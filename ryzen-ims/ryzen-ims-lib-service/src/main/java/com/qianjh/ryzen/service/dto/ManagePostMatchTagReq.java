package com.qianjh.ryzen.service.dto;


import jakarta.validation.constraints.NotNull;

public record ManagePostMatchTagReq(
        @NotNull
        String tag,
        String group
) {
}
