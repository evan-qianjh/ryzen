package com.qianjh.ryzen.topic._private.ims_message;


import com.qianjh.ryzen.manage.stream.from_ims.push_message.PushMessageInsert;
import com.qianjh.ryzen.manage.stream.from_ims.push_message.PushMessageRead;

public interface ImsMessagePusher {

    /**
     * 推送新增
     * @param payload 报文体
     */
    void pushInsert(PushMessageInsert.Body payload);

    /**
     * 推送已读
     * @param payload 报文体
     */
    void pushRead(PushMessageRead.Body payload);
}
