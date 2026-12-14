package com.qianjh.ryzen.topic._private.ims_message.model;

import lombok.Builder;

import java.util.List;


@Builder(toBuilder = true)
public record InsertData(
        String id,
        String seq,
        String direction,
        String senderName,
        String senderAvatar,
        String content,
        String contentType,
        Long sentTime,
        Boolean read,
        Long readTime,
        Long version,
        Boolean preview,
        Conversation conversation
) {

    @Builder(toBuilder = true)
    public record Conversation(
            String id,
            String imType,
            String title,
            String subTitle,
            String avatar,
            List<String> matchTags
    ) {

    }
}
