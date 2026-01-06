package com.webank.streaming.model;

import java.io.Serializable;

/**
 * Stream Message Base Class
 */
public class StreamMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String instanceId;    // Instance identifier
    private String sessionId;     // Session identifier
    private Long sequenceNo;      // Sequence number
    private Object payload;       // Business data
    private MessageType type;     // Message type
    private Long timestamp;       // Timestamp
    
    public StreamMessage() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public StreamMessage(String instanceId, String sessionId, Long sequenceNo, Object payload, MessageType type) {
        this.instanceId = instanceId;
        this.sessionId = sessionId;
        this.sequenceNo = sequenceNo;
        this.payload = payload;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getter and Setter methods
    public String getInstanceId() {
        return instanceId;
    }
    
    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public Long getSequenceNo() {
        return sequenceNo;
    }
    
    public void setSequenceNo(Long sequenceNo) {
        this.sequenceNo = sequenceNo;
    }
    
    public Object getPayload() {
        return payload;
    }
    
    public void setPayload(Object payload) {
        this.payload = payload;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public void setType(MessageType type) {
        this.type = type;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "StreamMessage{" +
                "instanceId='" + instanceId + '\'' +
                ", sessionId='" + sessionId + '\'' +
                ", sequenceNo=" + sequenceNo +
                ", type=" + type +
                ", timestamp=" + timestamp +
                '}';
    }
}