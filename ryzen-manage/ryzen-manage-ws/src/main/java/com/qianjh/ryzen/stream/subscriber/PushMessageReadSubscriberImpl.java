package com.qianjh.ryzen.stream.subscriber;

import com.qianjh.ryzen.manage.stream.from_ims.push_message.PushMessageRead;
import com.qianjh.ryzen.topic._private.ims_message.ImsMessagePusher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author QianJH
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PushMessageReadSubscriberImpl implements PushMessageRead.Subscriber {

    private final ImsMessagePusher imsMessagePusher;

    @Override
    public void subscribe(PushMessageRead.Body body) {
        log.info("消费 PushMessageRead ::: {}", body);
        imsMessagePusher.pushRead(body);
    }
}
