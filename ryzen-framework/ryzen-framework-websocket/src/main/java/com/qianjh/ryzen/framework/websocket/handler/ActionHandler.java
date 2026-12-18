package com.qianjh.ryzen.framework.websocket.handler;

import com.qianjh.ryzen.framework.websocket.message.RequestMessage;
import io.netty.channel.Channel;

/**
 *
 * @author QianJH
 */
public interface ActionHandler {

    /**
     * 处理
     *
     * @param client   客户端
     * @param oemId    OEM
     * @param request  请求
     */
    void handle(Channel client, Long oemId, RequestMessage request);
}
