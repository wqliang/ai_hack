package com.webank.streaming.example;

import com.webank.streaming.callback.ResponseHandler;
import com.webank.streaming.client.DefaultStreamClient;
import com.webank.streaming.client.StreamClient;
import com.webank.streaming.handler.DefaultStreamHandler;
import com.webank.streaming.handler.StreamHandler;
import com.webank.streaming.model.*;
import com.webank.streaming.util.TopicUtils;

import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Chat Service Example
 * Demonstrates One-to-Many interaction pattern: client sends single message, server returns chunked responses
 */
public class ChatServiceExample {
    
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java ChatServiceExample [server|client]");
            return;
        }
        
        if ("server".equalsIgnoreCase(args[0])) {
            startChatServer();
        } else if ("client".equalsIgnoreCase(args[0])) {
            startChatClient();
        } else {
            System.out.println("Invalid parameter, please use 'server' or 'client'");
        }
    }
    
    /**
     * Start chat server
     */
    private static void startChatServer() throws Exception {
        System.out.println("Starting chat server...");
        
        // Configure handler
        HandlerConfig handlerConfig = new HandlerConfig();
        handlerConfig.setGroupName("chat_service_group");
        handlerConfig.setThreadCount(2);
        
        StreamHandler handler = new DefaultStreamHandler(handlerConfig);
        
        // Subscribe to chat interface topic
        String chatTopic = TopicUtils.generateInterfaceTopic("chat", "sendMessage");
        handler.subscribe(chatTopic);
        
        // Register message handler
        ((DefaultStreamHandler) handler).registerHandler(chatTopic, (message, sender) -> {
            String sessionId = message.getSessionId();
            String instanceId = message.getInstanceId();
            Object payload = message.getPayload();
            
            System.out.println("Received message from " + instanceId + ": " + payload);
            
            // Simulate AI chat response with chunked returns
            String responseText = "Hello! I'm an AI assistant. Your question '";
            if (payload != null) {
                responseText += payload.toString() + "' is very interesting. Let me explain in detail...";
            }
            
            // Send responses in chunks
            String[] responseChunks = splitIntoChunks(responseText, 20);
            
            for (int i = 0; i < responseChunks.length; i++) {
                StreamResponse response = new StreamResponse();
                response.setInstanceId(instanceId);
                response.setSessionId(sessionId);
                response.setPayload(responseChunks[i]);
                response.setStatus(ResponseStatus.IN_PROGRESS);
                response.setLast(i == responseChunks.length - 1);
                
                sender.send(response);
                
                // Simulate processing delay
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            System.out.println("Completed response processing for session " + sessionId);
        });
        
        System.out.println("Chat server started, listening on topic: " + chatTopic);
        System.out.println("Press Enter to exit...");
        
        new Scanner(System.in).nextLine();
        handler.close();
    }
    
    /**
     * Start chat client
     */
    private static void startChatClient() throws Exception {
        System.out.println("Starting chat client...");
        
        // Configure client
        ClientConfig clientConfig = new ClientConfig();
        clientConfig.setNameServer("localhost:9876");
        clientConfig.setInstanceId("chat_client_001");
        clientConfig.setGroupName("chat_client_group");
        clientConfig.setTimeout(30000);
        
        StreamClient client = new DefaultStreamClient(clientConfig);
        
        Scanner scanner = new Scanner(System.in);
        AtomicInteger sessionCounter = new AtomicInteger(1);
        
        while (true) {
            System.out.print("Enter message (type 'quit' to exit): ");
            String input = scanner.nextLine();
            
            if ("quit".equalsIgnoreCase(input)) {
                break;
            }
            
            if (input.trim().isEmpty()) {
                continue;
            }
            
            // Create session ID
            String sessionId = "chat_session_" + sessionCounter.getAndIncrement();
            
            // Create request
            StreamRequest request = new StreamRequest();
            request.setSessionId(sessionId);
            request.setInterfaceName("chat");
            request.setMethodName("sendMessage");
            request.setRequestType(RequestType.ONE_TO_MANY);
            request.setPayload(input);
            
            // Register response handler
            client.registerHandler(sessionId, new ResponseHandler() {
                @Override
                public void onMessage(StreamResponse response) {
                    System.out.println("AI reply: " + response.getPayload());
                }
                
                @Override
                public void onError(String sessionId, String errorMessage) {
                    System.err.println("Processing error: " + errorMessage);
                }
                
                @Override
                public void onComplete(String sessionId) {
                    System.out.println("Session " + sessionId + " completed");
                }
            });
            
            System.out.println("Sending message: " + input);
            
            try {
                // Send request
                StreamResponse response = client.request(request);
                System.out.println("Received final response: " + response.getPayload());
            } catch (Exception e) {
                System.err.println("Request failed: " + e.getMessage());
            }
        }
        
        client.close();
        scanner.close();
    }
    
    /**
     * Split text into chunks
     */
    private static String[] splitIntoChunks(String text, int chunkSize) {
        if (text.length() <= chunkSize) {
            return new String[]{text};
        }
        
        int chunkCount = (text.length() + chunkSize - 1) / chunkSize;
        String[] chunks = new String[chunkCount];
        
        for (int i = 0; i < chunkCount; i++) {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, text.length());
            chunks[i] = text.substring(start, end);
            
            if (i < chunkCount - 1) {
                chunks[i] += "...";
            }
        }
        
        return chunks;
    }
}