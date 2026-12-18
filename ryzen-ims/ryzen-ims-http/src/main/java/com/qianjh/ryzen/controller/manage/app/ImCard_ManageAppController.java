package com.qianjh.ryzen.controller.manage.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qianjh.ryzen.controller.manage.app.dto.GetImCardsResp;
import com.qianjh.ryzen.entity.ImAccount;
import com.qianjh.ryzen.entity.ImCard;
import com.qianjh.ryzen.entity.ImConversation;
import com.qianjh.ryzen.framework.common.header.GatewayHeaderManageApp;
import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.http.controller.manage._ManageAppController;
import com.qianjh.ryzen.framework.http.model.Resp;
import com.qianjh.ryzen.framework.http.model.RespMc;
import com.qianjh.ryzen.framework.http.webmvc.util.McUtils;
import com.qianjh.ryzen.ims.enums.MessageCardType;
import com.qianjh.ryzen.plugin.aliyun.oss.service.PluginAliyunOssService;
import com.qianjh.ryzen.service.ImAccountService;
import com.qianjh.ryzen.service.ImCardService;
import com.qianjh.ryzen.service.ImConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.qianjh.ryzen.framework.http.controller.manage._ManageAppController.PATH_PREFIX;

@Slf4j
@Tag(name = "卡片")
@RestController
@RequestMapping(PATH_PREFIX)
@RequiredArgsConstructor
public class ImCard_ManageAppController extends _ManageAppController {

    private final ImCardService imCardService;
    private final ImAccountService imAccountService;
    private final ImConversationService imConversationService;
    private final PluginAliyunOssService pluginAliyunOssService;

    @Operation(summary = "查询列表")
    @GetMapping("/im-cards")
    public Resp<List<GetImCardsResp>> list(@RequestHeader(GatewayHeaderManageApp.OEM_ID) Long oemId,
                                           @RequestHeader(GatewayHeaderManageApp.ACCOUNT_ID) Long accountId,
                                           Long conversationId,
                                           MessageCardType type) {
        ImConversation imConversation = imConversationService.getById(oemId, conversationId);
        if (imConversation == null) {
            return Resp.failure(McUtils.i18n(RespMc.ILLEGAL_ARGUMENT));
        }
        ImAccount imAccount = imAccountService.getById(oemId, imConversation.getImAccountId());
        if (imAccount == null) {
            return Resp.failure(McUtils.i18n(RespMc.SYSTEM_EXCEPTION));
        }

        List<ImCard> entities = imCardService.list(new LambdaQueryWrapper<ImCard>()
                        .eq(ImCard::getImType, imAccount.getImType())
                        .eq(ImCard::getType, type)
                // TODO orderBy
        );

        List<GetImCardsResp> result = entities.stream()
                .map(e -> GetImCardsResp.builder()
                        .id(IdUtils.toString(e.getId()))
                        .coverImage(pluginAliyunOssService.getObjectUrl(oemId, e.getCoverImage()))
                        .title(e.getTitle())
                        .subTitle(e.getSubTitle())
                        .build()
                ).toList();
        return Resp.successOf(result);
    }
}
