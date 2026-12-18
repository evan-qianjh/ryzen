package com.qianjh.ryzen.framework.websocket.topic;

import io.netty.channel.ChannelId;

import java.util.List;

/**
 *
 * @author QianJH
 */
public interface TopicManager {

    void subscribe(Long oemId, ChannelId clientId, String topicKey);

    default void subscribe(Long oemId, ChannelId clientId, List<String> topicKeys) {
        for (String topicKey : topicKeys) {
            subscribe(oemId, clientId, topicKey);
        }
    }

    void unsubscribe(Long oemId, ChannelId clientId, String topicKey);

    default void unsubscribe(Long oemId, ChannelId clientId, List<String> topicKeys) {
        for (String topicKey : topicKeys) {
            unsubscribe(oemId, clientId, topicKey);
        }
    }

    void unsubscribe(Long oemId, ChannelId clientId);

}
