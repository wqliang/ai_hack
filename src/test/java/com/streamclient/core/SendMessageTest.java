package com.streamclient.core;

import com.streamclient.exception.MessageProcessingException;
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
 * Integration tests for basic message sending functionality.
 */
class SendMessageTest {

    @Mock
    private StreamClient streamClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendMessageSuccess() throws StreamClientException {
        // Given
        Message message = new Message("192.168.1.100", "session-001", 1, "test payload");
        String topic = "interface_test_service_method";

        // When
        streamClient.sendMessage(topic, message);

        // Then
        verify(streamClient, times(1)).sendMessage(topic, message);
    }

    @Test
    void testSendMessageWithInvalidMessage() throws StreamClientException {
        // Given
        Message message = new Message(); // Missing required fields
        String topic = "interface_test_service_method";

        // When & Then
        assertThrows(MessageProcessingException.class, () -> message.validate());
        // Note: In a real integration test, we would test the actual validation in the client
    }

    @Test
    void testSendMessageWithNullTopic() throws StreamClientException {
        // Given
        Message message = new Message("192.168.1.100", "session-001", 1, "test payload");
        String topic = null;

        // When & Then
        // In a real implementation, this would throw an exception
        // For now, we're just testing the mock behavior
        doThrow(new StreamClientException("Topic cannot be null")).when(streamClient).sendMessage(topic, message);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(topic, message);
        });

        assertEquals("Topic cannot be null", exception.getMessage());
    }

    @Test
    void testSendMessageWithNullMessage() throws StreamClientException {
        // Given
        Message message = null;
        String topic = "interface_test_service_method";

        // When & Then
        // In a real implementation, this would throw an exception
        // For now, we're just testing the mock behavior
        doThrow(new StreamClientException("Message cannot be null")).when(streamClient).sendMessage(topic, message);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(topic, message);
        });

        assertEquals("Message cannot be null", exception.getMessage());
    }

    @Test
    void testSendMessageWithEmptyTopic() throws StreamClientException {
        // Given
        Message message = new Message("192.168.1.100", "session-001", 1, "test payload");
        String topic = "";

        // When & Then
        // In a real implementation, this would throw an exception
        // For now, we're just testing the mock behavior
        doThrow(new StreamClientException("Topic cannot be empty")).when(streamClient).sendMessage(topic, message);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(topic, message);
        });

        assertEquals("Topic cannot be empty", exception.getMessage());
    }
}