package com.streamclient.model;

import com.streamclient.exception.MessageProcessingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Message model.
 */
class MessageTest {

    @Test
    void testValidMessageCreation() {
        // Given
        String instanceId = "192.168.1.100";
        String sessionId = "session-001";
        Integer sequenceNo = 1;
        String payload = "test payload";

        // When
        Message message = new Message(instanceId, sessionId, sequenceNo, payload);

        // Then
        assertNotNull(message);
        assertEquals(instanceId, message.getInstanceId());
        assertEquals(sessionId, message.getSessionId());
        assertEquals(sequenceNo, message.getSequenceNo());
        assertEquals(payload, message.getPayload());
        assertNotNull(message.getTimestamp());
    }

    @Test
    void testMessageValidationSuccess() {
        // Given
        Message message = new Message("192.168.1.100", "session-001", 1, "test payload");

        // When & Then
        assertDoesNotThrow(message::validate);
    }

    @Test
    void testMessageValidationNullInstanceId() {
        // Given
        Message message = new Message(null, "session-001", 1, "test payload");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("instanceId must not be null or empty", exception.getMessage());
    }

    @Test
    void testMessageValidationEmptyInstanceId() {
        // Given
        Message message = new Message("", "session-001", 1, "test payload");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("instanceId must not be null or empty", exception.getMessage());
    }

    @Test
    void testMessageValidationNullSessionId() {
        // Given
        Message message = new Message("192.168.1.100", null, 1, "test payload");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("sessionId must not be null or empty", exception.getMessage());
    }

    @Test
    void testMessageValidationEmptySessionId() {
        // Given
        Message message = new Message("192.168.1.100", "", 1, "test payload");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("sessionId must not be null or empty", exception.getMessage());
    }

    @Test
    void testMessageValidationNullSequenceNo() {
        // Given
        Message message = new Message("192.168.1.100", "session-001", null, "test payload");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("sequenceNo must be non-negative", exception.getMessage());
    }

    @Test
    void testMessageValidationNegativeSequenceNo() {
        // Given
        Message message = new Message("192.168.1.100", "session-001", -1, "test payload");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("sequenceNo must be non-negative", exception.getMessage());
    }

    @Test
    void testMessageValidationNullPayload() {
        // Given
        Message message = new Message("192.168.1.100", "session-001", 1, null);

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, message::validate);
        assertEquals("payload must not be null", exception.getMessage());
    }

    @Test
    void testMessageEquality() {
        // Given
        Message message1 = new Message("192.168.1.100", "session-001", 1, "test payload");
        Message message2 = new Message("192.168.1.100", "session-001", 1, "test payload");
        Message message3 = new Message("192.168.1.101", "session-001", 1, "test payload");

        // When & Then
        assertEquals(message1, message2);
        assertNotEquals(message1, message3);
        assertEquals(message1.hashCode(), message2.hashCode());
        assertNotEquals(message1.hashCode(), message3.hashCode());
    }

    @Test
    void testMessageToString() {
        // Given
        Message message = new Message("192.168.1.100", "session-001", 1, "test payload");

        // When
        String toStringResult = message.toString();

        // Then
        assertTrue(toStringResult.contains("192.168.1.100"));
        assertTrue(toStringResult.contains("session-001"));
        assertTrue(toStringResult.contains("1"));
        assertTrue(toStringResult.contains("test payload"));
    }
}