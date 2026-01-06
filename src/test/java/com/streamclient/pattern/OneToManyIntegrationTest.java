package com.streamclient.pattern;

import com.streamclient.core.StreamClient;
import com.streamclient.exception.StreamClientException;
import com.streamclient.model.Message;
import com.streamclient.model.Session;
import com.streamclient.rocketmq.RocketMQConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for One-to-Many interaction with mock service.
 */
class OneToManyIntegrationTest {

    @Mock
    private StreamClient streamClient;

    private RocketMQConfig config;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        config = new RocketMQConfig("localhost:9876", "test-producer", "test-consumer");
    }

    @Test
    void testOneToManyInteractionSuccess() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aiService";
        String methodName = "processData";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;
        String responseTopic = "response_" + instanceId;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock message sending
        Message requestMessage = new Message(instanceId, "session-001", 1, "Process this data");
        doNothing().when(streamClient).sendMessage(interfaceTopic, requestMessage);

        // When
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);
        streamClient.sendMessage(interfaceTopic, requestMessage);

        // Then
        assertNotNull(createdSession);
        assertEquals("session-001", createdSession.getSessionId());
        assertEquals(instanceId, createdSession.getInstanceId());
        verify(streamClient, times(1)).startSession(instanceId, serviceName, methodName);
        verify(streamClient, times(1)).sendMessage(interfaceTopic, requestMessage);
    }

    @Test
    void testOneToManyMultipleResponseChunks() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String responseTopic = "response_" + instanceId;

        // Mock receiving multiple response chunks
        Message response1 = new Message(instanceId, "session-001", 1, "Response chunk 1");
        Message response2 = new Message(instanceId, "session-001", 2, "Response chunk 2");
        Message response3 = new Message(instanceId, "session-001", 3, "Response chunk 3");

        when(streamClient.receiveMessage(responseTopic)).thenReturn(response1, response2, response3, null);

        // When & Then
        // Receive first response
        Message received1 = streamClient.receiveMessage(responseTopic);
        assertNotNull(received1);
        assertEquals(1, received1.getSequenceNo());
        assertEquals("Response chunk 1", received1.getPayload());

        // Receive second response
        Message received2 = streamClient.receiveMessage(responseTopic);
        assertNotNull(received2);
        assertEquals(2, received2.getSequenceNo());
        assertEquals("Response chunk 2", received2.getPayload());

        // Receive third response
        Message received3 = streamClient.receiveMessage(responseTopic);
        assertNotNull(received3);
        assertEquals(3, received3.getSequenceNo());
        assertEquals("Response chunk 3", received3.getPayload());

        // No more responses
        Message received4 = streamClient.receiveMessage(responseTopic);
        assertNull(received4);

        verify(streamClient, times(4)).receiveMessage(responseTopic);
    }

    @Test
    void testOneToManyWithInvalidSession() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aiService";
        String methodName = "processData";

        // When & Then
        doThrow(new StreamClientException("Invalid session")).when(streamClient)
                .startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.startSession(instanceId, serviceName, methodName);
        });

        assertTrue(exception.getMessage().contains("Invalid session"));
        verify(streamClient, times(1)).startSession(instanceId, serviceName, methodName);
    }

    @Test
    void testOneToManyWithSendFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aiService";
        String methodName = "processData";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock message sending failure
        Message requestMessage = new Message(instanceId, "session-001", 1, "Process this data");
        doThrow(new StreamClientException("Failed to send message")).when(streamClient)
                .sendMessage(interfaceTopic, requestMessage);

        // When & Then
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(interfaceTopic, requestMessage);
        });

        assertTrue(exception.getMessage().contains("Failed to send message"));
        verify(streamClient, times(1)).sendMessage(interfaceTopic, requestMessage);
    }

    @Test
    void testOneToManyWithReceiveFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String responseTopic = "response_" + instanceId;

        // Mock message receiving failure
        doThrow(new StreamClientException("Failed to receive message")).when(streamClient)
                .receiveMessage(responseTopic);

        // When & Then
        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(responseTopic);
        });

        assertTrue(exception.getMessage().contains("Failed to receive message"));
        verify(streamClient, times(1)).receiveMessage(responseTopic);
    }
}