package com.streamclient.exception;

/**
 * Base exception class for all stream client related exceptions.
 */
public class StreamClientException extends Exception {

    public StreamClientException(String message) {
        super(message);
    }

    public StreamClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public StreamClientException(Throwable cause) {
        super(cause);
    }
}