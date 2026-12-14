package com.qianjh.ryzen.stream.subscriber;

import com.qianjh.ryzen.entity.ImMessage;
import com.qianjh.ryzen.framework.common.util.DateTimeUtils;
import com.qianjh.ryzen.ims.stream.im_message.im_message.ImMessageRead;
import com.qianjh.ryzen.service.ImMessageService;
import com.qianjh.ryzen.tenant.stream.from_ims.push_message.PushMessageRead;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author QianJH
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImMessageReadSubscriberImpl implements ImMessageRead.Subscriber {

    private final ImMessageService imMessageService;
    private final PushMessageRead.Publisher pushMessageReadPublisher;

    @Override
    public void subscribe(ImMessageRead.Body body) {
        log.debug("消费 ImMessageRead ::: {}", body);
        Long oemId = body.getOemId();
        Long tenantId = body.getTenantId();

        ImMessage imMessage = imMessageService.getById(oemId, tenantId, body.getId());
        if (imMessage == null) {
            log.error("ImMessage不存在 ::: {}", body);
            return;
        }

        // build message
        PushMessageRead.Body message = PushMessageRead.Body.builder()
                .oemId(oemId)
                .tenantId(tenantId)
                .id(imMessage.getId())
                .seq(imMessage.getMessageSeq())
                .readTime(DateTimeUtils.getTime(imMessage.getReadTime()))
                .build();
        pushMessageReadPublisher.publish(message);

        log.info("消息创建，推送ws消息-READ ::: messageId={}, isFromReceipt={}", imMessage.getId(), imMessage.isFromReceipt());
    }
}
