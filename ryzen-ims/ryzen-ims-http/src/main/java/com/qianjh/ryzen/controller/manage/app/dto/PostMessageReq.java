package com.qianjh.ryzen.controller.manage.app.dto;

import com.qianjh.ryzen.ims.enums.MessageContentType;
import jakarta.validation.constraints.NotNull;

public record PostMessageReq(
        @NotNull
        Long conversationId,

        @NotNull
        String content,

        @NotNull
        MessageContentType contentType
) {
}
