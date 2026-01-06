package com.webank.streaming.client;

import com.webank.streaming.callback.ResponseHandler;
import com.webank.streaming.model.ClientConfig;
import com.webank.streaming.model.StreamRequest;
import com.webank.streaming.model.StreamResponse;

/**
 * Stream Client Interface
 */
public interface StreamClient {
    
    /**
     * Send one-way request (don't wait for response)
     * @param sessionId session ID
     * @param payload business data
     */
    void send(String sessionId, Object payload);
    
    /**
     * Send streaming request and wait for response
     * @param request request message
     * @return response message
     */
    StreamResponse request(StreamRequest request);
    
    /**
     * Register response handler
     * @param sessionId session ID
     * @param handler response handler
     */
    void registerHandler(String sessionId, ResponseHandler handler);
    
    /**
     * Unregister response handler
     * @param sessionId session ID
     */
    void unregisterHandler(String sessionId);
    
    /**
     * Get client configuration
     * @return client configuration
     */
    ClientConfig getConfig();
    
    /**
     * Check if client is connected
     * @return true if connected
     */
    boolean isConnected();
    
    /**
     * Close client
     */
    void close();
}