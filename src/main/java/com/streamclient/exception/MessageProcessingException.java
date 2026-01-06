package com.streamclient.exception;

/**
 * Exception thrown when there are issues processing messages.
 */
public class MessageProcessingException extends StreamClientException {

    public MessageProcessingException(String message) {
        super(message);
    }

    public MessageProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    public MessageProcessingException(Throwable cause) {
        super(cause);
    }
}