package com.streamclient.core;

import com.streamclient.model.Message;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Core message ordering mechanism based on sequence numbers.
 */
public class MessageOrderingManager {

    private final ConcurrentHashMap<String, PriorityBlockingQueue<OrderedMessage>> messageQueues = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicInteger> expectedSequenceNumbers = new ConcurrentHashMap<>();

    /**
     * Adds a message to the ordering queue for its session.
     *
     * @param message the message to add
     */
    public void addMessage(Message message) {
        String sessionId = message.getSessionId();
        int sequenceNo = message.getSequenceNo();

        System.out.println("MessageOrderingManager adding message for session: " + sessionId +
                          ", sequence: " + sequenceNo);

        // Initialize the queue for this session if it doesn't exist
        messageQueues.computeIfAbsent(sessionId, k -> new PriorityBlockingQueue<>());
        expectedSequenceNumbers.computeIfAbsent(sessionId, k -> new AtomicInteger(0));

        // Add the message to the queue
        messageQueues.get(sessionId).add(new OrderedMessage(message));

        System.out.println("MessageOrderingManager message added for session: " + sessionId +
                          ", sequence: " + sequenceNo);
    }

    /**
     * Gets the next message in order for a session.
     *
     * @param sessionId the session ID
     * @return the next ordered message, or null if none is available
     */
    public Message getNextOrderedMessage(String sessionId) {
        System.out.println("MessageOrderingManager getting next ordered message for session: " + sessionId);

        PriorityBlockingQueue<OrderedMessage> queue = messageQueues.get(sessionId);
        if (queue == null) {
            System.out.println("MessageOrderingManager no queue found for session: " + sessionId);
            return null;
        }

        AtomicInteger expectedSeq = expectedSequenceNumbers.get(sessionId);
        if (expectedSeq == null) {
            System.out.println("MessageOrderingManager no expected sequence found for session: " + sessionId);
            return null;
        }

        // Check if the message with the expected sequence number is available
        OrderedMessage nextMessage = queue.peek();
        if (nextMessage != null && nextMessage.getMessage().getSequenceNo() == expectedSeq.get()) {
            queue.poll(); // Remove the message from the queue
            int previousSeq = expectedSeq.getAndIncrement(); // Increment expected sequence number
            System.out.println("MessageOrderingManager returning ordered message for session: " + sessionId +
                              ", sequence: " + previousSeq);
            return nextMessage.getMessage();
        } else if (nextMessage != null) {
            System.out.println("MessageOrderingManager next message not in order for session: " + sessionId +
                              ", expected: " + expectedSeq.get() +
                              ", actual: " + nextMessage.getMessage().getSequenceNo());
        } else {
            System.out.println("MessageOrderingManager no messages available for session: " + sessionId +
                              ", expected: " + expectedSeq.get());
        }

        return null; // Next message in order is not available yet
    }

    /**
     * Checks if there are messages waiting for a session.
     *
     * @param sessionId the session ID
     * @return true if there are messages waiting, false otherwise
     */
    public boolean hasWaitingMessages(String sessionId) {
        PriorityBlockingQueue<OrderedMessage> queue = messageQueues.get(sessionId);
        boolean hasMessages = queue != null && !queue.isEmpty();
        System.out.println("MessageOrderingManager checking for waiting messages for session: " + sessionId +
                          ", hasMessages: " + hasMessages);
        return hasMessages;
    }

    /**
     * Clears all messages for a session.
     *
     * @param sessionId the session ID
     */
    public void clearSessionMessages(String sessionId) {
        System.out.println("MessageOrderingManager clearing messages for session: " + sessionId);

        messageQueues.remove(sessionId);
        expectedSequenceNumbers.remove(sessionId);

        System.out.println("MessageOrderingManager cleared messages for session: " + sessionId);
    }

    /**
     * Wrapper class for messages that implements Comparable based on sequence numbers.
     */
    private static class OrderedMessage implements Comparable<OrderedMessage> {
        private final Message message;

        public OrderedMessage(Message message) {
            this.message = message;
        }

        public Message getMessage() {
            return message;
        }

        @Override
        public int compareTo(OrderedMessage other) {
            return Integer.compare(this.message.getSequenceNo(), other.message.getSequenceNo());
        }
    }
}