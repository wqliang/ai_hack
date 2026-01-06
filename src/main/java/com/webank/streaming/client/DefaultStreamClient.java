package com.webank.streaming.client;

import com.webank.streaming.callback.ResponseHandler;
import com.webank.streaming.exception.StreamException;
import com.webank.streaming.manager.MessageOrderManager;
import com.webank.streaming.manager.SessionManager;
import com.webank.streaming.model.*;
import com.webank.streaming.util.JsonUtils;
import com.webank.streaming.util.TopicUtils;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Default Stream Client Implementation
 */
public class DefaultStreamClient implements StreamClient {
    private final ClientConfig config;
    private final RocketMQProducer producer;
    private final RocketMQConsumer consumer;
    private final SessionManager sessionManager;
    private final MessageOrderManager messageOrderManager;
    private final Map<String, ResponseHandler> responseHandlers = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<StreamResponse>> pendingRequests = new ConcurrentHashMap<>();
    private final AtomicLong sequenceCounter = new AtomicLong(0);
    private final ExecutorService executorService;
    
    public DefaultStreamClient(ClientConfig config) {
        this.config = config;
        this.producer = new RocketMQProducer(config.getNameServer(), config.getGroupName());
        this.consumer = new RocketMQConsumer(config.getNameServer(), config.getGroupName() + "_consumer");
        this.sessionManager = new SessionManager(config.getTimeout());
        this.messageOrderManager = new MessageOrderManager();
        this.executorService = Executors.newFixedThreadPool(4);
        
        initialize();
    }
    
    private void initialize() {
        try {
            // Start producer and consumer
            producer.start();
            
            // Subscribe to response topic
            String responseTopic = TopicUtils.generateResponseTopic(config.getInstanceId());
            consumer.subscribe(responseTopic, this::handleResponseMessage);
            
        } catch (Exception e) {
            throw new StreamException("Client initialization failed", e, null, ErrorCode.NETWORK_ERROR);
        }
    }
    
    @Override
    public void send(String sessionId, Object payload) {
        // Create session
        SessionInfo session = sessionManager.createSession(sessionId, config.getInstanceId());
        
        // Create request message
        StreamRequest request = new StreamRequest();
        request.setInstanceId(config.getInstanceId());
        request.setSessionId(sessionId);
        request.setSequenceNo(session.incrementSequenceNo());
        request.setPayload(payload);
        
        // Send one-way message
        try {
            String topic = generateTopicFromPayload(payload);
            producer.sendOneway(topic, request);
        } catch (Exception e) {
            throw new StreamException("Failed to send message", e, sessionId, ErrorCode.NETWORK_ERROR);
        }
    }
    
    @Override
    public StreamResponse request(StreamRequest request) {
        String sessionId = request.getSessionId();
        
        // Create session
        SessionInfo session = sessionManager.createSession(sessionId, config.getInstanceId());
        
        // Set required fields for request message
        request.setInstanceId(config.getInstanceId());
        request.setSequenceNo(session.incrementSequenceNo());
        
        // Create CompletableFuture for waiting response
        CompletableFuture<StreamResponse> future = new CompletableFuture<>();
        pendingRequests.put(sessionId, future);
        
        // Send request
        try {
            String topic = generateTopicFromRequest(request);
            producer.sendSync(topic, request);
            
            // Wait for response
            return future.get(config.getTimeout(), TimeUnit.MILLISECONDS);
            
        } catch (TimeoutException e) {
            pendingRequests.remove(sessionId);
            throw new StreamException("Request timeout", e, sessionId, ErrorCode.TIMEOUT);
        } catch (Exception e) {
            pendingRequests.remove(sessionId);
            throw new StreamException("Request failed", e, sessionId, ErrorCode.NETWORK_ERROR);
        }
    }
    
    @Override
    public void registerHandler(String sessionId, ResponseHandler handler) {
        responseHandlers.put(sessionId, handler);
    }
    
    @Override
    public void unregisterHandler(String sessionId) {
        responseHandlers.remove(sessionId);
    }
    
    @Override
    public ClientConfig getConfig() {
        return config;
    }
    
    @Override
    public boolean isConnected() {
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
     * Handle response message
     */
    private void handleResponseMessage(String messageBody) {
        executorService.submit(() -> {
            try {
                StreamResponse response = JsonUtils.fromJson(messageBody, StreamResponse.class);
                String sessionId = response.getSessionId();
                
                // Add to message order manager
                messageOrderManager.addMessage(sessionId, response);
                
                // Process ordered messages
                processOrderedMessages(sessionId);
                
            } catch (Exception e) {
                System.err.println("Failed to process response message: " + e.getMessage());
            }
        });
    }
    
    /**
     * Process ordered messages
     */
    private void processOrderedMessages(String sessionId) {
        while (messageOrderManager.hasPendingMessages(sessionId)) {
            StreamResponse response = messageOrderManager.getNextMessage(sessionId);
            if (response != null) {
                deliverResponse(sessionId, response);
            }
        }
    }
    
    /**
     * Deliver response
     */
    private void deliverResponse(String sessionId, StreamResponse response) {
        // Check if there's a waiting CompletableFuture
        CompletableFuture<StreamResponse> future = pendingRequests.get(sessionId);
        if (future != null) {
            future.complete(response);
            if (response.isLast()) {
                pendingRequests.remove(sessionId);
            }
        }
        
        // Call registered response handler
        ResponseHandler handler = responseHandlers.get(sessionId);
        if (handler != null) {
            try {
                handler.onMessage(response);
                
                if (response.isLast()) {
                    handler.onComplete(sessionId);
                    responseHandlers.remove(sessionId);
                }
                
            } catch (Exception e) {
                handler.onError(sessionId, "Failed to process response: " + e.getMessage());
            }
        }
        
        // If it's the last message, clean up session
        if (response.isLast()) {
            sessionManager.closeSession(sessionId);
            messageOrderManager.cleanupSession(sessionId);
        }
    }
    
    /**
     * Generate topic from request
     */
    private String generateTopicFromRequest(StreamRequest request) {
        return TopicUtils.generateInterfaceTopic(request.getInterfaceName(), request.getMethodName());
    }
    
    /**
     * Generate topic from payload (simple implementation)
     */
    private String generateTopicFromPayload(Object payload) {
        // This can be implemented with more complex logic based on business requirements
        return "default_interface_topic";
    }
    
    /**
     * Generate unique sequence number
     */
    private Long generateSequenceNo() {
        return sequenceCounter.incrementAndGet();
    }
}