package com.streamclient.model;

/**
 * Enumeration representing the different interaction patterns supported by the stream client.
 */
public enum InteractionPattern {
    /**
     * One-to-Many pattern where a single request results in multiple response chunks.
     */
    ONE_TO_MANY,

    /**
     * Many-to-One pattern where multiple request chunks result in a single aggregated response.
     */
    MANY_TO_ONE,

    /**
     * Many-to-Many pattern where multiple request chunks map to multiple response chunks.
     */
    MANY_TO_MANY
}