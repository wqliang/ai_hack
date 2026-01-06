package com.webank.streaming.handler;

import com.webank.streaming.model.HandlerConfig;

/**
 * Stream Handler Interface
 */
public interface StreamHandler {
    
    /**
     * Subscribe to interface topic
     * @param interfaceTopic interface topic
     */
    void subscribe(String interfaceTopic);
    
    /**
     * Unsubscribe from interface topic
     * @param interfaceTopic interface topic
     */
    void unsubscribe(String interfaceTopic);
    
    /**
     * Get handler configuration
     * @return handler configuration
     */
    HandlerConfig getConfig();
    
    /**
     * Check if handler is running
     * @return true if running
     */
    boolean isRunning();
    
    /**
     * Close handler
     */
    void close();
}