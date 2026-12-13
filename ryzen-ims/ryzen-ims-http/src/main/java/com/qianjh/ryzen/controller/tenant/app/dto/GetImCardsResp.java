package com.qianjh.ryzen.controller.tenant.app.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record GetImCardsResp(
        String id,
        String coverImage,
        String title,
        String subTitle
) {
}
