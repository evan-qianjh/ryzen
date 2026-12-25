package com.qianjh.ryzen.stream.publisher;

import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.stream.model.StreamPayload;
import com.qianjh.ryzen.stream.producer.AccountStreamProducer;
import com.qianjh.ryzen.user.stream.account.account.AccountCreatedStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountCreatedStreamPublisher implements AccountCreatedStream.Publisher {
    private final AccountStreamProducer producer;

    @Override
    public void publish(AccountCreatedStream.Body body) {
        StreamPayload<AccountCreatedStream.Body> payload = StreamPayload.<AccountCreatedStream.Body>builder()
                .domain(getDomain())
                .type(getType())
                .body(body)
                .build();
        producer.publish(payload, IdUtils.toString(body.id()), body.oemId());
    }

}
