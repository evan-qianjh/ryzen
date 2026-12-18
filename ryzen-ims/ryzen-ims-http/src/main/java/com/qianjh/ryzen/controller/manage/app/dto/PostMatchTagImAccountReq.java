package com.qianjh.ryzen.controller.manage.app.dto;

import jakarta.validation.constraints.NotNull;

public record PostMatchTagImAccountReq(
        @NotNull
        Long matchTagId,
        @NotNull
        Long imAccountId
) {
}
