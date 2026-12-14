package com.qianjh.ryzen.browser;


import com.qianjh.ryzen.ims.dto.Assignment;
import com.qianjh.ryzen.ims.dto.CardMessageTaskContent;
import com.qianjh.ryzen.ims.dto.ExecutorMessage;

import java.nio.file.Path;
import java.util.List;

/**
 * 浏览器会话
 * <p>
 * 所有方法都必须由创建该会话的ExecutorWorker线程来调用。
 * <p>
 * All methods must be called by the executor worker thread that created the session.
 *
 * @author QianJH
 */
public interface BrowserSession extends AutoCloseable {
    /**
     * 是否已登录
     *
     * @return 是否
     */
    boolean isLoggedIn();

    /**
     * 采集消息
     * @param assignment 分配
     * @return 消息集合
     */
    List<ExecutorMessage> collectMessages(Assignment assignment);

    /**
     * 发送文本
     * @param assignment 分配
     * @param conversationCode 对话
     * @param content        内容
     * @return 回执
     */
    String sendText(Assignment assignment, String conversationCode, String content);

    /**
     * 发送图片
     * @param assignment 分配
     * @param conversationCode 对话
     * @param file 文件
     * @return 回执
     */
    String sendImage(Assignment assignment, String conversationCode, Path file);

    /**
     * 发送视频
     * @param assignment 分配
     * @param conversationCode 对话
     * @param file 文件
     * @return 回执
     */
    String sendVideo(Assignment assignment, String conversationCode, Path file);

    /**
     * 发送文件
     * @param assignment 分配
     * @param conversationCode 对话
     * @param file 文件
     * @return 回执
     */
    String sendFile(Assignment assignment, String conversationCode, Path file);

    /**
     * 发送卡片
     * @param assignment 分配
     * @param conversationCode 对话
     * @param content 内容
     * @return 回执
     */
    String sendCard(Assignment assignment, String conversationCode, CardMessageTaskContent content);

    @Override
    void close();
}
