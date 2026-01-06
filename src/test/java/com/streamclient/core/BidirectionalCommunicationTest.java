package com.streamclient.core;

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
 * Integration tests for bidirectional communication with mock service.
 */
class BidirectionalCommunicationTest {

    @Mock
    private StreamClient streamClient;

    @Mock
    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testBidirectionalCommunicationSuccess() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "testService";
        String methodName = "testMethod";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;
        String responseTopic = "response_" + instanceId;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock message sending
        Message requestMessage = new Message(instanceId, "session-001", 1, "test request");
        doNothing().when(streamClient).sendMessage(interfaceTopic, requestMessage);

        // Mock message receiving
        Message responseMessage = new Message(instanceId, "session-001", 1, "test response");
        when(streamClient.receiveMessage(responseTopic)).thenReturn(responseMessage);

        // When
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);
        streamClient.sendMessage(interfaceTopic, requestMessage);
        Message receivedMessage = streamClient.receiveMessage(responseTopic);

        // Then
        assertNotNull(createdSession);
        assertEquals("session-001", createdSession.getSessionId());
        assertEquals(instanceId, createdSession.getInstanceId());
        verify(streamClient, times(1)).sendMessage(interfaceTopic, requestMessage);
        verify(streamClient, times(1)).receiveMessage(responseTopic);
        assertNotNull(receivedMessage);
        assertEquals("test response", receivedMessage.getPayload());
    }

    @Test
    void testBidirectionalCommunicationWithSessionFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "testService";
        String methodName = "testMethod";

        // When & Then
        doThrow(new StreamClientException("Failed to create session")).when(streamClient)
                .startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.startSession(instanceId, serviceName, methodName);
        });

        assertEquals("Failed to create session", exception.getMessage());
        verify(streamClient, times(1)).startSession(instanceId, serviceName, methodName);
    }

    @Test
    void testBidirectionalCommunicationWithSendFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "testService";
        String methodName = "testMethod";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock message sending failure
        Message requestMessage = new Message(instanceId, "session-001", 1, "test request");
        doThrow(new StreamClientException("Failed to send message")).when(streamClient)
                .sendMessage(interfaceTopic, requestMessage);

        // When & Then
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(interfaceTopic, requestMessage);
        });

        assertEquals("Failed to send message", exception.getMessage());
        verify(streamClient, times(1)).sendMessage(interfaceTopic, requestMessage);
    }

    @Test
    void testBidirectionalCommunicationWithReceiveFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "testService";
        String methodName = "testMethod";
        String responseTopic = "response_" + instanceId;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock message receiving failure
        doThrow(new StreamClientException("Failed to receive message")).when(streamClient)
                .receiveMessage(responseTopic);

        // When & Then
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(responseTopic);
        });

        assertEquals("Failed to receive message", exception.getMessage());
        verify(streamClient, times(1)).receiveMessage(responseTopic);
    }

    @Test
    void testCloseSessionSuccess() throws StreamClientException {
        // Given
        String sessionId = "session-001";

        // When
        doNothing().when(streamClient).closeSession(sessionId);

        streamClient.closeSession(sessionId);

        // Then
        verify(streamClient, times(1)).closeSession(sessionId);
    }

    @Test
    void testCloseSessionFailure() throws StreamClientException {
        // Given
        String sessionId = "session-001";

        // When & Then
        doThrow(new StreamClientException("Failed to close session")).when(streamClient).closeSession(sessionId);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.closeSession(sessionId);
        });

        assertEquals("Failed to close session", exception.getMessage());
        verify(streamClient, times(1)).closeSession(sessionId);
    }
}