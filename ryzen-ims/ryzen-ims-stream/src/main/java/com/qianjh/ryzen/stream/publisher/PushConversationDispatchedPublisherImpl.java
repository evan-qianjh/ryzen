package com.qianjh.ryzen.stream.publisher;

import com.qianjh.ryzen.framework.common.util.IdUtils;
import com.qianjh.ryzen.framework.stream.model.StreamPayload;
import com.qianjh.ryzen.manage.stream.from_ims.push_conversation.PushConversationDispatched;
import com.qianjh.ryzen.stream.producer.ToManageTopic_StreamProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 *
 * @author QianJH
 */
@Component
@RequiredArgsConstructor
public class PushConversationDispatchedPublisherImpl implements PushConversationDispatched.Publisher {
    private final ToManageTopic_StreamProducer producer;

    @Override
    public void publish(PushConversationDispatched.Body body) {
        StreamPayload<PushConversationDispatched.Body> payload = StreamPayload.<PushConversationDispatched.Body>builder()
                .domain(getDomain())
                .type(getType())
                .body(body)
                .build();
        producer.publish(payload, IdUtils.toString(body.id()), body.oemId());
    }
}
