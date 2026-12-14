package com.qianjh.ryzen.stream.publisher;

import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.stream.model.StreamPayload;
import com.qianjh.ryzen.ims.stream.im_message.im_message.ImMessageRead;
import com.qianjh.ryzen.stream.producer.ImMessageStreamProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImMessageReadPublisherImpl implements ImMessageRead.Publisher {
    private final ImMessageStreamProducer producer;

    @Override
    public void publish(ImMessageRead.Body body) {
        StreamPayload<ImMessageRead.Body> payload = StreamPayload.<ImMessageRead.Body>builder()
                .domain(getDomain())
                .type(getType())
                .body(body)
                .build();
        producer.publish(payload, IdUtils.toString(body.getId()), body.getTenantId());
    }
}
