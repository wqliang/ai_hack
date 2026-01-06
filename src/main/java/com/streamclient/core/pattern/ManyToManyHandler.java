package com.streamclient.core.pattern;

import com.streamclient.core.MessageHandler;
import com.streamclient.core.MessageOrderingManager;
import com.streamclient.core.SessionManager;
import com.streamclient.exception.MessageProcessingException;
import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Handler for Many-to-Many interaction pattern.
 * In this pattern, multiple request chunks map to multiple response chunks.
 */
public class ManyToManyHandler {

    private final SessionManager sessionManager;
    private final MessageOrderingManager messageOrderingManager;
    private final MessageHandler messageHandler;

    public ManyToManyHandler(SessionManager sessionManager, MessageOrderingManager messageOrderingManager,
                            MessageHandler messageHandler) {
        this.sessionManager = sessionManager;
        this.messageOrderingManager = messageOrderingManager;
        this.messageHandler = messageHandler;
    }

    /**
     * Sends multiple request chunks for Many-to-Many pattern.
     *
     * @param messages list of request messages to send
     * @throws MessageProcessingException if message processing fails
     */
    public void sendRequests(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Messages list cannot be null or empty");
        }

        System.out.println("ManyToManyHandler sending " + messages.size() + " request chunks for session: " +
                          messages.get(0).getSessionId());

        // Process each message
        for (Message message : messages) {
            System.out.println("ManyToManyHandler sending request chunk for session: " + message.getSessionId() +
                              ", sequence: " + message.getSequenceNo());

            // Process the message (validation, session update, etc.)
            messageHandler.processMessage(message);
        }

        System.out.println("ManyToManyHandler sent all " + messages.size() + " request chunks successfully");
    }

    /**
     * Sends a single request chunk for Many-to-Many pattern.
     *
     * @param message the request message to send
     * @throws MessageProcessingException if message processing fails
     */
    public void sendRequest(Message message) throws MessageProcessingException {
        System.out.println("ManyToManyHandler sending single request chunk for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        // Process the message (validation, session update, etc.)
        messageHandler.processMessage(message);

        System.out.println("ManyToManyHandler sent request chunk successfully for session: " + message.getSessionId());
    }

    /**
     * Receives multiple response chunks for Many-to-Many pattern.
     *
     * @param sessionId the session ID
     * @param responseConsumer consumer to handle each response chunk
     * @return list of received response messages
     * @throws MessageProcessingException if message processing fails
     */
    public List<Message> receiveResponses(String sessionId, Consumer<Message> responseConsumer) throws MessageProcessingException {
        System.out.println("ManyToManyHandler receiving responses for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }

        List<Message> responses = new ArrayList<>();
        Message response;

        // Process ordered messages as they become available
        while ((response = messageOrderingManager.getNextOrderedMessage(sessionId)) != null) {
            System.out.println("ManyToManyHandler received response chunk for session: " + sessionId +
                              ", sequence: " + response.getSequenceNo());

            responses.add(response);

            // Apply custom processing if provided
            if (responseConsumer != null) {
                responseConsumer.accept(response);
            }
        }

        System.out.println("ManyToManyHandler received " + responses.size() + " response chunks for session: " + sessionId);

        return responses;
    }

    /**
     * Checks if there are pending response messages for the session.
     *
     * @param sessionId the session ID
     * @return true if there are pending messages, false otherwise
     */
    public boolean hasPendingResponses(String sessionId) {
        return messageOrderingManager.hasWaitingMessages(sessionId);
    }

    /**
     * Waits for and processes response chunks until no more are expected within a timeout.
     *
     * @param sessionId the session ID
     * @param responseConsumer consumer to handle each response chunk
     * @param maxWaitTime maximum time to wait in milliseconds
     * @return list of received response messages
     * @throws MessageProcessingException if message processing fails
     * @throws StreamClientException if waiting fails
     */
    public List<Message> waitForResponses(String sessionId, Consumer<Message> responseConsumer,
                                        long maxWaitTime) throws MessageProcessingException, StreamClientException {
        System.out.println("ManyToManyHandler waiting for responses for session: " + sessionId +
                          ", maxWaitTime: " + maxWaitTime + "ms");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }

        List<Message> responses = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        long elapsed = 0;

        // Continue until max wait time is exceeded
        while (elapsed < maxWaitTime) {
            Message response = messageOrderingManager.getNextOrderedMessage(sessionId);
            if (response != null) {
                System.out.println("ManyToManyHandler received response chunk for session: " + sessionId +
                                  ", sequence: " + response.getSequenceNo());

                responses.add(response);

                // Apply custom processing if provided
                if (responseConsumer != null) {
                    responseConsumer.accept(response);
                }

                // Reset timer since we received a message
                startTime = System.currentTimeMillis();
            } else {
                // No message available, sleep briefly before checking again
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new StreamClientException("Interrupted while waiting for responses", e);
                }
            }

            elapsed = System.currentTimeMillis() - startTime;
        }

        System.out.println("ManyToManyHandler finished waiting, received " + responses.size() +
                          " response chunks for session: " + sessionId);

        return responses;
    }

    /**
     * Bidirectional communication: sends requests and receives responses in an interleaved manner.
     *
     * @param requestMessages list of request messages to send
     * @param responseConsumer consumer to handle each response chunk
     * @param interRequestDelay delay between sending requests in milliseconds
     * @return list of received response messages
     * @throws MessageProcessingException if message processing fails
     * @throws StreamClientException if communication fails
     */
    public List<Message> bidirectionalCommunicate(List<Message> requestMessages, Consumer<Message> responseConsumer,
                                                long interRequestDelay) throws MessageProcessingException, StreamClientException {
        if (requestMessages == null || requestMessages.isEmpty()) {
            throw new MessageProcessingException("Request messages list cannot be null or empty");
        }

        String sessionId = requestMessages.get(0).getSessionId();
        System.out.println("ManyToManyHandler starting bidirectional communication for session: " + sessionId +
                          ", request count: " + requestMessages.size());

        List<Message> responses = new ArrayList<>();

        // Send requests with delays and collect responses
        for (int i = 0; i < requestMessages.size(); i++) {
            Message request = requestMessages.get(i);

            // Send the request
            System.out.println("ManyToManyHandler sending request " + (i + 1) + " for session: " + sessionId +
                              ", sequence: " + request.getSequenceNo());
            messageHandler.processMessage(request);

            // Collect any available responses
            Message response;
            while ((response = messageOrderingManager.getNextOrderedMessage(sessionId)) != null) {
                System.out.println("ManyToManyHandler received response during bidirectional communication for session: " +
                                  sessionId + ", sequence: " + response.getSequenceNo());

                responses.add(response);

                // Apply custom processing if provided
                if (responseConsumer != null) {
                    responseConsumer.accept(response);
                }
            }

            // Delay before sending next request (except for the last one)
            if (i < requestMessages.size() - 1 && interRequestDelay > 0) {
                try {
                    Thread.sleep(interRequestDelay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new StreamClientException("Interrupted while delaying between requests", e);
                }
            }
        }

        System.out.println("ManyToManyHandler bidirectional communication completed for session: " + sessionId +
                          ", total responses: " + responses.size());

        return responses;
    }
}