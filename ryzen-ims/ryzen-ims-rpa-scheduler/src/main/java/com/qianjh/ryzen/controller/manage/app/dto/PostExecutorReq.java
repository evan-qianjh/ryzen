package com.qianjh.ryzen.controller.manage.app.dto;

import jakarta.validation.constraints.NotNull;

public record PostExecutorReq(
        @NotNull
        String code
) {
}
