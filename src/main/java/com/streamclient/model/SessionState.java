package com.streamclient.model;

/**
 * Enumeration representing the possible states of a session.
 */
public enum SessionState {
    /**
     * Session has been initialized but no activity yet
     */
    CREATED,

    /**
     * Session is actively processing messages
     */
    ACTIVE,

    /**
     * Session has no recent activity but not yet expired
     */
    INACTIVE,

    /**
     * Session has exceeded its TTL and is no longer valid
     */
    EXPIRED
}