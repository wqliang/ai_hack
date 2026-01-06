package com.streamclient.rocketmq;

import com.streamclient.exception.MessageProcessingException;
import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;
import com.streamclient.serializer.JsonSerializer;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.MessageExt;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * RocketMQ consumer wrapper for receiving messages.
 */
public class RocketMQConsumer {

    private final DefaultMQPushConsumer consumer;
    private final RocketMQConfig config;
    private final BlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>();
    private volatile boolean running = false;

    public RocketMQConsumer(RocketMQConfig config) throws StreamClientException {
        this.config = config;
        this.consumer = new DefaultMQPushConsumer(config.getConsumerGroup());
        this.consumer.setNamesrvAddr(config.getNamesrvAddr());
        this.consumer.setConsumeTimeout(config.getConsumeTimeout());

        System.out.println("Initializing RocketMQ consumer with config: " + config);

        try {
            // Set up message listener
            consumer.registerMessageListener(new MessageListenerConcurrently() {
                @Override
                public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> msgs, ConsumeConcurrentlyContext context) {
                    for (MessageExt msg : msgs) {
                        try {
                            String jsonPayload = new String(msg.getBody());
                            Message message = JsonSerializer.deserialize(jsonPayload, Message.class);
                            messageQueue.offer(message);
                            System.out.println("Received message for session: " + message.getSessionId() +
                                              ", sequence: " + message.getSequenceNo());
                        } catch (MessageProcessingException e) {
                            // Log error and continue processing other messages
                            System.err.println("Failed to deserialize message: " + e.getMessage());
                            return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                        }
                    }
                    return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
                }
            });
        } catch (Exception e) {
            System.err.println("Failed to initialize RocketMQ consumer: " + e.getMessage());
            throw new StreamClientException("Failed to initialize RocketMQ consumer", e);
        }
    }

    /**
     * Subscribes to the specified topic.
     *
     * @param topic the topic to subscribe to
     * @throws StreamClientException if subscription fails
     */
    public void subscribe(String topic) throws StreamClientException {
        if (topic == null || topic.trim().isEmpty()) {
            System.err.println("Attempted to subscribe to null or empty topic");
            throw new StreamClientException("Topic cannot be null or empty");
        }

        System.out.println("Subscribing to topic: " + topic);

        try {
            consumer.subscribe(topic, "*");
            System.out.println("Successfully subscribed to topic: " + topic);
        } catch (MQClientException e) {
            System.err.println("Failed to subscribe to topic: " + topic + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to subscribe to topic: " + topic, e);
        }
    }

    /**
     * Starts the consumer.
     *
     * @throws StreamClientException if starting fails
     */
    public void start() throws StreamClientException {
        System.out.println("Starting RocketMQ consumer");

        try {
            consumer.start();
            running = true;
            System.out.println("RocketMQ consumer started successfully");
        } catch (MQClientException e) {
            System.err.println("Failed to start RocketMQ consumer: " + e.getMessage());
            throw new StreamClientException("Failed to start RocketMQ consumer", e);
        }
    }

    /**
     * Receives a message from the queue.
     *
     * @param timeout the timeout in milliseconds
     * @return the received message, or null if no message is available within the timeout
     * @throws StreamClientException if receiving fails
     */
    public Message receiveMessage(long timeout) throws StreamClientException {
        if (!running) {
            System.err.println("Attempted to receive message but consumer is not running");
            throw new StreamClientException("Consumer is not running");
        }

        if (timeout < 0) {
            System.err.println("Attempted to receive message with negative timeout: " + timeout);
            throw new StreamClientException("Timeout cannot be negative");
        }

        try {
            System.out.println("Attempting to receive message with timeout: " + timeout + "ms");

            Message message = messageQueue.poll(timeout, TimeUnit.MILLISECONDS);

            // Validate received message if not null
            if (message != null) {
                try {
                    message.validate();
                    System.out.println("Received valid message for session: " + message.getSessionId() +
                                      ", sequence: " + message.getSequenceNo());
                } catch (Exception e) {
                    System.err.println("Received invalid message: " + e.getMessage());
                    throw new StreamClientException("Received invalid message: " + e.getMessage(), e);
                }
            } else {
                System.out.println("No message received within timeout period");
            }

            return message;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for message: " + e.getMessage());
            throw new StreamClientException("Interrupted while waiting for message", e);
        } catch (StreamClientException e) {
            // Re-throw StreamClientException as-is
            System.err.println("StreamClientException while receiving message: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            // Wrap other exceptions
            System.err.println("Unexpected error while receiving message: " + e.getMessage());
            throw new StreamClientException("Failed to receive message", e);
        }
    }

    /**
     * Receives a message from the queue with default timeout.
     *
     * @return the received message, or null if no message is available
     * @throws StreamClientException if receiving fails
     */
    public Message receiveMessage() throws StreamClientException {
        return receiveMessage(1000); // Default 1 second timeout
    }

    /**
     * Shuts down the consumer gracefully.
     */
    public void shutdown() {
        System.out.println("Shutting down RocketMQ consumer");
        running = false;
        if (consumer != null) {
            consumer.shutdown();
            System.out.println("RocketMQ consumer shut down successfully");
        }
    }

    /**
     * Gets the underlying RocketMQ consumer.
     *
     * @return the RocketMQ consumer
     */
    public DefaultMQPushConsumer getConsumer() {
        return consumer;
    }

    /**
     * Checks if the consumer is running.
     *
     * @return true if the consumer is running, false otherwise
     */
    public boolean isRunning() {
        return running;
    }
}