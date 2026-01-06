package com.streamclient.model;

import com.streamclient.exception.MessageProcessingException;

import java.util.Objects;

/**
 * Represents a single unit of data transfer containing instanceId, sessionId, sequenceNo, and payload.
 */
public class Message {

    private String instanceId;
    private String sessionId;
    private Integer sequenceNo;
    private Object payload;
    private Long timestamp;

    public Message() {
        this.timestamp = System.currentTimeMillis();
    }

    public Message(String instanceId, String sessionId, Integer sequenceNo, Object payload) {
        this.instanceId = instanceId;
        this.sessionId = sessionId;
        this.sequenceNo = sequenceNo;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Validates the message fields according to the specification.
     *
     * @throws MessageProcessingException if validation fails
     */
    public void validate() throws MessageProcessingException {
        if (instanceId == null || instanceId.isEmpty()) {
            throw new MessageProcessingException("instanceId must not be null or empty");
        }
        if (sessionId == null || sessionId.isEmpty()) {
            throw new MessageProcessingException("sessionId must not be null or empty");
        }
        if (sequenceNo == null || sequenceNo < 0) {
            throw new MessageProcessingException("sequenceNo must be non-negative");
        }
        if (payload == null) {
            throw new MessageProcessingException("payload must not be null");
        }
    }

    // Getters and setters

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

    public Integer getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(Integer sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message = (Message) o;
        return Objects.equals(instanceId, message.instanceId) &&
                Objects.equals(sessionId, message.sessionId) &&
                Objects.equals(sequenceNo, message.sequenceNo) &&
                Objects.equals(payload, message.payload) &&
                Objects.equals(timestamp, message.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(instanceId, sessionId, sequenceNo, payload, timestamp);
    }

    @Override
    public String toString() {
        return "Message{" +
                "instanceId='" + instanceId + '\'' +
                ", sessionId='" + sessionId + '\'' +
                ", sequenceNo=" + sequenceNo +
                ", payload=" + payload +
                ", timestamp=" + timestamp +
                '}';
    }
}