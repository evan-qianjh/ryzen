package com.qianjh.ryzen.stream.subscriber;

import com.qianjh.ryzen.user.stream.account.account.AccountCreatedStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author QianJH
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserAccountCreatedStreamSubscriber implements AccountCreatedStream.Subscriber {

    @Override
    public void subscribe(AccountCreatedStream.Body body) {
        log.info("消费 UserAccountCreatedStream ::: {}", body);
        // TODO
    }
}
