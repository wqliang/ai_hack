package com.webank.streaming.manager;

import com.webank.streaming.model.StreamResponse;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Message Order Manager
 */
public class MessageOrderManager {
    private final Map<String, SessionQueue> sessionQueues = new ConcurrentHashMap<>();
    
    /**
     * Add message to queue
     */
    public void addMessage(String sessionId, StreamResponse response) {
        SessionQueue queue = sessionQueues.computeIfAbsent(sessionId, k -> new SessionQueue());
        queue.addMessage(response);
    }
    
    /**
     * Get next processable message
     */
    public StreamResponse getNextMessage(String sessionId) {
        SessionQueue queue = sessionQueues.get(sessionId);
        if (queue != null) {
            return queue.getNextMessage();
        }
        return null;
    }
    
    /**
     * Check if session has pending messages
     */
    public boolean hasPendingMessages(String sessionId) {
        SessionQueue queue = sessionQueues.get(sessionId);
        return queue != null && !queue.isEmpty();
    }
    
    /**
     * Clean up session queue
     */
    public void cleanupSession(String sessionId) {
        sessionQueues.remove(sessionId);
    }
    
    /**
     * Session message queue
     */
    private static class SessionQueue {
        private final TreeMap<Long, StreamResponse> messageMap = new TreeMap<>();
        private long expectedSequenceNo = 0L;
        private final ReentrantLock lock = new ReentrantLock();
        
        public void addMessage(StreamResponse response) {
            lock.lock();
            try {
                messageMap.put(response.getSequenceNo(), response);
            } finally {
                lock.unlock();
            }
        }
        
        public StreamResponse getNextMessage() {
            lock.lock();
            try {
                // Check if there's a message with expected sequence number
                StreamResponse response = messageMap.get(expectedSequenceNo);
                if (response != null) {
                    messageMap.remove(expectedSequenceNo);
                    expectedSequenceNo++;
                    return response;
                }
                
                // If no expected message, check for smaller sequence numbers (might be retransmissions)
                if (!messageMap.isEmpty()) {
                    Long firstKey = messageMap.firstKey();
                    if (firstKey < expectedSequenceNo) {
                        // Process retransmitted message
                        StreamResponse resendResponse = messageMap.remove(firstKey);
                        return resendResponse;
                    }
                }
                
                return null;
            } finally {
                lock.unlock();
            }
        }
        
        public boolean isEmpty() {
            lock.lock();
            try {
                return messageMap.isEmpty();
            } finally {
                lock.unlock();
            }
        }
        
        public int size() {
            lock.lock();
            try {
                return messageMap.size();
            } finally {
                lock.unlock();
            }
        }
    }
}