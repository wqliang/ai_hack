package com.streamclient.model;

import com.streamclient.exception.MessageProcessingException;

import java.util.Objects;

/**
 * Represents a continuous interaction between client and service identified by sessionId.
 */
public class Session {

    private String sessionId;
    private String instanceId;
    private SessionState state;
    private Long createdAt;
    private Long lastActivityAt;
    private Long ttl;
    private InteractionPattern interactionPattern;

    public Session() {
        this.createdAt = System.currentTimeMillis();
        this.lastActivityAt = this.createdAt;
        this.state = SessionState.CREATED;
        this.interactionPattern = InteractionPattern.ONE_TO_MANY; // Default pattern
    }

    public Session(String sessionId, String instanceId, Long ttl) {
        this.sessionId = sessionId;
        this.instanceId = instanceId;
        this.ttl = ttl;
        this.createdAt = System.currentTimeMillis();
        this.lastActivityAt = this.createdAt;
        this.state = SessionState.CREATED;
        this.interactionPattern = InteractionPattern.ONE_TO_MANY; // Default pattern
    }

    public Session(String sessionId, String instanceId, Long ttl, InteractionPattern interactionPattern) {
        this.sessionId = sessionId;
        this.instanceId = instanceId;
        this.ttl = ttl;
        this.createdAt = System.currentTimeMillis();
        this.lastActivityAt = this.createdAt;
        this.state = SessionState.CREATED;
        this.interactionPattern = interactionPattern != null ? interactionPattern : InteractionPattern.ONE_TO_MANY;
    }

    /**
     * Validates the session fields according to the specification.
     *
     * @throws MessageProcessingException if validation fails
     */
    public void validate() throws MessageProcessingException {
        if (sessionId == null || sessionId.isEmpty()) {
            throw new MessageProcessingException("sessionId must not be null or empty");
        }
        if (instanceId == null || instanceId.isEmpty()) {
            throw new MessageProcessingException("instanceId must not be null or empty");
        }
        if (state == null) {
            throw new MessageProcessingException("state must not be null");
        }
        if (createdAt == null || createdAt <= 0) {
            throw new MessageProcessingException("createdAt must be positive");
        }
        if (ttl == null || ttl <= 0) {
            throw new MessageProcessingException("ttl must be positive");
        }
        if (interactionPattern == null) {
            throw new MessageProcessingException("interactionPattern must not be null");
        }
    }

    /**
     * Updates the last activity timestamp to current time.
     */
    public void updateLastActivity() {
        this.lastActivityAt = System.currentTimeMillis();
    }

    /**
     * Checks if the session has expired based on TTL.
     *
     * @return true if session has expired, false otherwise
     */
    public boolean isExpired() {
        return System.currentTimeMillis() > (createdAt + ttl);
    }

    // Getters and setters

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public SessionState getState() {
        return state;
    }

    public void setState(SessionState state) {
        this.state = state;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getLastActivityAt() {
        return lastActivityAt;
    }

    public void setLastActivityAt(Long lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
    }

    public Long getTtl() {
        return ttl;
    }

    public void setTtl(Long ttl) {
        this.ttl = ttl;
    }

    public InteractionPattern getInteractionPattern() {
        return interactionPattern;
    }

    public void setInteractionPattern(InteractionPattern interactionPattern) {
        this.interactionPattern = interactionPattern;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Session session = (Session) o;
        return Objects.equals(sessionId, session.sessionId) &&
                Objects.equals(instanceId, session.instanceId) &&
                state == session.state &&
                Objects.equals(createdAt, session.createdAt) &&
                Objects.equals(lastActivityAt, session.lastActivityAt) &&
                Objects.equals(ttl, session.ttl) &&
                interactionPattern == session.interactionPattern;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId, instanceId, state, createdAt, lastActivityAt, ttl, interactionPattern);
    }

    @Override
    public String toString() {
        return "Session{" +
                "sessionId='" + sessionId + '\'' +
                ", instanceId='" + instanceId + '\'' +
                ", state=" + state +
                ", createdAt=" + createdAt +
                ", lastActivityAt=" + lastActivityAt +
                ", ttl=" + ttl +
                '}';
    }
}