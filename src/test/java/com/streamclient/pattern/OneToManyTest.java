package com.streamclient.pattern;

import com.streamclient.core.MessageHandler;
import com.streamclient.core.MessageOrderingManager;
import com.streamclient.core.SessionManager;
import com.streamclient.exception.MessageProcessingException;
import com.streamclient.model.Message;
import com.streamclient.model.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for One-to-Many pattern handling.
 */
class OneToManyTest {

    private SessionManager sessionManager;
    private MessageOrderingManager messageOrderingManager;
    private MessageHandler messageHandler;

    @BeforeEach
    void setUp() {
        sessionManager = new SessionManager();
        messageOrderingManager = new MessageOrderingManager();
        messageHandler = new MessageHandler(sessionManager, messageOrderingManager);
    }

    @Test
    void testOneToManyPatternMessageHandling() throws MessageProcessingException {
        // Given
        String sessionId = "session-001";
        String instanceId = "192.168.1.100";
        Session session = new Session(sessionId, instanceId, 300000L);
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Single request message
        Message requestMessage = new Message(instanceId, sessionId, 1, "Process this data");

        // Multiple response messages
        List<Message> responseMessages = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Message responseMessage = new Message(instanceId, sessionId, i, "Response chunk " + i);
            responseMessages.add(responseMessage);
        }

        // When & Then
        // Process the request message
        assertDoesNotThrow(() -> messageHandler.processMessage(requestMessage));

        // Process response messages
        for (Message responseMessage : responseMessages) {
            assertDoesNotThrow(() -> messageHandler.processMessage(responseMessage));
        }

        // Verify messages are queued for ordering
        assertTrue(messageOrderingManager.hasWaitingMessages(sessionId));
    }

    @Test
    void testOneToManyPatternMessageOrdering() throws MessageProcessingException {
        // Given
        String sessionId = "session-002";
        String instanceId = "192.168.1.100";
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Create response messages in order
        List<Message> responseMessages = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Message responseMessage = new Message(instanceId, sessionId, i, "Response chunk " + i);
            responseMessages.add(responseMessage);
            messageHandler.processMessage(responseMessage);
        }

        // When & Then
        // Process messages in order and verify they are returned correctly
        List<Message> orderedMessages = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Message orderedMessage = messageOrderingManager.getNextOrderedMessage(sessionId);
            assertNotNull(orderedMessage);
            assertEquals(i, orderedMessage.getSequenceNo());
            orderedMessages.add(orderedMessage);
        }

        // Verify we got all messages in order
        assertEquals(3, orderedMessages.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(i + 1, orderedMessages.get(i).getSequenceNo());
        }

        // No more messages should be available
        assertNull(messageOrderingManager.getNextOrderedMessage(sessionId));
    }

    @Test
    void testOneToManyPatternOutOfOrderMessages() throws MessageProcessingException {
        // Given
        String sessionId = "session-003";
        String instanceId = "192.168.1.100";
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Send messages out of order (2, 1, 3)
        Message message2 = new Message(instanceId, sessionId, 2, "Response chunk 2");
        Message message1 = new Message(instanceId, sessionId, 1, "Response chunk 1");
        Message message3 = new Message(instanceId, sessionId, 3, "Response chunk 3");

        messageHandler.processMessage(message2);
        messageHandler.processMessage(message1);
        messageHandler.processMessage(message3);

        // When & Then
        // Should get message 1 first (lowest sequence number)
        Message orderedMessage1 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage1);
        assertEquals(1, orderedMessage1.getSequenceNo());

        // Should get message 2 next
        Message orderedMessage2 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage2);
        assertEquals(2, orderedMessage2.getSequenceNo());

        // Should get message 3 last
        Message orderedMessage3 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage3);
        assertEquals(3, orderedMessage3.getSequenceNo());

        // No more messages should be available
        assertNull(messageOrderingManager.getNextOrderedMessage(sessionId));
    }

    @Test
    void testOneToManyPatternWithInvalidSession() {
        // Given
        String sessionId = "non-existent-session";
        String instanceId = "192.168.1.100";
        Message message = new Message(instanceId, sessionId, 1, "Response chunk 1");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, () -> {
            messageHandler.processMessage(message);
        });

        assertTrue(exception.getMessage().contains("Invalid or expired session"));
    }

    @Test
    void testOneToManyPatternWithNullMessage() {
        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, () -> {
            messageHandler.processMessage(null);
        });

        assertEquals("Message cannot be null", exception.getMessage());
    }
}