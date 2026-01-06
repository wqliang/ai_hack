package com.streamclient.model;

import com.streamclient.exception.MessageProcessingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Session model.
 */
class SessionTest {

    @Test
    void testValidSessionCreation() {
        // Given
        String sessionId = "session-001";
        String instanceId = "192.168.1.100";
        Long ttl = 300000L; // 5 minutes

        // When
        Session session = new Session(sessionId, instanceId, ttl);

        // Then
        assertNotNull(session);
        assertEquals(sessionId, session.getSessionId());
        assertEquals(instanceId, session.getInstanceId());
        assertEquals(ttl, session.getTtl());
        assertNotNull(session.getCreatedAt());
        assertNotNull(session.getLastActivityAt());
        assertEquals(SessionState.CREATED, session.getState());
    }

    @Test
    void testSessionValidationSuccess() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);

        // When & Then
        assertDoesNotThrow(session::validate);
    }

    @Test
    void testSessionValidationNullSessionId() {
        // Given
        Session session = new Session(null, "192.168.1.100", 300000L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("sessionId must not be null or empty", exception.getMessage());
    }

    @Test
    void testSessionValidationEmptySessionId() {
        // Given
        Session session = new Session("", "192.168.1.100", 300000L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("sessionId must not be null or empty", exception.getMessage());
    }

    @Test
    void testSessionValidationNullInstanceId() {
        // Given
        Session session = new Session("session-001", null, 300000L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("instanceId must not be null or empty", exception.getMessage());
    }

    @Test
    void testSessionValidationEmptyInstanceId() {
        // Given
        Session session = new Session("session-001", "", 300000L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("instanceId must not be null or empty", exception.getMessage());
    }

    @Test
    void testSessionValidationNullState() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);
        session.setState(null);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("state must not be null", exception.getMessage());
    }

    @Test
    void testSessionValidationNullCreatedAt() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);
        session.setCreatedAt(null);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("createdAt must be positive", exception.getMessage());
    }

    @Test
    void testSessionValidationZeroCreatedAt() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);
        session.setCreatedAt(0L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("createdAt must be positive", exception.getMessage());
    }

    @Test
    void testSessionValidationNegativeCreatedAt() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);
        session.setCreatedAt(-1L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("createdAt must be positive", exception.getMessage());
    }

    @Test
    void testSessionValidationNullTtl() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", null);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("ttl must be positive", exception.getMessage());
    }

    @Test
    void testSessionValidationZeroTtl() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 0L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("ttl must be positive", exception.getMessage());
    }

    @Test
    void testSessionValidationNegativeTtl() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", -1L);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, session::validate);
        assertEquals("ttl must be positive", exception.getMessage());
    }

    @Test
    void testUpdateLastActivity() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);
        Long initialLastActivity = session.getLastActivityAt();

        // When
        try {
            Thread.sleep(10); // Small delay to ensure time difference
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        session.updateLastActivity();
        Long updatedLastActivity = session.getLastActivityAt();

        // Then
        assertTrue(updatedLastActivity > initialLastActivity);
    }

    @Test
    void testSessionExpiration() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 1L); // 1ms TTL

        // When
        try {
            Thread.sleep(5); // Wait for session to expire
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Then
        assertTrue(session.isExpired());
    }

    @Test
    void testSessionNotExpired() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L); // 5 minutes TTL

        // When & Then
        assertFalse(session.isExpired());
    }

    @Test
    void testSessionEquality() {
        // Given
        Session session1 = new Session("session-001", "192.168.1.100", 300000L);
        Session session2 = new Session("session-001", "192.168.1.100", 300000L);
        Session session3 = new Session("session-002", "192.168.1.100", 300000L);

        // When & Then
        assertEquals(session1, session2);
        assertNotEquals(session1, session3);
        assertEquals(session1.hashCode(), session2.hashCode());
        assertNotEquals(session1.hashCode(), session3.hashCode());
    }

    @Test
    void testSessionToString() {
        // Given
        Session session = new Session("session-001", "192.168.1.100", 300000L);

        // When
        String toStringResult = session.toString();

        // Then
        assertTrue(toStringResult.contains("session-001"));
        assertTrue(toStringResult.contains("192.168.1.100"));
        assertTrue(toStringResult.contains("CREATED"));
    }
}