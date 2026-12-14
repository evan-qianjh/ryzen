package com.qianjh.ryzen.tenant.stream.from_ims.push_message;

import com.qianjh.ryzen.framework.stream.publisher.StreamPublisher;
import com.qianjh.ryzen.framework.stream.subscriber.StreamSubscriber;
import com.qianjh.ryzen.tenant.stream.from_ims.PushMessage;
import lombok.Builder;

/**
 *
 * @param <T>
 * @author QianJH
 */
public interface PushMessageRead<T> extends PushMessage<T> {
    String TYPE = "READ";

    /**
     * 报文体
     */
    @Builder(toBuilder = true)
    record Body(
            Long oemId,
            Long tenantId,
            Long id,
            Long seq,
            Long readTime,

            //
            Long conversationId,
            Long serviceAccountId
    ) {

    }

    /**
     * 发布者
     */
    interface Publisher extends StreamPublisher<Body> {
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

        void publish(Body body);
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
