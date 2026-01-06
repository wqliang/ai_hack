package com.streamclient.core.pattern;

import com.streamclient.core.MessageHandler;
import com.streamclient.core.MessageOrderingManager;
import com.streamclient.core.SessionManager;
import com.streamclient.exception.MessageProcessingException;
import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Handler for Many-to-One interaction pattern.
 * In this pattern, multiple request chunks result in a single aggregated response.
 */
public class ManyToOneHandler {

    private final SessionManager sessionManager;
    private final MessageOrderingManager messageOrderingManager;
    private final MessageHandler messageHandler;

    public ManyToOneHandler(SessionManager sessionManager, MessageOrderingManager messageOrderingManager,
                           MessageHandler messageHandler) {
        this.sessionManager = sessionManager;
        this.messageOrderingManager = messageOrderingManager;
        this.messageHandler = messageHandler;
    }

    /**
     * Sends multiple request chunks for Many-to-One pattern.
     *
     * @param messages list of request messages to send
     * @throws MessageProcessingException if message processing fails
     */
    public void sendRequests(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Messages list cannot be null or empty");
        }

        System.out.println("ManyToOneHandler sending " + messages.size() + " request chunks for session: " +
                          messages.get(0).getSessionId());

        // Process each message
        for (Message message : messages) {
            System.out.println("ManyToOneHandler sending request chunk for session: " + message.getSessionId() +
                              ", sequence: " + message.getSequenceNo());

            // Process the message (validation, session update, etc.)
            messageHandler.processMessage(message);
        }

        System.out.println("ManyToOneHandler sent all " + messages.size() + " request chunks successfully");
    }

    /**
     * Sends a single request chunk for Many-to-One pattern.
     *
     * @param message the request message to send
     * @throws MessageProcessingException if message processing fails
     */
    public void sendRequest(Message message) throws MessageProcessingException {
        System.out.println("ManyToOneHandler sending single request chunk for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        // Process the message (validation, session update, etc.)
        messageHandler.processMessage(message);

        System.out.println("ManyToOneHandler sent request chunk successfully for session: " + message.getSessionId());
    }

    /**
     * Receives a single aggregated response for Many-to-One pattern.
     *
     * @param sessionId the session ID
     * @param responseConsumer consumer to handle the aggregated response
     * @return the aggregated response message, or null if none available
     * @throws MessageProcessingException if message processing fails
     */
    public Message receiveAggregatedResponse(String sessionId, Consumer<Message> responseConsumer) throws MessageProcessingException {
        System.out.println("ManyToOneHandler receiving aggregated response for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }

        // Process ordered messages as they become available
        Message response = messageOrderingManager.getNextOrderedMessage(sessionId);
        if (response != null) {
            System.out.println("ManyToOneHandler received aggregated response for session: " + sessionId +
                              ", sequence: " + response.getSequenceNo());

            // Apply custom processing if provided
            if (responseConsumer != null) {
                responseConsumer.accept(response);
            }

            return response;
        }

        System.out.println("ManyToOneHandler no aggregated response available for session: " + sessionId);

        return null;
    }

    /**
     * Checks if there is a pending aggregated response for the session.
     *
     * @param sessionId the session ID
     * @return true if there is a pending response, false otherwise
     */
    public boolean hasPendingResponse(String sessionId) {
        return messageOrderingManager.hasWaitingMessages(sessionId);
    }

    /**
     * Waits for and processes an aggregated response.
     *
     * @param sessionId the session ID
     * @param responseConsumer consumer to handle the aggregated response
     * @param maxWaitTime maximum time to wait in milliseconds
     * @return the aggregated response message, or null if none received within timeout
     * @throws MessageProcessingException if message processing fails
     * @throws StreamClientException if waiting fails
     */
    public Message waitForAggregatedResponse(String sessionId, Consumer<Message> responseConsumer,
                                           long maxWaitTime) throws MessageProcessingException, StreamClientException {
        System.out.println("ManyToOneHandler waiting for aggregated response for session: " + sessionId +
                          ", maxWaitTime: " + maxWaitTime + "ms");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }

        long startTime = System.currentTimeMillis();
        long elapsed = 0;

        // Continue until max wait time is exceeded or a message is received
        while (elapsed < maxWaitTime) {
            Message response = messageOrderingManager.getNextOrderedMessage(sessionId);
            if (response != null) {
                System.out.println("ManyToOneHandler received aggregated response for session: " + sessionId +
                                  ", sequence: " + response.getSequenceNo());

                // Apply custom processing if provided
                if (responseConsumer != null) {
                    responseConsumer.accept(response);
                }

                return response;
            } else {
                // No message available, sleep briefly before checking again
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new StreamClientException("Interrupted while waiting for response", e);
                }
            }

            elapsed = System.currentTimeMillis() - startTime;
        }

        System.out.println("ManyToOneHandler timed out waiting for aggregated response for session: " + sessionId);

        return null;
    }

    /**
     * Aggregates multiple messages into a single response based on a custom aggregation function.
     *
     * @param sessionId the session ID
     * @param aggregationFunction function to aggregate messages
     * @param maxWaitTime maximum time to wait for all messages in milliseconds
     * @return aggregated message, or null if aggregation fails
     * @throws MessageProcessingException if message processing fails
     * @throws StreamClientException if waiting fails
     */
    public Message aggregateMessages(String sessionId, MessageAggregator aggregationFunction,
                                   long maxWaitTime) throws MessageProcessingException, StreamClientException {
        System.out.println("ManyToOneHandler aggregating messages for session: " + sessionId +
                          ", maxWaitTime: " + maxWaitTime + "ms");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }
        if (aggregationFunction == null) {
            throw new MessageProcessingException("Aggregation function cannot be null");
        }

        List<Message> messages = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        long elapsed = 0;

        // Continue until max wait time is exceeded
        while (elapsed < maxWaitTime) {
            Message message = messageOrderingManager.getNextOrderedMessage(sessionId);
            if (message != null) {
                System.out.println("ManyToOneHandler received message for aggregation for session: " + sessionId +
                                  ", sequence: " + message.getSequenceNo());

                messages.add(message);

                // Apply custom processing if provided
                aggregationFunction.aggregate(messages);
            } else {
                // No message available, sleep briefly before checking again
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new StreamClientException("Interrupted while aggregating messages", e);
                }
            }

            elapsed = System.currentTimeMillis() - startTime;
        }

        System.out.println("ManyToOneHandler finished collecting messages for aggregation, count: " + messages.size());

        // Perform final aggregation
        return aggregationFunction.finalizeAggregation(messages);
    }

    /**
     * Functional interface for message aggregation.
     */
    @FunctionalInterface
    public interface MessageAggregator {
        /**
         * Aggregates messages as they arrive.
         *
         * @param messages list of messages received so far
         */
        void aggregate(List<Message> messages);

        /**
         * Finalizes the aggregation process and returns the aggregated message.
         *
         * @param messages list of all messages to aggregate
         * @return the aggregated message
         * @throws MessageProcessingException if aggregation fails
         */
        default Message finalizeAggregation(List<Message> messages) throws MessageProcessingException {
            if (messages.isEmpty()) {
                return null;
            }

            // Default implementation: return the last message as the aggregated result
            return messages.get(messages.size() - 1);
        }
    }
}