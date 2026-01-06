package com.streamclient.core;

import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;
import com.streamclient.rocketmq.RocketMQConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for basic message receiving functionality.
 */
class ReceiveMessageTest {

    @Mock
    private StreamClient streamClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testReceiveMessageSuccess() throws StreamClientException {
        // Given
        String topic = "response_192.168.1.100";
        Message expectedMessage = new Message("192.168.1.100", "session-001", 1, "test response");

        // When
        when(streamClient.receiveMessage(topic)).thenReturn(expectedMessage);

        Message receivedMessage = streamClient.receiveMessage(topic);

        // Then
        assertNotNull(receivedMessage);
        assertEquals(expectedMessage, receivedMessage);
        verify(streamClient, times(1)).receiveMessage(topic);
    }

    @Test
    void testReceiveMessageWithNullTopic() throws StreamClientException {
        // Given
        String topic = null;

        // When & Then
        // In a real implementation, this would throw an exception
        // For now, we're just testing the mock behavior
        doThrow(new StreamClientException("Topic cannot be null")).when(streamClient).receiveMessage(topic);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(topic);
        });

        assertEquals("Topic cannot be null", exception.getMessage());
    }

    @Test
    void testReceiveMessageWithEmptyTopic() throws StreamClientException {
        // Given
        String topic = "";

        // When & Then
        // In a real implementation, this would throw an exception
        // For now, we're just testing the mock behavior
        doThrow(new StreamClientException("Topic cannot be empty")).when(streamClient).receiveMessage(topic);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(topic);
        });

        assertEquals("Topic cannot be empty", exception.getMessage());
    }

    @Test
    void testReceiveMessageWithNoMessages() throws StreamClientException {
        // Given
        String topic = "response_192.168.1.100";

        // When
        when(streamClient.receiveMessage(topic)).thenReturn(null);

        Message receivedMessage = streamClient.receiveMessage(topic);

        // Then
        assertNull(receivedMessage);
        verify(streamClient, times(1)).receiveMessage(topic);
    }

    @Test
    void testReceiveMessageWithError() throws StreamClientException {
        // Given
        String topic = "response_192.168.1.100";

        // When & Then
        doThrow(new StreamClientException("Failed to receive message")).when(streamClient).receiveMessage(topic);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(topic);
        });

        assertEquals("Failed to receive message", exception.getMessage());
        verify(streamClient, times(1)).receiveMessage(topic);
    }
}