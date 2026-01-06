package com.webank.streaming.client;

import com.webank.streaming.util.JsonUtils;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.remoting.exception.RemotingException;

import java.nio.charset.StandardCharsets;

/**
 * RocketMQ Message Producer Wrapper
 */
public class RocketMQProducer {
    private final DefaultMQProducer producer;
    private final String nameServer;
    private final String groupName;
    
    public RocketMQProducer(String nameServer, String groupName) {
        this.nameServer = nameServer;
        this.groupName = groupName;
        this.producer = new DefaultMQProducer(groupName);
        this.producer.setNamesrvAddr(nameServer);
        this.producer.setRetryTimesWhenSendAsyncFailed(3);
    }
    
    /**
     * Start producer
     */
    public void start() throws MQClientException {
        producer.start();
    }
    
    /**
     * Shutdown producer
     */
    public void shutdown() {
        if (producer != null) {
            producer.shutdown();
        }
    }
    
    /**
     * Send message synchronously
     */
    public SendResult sendSync(String topic, Object message) throws Exception {
        Message msg = createMessage(topic, message);
        return producer.send(msg);
    }
    
    /**
     * Send message asynchronously
     */
    public void sendAsync(String topic, Object message, SendCallback callback) throws Exception {
        Message msg = createMessage(topic, message);
        producer.send(msg, callback);
    }
    
    /**
     * Send message oneway (don't care about result)
     */
    public void sendOneway(String topic, Object message) throws Exception {
        Message msg = createMessage(topic, message);
        producer.sendOneway(msg);
    }
    
    /**
     * Create RocketMQ message
     */
    private Message createMessage(String topic, Object message) {
        String messageBody = JsonUtils.toJson(message);
        Message msg = new Message(topic, messageBody.getBytes(StandardCharsets.UTF_8));
        
        // Set message properties
        msg.putUserProperty("timestamp", String.valueOf(System.currentTimeMillis()));
        
        return msg;
    }
    
    /**
     * Check if producer is running
     */
    public boolean isRunning() {
        return producer != null;
    }
    
    /**
     * Get producer group name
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
}