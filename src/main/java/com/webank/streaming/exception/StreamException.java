package com.webank.streaming.exception;

import com.webank.streaming.model.ErrorCode;

/**
 * Stream Exception
 */
public class StreamException extends RuntimeException {
    private String sessionId;     // Session ID
    private ErrorCode errorCode;  // Error code
    
    public StreamException(String message, String sessionId, ErrorCode errorCode) {
        super(message);
        this.sessionId = sessionId;
        this.errorCode = errorCode;
    }
    
    public StreamException(String message, Throwable cause, String sessionId, ErrorCode errorCode) {
        super(message, cause);
        this.sessionId = sessionId;
        this.errorCode = errorCode;
    }
    
    // Getter and Setter methods
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public ErrorCode getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }
    
    @Override
    public String toString() {
        return "StreamException{" +
                "sessionId='" + sessionId + '\'' +
                ", errorCode=" + errorCode +
                ", message='" + getMessage() + '\'' +
                '}';
    }
}