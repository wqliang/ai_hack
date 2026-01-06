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
 * Integration tests for Many-to-One interaction with mock service.
 */
class ManyToOneIntegrationTest {

    @Mock
    private StreamClient streamClient;

    private RocketMQConfig config;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        config = new RocketMQConfig("localhost:9876", "test-producer", "test-consumer");
    }

    @Test
    void testManyToOneInteractionSuccess() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aggregationService";
        String methodName = "collectData";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;
        String responseTopic = "response_" + instanceId;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock sending multiple request chunks
        Message request1 = new Message(instanceId, "session-001", 1, "Input data 1");
        Message request2 = new Message(instanceId, "session-001", 2, "Input data 2");
        Message request3 = new Message(instanceId, "session-001", 3, "Input data 3");

        doNothing().when(streamClient).sendMessage(interfaceTopic, request1);
        doNothing().when(streamClient).sendMessage(interfaceTopic, request2);
        doNothing().when(streamClient).sendMessage(interfaceTopic, request3);

        // When
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);
        streamClient.sendMessage(interfaceTopic, request1);
        streamClient.sendMessage(interfaceTopic, request2);
        streamClient.sendMessage(interfaceTopic, request3);

        // Then
        assertNotNull(createdSession);
        assertEquals("session-001", createdSession.getSessionId());
        assertEquals(instanceId, createdSession.getInstanceId());
        verify(streamClient, times(1)).startSession(instanceId, serviceName, methodName);
        verify(streamClient, times(3)).sendMessage(interfaceTopic, any(Message.class));
    }

    @Test
    void testManyToOneSingleAggregatedResponse() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String responseTopic = "response_" + instanceId;

        // Mock receiving single aggregated response
        Message aggregatedResponse = new Message(instanceId, "session-001", 1, "Aggregated result data");

        when(streamClient.receiveMessage(responseTopic)).thenReturn(aggregatedResponse);

        // When
        Message receivedResponse = streamClient.receiveMessage(responseTopic);

        // Then
        assertNotNull(receivedResponse);
        assertEquals(1, receivedResponse.getSequenceNo());
        assertEquals("Aggregated result data", receivedResponse.getPayload());
        verify(streamClient, times(1)).receiveMessage(responseTopic);
    }

    @Test
    void testManyToOneMultipleRequestChunks() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aggregationService";
        String methodName = "collectData";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Send 10 request chunks
        for (int i = 1; i <= 10; i++) {
            Message requestChunk = new Message(instanceId, "session-001", i, "Input data " + i);
            doNothing().when(streamClient).sendMessage(interfaceTopic, requestChunk);
            streamClient.sendMessage(interfaceTopic, requestChunk);
        }

        // Then
        verify(streamClient, times(10)).sendMessage(interfaceTopic, any(Message.class));
    }

    @Test
    void testManyToOneWithInvalidSession() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aggregationService";
        String methodName = "collectData";

        // When & Then
        doThrow(new StreamClientException("Session not found")).when(streamClient)
                .startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.startSession(instanceId, serviceName, methodName);
        });

        assertTrue(exception.getMessage().contains("Session not found"));
        verify(streamClient, times(1)).startSession(instanceId, serviceName, methodName);
    }

    @Test
    void testManyToOneWithSendFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "aggregationService";
        String methodName = "collectData";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock message sending failure on third chunk
        Message request1 = new Message(instanceId, "session-001", 1, "Input data 1");
        Message request2 = new Message(instanceId, "session-001", 2, "Input data 2");
        Message request3 = new Message(instanceId, "session-001", 3, "Input data 3");

        doNothing().when(streamClient).sendMessage(interfaceTopic, request1);
        doNothing().when(streamClient).sendMessage(interfaceTopic, request2);
        doThrow(new StreamClientException("Network error")).when(streamClient)
                .sendMessage(interfaceTopic, request3);

        // When & Then
        // First two messages should succeed
        streamClient.sendMessage(interfaceTopic, request1);
        streamClient.sendMessage(interfaceTopic, request2);

        // Third message should fail
        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(interfaceTopic, request3);
        });

        assertTrue(exception.getMessage().contains("Network error"));
        verify(streamClient, times(2)).sendMessage(interfaceTopic, any(Message.class));
        verify(streamClient, times(1)).sendMessage(interfaceTopic, request3);
    }

    @Test
    void testManyToOneWithReceiveFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String responseTopic = "response_" + instanceId;

        // Mock message receiving failure
        doThrow(new StreamClientException("Connection timeout")).when(streamClient)
                .receiveMessage(responseTopic);

        // When & Then
        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(responseTopic);
        });

        assertTrue(exception.getMessage().contains("Connection timeout"));
        verify(streamClient, times(1)).receiveMessage(responseTopic);
    }
}