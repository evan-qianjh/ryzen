package com.qianjh.ryzen.controller.manage.app.dto;

import com.qianjh.ryzen.ims.enums.MessageContentType;
import com.qianjh.ryzen.ims.enums.MessageDirection;
import lombok.Builder;

@Builder(toBuilder = true)
public record GetMessagesResp(
        String id,
        String seq,
        MessageDirection direction,
        String senderName,
        String senderAvatar,
        Long sentTime,
        String content,
        MessageContentType contentType,
        Long readTime
) {
}
