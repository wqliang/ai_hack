package com.webank.streaming.model;

/**
 * Response Message
 */
public class StreamResponse extends StreamMessage {
    private ResponseStatus status; // Response status
    private String errorMessage;  // Error message
    private boolean isLast;       // Whether it's the last message
    
    public StreamResponse() {
        super();
        this.setType(MessageType.RESPONSE);
    }
    
    public StreamResponse(String instanceId, String sessionId, Long sequenceNo, Object payload, 
                         ResponseStatus status, boolean isLast) {
        super(instanceId, sessionId, sequenceNo, payload, MessageType.RESPONSE);
        this.status = status;
        this.isLast = isLast;
    }
    
    // Getter and Setter methods
    public ResponseStatus getStatus() {
        return status;
    }
    
    public void setStatus(ResponseStatus status) {
        this.status = status;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public boolean isLast() {
        return isLast;
    }
    
    public void setLast(boolean last) {
        isLast = last;
    }
    
    @Override
    public String toString() {
        return "StreamResponse{" +
                "status=" + status +
                ", errorMessage='" + errorMessage + '\'' +
                ", isLast=" + isLast +
                ", " + super.toString() + '\'' +
                '}';
    }
}