package com.streamclient.core;

import com.streamclient.exception.StreamClientException;
import com.streamclient.model.InteractionPattern;
import com.streamclient.model.Message;
import com.streamclient.model.Session;
import com.streamclient.rocketmq.RocketMQConfig;
import com.streamclient.rocketmq.RocketMQConsumer;
import com.streamclient.rocketmq.RocketMQProducer;
import com.streamclient.core.pattern.OneToManyHandler;
import com.streamclient.core.pattern.ManyToOneHandler;
import com.streamclient.core.pattern.ManyToManyHandler;

import java.util.List;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Core StreamClient implementation for bidirectional streaming communication.
 */
public class StreamClient {

    private final RocketMQConfig config;
    private final RocketMQProducer producer;
    private final SessionManager sessionManager;
    private final ThreadPoolManager threadPoolManager;
    private final MessageOrderingManager messageOrderingManager;
    private final MessageHandler messageHandler;
    private final ConcurrentHashMap<String, RocketMQConsumer> consumers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, OneToManyHandler> oneToManyHandlers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ManyToOneHandler> manyToOneHandlers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ManyToManyHandler> manyToManyHandlers = new ConcurrentHashMap<>();

    public StreamClient(RocketMQConfig config) throws StreamClientException {
        System.out.println("Initializing StreamClient with config: " + config);
        this.config = config;
        this.producer = new RocketMQProducer(config);
        this.sessionManager = new SessionManager();
        this.threadPoolManager = new ThreadPoolManager();
        this.messageOrderingManager = new MessageOrderingManager();
        this.messageHandler = new MessageHandler(sessionManager, messageOrderingManager);
        System.out.println("StreamClient initialized successfully");
    }

    /**
     * Sends a message through the stream client.
     *
     * @param topic the destination topic following naming convention
     * @param message the message to send
     * @throws StreamClientException if sending fails
     */
    public void sendMessage(String topic, Message message) throws StreamClientException {
        if (topic == null || topic.trim().isEmpty()) {
            System.err.println("Attempted to send message with null or empty topic");
            throw new StreamClientException("Topic cannot be null or empty");
        }
        if (message == null) {
            System.err.println("Attempted to send null message to topic: " + topic);
            throw new StreamClientException("Message cannot be null");
        }

        System.out.println("StreamClient sending message to topic: " + topic +
                          ", session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        message.validate();
        producer.sendMessage(topic, message);
        sessionManager.updateSessionActivity(message.getSessionId());

        System.out.println("StreamClient message sent successfully to topic: " + topic);
    }

    /**
     * Receives a message from the stream.
     *
     * @param topic the source topic to receive from
     * @return the received message, or null if no message is available
     * @throws StreamClientException if receiving fails
     */
    public Message receiveMessage(String topic) throws StreamClientException {
        if (topic == null || topic.trim().isEmpty()) {
            System.err.println("Attempted to receive message with null or empty topic");
            throw new StreamClientException("Topic cannot be null or empty");
        }

        RocketMQConsumer consumer = consumers.get(topic);
        if (consumer == null) {
            System.err.println("No consumer subscribed to topic: " + topic);
            throw new StreamClientException("No consumer subscribed to topic: " + topic);
        }

        System.out.println("StreamClient attempting to receive message from topic: " + topic);

        Message message = consumer.receiveMessage();
        if (message != null) {
            System.out.println("StreamClient received message from topic: " + topic +
                              ", session: " + message.getSessionId() +
                              ", sequence: " + message.getSequenceNo());

            sessionManager.updateSessionActivity(message.getSessionId());
            messageOrderingManager.addMessage(message);

            // Try to get the next ordered message
            Message orderedMessage = messageOrderingManager.getNextOrderedMessage(message.getSessionId());
            if (orderedMessage != null) {
                System.out.println("StreamClient returning ordered message for session: " + message.getSessionId() +
                                  ", sequence: " + orderedMessage.getSequenceNo());
                return orderedMessage;
            } else {
                System.out.println("StreamClient message queued for ordering, session: " + message.getSessionId() +
                                  ", sequence: " + message.getSequenceNo());
                return null; // Message is queued for ordering
            }
        } else {
            System.out.println("StreamClient no message received from topic: " + topic);
        }

        return null;
    }

    /**
     * Starts a new streaming session.
     *
     * @param instanceId the client instance identifier
     * @param serviceName the service name for topic naming
     * @param methodName the method name for topic naming
     * @return the created session
     * @throws StreamClientException if session creation fails
     */
    public Session startSession(String instanceId, String serviceName, String methodName) throws StreamClientException {
        return startSession(instanceId, serviceName, methodName, InteractionPattern.ONE_TO_MANY);
    }

    public Session startSession(String instanceId, String serviceName, String methodName, InteractionPattern pattern) throws StreamClientException {
        if (instanceId == null || instanceId.trim().isEmpty()) {
            System.err.println("Attempted to start session with null or empty instanceId");
            throw new StreamClientException("InstanceId cannot be null or empty");
        }
        if (serviceName == null || serviceName.trim().isEmpty()) {
            System.err.println("Attempted to start session with null or empty serviceName");
            throw new StreamClientException("ServiceName cannot be null or empty");
        }
        if (methodName == null || methodName.trim().isEmpty()) {
            System.err.println("Attempted to start session with null or empty methodName");
            throw new StreamClientException("MethodName cannot be null or empty");
        }
        if (pattern == null) {
            System.err.println("Attempted to start session with null interaction pattern");
            throw new StreamClientException("InteractionPattern cannot be null");
        }

        System.out.println("StreamClient starting session for instance: " + instanceId +
                          ", service: " + serviceName + ", method: " + methodName +
                          ", pattern: " + pattern);

        String sessionId = generateSessionId();
        Session session = sessionManager.createSession(sessionId, instanceId, config.getSessionTtl(), pattern);

        System.out.println("StreamClient created session: " + sessionId + " with pattern: " + pattern);

        // Subscribe to the response topic
        String responseTopic = "response_" + instanceId;
        System.out.println("StreamClient subscribing to response topic: " + responseTopic);

        RocketMQConsumer consumer = new RocketMQConsumer(config);
        consumer.subscribe(responseTopic);
        consumer.start();
        consumers.put(responseTopic, consumer);

        System.out.println("StreamClient session started successfully: " + sessionId);

        return session;
    }

    /**
     * Sends a single request message for One-to-Many pattern.
     *
     * @param sessionId the session ID
     * @param message the request message to send
     * @throws StreamClientException if sending fails
     */
    public void sendOneToManyRequest(String sessionId, Message message) throws StreamClientException {
        System.out.println("StreamClient sending One-to-Many request for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to send One-to-Many request with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }
        if (message == null) {
            System.err.println("Attempted to send null One-to-Many request message for session: " + sessionId);
            throw new StreamClientException("Message cannot be null");
        }

        OneToManyHandler handler = getOneToManyHandler(sessionId);
        try {
            handler.sendRequest(message);
            System.out.println("StreamClient One-to-Many request sent successfully for session: " + sessionId);
        } catch (Exception e) {
            System.err.println("StreamClient failed to send One-to-Many request for session: " + sessionId + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to send One-to-Many request", e);
        }
    }

    /**
     * Receives multiple response chunks for One-to-Many pattern.
     *
     * @param sessionId the session ID
     * @return list of received response messages
     * @throws StreamClientException if receiving fails
     */
    public List<Message> receiveOneToManyResponses(String sessionId) throws StreamClientException {
        System.out.println("StreamClient receiving One-to-Many responses for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to receive One-to-Many responses with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }

        OneToManyHandler handler = getOneToManyHandler(sessionId);
        try {
            List<Message> responses = handler.receiveResponses(sessionId, null);
            System.out.println("StreamClient received " + responses.size() + " One-to-Many responses for session: " + sessionId);
            return responses;
        } catch (Exception e) {
            System.err.println("StreamClient failed to receive One-to-Many responses for session: " + sessionId + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to receive One-to-Many responses", e);
        }
    }

    /**
     * Sends multiple request chunks for Many-to-One pattern.
     *
     * @param sessionId the session ID
     * @param messages list of request messages to send
     * @throws StreamClientException if sending fails
     */
    public void sendManyToOneRequests(String sessionId, List<Message> messages) throws StreamClientException {
        System.out.println("StreamClient sending Many-to-One requests for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to send Many-to-One requests with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }
        if (messages == null || messages.isEmpty()) {
            System.err.println("Attempted to send null or empty Many-to-One request messages for session: " + sessionId);
            throw new StreamClientException("Messages list cannot be null or empty");
        }

        ManyToOneHandler handler = getManyToOneHandler(sessionId);
        try {
            handler.sendRequests(messages);
            System.out.println("StreamClient Many-to-One requests sent successfully for session: " + sessionId);
        } catch (Exception e) {
            System.err.println("StreamClient failed to send Many-to-One requests for session: " + sessionId + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to send Many-to-One requests", e);
        }
    }

    /**
     * Receives a single aggregated response for Many-to-One pattern.
     *
     * @param sessionId the session ID
     * @return the aggregated response message, or null if none available
     * @throws StreamClientException if receiving fails
     */
    public Message receiveManyToOneResponse(String sessionId) throws StreamClientException {
        System.out.println("StreamClient receiving Many-to-One response for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to receive Many-to-One response with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }

        ManyToOneHandler handler = getManyToOneHandler(sessionId);
        try {
            Message response = handler.receiveAggregatedResponse(sessionId, null);
            if (response != null) {
                System.out.println("StreamClient received Many-to-One response for session: " + sessionId);
            } else {
                System.out.println("StreamClient no Many-to-One response available for session: " + sessionId);
            }
            return response;
        } catch (Exception e) {
            System.err.println("StreamClient failed to receive Many-to-One response for session: " + sessionId + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to receive Many-to-One response", e);
        }
    }

    /**
     * Sends multiple request chunks for Many-to-Many pattern.
     *
     * @param sessionId the session ID
     * @param messages list of request messages to send
     * @throws StreamClientException if sending fails
     */
    public void sendManyToManyRequests(String sessionId, List<Message> messages) throws StreamClientException {
        System.out.println("StreamClient sending Many-to-Many requests for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to send Many-to-Many requests with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }
        if (messages == null || messages.isEmpty()) {
            System.err.println("Attempted to send null or empty Many-to-Many request messages for session: " + sessionId);
            throw new StreamClientException("Messages list cannot be null or empty");
        }

        ManyToManyHandler handler = getManyToManyHandler(sessionId);
        try {
            handler.sendRequests(messages);
            System.out.println("StreamClient Many-to-Many requests sent successfully for session: " + sessionId);
        } catch (Exception e) {
            System.err.println("StreamClient failed to send Many-to-Many requests for session: " + sessionId + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to send Many-to-Many requests", e);
        }
    }

    /**
     * Receives multiple response chunks for Many-to-Many pattern.
     *
     * @param sessionId the session ID
     * @return list of received response messages
     * @throws StreamClientException if receiving fails
     */
    public List<Message> receiveManyToManyResponses(String sessionId) throws StreamClientException {
        System.out.println("StreamClient receiving Many-to-Many responses for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to receive Many-to-Many responses with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }

        ManyToManyHandler handler = getManyToManyHandler(sessionId);
        try {
            List<Message> responses = handler.receiveResponses(sessionId, null);
            System.out.println("StreamClient received " + responses.size() + " Many-to-Many responses for session: " + sessionId);
            return responses;
        } catch (Exception e) {
            System.err.println("StreamClient failed to receive Many-to-Many responses for session: " + sessionId + ", error: " + e.getMessage());
            throw new StreamClientException("Failed to receive Many-to-Many responses", e);
        }
    }

    /**
     * Closes an existing streaming session.
     *
     * @param sessionId the session identifier to close
     * @throws StreamClientException if session closing fails
     */
    public void closeSession(String sessionId) throws StreamClientException {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("Attempted to close session with null or empty sessionId");
            throw new StreamClientException("SessionId cannot be null or empty");
        }

        System.out.println("StreamClient closing session: " + sessionId);

        Session session = sessionManager.getSession(sessionId);
        if (session == null) {
            System.err.println("Attempted to close non-existent session: " + sessionId);
            throw new StreamClientException("Session not found: " + sessionId);
        }

        // Close consumer for this session
        String responseTopic = "response_" + session.getInstanceId();
        System.out.println("StreamClient closing consumer for topic: " + responseTopic);

        RocketMQConsumer consumer = consumers.remove(responseTopic);
        if (consumer != null) {
            consumer.shutdown();
        }

        // Clean up message ordering manager
        System.out.println("StreamClient clearing message queue for session: " + sessionId);
        messageOrderingManager.clearSessionMessages(sessionId);

        // Clean up pattern handlers
        System.out.println("StreamClient cleaning up pattern handlers for session: " + sessionId);
        oneToManyHandlers.remove(sessionId);
        manyToOneHandlers.remove(sessionId);
        manyToManyHandlers.remove(sessionId);

        // Remove session
        System.out.println("StreamClient removing session: " + sessionId);
        sessionManager.removeSession(sessionId);

        System.out.println("StreamClient session closed successfully: " + sessionId);
    }

    /**
     * Generates a unique session ID.
     *
     * @return a unique session ID
     */
    private String generateSessionId() {
        return "session-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId();
    }

    /**
     * Shuts down the stream client and all its components.
     */
    public void shutdown() {
        System.out.println("StreamClient shutting down");

        // Shutdown producer
        System.out.println("StreamClient shutting down producer");
        if (producer != null) {
            producer.shutdown();
        }

        // Shutdown consumers
        System.out.println("StreamClient shutting down consumers");
        for (RocketMQConsumer consumer : consumers.values()) {
            consumer.shutdown();
        }
        consumers.clear();

        // Clean up pattern handlers
        System.out.println("StreamClient cleaning up pattern handlers");
        oneToManyHandlers.clear();
        manyToOneHandlers.clear();
        manyToManyHandlers.clear();

        // Shutdown session manager
        System.out.println("StreamClient shutting down session manager");
        if (sessionManager != null) {
            sessionManager.shutdown();
        }

        // Shutdown thread pool manager
        System.out.println("StreamClient shutting down thread pool manager");
        if (threadPoolManager != null) {
            threadPoolManager.shutdown();
        }

        System.out.println("StreamClient shutdown completed");
    }

    /**
     * Gets the One-to-Many handler for a session, creating it if necessary.
     *
     * @param sessionId the session ID
     * @return the OneToManyHandler for the session
     * @throws StreamClientException if the session is invalid or has wrong pattern
     */
    private OneToManyHandler getOneToManyHandler(String sessionId) throws StreamClientException {
        Session session = sessionManager.getSession(sessionId);
        if (session == null) {
            throw new StreamClientException("Session not found: " + sessionId);
        }

        if (session.getInteractionPattern() != InteractionPattern.ONE_TO_MANY) {
            throw new StreamClientException("Session " + sessionId + " is not configured for One-to-Many pattern");
        }

        return oneToManyHandlers.computeIfAbsent(sessionId,
            id -> new OneToManyHandler(sessionManager, messageOrderingManager, messageHandler));
    }

    /**
     * Gets the Many-to-One handler for a session, creating it if necessary.
     *
     * @param sessionId the session ID
     * @return the ManyToOneHandler for the session
     * @throws StreamClientException if the session is invalid or has wrong pattern
     */
    private ManyToOneHandler getManyToOneHandler(String sessionId) throws StreamClientException {
        Session session = sessionManager.getSession(sessionId);
        if (session == null) {
            throw new StreamClientException("Session not found: " + sessionId);
        }

        if (session.getInteractionPattern() != InteractionPattern.MANY_TO_ONE) {
            throw new StreamClientException("Session " + sessionId + " is not configured for Many-to-One pattern");
        }

        return manyToOneHandlers.computeIfAbsent(sessionId,
            id -> new ManyToOneHandler(sessionManager, messageOrderingManager, messageHandler));
    }

    /**
     * Gets the Many-to-Many handler for a session, creating it if necessary.
     *
     * @param sessionId the session ID
     * @return the ManyToManyHandler for the session
     * @throws StreamClientException if the session is invalid or has wrong pattern
     */
    private ManyToManyHandler getManyToManyHandler(String sessionId) throws StreamClientException {
        Session session = sessionManager.getSession(sessionId);
        if (session == null) {
            throw new StreamClientException("Session not found: " + sessionId);
        }

        if (session.getInteractionPattern() != InteractionPattern.MANY_TO_MANY) {
            throw new StreamClientException("Session " + sessionId + " is not configured for Many-to-Many pattern");
        }

        return manyToManyHandlers.computeIfAbsent(sessionId,
            id -> new ManyToManyHandler(sessionManager, messageOrderingManager, messageHandler));
    }
}