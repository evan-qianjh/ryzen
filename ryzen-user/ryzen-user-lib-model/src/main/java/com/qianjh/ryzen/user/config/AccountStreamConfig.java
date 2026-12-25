package com.qianjh.ryzen.user.config;

import com.qianjh.ryzen.user.stream.account.account.AccountCreatedStream;
import com.qianjh.ryzen.user.stream.account.account.AccountPatchedStream;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class AccountStreamConfig {

    @Bean
    @ConditionalOnMissingBean(AccountCreatedStream.Publisher.class)
    public AccountCreatedStream.Publisher accountCreatedStreamPublisher() {
        return _ -> {
            throw new UnsupportedOperationException(
                    "AccountCreatedStream.Publisher is not configured"
            );
        };
    }

    @Bean
    @ConditionalOnMissingBean(AccountCreatedStream.Subscriber.class)
    public AccountCreatedStream.Subscriber accountCreatedStreamSubscriber() {
        return _ -> {
            throw new UnsupportedOperationException(
                    "AccountCreatedStream.Subscriber is not configured"
            );
        };
    }

    @Bean
    @ConditionalOnMissingBean(AccountPatchedStream.Publisher.class)
    public AccountPatchedStream.Publisher accountPatchedStreamPublisher() {
        return _ -> {
            throw new UnsupportedOperationException(
                    "AccountPatchedStream.Publisher is not configured"
            );
        };
    }

    @Bean
    @ConditionalOnMissingBean(AccountPatchedStream.Subscriber.class)
    public AccountPatchedStream.Subscriber accountPatchedStreamSubscriber() {
        return _ -> {
            throw new UnsupportedOperationException(
                    "AccountPatchedStream.Subscriber is not configured"
            );
        };
    }
}
