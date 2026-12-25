package com.qianjh.ryzen.user.stream.account;


import com.qianjh.ryzen.framework.stream.model.Stream;

public interface AccountStream<T> extends Stream<T> {
    String DOMAIN = "ACCOUNT";

    @Override
    default String getDomain() {
        return DOMAIN;
    }
}
