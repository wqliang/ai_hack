package com.webank.streaming.callback;

import com.webank.streaming.model.StreamResponse;

/**
 * Response Handler Interface
 */
public interface ResponseHandler {
    /**
     * Callback when message is received
     * @param response response message
     */
    void onMessage(StreamResponse response);
    
    /**
     * Callback when error occurs
     * @param sessionId session ID
     * @param errorMessage error message
     */
    void onError(String sessionId, String errorMessage);
    
    /**
     * Callback when session is completed
     * @param sessionId session ID
     */
    void onComplete(String sessionId);
}