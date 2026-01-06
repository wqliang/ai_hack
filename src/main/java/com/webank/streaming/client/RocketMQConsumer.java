package com.webank.streaming.client;

import com.webank.streaming.util.JsonUtils;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.MessageExt;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;

/**
 * RocketMQ Message Consumer Wrapper
 */
public class RocketMQConsumer {
    private final DefaultMQPushConsumer consumer;
    private final String nameServer;
    private final String groupName;
    private final ConcurrentMap<String, Consumer<String>> messageHandlers = new ConcurrentHashMap<>();
    
    public RocketMQConsumer(String nameServer, String groupName) {
        this.nameServer = nameServer;
        this.groupName = groupName;
        this.consumer = new DefaultMQPushConsumer(groupName);
        this.consumer.setNamesrvAddr(nameServer);
        this.consumer.setConsumeThreadMin(1);
        this.consumer.setConsumeThreadMax(4);
    }
    
    /**
     * Subscribe to Topic
     */
    public void subscribe(String topic, Consumer<String> messageHandler) throws MQClientException {
        consumer.subscribe(topic, "*");
        consumer.registerMessageListener(new MessageListener());
        consumer.start();
        messageHandlers.put(topic, messageHandler);
    }
    
    /**
     * Unsubscribe from Topic
     */
    public void unsubscribe(String topic) {
        messageHandlers.remove(topic);
        try {
            consumer.unsubscribe(topic);
        } catch (Exception e) {
            // Ignore unsubscribe exceptions
        }
    }
    
    /**
     * Shutdown consumer
     */
    public void shutdown() {
        if (consumer != null) {
            consumer.shutdown();
        }
    }
    
    /**
     * Set consume thread count
     */
    public void setConsumeThreadCount(int minThreads, int maxThreads) {
        consumer.setConsumeThreadMin(minThreads);
        consumer.setConsumeThreadMax(maxThreads);
    }
    
    /**
     * Check if consumer is running
     */
    public boolean isRunning() {
        return consumer != null;
    }
    
    /**
     * Get consumer group name
     */
    public String getGroupName() {
        return groupName;
    }
    
    /**
     * Get NameServer address
     */
    public String getNameServer() {
        return nameServer;
    }
    
    /**
     * Message listener
     */
    private class MessageListener implements MessageListenerConcurrently {
        @Override
        public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> messages, 
                                                       ConsumeConcurrentlyContext context) {
            for (MessageExt message : messages) {
                try {
                    String topic = message.getTopic();
                    String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
                    
                    Consumer<String> handler = messageHandlers.get(topic);
                    if (handler != null) {
                        handler.accept(messageBody);
                    }
                } catch (Exception e) {
                    // Log error but continue processing other messages
                    System.err.println("Failed to process message: " + e.getMessage());
                    return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                }
            }
            return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
        }
    }
}