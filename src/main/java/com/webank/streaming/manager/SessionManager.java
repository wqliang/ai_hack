package com.webank.streaming.manager;

import com.webank.streaming.model.SessionInfo;
import com.webank.streaming.model.SessionStatus;
import com.webank.streaming.model.StreamResponse;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Session Manager
 */
public class SessionManager {
    private final Map<String, SessionInfo> sessions = new ConcurrentHashMap<>();
    private final long sessionTimeout; // Session timeout in milliseconds
    
    public SessionManager() {
        this(300000); // Default 5 minutes timeout
    }
    
    public SessionManager(long sessionTimeout) {
        this.sessionTimeout = sessionTimeout;
        startCleanupTask();
    }
    
    /**
     * Create new session
     */
    public SessionInfo createSession(String sessionId, String instanceId) {
        SessionInfo sessionInfo = new SessionInfo(sessionId, instanceId);
        sessions.put(sessionId, sessionInfo);
        return sessionInfo;
    }
    
    /**
     * Get session information
     */
    public SessionInfo getSession(String sessionId) {
        return sessions.get(sessionId);
    }
    
    /**
     * Check if session exists and is active
     */
    public boolean isSessionActive(String sessionId) {
        SessionInfo session = sessions.get(sessionId);
        return session != null && session.getStatus() == SessionStatus.ACTIVE;
    }
    
    /**
     * Update session sequence number
     */
    public Long updateSequenceNo(String sessionId) {
        SessionInfo session = sessions.get(sessionId);
        if (session != null) {
            return session.incrementSequenceNo();
        }
        return null;
    }
    
    /**
     * Close session
     */
    public void closeSession(String sessionId) {
        SessionInfo session = sessions.get(sessionId);
        if (session != null) {
            session.setStatus(SessionStatus.CLOSED);
        }
    }
    
    /**
     * Mark session as timeout
     */
    public void markSessionTimeout(String sessionId) {
        SessionInfo session = sessions.get(sessionId);
        if (session != null) {
            session.setStatus(SessionStatus.TIMEOUT);
        }
    }
    
    /**
     * Clean up expired sessions
     */
    public void cleanupExpiredSessions() {
        long currentTime = System.currentTimeMillis();
        sessions.entrySet().removeIf(entry -> {
            SessionInfo session = entry.getValue();
            // Clean up timeout sessions or long inactive sessions
            return session.getStatus() != SessionStatus.ACTIVE || 
                   (currentTime - session.getCreateTime() > sessionTimeout);
        });
    }
    
    /**
     * Start cleanup task
     */
    private void startCleanupTask() {
        Thread cleanupThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    TimeUnit.MINUTES.sleep(1); // Clean up every minute
                    cleanupExpiredSessions();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        cleanupThread.setDaemon(true);
        cleanupThread.setName("Session-Cleanup-Thread");
        cleanupThread.start();
    }
    
    /**
     * Get active session count
     */
    public int getActiveSessionCount() {
        return (int) sessions.values().stream()
                .filter(session -> session.getStatus() == SessionStatus.ACTIVE)
                .count();
    }
    
    /**
     * Get total session count
     */
    public int getTotalSessionCount() {
        return sessions.size();
    }
}