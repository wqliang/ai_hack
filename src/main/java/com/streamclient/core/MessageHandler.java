package com.streamclient.core;

import com.streamclient.exception.MessageProcessingException;
import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;
import com.streamclient.model.Session;
import com.streamclient.serializer.JsonSerializer;

import java.util.function.Consumer;

/**
 * Message handler for processing incoming messages.
 */
public class MessageHandler {

    private final SessionManager sessionManager;
    private final MessageOrderingManager messageOrderingManager;

    public MessageHandler(SessionManager sessionManager, MessageOrderingManager messageOrderingManager) {
        this.sessionManager = sessionManager;
        this.messageOrderingManager = messageOrderingManager;
    }

    /**
     * Processes an incoming message.
     *
     * @param message the message to process
     * @throws MessageProcessingException if processing fails
     */
    public void processMessage(Message message) throws MessageProcessingException {
        if (message == null) {
            System.err.println("MessageHandler attempted to process null message");
            throw new MessageProcessingException("Message cannot be null");
        }

        System.out.println("MessageHandler processing message for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        // Validate the message
        message.validate();

        // Check if session is valid
        String sessionId = message.getSessionId();
        if (!sessionManager.isValidSession(sessionId)) {
            System.err.println("MessageHandler invalid or expired session: " + sessionId);
            throw new MessageProcessingException("Invalid or expired session: " + sessionId);
        }

        // Update session activity
        sessionManager.updateSessionActivity(sessionId);

        // Add message to ordering manager
        messageOrderingManager.addMessage(message);

        System.out.println("MessageHandler message processed successfully for session: " + sessionId);
    }

    /**
     * Processes the next ordered message for a session.
     *
     * @param sessionId the session ID
     * @param messageConsumer the consumer to handle the ordered message
     * @return true if a message was processed, false otherwise
     * @throws MessageProcessingException if processing fails
     */
    public boolean processNextOrderedMessage(String sessionId, Consumer<Message> messageConsumer) throws MessageProcessingException {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.err.println("MessageHandler attempted to process ordered message with null or empty sessionId");
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }
        if (messageConsumer == null) {
            System.err.println("MessageHandler attempted to process ordered message with null messageConsumer");
            throw new MessageProcessingException("MessageConsumer cannot be null");
        }

        System.out.println("MessageHandler processing next ordered message for session: " + sessionId);

        Message orderedMessage = messageOrderingManager.getNextOrderedMessage(sessionId);
        if (orderedMessage != null) {
            System.out.println("MessageHandler processing ordered message for session: " + sessionId +
                              ", sequence: " + orderedMessage.getSequenceNo());
            messageConsumer.accept(orderedMessage);
            System.out.println("MessageHandler ordered message processed successfully for session: " + sessionId);
            return true;
        } else {
            System.out.println("MessageHandler no ordered message available for session: " + sessionId);
        }

        return false;
    }

    /**
     * Handles a message with custom processing logic.
     *
     * @param message the message to handle
     * @param customHandler the custom handler function
     * @throws MessageProcessingException if processing fails
     */
    public void handleMessage(Message message, MessageProcessor customHandler) throws MessageProcessingException {
        if (message == null) {
            System.err.println("MessageHandler attempted to handle null message");
            throw new MessageProcessingException("Message cannot be null");
        }
        if (customHandler == null) {
            System.err.println("MessageHandler attempted to handle message with null customHandler");
            throw new MessageProcessingException("CustomHandler cannot be null");
        }

        System.out.println("MessageHandler handling message with custom processor for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        // Process the message first
        processMessage(message);

        // Apply custom processing logic
        customHandler.process(message);

        System.out.println("MessageHandler custom processing completed for session: " + message.getSessionId());
    }

    /**
     * Serializes a message to JSON.
     *
     * @param message the message to serialize
     * @return the JSON representation of the message
     * @throws MessageProcessingException if serialization fails
     */
    public String serializeMessage(Message message) throws MessageProcessingException {
        if (message == null) {
            System.err.println("MessageHandler attempted to serialize null message");
            throw new MessageProcessingException("Message cannot be null");
        }

        System.out.println("MessageHandler serializing message for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        String json = JsonSerializer.serialize(message);

        System.out.println("MessageHandler message serialized successfully for session: " + message.getSessionId());

        return json;
    }

    /**
     * Deserializes a JSON string to a message.
     *
     * @param json the JSON string to deserialize
     * @return the deserialized message
     * @throws MessageProcessingException if deserialization fails
     */
    public Message deserializeMessage(String json) throws MessageProcessingException {
        if (json == null || json.trim().isEmpty()) {
            System.err.println("MessageHandler attempted to deserialize null or empty JSON");
            throw new MessageProcessingException("JSON cannot be null or empty");
        }

        System.out.println("MessageHandler deserializing message from JSON");

        Message message = JsonSerializer.deserialize(json, Message.class);

        System.out.println("MessageHandler message deserialized successfully for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        return message;
    }

    /**
     * Functional interface for custom message processing.
     */
    @FunctionalInterface
    public interface MessageProcessor {
        void process(Message message) throws MessageProcessingException;
    }
}