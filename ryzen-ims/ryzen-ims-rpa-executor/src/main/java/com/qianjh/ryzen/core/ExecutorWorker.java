package com.qianjh.ryzen.core;

import com.qianjh.ryzen.browser.BrowserSession;
import com.qianjh.ryzen.browser.BrowserSessionFactory;
import com.qianjh.ryzen.config.ExecutorProperties;
import com.qianjh.ryzen.framework.common.util.GsonUtils;
import com.qianjh.ryzen.ims.dto.Assignment;
import com.qianjh.ryzen.ims.dto.CardMessageTaskContent;
import com.qianjh.ryzen.ims.dto.ExecutorMessage;
import com.qianjh.ryzen.ims.dto.ExecutorSnapshot;
import com.qianjh.ryzen.ims.enums.ExecutorOperationType;
import com.qianjh.ryzen.ims.enums.ExecutorStatus;
import com.qianjh.ryzen.ims.enums.ExecutorToSchedulerReportEventType;
import com.qianjh.ryzen.ims.enums.ExecutorToSchedulerTaskResult;
import com.qianjh.ryzen.ims.stream.executor_to_scheduler.report.ExecutorToSchedulerCommandResponse;
import com.qianjh.ryzen.ims.stream.executor_to_scheduler.report.ExecutorToSchedulerTaskResponse;
import com.qianjh.ryzen.ims.stream.scheduler_to_executor.command.SchedulerToExecutorCommandRequest;
import com.qianjh.ryzen.ims.stream.scheduler_to_executor.command.SchedulerToExecutorTaskRequest;
import com.qianjh.ryzen.transport.ExecutorTransport;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 执行器Worker
 *
 * @author QianJH
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExecutorWorker {

    private volatile BrowserSession session;
    private volatile Assignment assignment;

    private final ExecutorTransport transport;
    private final ExecutorProperties properties;
    private final FileDownloader fileDownloader;
    private final BrowserSessionFactory browserSessionFactory;

    /**
     * 指令队列
     */
    private final BlockingQueue<SchedulerToExecutorCommandRequest.Body> commandQueue = new LinkedBlockingQueue<>();
    /**
     * 任务队列
     */
    private final PriorityBlockingQueue<QueuedTask> taskQueue = new PriorityBlockingQueue<>();
    /**
     * 已知任务ID集合
     */
    private final Set<Long> knownTaskIds = ConcurrentHashMap.newKeySet();
    /**
     * 原子计数，任务排序用
     */
    private final AtomicLong sequence = new AtomicLong();

    private volatile boolean running = true;
    private volatile ExecutorStatus status = ExecutorStatus.OFFLINE;
    private volatile ExecutorOperationType currentOperation = ExecutorOperationType.NONE;
    private volatile Long currentTaskId;
    private volatile String errorMessage;
    private Thread workerThread;


    @PostConstruct
    public void startup() {
        workerThread = new Thread(this::run, "browser-worker");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    /**
     * 接受指令
     *
     * @param command 指令
     */
    public void acceptCommand(SchedulerToExecutorCommandRequest.Body command) {
        if (!properties.getCode().equals(command.executorCode())) {
            return;
        }

        transport.commandResponse(ExecutorToSchedulerCommandResponse.Body.builder()
                .code(command.code())
                .executorCode(command.executorCode())
                .type(command.type())
                .build()
        );

        // 压入队列
        boolean success = commandQueue.offer(command);

        log.info("命令已受理 ::: command={}, success={}", command, success);
    }

    /**
     * 接受任务
     *
     * @param task 任务
     */
    public void acceptTask(SchedulerToExecutorTaskRequest.Body task) {
        if (task == null || task.taskId() == null) {
            throw new IllegalArgumentException("taskId must not be blank");
        }

        Assignment current = assignment;
        if (current == null) {
            log.debug("忽略任务-未分配 ::: task={}", task);
            return;
        }
        if (session == null) {
            log.debug("忽略任务-未初始化浏览器 ::: task={}", task);
            return;
        }
        if (status != ExecutorStatus.READY) {
            log.debug("忽略任务-非就绪状态 ::: task={}", task);
            return;
        }
        if (!properties.getCode().equals(task.executorCode())) {
            log.debug("忽略任务-非当前执行器 ::: task={}", task);
            return;
        }
        if (!current.id().equals(task.assignmentId())) {
            log.debug("忽略任务-非当前执行器分配 ::: task={}", task);
            return;
        }
        if (!knownTaskIds.add(task.taskId())) {
            log.warn("忽略任务-重复 ::: task={}", task);
            return;
        }

        // 任务受理
        transport.taskResponse(ExecutorToSchedulerTaskResponse.Body.builder()
                .assignmentId(task.assignmentId())
                .executorCode(task.executorCode())
                .taskId(task.taskId())
                .result(ExecutorToSchedulerTaskResult.ACCEPTED)
                .build());
        // 压入队列
        boolean success = taskQueue.offer(new QueuedTask(task, sequence.incrementAndGet()));
        log.info("任务已受理 ::: task={}, success={}", task, success);
    }


    /**
     * 在线程中执行
     */
    private void run() {
        // Executor 启动后立即注册
        status = ExecutorStatus.IDLE;
        transport.reportRegister(snapshot());

        // 上次采集时间
        Instant lastCollectedAt = Instant.EPOCH;

        while (running) {
            try {
                // ==================================================
                // 1. 未分配账号：阻塞等待 Scheduler 命令
                // ==================================================
                if (assignment == null) {
                    status = ExecutorStatus.IDLE;

                    // 阻塞获取
                    SchedulerToExecutorCommandRequest.Body command = commandQueue.take();
                    handleCommand(command);

                    continue;
                }

                // ==================================================
                // 2. 已分配账号，但尚未创建浏览器会话
                // ==================================================
                if (session == null) {
                    status = ExecutorStatus.STARTING;
                    transport.reportEvent(snapshot(), ExecutorToSchedulerReportEventType.STARTING);

                    session = browserSessionFactory.open(assignment);

                    lastCollectedAt = Instant.EPOCH;

                    status = ExecutorStatus.WAIT_LOGIN;
                    transport.reportEvent(snapshot(), ExecutorToSchedulerReportEventType.WAIT_LOGIN);

                    log.info("等待登录 ::: accountCode={}", assignment.accountCode());
                }

                // ==================================================
                // 3. 等待登录
                // ==================================================
                if (status == ExecutorStatus.WAIT_LOGIN) {
                    // 优先处理控制命令，例如 RELEASE_ACCOUNT
                    handlePendingCommand();

                    // 命令可能已经释放账号或关闭 Session
                    if (assignment == null || session == null) {
                        continue;
                    }

                    // 已登录
                    if (session.isLoggedIn()) {
                        status = ExecutorStatus.STARTED;
                        transport.reportEvent(snapshot(), ExecutorToSchedulerReportEventType.STARTED);

                        status = ExecutorStatus.READY;
                        errorMessage = null;

                        log.info("账户登录成功 ::: accountCode={}", assignment.accountCode());
                    }
                    // 未登录
                    else {
                        Thread.sleep(properties.getLoginCheckIntervalSeconds() * 1000);
                        continue;
                    }
                }

                // ==================================================
                // 4. 已登录：优先发送任务，按间隔执行采集
                // ==================================================
                if (status == ExecutorStatus.READY || status == ExecutorStatus.BUSY) {
                    // 优先处理控制命令
                    handlePendingCommand();

                    // 控制命令可能已经释放账号或关闭 Session
                    if (assignment == null || session == null) {
                        continue;
                    }

                    // 如果命令改变了状态，例如重新进入 WAIT_LOGIN
                    if (status != ExecutorStatus.READY && status != ExecutorStatus.BUSY) {
                        continue;
                    }

                    // ------------------------------------------
                    // 4.1 优先处理发送任务
                    // ------------------------------------------
                    QueuedTask queued = taskQueue.poll();
                    if (queued != null) {
                        executeTask(assignment, session, queued.task());
                        continue;
                    }

                    // ------------------------------------------
                    // 4.2 到达采集间隔才执行采集
                    // ------------------------------------------
                    Instant now = Instant.now();

                    // 超过了采集间隔
                    if (now.isAfter(lastCollectedAt.plusSeconds(properties.getCollectIntervalSeconds()))) {
                        // 采集
                        executeCollect(assignment, session);

                        lastCollectedAt = Instant.now();
                    } else {
                        // 高频轮询发送任务，避免发送延迟
                        Thread.sleep(250);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                status = ExecutorStatus.ERROR;
                errorMessage = e.getMessage();

                log.error("Executor browser loop failed", e);

                // 关闭异常的浏览器会话
                closeSession();

                // 注意：保留 assignment。
                // 账号租约由 Scheduler 管理，不能因为 Session 异常就认为账号已释放。
                if (running) {
                    try {
                        Thread.sleep(3_000);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        // ==================================================
        // 5. Executor 停止
        // ==================================================
        closeSession();

        status = ExecutorStatus.OFFLINE;
    }


    /**
     * 快照
     *
     * @return 快照
     */
    public ExecutorSnapshot snapshot() {
        Assignment current = assignment;

        return ExecutorSnapshot.builder()
                .executorCode(properties.getCode())
                .assignmentId(current == null ? null : current.id())
                .status(status)
                .currentOperation(currentOperation)
                .currentTaskId(currentTaskId)
                .errorMessage(errorMessage)
//                .time(System.currentTimeMillis())
                .build();
    }

    /**
     * 处理待执行的指令
     */
    private void handlePendingCommand() {
        SchedulerToExecutorCommandRequest.Body command;

        while ((command = commandQueue.poll()) != null) {
            handleCommand(command);
            // 可能在指令中销毁会话
            if (session == null) {
                return;
            }
        }
    }

    /**
     * 处理指令
     *
     * @param command 指令
     */
    private void handleCommand(SchedulerToExecutorCommandRequest.Body command) {
        // 非当前执行器
        if (!properties.getCode().equals(command.executorCode())) {
            return;
        }

        switch (command.type()) {
            case START -> start(command.assignment());
            case STOP -> stop();
            case RESTART -> restart();
//            case SHUTDOWN -> running = false;
            case SHUTDOWN -> shutdown();
        }
    }

    /**
     * 启动
     *
     * @param newAssignment 新的指派
     */
    private void start(Assignment newAssignment) {
        if (assignment != null) {
            log.warn("Executor already has an account assigned");
            return;
        }
        if (newAssignment == null) {
            throw new IllegalArgumentException("assignment is required");
        }

        assignment = newAssignment;

        status = ExecutorStatus.STARTING;

        log.info("Account assigned ::: accountCode={}", assignment.accountCode());
    }

    /**
     * 停止
     */
    private void stop() {
        Assignment current = this.assignment;

        if (current == null) {
            this.status = ExecutorStatus.IDLE;
            return;
        }

        log.info("释放账号, accountCode={}, id={}", current.accountCode(), current.id());

        // 停止接收新任务
//        this.status = ExecutorStatus.STARTING;
        this.status = ExecutorStatus.STOPPED;
        transport.reportEvent(snapshot(), ExecutorToSchedulerReportEventType.STOPPED);


        // 取消未执行任务
        cancelPendingTasks("Executor STOP");

        // 关闭浏览器
        closeSession();

        // 清理账号上下文
        this.assignment = null;

        // 恢复空闲状态
        this.status = ExecutorStatus.IDLE;

        log.info("账号释放完成, executorKey={}, accountCode={}", properties.getCode(), current.accountCode());
    }

    /**
     * 重启会话
     */
    private void restart() {
        Assignment current = this.assignment;

        if (current == null) {
            log.warn("当前没有账号分配，无法重启 Session");
            return;
        }

        log.info("准备重启浏览器会话, executorKey={}, accountKey={}",
                properties.getCode(),
                current.accountCode());

        // 停止接收新任务
        this.status = ExecutorStatus.STARTING;

        // 取消尚未执行的任务
        cancelPendingTasks("Executor RESTART");

        // 关闭旧会话
        closeSession();

        try {
            // 创建新会话
            this.session = browserSessionFactory.open(current);

            // 进入登录等待状态
            this.status = ExecutorStatus.WAIT_LOGIN;

            log.info("浏览器会话重启完成，等待登录, accountKey={}",
                    current.accountCode());

        } catch (Exception e) {
            this.status = ExecutorStatus.ERROR;

            log.error("浏览器会话重启失败, accountKey={}",
                    current.accountCode(), e);

            // TODO reportExecutorError(e);
        }
    }

    /**
     * 销毁浏览器会话
     */
    private void closeSession() {
        BrowserSession current = session;
        session = null;

        if (current != null) {
            try {
                current.close();
            } catch (Exception e) {
                log.error("Failed to close browser session", e);
            }
        }
    }

    /**
     * 执行采集
     *
     * @param assignment 分配
     * @param session 会话
     */
    private void executeCollect(Assignment assignment, BrowserSession session) {
        status = ExecutorStatus.BUSY;
        currentOperation = ExecutorOperationType.COLLECT;
        currentTaskId = null;
        try {
            for (ExecutorMessage message : session.collectMessages(assignment)) {
                transport.reportMessage(message);
            }
        } catch (Exception e) {
            errorMessage = "COLLECT: " + e.getMessage();
            log.error("Message collection failed", e);
        } finally {
            currentOperation = ExecutorOperationType.NONE;
            status = ExecutorStatus.READY;
        }
    }

    /**
     * 执行发消息
     *
     * @param assignment 分派
     * @param session 会话
     * @param task    任务
     */
    private void executeTask(Assignment assignment, BrowserSession session, SchedulerToExecutorTaskRequest.Body task) {
        status = ExecutorStatus.BUSY;
        currentOperation = ExecutorOperationType.SEND;
        currentTaskId = task.taskId();
        transport.taskResponse(ExecutorToSchedulerTaskResponse.Body.builder()
                .assignmentId(task.assignmentId())
                .executorCode(task.executorCode())
                .taskId(task.taskId())
                .result(ExecutorToSchedulerTaskResult.RUNNING)
                .build()
        );
        Path filePath = null;
        try {
            // 执行并拿到回执(消息ID)
            String receiptCode = null;

            // 根据任务类型
            switch (task.type()) {
                // 发消息
                case SEND_MESSAGE -> {
                    switch (task.contentType()) {
                        // 文本
                        case TEXT ->
                                receiptCode = session.sendText(assignment, task.conversationCode(), task.content());
                        // 图片
                        case IMAGE -> {
                            filePath = fileDownloader.download(task.content());
                            receiptCode = session.sendImage(assignment, task.conversationCode(), filePath);
                        }
                        case VIDEO -> {
                            filePath = fileDownloader.download(task.content());
                            receiptCode = session.sendVideo(assignment, task.conversationCode(), filePath);
                        }
                        case FILE -> {
                            filePath = fileDownloader.download(task.content());
                            receiptCode = session.sendFile(assignment, task.conversationCode(), filePath);
                        }
                        // 卡片
                        case CARD -> {
                            CardMessageTaskContent content = GsonUtils.GSON.fromJson(task.content(), CardMessageTaskContent.class);
                            receiptCode = session.sendCard(assignment, task.conversationCode(), content);
                        }
                        // 兜底
                        default -> receiptCode = session.sendText(assignment, task.conversationCode(), task.content());
                    }
                }
            }

            transport.taskResponse(ExecutorToSchedulerTaskResponse.Body.builder()
                    .assignmentId(assignment.id())
                    .executorCode(properties.getCode())
                    .taskId(task.taskId())
                    .result(ExecutorToSchedulerTaskResult.SUCCESS)
                    .errorMessage(null)
                    .receiptCode(receiptCode)
                    .build());

        } catch (Exception e) {
            // A browser exception can happen after the platform accepted the message.
            // UNKNOWN prevents the scheduler from blindly retrying and sending duplicates.
            errorMessage = "SEND: " + e.getMessage();
            log.error("Send task outcome is unknown: {}", task.taskId(), e);
            transport.taskResponse(ExecutorToSchedulerTaskResponse.Body.builder()
                    .assignmentId(assignment.id())
                    .executorCode(properties.getCode())
                    .taskId(task.taskId())
                    .result(ExecutorToSchedulerTaskResult.UNKNOWN)
                    .errorMessage(e.getMessage())
                    .build());
        } finally {
            currentTaskId = null;
            currentOperation = ExecutorOperationType.NONE;
            status = ExecutorStatus.READY;

            if (filePath != null) {
                try {
                    Files.deleteIfExists(filePath);
                } catch (IOException e) {
                    log.error("删除文件失败 ::: filePath={}", filePath, e);
                }
            }
        }
    }

    /**
     * 取消待执行的任务
     *
     * @param reason 原因
     */
    private void cancelPendingTasks(String reason) {
        Assignment current = this.assignment;

        if (current == null) {
            return;
        }

        List<QueuedTask> cancelledTasks = new ArrayList<>();

        taskQueue.drainTo(cancelledTasks);

        for (QueuedTask queue : cancelledTasks) {
            SchedulerToExecutorTaskRequest.Body task = queue.task;
            // 只取消当前账号分配下的任务
            if (!Objects.equals(task.assignmentId(), current.id())) {
                // 理论上不应该出现其他分配的任务，避免误取消
                taskQueue.offer(queue);
                continue;
            }

            try {
                transport.taskResponse(ExecutorToSchedulerTaskResponse.Body.builder()
                        .assignmentId(assignment.id())
                        .executorCode(properties.getCode())
                        .taskId(task.taskId())
                        .result(ExecutorToSchedulerTaskResult.CANCELED)
                        .errorMessage(reason)
                        .build()
                );
            } catch (Exception e) {
                log.error("上报任务取消结果失败, taskId={}", task.taskId(), e);
            }
        }

        log.info("取消待执行任务, executorKey={}, accountKey={}, count={}",
                properties.getCode(),
                current.accountCode(),
                cancelledTasks.size());
    }


    @PreDestroy
    public void shutdown() {
        running = false;
        if (workerThread != null) {
            workerThread.interrupt();
            try {
                workerThread.join(5_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private record QueuedTask(SchedulerToExecutorTaskRequest.Body task,
                              long sequence) implements Comparable<QueuedTask> {
        @Override
        public int compareTo(QueuedTask other) {
            return Long.compare(sequence, other.sequence);
        }
    }
}
