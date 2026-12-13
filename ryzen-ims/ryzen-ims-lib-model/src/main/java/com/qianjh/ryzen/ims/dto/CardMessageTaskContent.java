package com.qianjh.ryzen.ims.dto;

import com.qianjh.ryzen.ims.enums.MessageCardType;
import lombok.Builder;

@Builder(toBuilder = true)
public record CardMessageTaskContent(
        MessageCardType type,
        String coverImage,
        String title,
        String subTitle
) {

}
