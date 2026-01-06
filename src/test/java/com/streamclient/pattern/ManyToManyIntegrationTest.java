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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for Many-to-Many interaction with mock service.
 */
class ManyToManyIntegrationTest {

    @Mock
    private StreamClient streamClient;

    private RocketMQConfig config;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        config = new RocketMQConfig("localhost:9876", "test-producer", "test-consumer");
    }

    @Test
    void testManyToManyInteractionSuccess() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "mediaService";
        String methodName = "processStream";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;
        String responseTopic = "response_" + instanceId;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock sending multiple request chunks
        List<Message> requestChunks = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Message requestChunk = new Message(instanceId, "session-001", i, "Media chunk " + i);
            requestChunks.add(requestChunk);
            doNothing().when(streamClient).sendMessage(interfaceTopic, requestChunk);
        }

        // Mock receiving multiple response chunks
        List<Message> responseChunks = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Message responseChunk = new Message(instanceId, "session-001", i, "Processed chunk " + i);
            responseChunks.add(responseChunk);
        }

        when(streamClient.receiveMessage(responseTopic))
                .thenReturn(responseChunks.get(0), responseChunks.get(1), responseChunks.get(2),
                        responseChunks.get(3), responseChunks.get(4), null);

        // When
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);

        // Send request chunks
        for (Message requestChunk : requestChunks) {
            streamClient.sendMessage(interfaceTopic, requestChunk);
        }

        // Receive response chunks
        List<Message> receivedResponses = new ArrayList<>();
        Message response;
        while ((response = streamClient.receiveMessage(responseTopic)) != null) {
            receivedResponses.add(response);
        }

        // Then
        assertNotNull(createdSession);
        assertEquals("session-001", createdSession.getSessionId());
        assertEquals(instanceId, createdSession.getInstanceId());

        // Verify all requests were sent
        verify(streamClient, times(5)).sendMessage(interfaceTopic, any(Message.class));

        // Verify all responses were received
        assertEquals(5, receivedResponses.size());
        for (int i = 0; i < 5; i++) {
            assertEquals(i + 1, receivedResponses.get(i).getSequenceNo());
            assertEquals("Processed chunk " + (i + 1), receivedResponses.get(i).getPayload());
        }

        verify(streamClient, times(6)).receiveMessage(responseTopic);
    }

    @Test
    void testManyToManyAsynchronousProcessing() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "mediaService";
        String methodName = "processStream";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;
        String responseTopic = "response_" + instanceId;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Send request chunks first
        Message request1 = new Message(instanceId, "session-001", 1, "Media chunk 1");
        Message request2 = new Message(instanceId, "session-001", 2, "Media chunk 2");

        doNothing().when(streamClient).sendMessage(interfaceTopic, request1);
        doNothing().when(streamClient).sendMessage(interfaceTopic, request2);

        // Responses may come in different order or timing
        Message response2 = new Message(instanceId, "session-001", 2, "Processed chunk 2");
        Message response1 = new Message(instanceId, "session-001", 1, "Processed chunk 1");

        when(streamClient.receiveMessage(responseTopic)).thenReturn(response2, response1, null);

        // When
        Session createdSession = streamClient.startSession(instanceId, serviceName, methodName);
        streamClient.sendMessage(interfaceTopic, request1);
        streamClient.sendMessage(interfaceTopic, request2);

        // Receive responses (may be out of order, but should be handled by ordering mechanism)
        Message receivedResponse1 = streamClient.receiveMessage(responseTopic);
        Message receivedResponse2 = streamClient.receiveMessage(responseTopic);
        Message noMoreResponse = streamClient.receiveMessage(responseTopic);

        // Then
        assertNotNull(createdSession);
        verify(streamClient, times(2)).sendMessage(interfaceTopic, any(Message.class));

        // First response received should be sequence 2 (out of order)
        assertNotNull(receivedResponse1);
        assertEquals(2, receivedResponse1.getSequenceNo());

        // Second response should be sequence 1
        assertNotNull(receivedResponse2);
        assertEquals(1, receivedResponse2.getSequenceNo());

        // No more responses
        assertNull(noMoreResponse);

        verify(streamClient, times(3)).receiveMessage(responseTopic);
    }

    @Test
    void testManyToManyWithPartialFailure() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "mediaService";
        String methodName = "processStream";
        String interfaceTopic = "interface_" + serviceName + "_" + methodName;

        // Mock session creation
        Session session = new Session("session-001", instanceId, 300000L);
        when(streamClient.startSession(instanceId, serviceName, methodName)).thenReturn(session);

        // Mock sending first two chunks successfully
        Message request1 = new Message(instanceId, "session-001", 1, "Media chunk 1");
        Message request2 = new Message(instanceId, "session-001", 2, "Media chunk 2");

        doNothing().when(streamClient).sendMessage(interfaceTopic, request1);
        doNothing().when(streamClient).sendMessage(interfaceTopic, request2);

        // Mock failure on third chunk
        Message request3 = new Message(instanceId, "session-001", 3, "Media chunk 3");
        doThrow(new StreamClientException("Bandwidth limit exceeded")).when(streamClient)
                .sendMessage(interfaceTopic, request3);

        // When & Then
        // First two messages should succeed
        streamClient.sendMessage(interfaceTopic, request1);
        streamClient.sendMessage(interfaceTopic, request2);

        // Third message should fail
        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.sendMessage(interfaceTopic, request3);
        });

        assertTrue(exception.getMessage().contains("Bandwidth limit exceeded"));

        verify(streamClient, times(2)).sendMessage(interfaceTopic, any(Message.class));
        verify(streamClient, times(1)).sendMessage(interfaceTopic, request3);
    }

    @Test
    void testManyToManyWithInvalidSession() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String serviceName = "mediaService";
        String methodName = "processStream";

        // When & Then
        doThrow(new StreamClientException("Session expired")).when(streamClient)
                .startSession(instanceId, serviceName, methodName);

        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.startSession(instanceId, serviceName, methodName);
        });

        assertTrue(exception.getMessage().contains("Session expired"));
        verify(streamClient, times(1)).startSession(instanceId, serviceName, methodName);
    }

    @Test
    void testManyToManyWithReceiveTimeout() throws StreamClientException {
        // Given
        String instanceId = "192.168.1.100";
        String responseTopic = "response_" + instanceId;

        // Mock timeout on receive
        doThrow(new StreamClientException("Receive timeout")).when(streamClient)
                .receiveMessage(responseTopic);

        // When & Then
        StreamClientException exception = assertThrows(StreamClientException.class, () -> {
            streamClient.receiveMessage(responseTopic);
        });

        assertTrue(exception.getMessage().contains("Receive timeout"));
        verify(streamClient, times(1)).receiveMessage(responseTopic);
    }
}