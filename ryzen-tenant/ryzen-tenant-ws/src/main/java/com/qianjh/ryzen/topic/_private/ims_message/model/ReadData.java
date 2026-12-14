package com.qianjh.ryzen.topic._private.ims_message.model;

import lombok.Builder;


@Builder(toBuilder = true)
public record ReadData(
        String id,
        String seq,
        Long readTime,
        String conversationId
) {
}
