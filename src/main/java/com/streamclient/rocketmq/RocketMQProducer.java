package com.streamclient.rocketmq;

import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;
import com.streamclient.serializer.JsonSerializer;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.MessageExt;

/**
 * RocketMQ producer wrapper for sending messages.
 */
public class RocketMQProducer {

    private final DefaultMQProducer producer;
    private final RocketMQConfig config;

    public RocketMQProducer(RocketMQConfig config) throws StreamClientException {
        this.config = config;
        this.producer = new DefaultMQProducer(config.getProducerGroup());
        this.producer.setNamesrvAddr(config.getNamesrvAddr());
        this.producer.setSendMsgTimeout(config.getSendMsgTimeout());

        System.out.println("Initializing RocketMQ producer with config: " + config);

        try {
            this.producer.start();
            System.out.println("RocketMQ producer started successfully");
        } catch (MQClientException e) {
            System.err.println("Failed to start RocketMQ producer: " + e.getMessage());
            throw new StreamClientException("Failed to start RocketMQ producer", e);
        }
    }

    /**
     * Sends a message to the specified topic.
     *
     * @param topic the topic to send the message to
     * @param message the message to send
     * @return the send result
     * @throws StreamClientException if sending fails
     */
    public SendResult sendMessage(String topic, Message message) throws StreamClientException {
        // Validate inputs
        if (topic == null || topic.trim().isEmpty()) {
            System.err.println("Attempted to send message with null or empty topic");
            throw new StreamClientException("Topic cannot be null or empty");
        }
        if (message == null) {
            System.err.println("Attempted to send null message to topic: " + topic);
            throw new StreamClientException("Message cannot be null");
        }

        try {
            // Validate message
            message.validate();

            // Serialize message
            String jsonPayload = JsonSerializer.serialize(message);
            if (jsonPayload == null || jsonPayload.isEmpty()) {
                System.err.println("Failed to serialize message: serialized payload is null or empty");
                throw new StreamClientException("Failed to serialize message: serialized payload is null or empty");
            }

            // Check message size (1MB limit)
            byte[] payloadBytes = jsonPayload.getBytes();
            if (payloadBytes.length > 1024 * 1024) { // 1MB limit
                System.err.println("Message payload exceeds 1MB limit: " + payloadBytes.length + " bytes");
                throw new StreamClientException("Message payload exceeds 1MB limit: " + payloadBytes.length + " bytes");
            }

            // Create and send RocketMQ message
            org.apache.rocketmq.common.message.Message rocketMQMessage =
                    new org.apache.rocketmq.common.message.Message(topic, payloadBytes);

            System.out.println("Sending message to topic: " + topic + ", session: " + message.getSessionId() +
                              ", sequence: " + message.getSequenceNo());

            SendResult result = producer.send(rocketMQMessage);

            System.out.println("Message sent successfully to topic: " + topic + ", msgId: " + result.getMsgId());

            return result;
        } catch (StreamClientException e) {
            // Re-throw StreamClientException as-is
            System.err.println("StreamClientException while sending message: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            // Wrap other exceptions
            System.err.println("Unexpected error while sending message to topic " + topic + ": " + e.getMessage());
            throw new StreamClientException("Failed to send message to topic: " + topic, e);
        }
    }

    /**
     * Shuts down the producer gracefully.
     */
    public void shutdown() {
        System.out.println("Shutting down RocketMQ producer");
        if (producer != null) {
            producer.shutdown();
            System.out.println("RocketMQ producer shut down successfully");
        }
    }

    /**
     * Gets the underlying RocketMQ producer.
     *
     * @return the RocketMQ producer
     */
    public DefaultMQProducer getProducer() {
        return producer;
    }
}