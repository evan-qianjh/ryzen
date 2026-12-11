package com.qianjh.ryzen.ims.dto;

import com.qianjh.ryzen.ims.enums.MessageCardType;
import lombok.Builder;

@Builder(toBuilder = true)
public record MessageCard<T>(
        MessageCardType type,
        String coverImage,
        String title,
        String subTitle,
        String link,
        T extra
) {

    @Builder(toBuilder = true)
    public record Goods(
            String salePrice
    ) {
    }
}
