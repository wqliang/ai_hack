package com.webank.streaming.callback;

import com.webank.streaming.model.StreamResponse;

/**
 * Response Sender Interface
 */
public interface ResponseSender {
    /**
     * Send response message
     * @param response response message
     */
    void send(StreamResponse response);
    
    /**
     * Send error message
     * @param sessionId session ID
     * @param errorMessage error message
     */
    void sendError(String sessionId, String errorMessage);
    
    /**
     * Complete session
     * @param sessionId session ID
     */
    void complete(String sessionId);
}