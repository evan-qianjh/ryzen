package com.qianjh.ryzen.user.stream.account.account;

import com.qianjh.ryzen.framework.stream.publisher.StreamPublisher;
import com.qianjh.ryzen.framework.stream.subscriber.StreamSubscriber;
import com.qianjh.ryzen.user.stream.account.AccountStream;
import lombok.Builder;

/**
 * 账户修改stream
 *
 * @param <T>
 * @author QianJH
 */
public interface AccountPatchedStream<T> extends AccountStream<T> {
    String TYPE = "PATCHED";

    /**
     * 报文体
     */
    @Builder(toBuilder = true)
    record Body(Long id, Long oemId) {
    }

    /**
     * 发布者
     */
    interface Publisher extends StreamPublisher<AccountPatchedStream.Body> {
        @Override
        default String getDomain() {
            return DOMAIN;
        }

        @Override
        default String getType() {
            return TYPE;
        }

        @Override
        default Class<AccountPatchedStream.Body> getBodyClass() {
            return AccountPatchedStream.Body.class;
        }

        void publish(AccountPatchedStream.Body body);
    }

    /**
     * 订阅者
     */
    interface Subscriber extends StreamSubscriber<Body> {
        @Override
        default String getDomain() {
            return DOMAIN;
        }

        @Override
        default String getType() {
            return TYPE;
        }

        @Override
        default Class<Body> getBodyClass() {
            return Body.class;
        }
    }
}
