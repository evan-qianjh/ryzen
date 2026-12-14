package com.qianjh.ryzen.controller.tenant.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qianjh.ryzen.controller.tenant.app.dto.GetMessagesResp;
import com.qianjh.ryzen.controller.tenant.app.dto.PostMessageReq;
import com.qianjh.ryzen.entity.*;
import com.qianjh.ryzen.framework.common.dto.CursorPage;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderTenant;
import com.qianjh.ryzen.framework.common.util.DateTimeUtils;
import com.qianjh.ryzen.framework.common.util.GsonUtils;
import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.http.controller.tenant._TenantAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.framework.http.webmvc.util.PageUtils;
import com.qianjh.ryzen.ims.dto.CardMessageTaskContent;
import com.qianjh.ryzen.ims.enums.ImAccountAssignStatus;
import com.qianjh.ryzen.ims.enums.ImAccountExecutorStatus;
import com.qianjh.ryzen.ims.enums.MessageContentType;
import com.qianjh.ryzen.ims.enums.SchedulerTaskType;
import com.qianjh.ryzen.plugin.aliyun.oss.service.PluginAliyunOssService;
import com.qianjh.ryzen.service.*;
import com.qianjh.ryzen.service.dto.AppToSchedulerTaskContent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.qianjh.ryzen.framework.http.controller.tenant._TenantAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "消息")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class ImMessage_TenantAppController extends _TenantAppController {

    private final ImCardService imCardService;
    private final ImAccountService imAccountService;
    private final ImMessageService imMessageService;
    private final SchedulerService schedulerService;
    private final ImConversationService conversationService;
    private final ServiceAccountService serviceAccountService;
    private final PluginAliyunOssService pluginAliyunOssService;

    @Operation(summary = "分页查询对话(管理)")
    @GetMapping("/manage/messages")
    public Resp<CursorPage<GetMessagesResp>> managePage(@RequestHeader(GatewayHeaderTenant.OEM_ID) Long oemId,
                                                        @RequestHeader(GatewayHeaderTenant.TENANT_ID) Long tenantId,
                                                        @RequestHeader(GatewayHeaderTenant.ACCOUNT_ID) Long accountId,
                                                        //
                                                        @RequestParam(required = false) Long conversationId,
                                                        @RequestParam(required = false) Boolean read,
                                                        @RequestParam(required = false) Long fromId,
                                                        @RequestParam(required = false) Integer limit) {
        // TODO
        return Resp.successOf(null);
    }

    @Operation(summary = "分页查询对话(客服)")
    @GetMapping("/messages")
    public Resp<CursorPage<GetMessagesResp>> page(@RequestHeader(GatewayHeaderTenant.OEM_ID) Long oemId,
                                                  @RequestHeader(GatewayHeaderTenant.TENANT_ID) Long tenantId,
                                                  @RequestHeader(GatewayHeaderTenant.ACCOUNT_ID) Long accountId,
                                                  //
                                                  Long conversationId,
                                                  @RequestParam(required = false) Boolean read,
                                                  @RequestParam(required = false) Long fromId,
                                                  @RequestParam(required = false) Integer limit) {
        int pageSize = safePageSize(limit);
        List<ImMessage> entities = imMessageService.list(new LambdaQueryWrapper<ImMessage>()
                .eq(ImMessage::getOemId, oemId)
                .eq(ImMessage::getTenantId, tenantId)
                .eq(ImMessage::getConversationId, conversationId)
                //
                .lt(fromId != null, ImMessage::getMessageSeq, fromId)
                .eq(read != null, ImMessage::getRead, read)
                .orderByDesc(ImMessage::getMessageSeq)
                .last("limit " + pageSize)
        );

        List<GetMessagesResp> records = entities.stream()
                .map(e -> GetMessagesResp.builder()
                        .id(IdUtils.toString(e.getId()))
                        .seq(IdUtils.toString(e.getMessageSeq()))
                        .direction(e.getDirection())
                        .senderName(e.getSenderName())
                        .senderAvatar(e.getSenderAvatar())
                        .sentTime(DateTimeUtils.getTime(e.getSentTime()))
                        .content(e.getContent())
                        .contentType(e.getContentType())
                        .read(e.getRead())
                        .readTime(DateTimeUtils.getTime(e.getReadTime()))
                        .build()
                ).toList();

        CursorPage<GetMessagesResp> result = PageUtils.wrap(records, pageSize);
        return Resp.successOf(result);
    }

    @Operation(summary = "创建消息")
    @PostMapping("/message")
    public Resp<?> create(@RequestHeader(GatewayHeaderTenant.OEM_ID) Long oemId,
                          @RequestHeader(GatewayHeaderTenant.TENANT_ID) Long tenantId,
                          @RequestHeader(GatewayHeaderTenant.ACCOUNT_ID) Long accountId,
                          @RequestBody @Validated PostMessageReq body
    ) {
        //
        ServiceAccount serviceAccount = serviceAccountService.getByUk(oemId, tenantId, accountId);
        if (serviceAccount == null) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }
        //
        ImConversation imConversation = conversationService.getById(body.conversationId());
        if (imConversation == null) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }
        //
        ImAccount imAccount = imAccountService.getById(imConversation.getImAccountId());
        if (imAccount == null) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }
        //
        if (imAccount.getAssignStatus() != ImAccountAssignStatus.ASSIGNED || imAccount.getExecutorAssignmentId() == null) {
            return Resp.failure("请先分配执行器");
        }
        if (imAccount.getExecutorStatus() != ImAccountExecutorStatus.STARTED) {
            return Resp.failure("请先启动执行器");
        }

        // 转换内容
        AppToSchedulerTaskContent content = convertContent(oemId, tenantId, body.contentType(), body.content());
        if (content == null) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }
        // 创建任务
        schedulerService.createTask(serviceAccount, imAccount, imConversation, SchedulerTaskType.SEND_MESSAGE, content);

        return Resp.success();
    }

    @Operation(summary = "标记已读")
    @PostMapping("/message/{id}/read")
    public Resp<?> postRead(@RequestHeader(GatewayHeaderTenant.OEM_ID) Long oemId,
                            @RequestHeader(GatewayHeaderTenant.TENANT_ID) Long tenantId,
                            @RequestHeader(GatewayHeaderTenant.ACCOUNT_ID) Long accountId,
                            @PathVariable Long id) {
        ImMessage message = imMessageService.getById(oemId, tenantId, id);
        if (message == null) {
            return Resp.failure(McUtils.i18n(RespMc.TARGET_NOT_EXIST));
        }

        ServiceAccount serviceAccount = serviceAccountService.getByUk(oemId, tenantId, accountId);
        if (serviceAccount == null) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }

        boolean success = imMessageService.read(message, serviceAccount);

        return success ? Resp.success() : Resp.failure();
    }

    /**
     * 转换内容
     * @param oemId OEM
     * @param tenantId 租户
     * @param contentType 内容类型
     * @param content 内容
     * @return 任务内容
     */
    private AppToSchedulerTaskContent convertContent(Long oemId, Long tenantId, MessageContentType contentType, String content) {
        String contentText;
        switch (contentType) {
            case IMAGE, VIDEO, FILE -> contentText = pluginAliyunOssService.getObjectUrl(oemId, content);
            case CARD -> {
                ImCard imCard = imCardService.getById(oemId, tenantId, IdUtils.ofString(content));
                if (imCard == null) {
                    log.error("IM卡片不存在 ::: content={}", content);
                    return null;
                }
                contentText = GsonUtils.toJson(
                        CardMessageTaskContent.builder()
                                .type(imCard.getType())
                                .coverImage(pluginAliyunOssService.getObjectUrl(oemId, imCard.getCoverImage()))
                                .title(imCard.getTitle())
                                .subTitle(imCard.getSubTitle())
                                .build()
                );
            }
            // TEXT
            default -> contentText = content;
        }
        if (StringUtils.isBlank(contentText)) {
            log.error("转换内容失败 ::: contentType={}, content={}", contentType, content);
            return null;
        }
        return AppToSchedulerTaskContent.builder()
                .content(contentText)
                .contentType(contentType)
                .build();
    }
}
