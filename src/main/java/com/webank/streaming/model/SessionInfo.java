package com.webank.streaming.model;

/**
 * Session Information
 */
public class SessionInfo {
    private String sessionId;     // Session ID
    private String instanceId;    // Instance ID
    private Long createTime;      // Create time
    private SessionStatus status; // Session status
    private Long lastSequenceNo;  // Last sequence number
    
    public SessionInfo() {
        this.createTime = System.currentTimeMillis();
        this.status = SessionStatus.ACTIVE;
        this.lastSequenceNo = 0L;
    }
    
    public SessionInfo(String sessionId, String instanceId) {
        this();
        this.sessionId = sessionId;
        this.instanceId = instanceId;
    }
    
    // Getter and Setter methods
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
    
    public Long getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }
    
    public SessionStatus getStatus() {
        return status;
    }
    
    public void setStatus(SessionStatus status) {
        this.status = status;
    }
    
    public Long getLastSequenceNo() {
        return lastSequenceNo;
    }
    
    public void setLastSequenceNo(Long lastSequenceNo) {
        this.lastSequenceNo = lastSequenceNo;
    }
    
    /**
     * Increment sequence number
     */
    public Long incrementSequenceNo() {
        this.lastSequenceNo++;
        return this.lastSequenceNo;
    }
    
    @Override
    public String toString() {
        return "SessionInfo{" +
                "sessionId='" + sessionId + '\'' +
                ", instanceId='" + instanceId + '\'' +
                ", createTime=" + createTime +
                ", status=" + status +
                ", lastSequenceNo=" + lastSequenceNo +
                '}';
    }
}