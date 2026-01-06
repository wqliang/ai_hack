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
 * Unit tests for Many-to-One pattern handling.
 */
class ManyToOneTest {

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
    void testManyToOnePatternMessageHandling() throws MessageProcessingException {
        // Given
        String sessionId = "session-001";
        String instanceId = "192.168.1.100";
        Session session = new Session(sessionId, instanceId, 300000L);
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Multiple request messages
        List<Message> requestMessages = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Message requestMessage = new Message(instanceId, sessionId, i, "Request chunk " + i);
            requestMessages.add(requestMessage);
        }

        // Single response message
        Message responseMessage = new Message(instanceId, sessionId, 1, "Aggregated response");

        // When & Then
        // Process the request messages
        for (Message requestMessage : requestMessages) {
            assertDoesNotThrow(() -> messageHandler.processMessage(requestMessage));
        }

        // Process the response message
        assertDoesNotThrow(() -> messageHandler.processMessage(responseMessage));

        // Verify messages are queued for ordering
        assertTrue(messageOrderingManager.hasWaitingMessages(sessionId));
    }

    @Test
    void testManyToOnePatternMessageAggregation() throws MessageProcessingException {
        // Given
        String sessionId = "session-002";
        String instanceId = "192.168.1.100";
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Create request messages in order
        List<Message> requestMessages = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Message requestMessage = new Message(instanceId, sessionId, i, "Request chunk " + i);
            requestMessages.add(requestMessage);
            messageHandler.processMessage(requestMessage);
        }

        // Create response message
        Message responseMessage = new Message(instanceId, sessionId, 4, "Aggregated response");
        messageHandler.processMessage(responseMessage);

        // When & Then
        // Process messages in order and verify they are returned correctly
        List<Message> orderedMessages = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            Message orderedMessage = messageOrderingManager.getNextOrderedMessage(sessionId);
            assertNotNull(orderedMessage);
            assertEquals(i, orderedMessage.getSequenceNo());
            orderedMessages.add(orderedMessage);
        }

        // Verify we got all messages in order
        assertEquals(4, orderedMessages.size());
        for (int i = 0; i < 3; i++) {
            assertEquals(i + 1, orderedMessages.get(i).getSequenceNo());
            assertTrue(orderedMessages.get(i).getPayload().toString().contains("Request chunk"));
        }
        assertEquals(4, orderedMessages.get(3).getSequenceNo());
        assertTrue(orderedMessages.get(3).getPayload().toString().contains("Aggregated response"));

        // No more messages should be available
        assertNull(messageOrderingManager.getNextOrderedMessage(sessionId));
    }

    @Test
    void testManyToOnePatternOutOfOrderMessages() throws MessageProcessingException {
        // Given
        String sessionId = "session-003";
        String instanceId = "192.168.1.100";
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Send request messages out of order (3, 1, 2)
        Message request3 = new Message(instanceId, sessionId, 3, "Request chunk 3");
        Message request1 = new Message(instanceId, sessionId, 1, "Request chunk 1");
        Message request2 = new Message(instanceId, sessionId, 2, "Request chunk 2");

        messageHandler.processMessage(request3);
        messageHandler.processMessage(request1);
        messageHandler.processMessage(request2);

        // Send response message
        Message response = new Message(instanceId, sessionId, 4, "Aggregated response");
        messageHandler.processMessage(response);

        // When & Then
        // Should get messages in sequence order (1, 2, 3, 4)
        Message orderedMessage1 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage1);
        assertEquals(1, orderedMessage1.getSequenceNo());
        assertTrue(orderedMessage1.getPayload().toString().contains("Request chunk 1"));

        Message orderedMessage2 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage2);
        assertEquals(2, orderedMessage2.getSequenceNo());
        assertTrue(orderedMessage2.getPayload().toString().contains("Request chunk 2"));

        Message orderedMessage3 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage3);
        assertEquals(3, orderedMessage3.getSequenceNo());
        assertTrue(orderedMessage3.getPayload().toString().contains("Request chunk 3"));

        Message orderedMessage4 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage4);
        assertEquals(4, orderedMessage4.getSequenceNo());
        assertTrue(orderedMessage4.getPayload().toString().contains("Aggregated response"));

        // No more messages should be available
        assertNull(messageOrderingManager.getNextOrderedMessage(sessionId));
    }

    @Test
    void testManyToOnePatternWithGapInSequence() throws MessageProcessingException {
        // Given
        String sessionId = "session-004";
        String instanceId = "192.168.1.100";
        sessionManager.createSession(sessionId, instanceId, 300000L);

        // Send messages with gap in sequence (1, 3, 4) - missing 2
        Message message1 = new Message(instanceId, sessionId, 1, "Request chunk 1");
        Message message3 = new Message(instanceId, sessionId, 3, "Request chunk 3");
        Message message4 = new Message(instanceId, sessionId, 4, "Request chunk 4");

        messageHandler.processMessage(message1);
        messageHandler.processMessage(message3);
        messageHandler.processMessage(message4);

        // When & Then
        // Should get message 1 first
        Message orderedMessage1 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNotNull(orderedMessage1);
        assertEquals(1, orderedMessage1.getSequenceNo());

        // Should not get message 3 because sequence 2 is missing
        Message orderedMessage2 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNull(orderedMessage2);

        // Still should not get message 3 or 4
        Message orderedMessage3 = messageOrderingManager.getNextOrderedMessage(sessionId);
        assertNull(orderedMessage3);

        // Verify messages are still waiting
        assertTrue(messageOrderingManager.hasWaitingMessages(sessionId));
    }

    @Test
    void testManyToOnePatternWithInvalidSession() {
        // Given
        String sessionId = "non-existent-session";
        String instanceId = "192.168.1.100";
        Message message = new Message(instanceId, sessionId, 1, "Request chunk 1");

        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, () -> {
            messageHandler.processMessage(message);
        });

        assertTrue(exception.getMessage().contains("Invalid or expired session"));
    }

    @Test
    void testManyToOnePatternWithNullMessage() {
        // When & Then
        MessageProcessingException exception = assertThrows(MessageProcessingException.class, () -> {
            messageHandler.processMessage(null);
        });

        assertEquals("Message cannot be null", exception.getMessage());
    }
}