package com.webank.streaming.handler;

import com.webank.streaming.callback.ResponseSender;
import com.webank.streaming.client.RocketMQProducer;
import com.webank.streaming.client.RocketMQConsumer;
import com.webank.streaming.exception.StreamException;
import com.webank.streaming.manager.SessionManager;
import com.webank.streaming.model.*;
import com.webank.streaming.util.JsonUtils;
import com.webank.streaming.util.TopicUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

/**
 * Default Stream Handler Implementation
 */
public class DefaultStreamHandler implements StreamHandler {
    private final HandlerConfig config;
    private final RocketMQProducer producer;
    private final RocketMQConsumer consumer;
    private final SessionManager sessionManager;
    private final Map<String, BiConsumer<StreamMessage, ResponseSender>> messageHandlers = new ConcurrentHashMap<>();
    private final ExecutorService executorService;
    
    public DefaultStreamHandler(HandlerConfig config) {
        this.config = config;
        this.producer = new RocketMQProducer("localhost:9876", config.getGroupName()); // Default NameServer
        this.consumer = new RocketMQConsumer("localhost:9876", config.getGroupName());
        this.sessionManager = new SessionManager();
        this.executorService = Executors.newFixedThreadPool(config.getThreadCount());
        
        initialize();
    }
    
    private void initialize() {
        try {
            producer.start();
            consumer.setConsumeThreadCount(1, config.getThreadCount());
        } catch (Exception e) {
            throw new StreamException("Handler initialization failed", e, null, ErrorCode.NETWORK_ERROR);
        }
    }
    
    @Override
    public void subscribe(String interfaceTopic) {
        try {
            consumer.subscribe(interfaceTopic, messageBody -> {
                handleRequestMessage(interfaceTopic, messageBody);
            });
        } catch (Exception e) {
            throw new StreamException("Failed to subscribe to topic: " + interfaceTopic, e, null, ErrorCode.NETWORK_ERROR);
        }
    }
    
    @Override
    public void unsubscribe(String interfaceTopic) {
        consumer.unsubscribe(interfaceTopic);
    }
    
    @Override
    public HandlerConfig getConfig() {
        return config;
    }
    
    @Override
    public boolean isRunning() {
        return producer.isRunning() && consumer.isRunning();
    }
    
    @Override
    public void close() {
        try {
            if (producer != null) {
                producer.shutdown();
            }
            if (consumer != null) {
                consumer.shutdown();
            }
            if (executorService != null) {
                executorService.shutdown();
            }
        } catch (Exception e) {
            // Ignore shutdown exceptions
        }
    }
    
    /**
     * Register message handler
     * @param interfaceTopic interface topic
     * @param handler message handler
     */
    public void registerHandler(String interfaceTopic, BiConsumer<StreamMessage, ResponseSender> handler) {
        messageHandlers.put(interfaceTopic, handler);
    }
    
    /**
     * Unregister message handler
     * @param interfaceTopic interface topic
     */
    public void unregisterHandler(String interfaceTopic) {
        messageHandlers.remove(interfaceTopic);
    }
    
    /**
     * Handle request message
     */
    private void handleRequestMessage(String interfaceTopic, String messageBody) {
        executorService.submit(() -> {
            try {
                StreamMessage message = JsonUtils.fromJson(messageBody, StreamMessage.class);
                
                // Check message type
                if (message.getType() != MessageType.REQUEST) {
                    System.err.println("Received non-request message, ignoring");
                    return;
                }
                
                // Get message handler
                BiConsumer<StreamMessage, ResponseSender> handler = messageHandlers.get(interfaceTopic);
                if (handler == null) {
                    System.err.println("No corresponding message handler found: " + interfaceTopic);
                    return;
                }
                
                // Create response sender
                ResponseSender responseSender = createResponseSender(message.getInstanceId());
                
                // Process message
                handler.accept(message, responseSender);
                
            } catch (Exception e) {
                System.err.println("Failed to process request message: " + e.getMessage());
            }
        });
    }
    
    /**
     * Create response sender
     */
    private ResponseSender createResponseSender(String instanceId) {
        return new ResponseSender() {
            private final String responseTopic = TopicUtils.generateResponseTopic(instanceId);
            private long currentSequenceNo = 0L;
            
            @Override
            public void send(StreamResponse response) {
                try {
                    // Set sequence number
                    response.setSequenceNo(++currentSequenceNo);
                    
                    // Send response
                    producer.sendSync(responseTopic, response);
                    
                } catch (Exception e) {
                    throw new StreamException("Failed to send response", e, response.getSessionId(), ErrorCode.NETWORK_ERROR);
                }
            }
            
            @Override
            public void sendError(String sessionId, String errorMessage) {
                StreamResponse errorResponse = new StreamResponse();
                errorResponse.setInstanceId(instanceId);
                errorResponse.setSessionId(sessionId);
                errorResponse.setSequenceNo(++currentSequenceNo);
                errorResponse.setStatus(ResponseStatus.ERROR);
                errorResponse.setErrorMessage(errorMessage);
                errorResponse.setLast(true);
                
                try {
                    producer.sendSync(responseTopic, errorResponse);
                } catch (Exception e) {
                    System.err.println("Failed to send error response: " + e.getMessage());
                }
            }
            
            @Override
            public void complete(String sessionId) {
                StreamResponse completeResponse = new StreamResponse();
                completeResponse.setInstanceId(instanceId);
                completeResponse.setSessionId(sessionId);
                completeResponse.setSequenceNo(++currentSequenceNo);
                completeResponse.setStatus(ResponseStatus.COMPLETED);
                completeResponse.setLast(true);
                
                try {
                    producer.sendSync(responseTopic, completeResponse);
                } catch (Exception e) {
                    System.err.println("Failed to send completion response: " + e.getMessage());
                }
            }
        };
    }
    
    /**
     * Get active session count
     */
    public int getActiveSessionCount() {
        return sessionManager.getActiveSessionCount();
    }
    
    /**
     * Get total session count
     */
    public int getTotalSessionCount() {
        return sessionManager.getTotalSessionCount();
    }
}