package com.streamclient.core;

import com.streamclient.exception.MessageProcessingException;
import com.streamclient.model.InteractionPattern;
import com.streamclient.model.Session;
import com.streamclient.model.SessionState;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * In-memory session management framework with configurable TTL.
 */
public class SessionManager {

    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public SessionManager() {
        System.out.println("Initializing SessionManager");
        // Schedule periodic cleanup of expired sessions
        scheduler.scheduleAtFixedRate(this::cleanupExpiredSessions, 60, 60, TimeUnit.SECONDS);
        System.out.println("SessionManager initialized with periodic cleanup scheduled");
    }

    /**
     * Creates a new session.
     *
     * @param sessionId the session ID
     * @param instanceId the instance ID
     * @param ttl the time-to-live in milliseconds
     * @return the created session
     * @throws MessageProcessingException if validation fails
     */
    public Session createSession(String sessionId, String instanceId, Long ttl) throws MessageProcessingException {
        return createSession(sessionId, instanceId, ttl, InteractionPattern.ONE_TO_MANY);
    }

    /**
     * Creates a new session with a specific interaction pattern.
     *
     * @param sessionId the session ID
     * @param instanceId the instance ID
     * @param ttl the time-to-live in milliseconds
     * @param interactionPattern the interaction pattern for this session
     * @return the created session
     * @throws MessageProcessingException if validation fails
     */
    public Session createSession(String sessionId, String instanceId, Long ttl, InteractionPattern interactionPattern) throws MessageProcessingException {
        System.out.println("SessionManager creating session: " + sessionId +
                          ", instance: " + instanceId + ", ttl: " + ttl +
                          ", pattern: " + interactionPattern);

        Session session = new Session(sessionId, instanceId, ttl, interactionPattern);
        session.validate();
        sessions.put(sessionId, session);

        System.out.println("SessionManager session created successfully: " + sessionId);

        return session;
    }

    /**
     * Gets a session by its ID.
     *
     * @param sessionId the session ID
     * @return the session, or null if not found
     */
    public Session getSession(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session != null) {
            System.out.println("SessionManager retrieved session: " + sessionId);
        } else {
            System.out.println("SessionManager session not found: " + sessionId);
        }
        return session;
    }

    /**
     * Updates the last activity timestamp for a session.
     *
     * @param sessionId the session ID
     */
    public void updateSessionActivity(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session != null) {
            System.out.println("SessionManager updating activity for session: " + sessionId);
            session.updateLastActivity();
            if (session.getState() != SessionState.ACTIVE) {
                session.setState(SessionState.ACTIVE);
                System.out.println("SessionManager updated session state to ACTIVE: " + sessionId);
            }
        } else {
            System.out.println("SessionManager session not found for activity update: " + sessionId);
        }
    }

    /**
     * Removes a session.
     *
     * @param sessionId the session ID
     */
    public void removeSession(String sessionId) {
        System.out.println("SessionManager removing session: " + sessionId);
        sessions.remove(sessionId);
        System.out.println("SessionManager session removed: " + sessionId);
    }

    /**
     * Checks if a session exists and is valid.
     *
     * @param sessionId the session ID
     * @return true if session exists and is valid, false otherwise
     */
    public boolean isValidSession(String sessionId) {
        Session session = sessions.get(sessionId);
        boolean isValid = session != null && !session.isExpired();
        System.out.println("SessionManager checking validity for session: " + sessionId + ", valid: " + isValid);
        return isValid;
    }

    /**
     * Cleans up expired sessions periodically.
     */
    private void cleanupExpiredSessions() {
        System.out.println("SessionManager performing periodic cleanup of expired sessions");
        int removedCount = 0;

        removedCount = sessions.entrySet().removeIf(entry -> {
            Session session = entry.getValue();
            if (session.isExpired()) {
                session.setState(SessionState.EXPIRED);
                System.out.println("SessionManager removing expired session: " + session.getSessionId());
                return true;
            }
            return false;
        }) ? 1 : 0; // Simplified count for this example

        System.out.println("SessionManager cleanup completed, removed " + removedCount + " expired sessions");
    }

    /**
     * Shuts down the session manager and its background threads.
     */
    public void shutdown() {
        System.out.println("SessionManager shutting down");

        scheduler.shutdown();
        try {
            System.out.println("SessionManager waiting for scheduler termination");
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("SessionManager forcing scheduler shutdown");
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("SessionManager scheduler shutdown interrupted: " + e.getMessage());
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("SessionManager shutdown completed");
    }
}