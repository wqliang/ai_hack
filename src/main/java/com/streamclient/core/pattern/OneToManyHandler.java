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
 * Handler for One-to-Many interaction pattern.
 * In this pattern, a single request results in multiple response chunks.
 */
public class OneToManyHandler {

    private final SessionManager sessionManager;
    private final MessageOrderingManager messageOrderingManager;
    private final MessageHandler messageHandler;

    public OneToManyHandler(SessionManager sessionManager, MessageOrderingManager messageOrderingManager,
                           MessageHandler messageHandler) {
        this.sessionManager = sessionManager;
        this.messageOrderingManager = messageOrderingManager;
        this.messageHandler = messageHandler;
    }

    /**
     * Sends a single request message for One-to-Many pattern.
     *
     * @param message the request message to send
     * @throws MessageProcessingException if message processing fails
     */
    public void sendRequest(Message message) throws MessageProcessingException {
        System.out.println("OneToManyHandler sending request for session: " + message.getSessionId() +
                          ", sequence: " + message.getSequenceNo());

        // Process the message (validation, session update, etc.)
        messageHandler.processMessage(message);

        System.out.println("OneToManyHandler request sent successfully for session: " + message.getSessionId());
    }

    /**
     * Receives multiple response chunks for One-to-Many pattern.
     *
     * @param sessionId the session ID
     * @param responseConsumer consumer to handle each response chunk
     * @return list of received response messages
     * @throws MessageProcessingException if message processing fails
     */
    public List<Message> receiveResponses(String sessionId, Consumer<Message> responseConsumer) throws MessageProcessingException {
        System.out.println("OneToManyHandler receiving responses for session: " + sessionId);

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }

        List<Message> responses = new ArrayList<>();
        Message response;

        // Process ordered messages as they become available
        while ((response = messageOrderingManager.getNextOrderedMessage(sessionId)) != null) {
            System.out.println("OneToManyHandler received response chunk for session: " + sessionId +
                              ", sequence: " + response.getSequenceNo());

            responses.add(response);

            // Apply custom processing if provided
            if (responseConsumer != null) {
                responseConsumer.accept(response);
            }
        }

        System.out.println("OneToManyHandler received " + responses.size() + " response chunks for session: " + sessionId);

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
     * Waits for and processes all response chunks until no more are expected.
     *
     * @param sessionId the session ID
     * @param responseConsumer consumer to handle each response chunk
     * @param maxWaitTime maximum time to wait in milliseconds
     * @return list of received response messages
     * @throws MessageProcessingException if message processing fails
     * @throws StreamClientException if waiting fails
     */
    public List<Message> waitForAllResponses(String sessionId, Consumer<Message> responseConsumer,
                                           long maxWaitTime) throws MessageProcessingException, StreamClientException {
        System.out.println("OneToManyHandler waiting for all responses for session: " + sessionId +
                          ", maxWaitTime: " + maxWaitTime + "ms");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new MessageProcessingException("SessionId cannot be null or empty");
        }

        List<Message> responses = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        long elapsed = 0;

        // Continue until max wait time is exceeded or no more messages are expected
        while (elapsed < maxWaitTime) {
            Message response = messageOrderingManager.getNextOrderedMessage(sessionId);
            if (response != null) {
                System.out.println("OneToManyHandler received response chunk for session: " + sessionId +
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

        System.out.println("OneToManyHandler finished waiting, received " + responses.size() +
                          " response chunks for session: " + sessionId);

        return responses;
    }
}