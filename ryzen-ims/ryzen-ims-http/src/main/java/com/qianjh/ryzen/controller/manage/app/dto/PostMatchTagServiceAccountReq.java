package com.qianjh.ryzen.controller.manage.app.dto;

import jakarta.validation.constraints.NotNull;

public record PostMatchTagServiceAccountReq(
        @NotNull
        Long matchTagId,
        @NotNull
        Long serviceAccountId
) {
}
