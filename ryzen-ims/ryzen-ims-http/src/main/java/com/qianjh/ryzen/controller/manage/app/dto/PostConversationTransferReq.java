package com.qianjh.ryzen.controller.manage.app.dto;

import jakarta.validation.constraints.NotNull;

public record PostConversationTransferReq(
        @NotNull
        Long serviceAccountId,
        String remark
) {
}
