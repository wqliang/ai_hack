# Quick Start Guide: Stream Client

## Overview

This guide provides step-by-step instructions for using the Stream Client to implement bidirectional streaming communication with Apache RocketMQ.

## Prerequisites

1. JDK 21 (compatible with JDK 8+)
2. Gradle build tool (use gradlew with no-daemon mode)
3. Access to RocketMQ cluster
4. Apache RocketMQ client library (configured in private repository)
5. Jackson JSON library for serialization

## Installation

### Gradle Dependency

Add the following dependency to your `build.gradle` file:

```gradle
dependencies {
    implementation 'com.streamclient:stream-client:1.0.0'
    // RocketMQ dependency is already declared in the project
    // Jackson dependency is already declared in the project
}
```

## Basic Usage

### 1. Initialize Stream Client

```java
import com.streamclient.core.StreamClient;
import com.streamclient.rocketmq.RocketMQConfig;

// Configure RocketMQ connection
RocketMQConfig config = new RocketMQConfig();
config.setNamesrvAddr("localhost:9876");
config.setProducerGroup("stream-client-producer");
config.setConsumerGroup("stream-client-consumer");

// Create stream client
StreamClient client = new StreamClient(config);
```

### 2. Send a Message

```java
import com.streamclient.model.Message;

// Create a message
Message message = new Message();
message.setInstanceId("192.168.1.100");
message.setSessionId("session-001");
message.setSequenceNo(1);
message.setPayload("Hello, Stream Client!");

// Send message to interface topic
client.sendMessage("interface_service_method", message);
```

### 3. Receive a Message

```java
// Receive message from response topic
Message receivedMessage = client.receiveMessage("response_192.168.1.100");
System.out.println("Received payload: " + receivedMessage.getPayload());
```

### 4. Session Management

```java
import com.streamclient.model.Session;

// Start a new session
Session session = client.startSession("192.168.1.100", "userService", "getUserData");

// Use session for communication
Message msg = new Message();
msg.setInstanceId("192.168.1.100");
msg.setSessionId(session.getSessionId());
msg.setSequenceNo(1);
msg.setPayload(userDataRequest);

client.sendMessage("interface_userService_getUserData", msg);

// Close session when done
client.closeSession(session.getSessionId());
```

## One-to-Many Pattern Example

```java
// Send single request
Message request = new Message();
request.setInstanceId("192.168.1.100");
request.setSessionId("session-001");
request.setSequenceNo(1);
request.setPayload("Process this data");

client.sendMessage("interface_aiService_processData", request);

// Receive multiple response chunks
List<Message> responses = new ArrayList<>();
Message response;
do {
    response = client.receiveMessage("response_192.168.1.100");
    if (response != null) {
        responses.add(response);
    }
} while (response != null && !isCompleteResponse(response));

// Process all response chunks
for (Message resp : responses) {
    processChunk(resp.getPayload());
}
```

## Many-to-Many Pattern Example

```java
// Send multiple request chunks
String sessionId = "session-002";
for (int i = 0; i < 5; i++) {
    Message chunk = new Message();
    chunk.setInstanceId("192.168.1.100");
    chunk.setSessionId(sessionId);
    chunk.setSequenceNo(i + 1);
    chunk.setPayload("Data chunk " + (i + 1));

    client.sendMessage("interface_mediaService_processStream", chunk);
}

// Receive multiple response chunks
List<Message> responses = new ArrayList<>();
Message response;
do {
    response = client.receiveMessage("response_192.168.1.100");
    if (response != null) {
        responses.add(response);
    }
} while (response != null && !isStreamComplete(response));
```

## Many-to-One Pattern Example

```java
// Send multiple request chunks
String sessionId = "session-003";
for (int i = 0; i < 10; i++) {
    Message chunk = new Message();
    chunk.setInstanceId("192.168.1.100");
    chunk.setSessionId(sessionId);
    chunk.setSequenceNo(i + 1);
    chunk.setPayload("Input data " + (i + 1));

    client.sendMessage("interface_aggregationService_collectData", chunk);
}

// Receive single aggregated response
Message aggregatedResponse = client.receiveMessage("response_192.168.1.100");
processAggregatedResult(aggregatedResponse.getPayload());
```

## Error Handling

```java
import com.streamclient.exception.StreamClientException;

try {
    client.sendMessage("interface_service_method", message);
} catch (StreamClientException e) {
    // Handle error immediately as specified
    System.err.println("Message sending failed: " + e.getMessage());
    // Implement your error handling logic here
}
```

## Configuration

### RocketMQ Configuration

```java
RocketMQConfig config = new RocketMQConfig();
config.setNamesrvAddr("localhost:9876");           // Nameserver address
config.setProducerGroup("stream-client-producer"); // Producer group
config.setConsumerGroup("stream-client-consumer"); // Consumer group
config.setSendMsgTimeout(3000);                    // Send timeout in ms
config.setConsumeTimeout(15);                      // Consume timeout in minutes
```

### Session Configuration

```java
// Configure session TTL (in milliseconds)
config.setSessionTtl(300000); // 5 minutes
```

## Build and Run

### Using Gradle Wrapper

```bash
# Build the project
./gradlew build --no-daemon

# Run tests
./gradlew test --no-daemon

# Run application
./gradlew run --no-daemon
```

## Testing

### Unit Testing Example

```java
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class StreamClientTest {

    @Test
    void testSendMessage() {
        // Arrange
        RocketMQConfig config = new RocketMQConfig();
        StreamClient client = new StreamClient(config);
        Message message = new Message();
        message.setInstanceId("192.168.1.100");
        message.setSessionId("test-session");
        message.setSequenceNo(1);
        message.setPayload("test data");

        // Act & Assert
        assertDoesNotThrow(() -> client.sendMessage("test-topic", message));
    }
}
```

## Best Practices

1. **Always close sessions** when communication is complete to free resources
2. **Handle errors immediately** as automatic retry is not implemented
3. **Use appropriate sequence numbers** to ensure message ordering
4. **Configure session TTL** based on your application's needs
5. **Follow topic naming conventions** for proper routing
6. **Validate message payloads** before sending

## Troubleshooting

### Common Issues

1. **Connection failures**: Verify RocketMQ nameserver is accessible
2. **Message ordering issues**: Ensure sequence numbers are correctly assigned
3. **Session expiration**: Increase TTL or refresh session activity
4. **Memory issues**: Monitor session count and close unused sessions

### Logging

Enable debug logging for detailed information:

```java
// Enable debug logging (implementation dependent on logging framework)
System.setProperty("logging.level.com.streamclient", "DEBUG");
```

## Next Steps

1. Review the full API documentation in `contracts/api-contract.md`
2. Examine the data model in `data-model.md`
3. Check the implementation plan in `plan.md`
4. Run the sample applications in the examples directory