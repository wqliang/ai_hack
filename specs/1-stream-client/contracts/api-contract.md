# Stream Client API Contract

## Overview

The Stream Client provides a bidirectional streaming communication interface using Apache RocketMQ as the messaging backbone. It supports three interaction patterns: One-to-Many, Many-to-Many, and Many-to-One.

## Core Interfaces

### StreamClient Interface

#### Methods

##### sendMessage
Sends a message through the stream client.

**Signature**: `void sendMessage(String topic, Message message)`

**Parameters**:
- topic (String): The destination topic following naming convention
- message (Message): The message to send

**Returns**: void

**Exceptions**:
- StreamClientException: If sending fails

##### receiveMessage
Receives a message from the stream.

**Signature**: `Message receiveMessage(String topic)`

**Parameters**:
- topic (String): The source topic to receive from

**Returns**: Message - The received message

**Exceptions**:
- StreamClientException: If receiving fails

##### startSession
Starts a new streaming session.

**Signature**: `Session startSession(String instanceId, String serviceName, String methodName)`

**Parameters**:
- instanceId (String): The client instance identifier
- serviceName (String): The service name for topic naming
- methodName (String): The method name for topic naming

**Returns**: Session - The created session

**Exceptions**:
- StreamClientException: If session creation fails

##### closeSession
Closes an existing streaming session.

**Signature**: `void closeSession(String sessionId)`

**Parameters**:
- sessionId (String): The session identifier to close

**Returns**: void

**Exceptions**:
- StreamClientException: If session closing fails

## Topic Naming Convention

### Interface Topics
Format: `interface_{service_name}_{method_name}`

Used for sending requests from client to service.

### Response Topics
Format: `response_{instanceId}`

Used for receiving responses from service to client.

## Message Format

### JSON Structure
```json
{
  "instanceId": "string",
  "sessionId": "string",
  "sequenceNo": "integer",
  "payload": "object",
  "timestamp": "long"
}
```

### Field Descriptions
- instanceId: Unique identifier for the client instance
- sessionId: Identifier for maintaining session continuity
- sequenceNo: Incrementing number for message ordering
- payload: Business data payload
- timestamp: Message creation timestamp