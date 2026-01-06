package com.webank.streaming.model;

/**
 * Request Type Enum
 */
public enum RequestType {
    ONE_TO_MANY,  // One-to-many: client sends once, server responds multiple times
    MANY_TO_MANY, // Many-to-many: client sends multiple times, server responds multiple times
    MANY_TO_ONE   // Many-to-one: client sends multiple times, server responds once
}