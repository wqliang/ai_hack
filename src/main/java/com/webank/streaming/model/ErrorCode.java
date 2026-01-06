package com.webank.streaming.model;

/**
 * Error Code Enum
 */
public enum ErrorCode {
    TIMEOUT,           // Timeout
    NETWORK_ERROR,     // Network error
    MESSAGE_LOST,      // Message lost
    SESSION_EXPIRED,   // Session expired
    INVALID_MESSAGE    // Invalid message
}