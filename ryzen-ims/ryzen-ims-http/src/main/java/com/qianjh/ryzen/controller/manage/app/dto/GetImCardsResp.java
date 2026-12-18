package com.qianjh.ryzen.controller.manage.app.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record GetImCardsResp(
        String id,
        String coverImage,
        String title,
        String subTitle
) {
}
