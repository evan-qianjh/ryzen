package com.qianjh.ryzen.manage.stream.from_ims;


import com.qianjh.ryzen.framework.stream.model.Stream;

public interface PushMessage<T> extends Stream<T> {
    String DOMAIN = "PUSH_MESSAGE";

    @Override
    default String getDomain() {
        return DOMAIN;
    }
}
