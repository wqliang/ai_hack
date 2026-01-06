# Data Model: Stream Client Implementation

## Entities

### Message

Represents a single unit of data transfer containing instanceId, sessionId, sequenceNo, and payload.

**Fields**:
- instanceId (String): Unique identifier for the client instance, typically IP address format
- sessionId (String): Identifier for the session to maintain continuity
- sequenceNo (Integer): Incrementing number for ordering purposes
- payload (Object): Actual business data to be transferred
- timestamp (Long): Creation timestamp for the message

**Validation Rules**:
- instanceId must not be null or empty
- sessionId must not be null or empty
- sequenceNo must be non-negative
- payload must not be null

### Session

Represents a continuous interaction between client and service identified by sessionId.

**Fields**:
- sessionId (String): Unique identifier for the session
- instanceId (String): Associated client instance identifier
- state (SessionState): Current state of the session
- createdAt (Long): Timestamp when session was created
- lastActivityAt (Long): Timestamp of last activity
- ttl (Long): Time-to-live in milliseconds

**Validation Rules**:
- sessionId must not be null or empty
- instanceId must not be null or empty
- state must not be null
- createdAt must be positive
- ttl must be positive

**State Transitions**:
- CREATED → ACTIVE (when first message is sent/received)
- ACTIVE → INACTIVE (when session times out)
- INACTIVE → EXPIRED (when TTL is exceeded)

### SessionState

Enumeration representing the possible states of a session.

**Values**:
- CREATED: Session has been initialized but no activity yet
- ACTIVE: Session is actively processing messages
- INACTIVE: Session has no recent activity but not yet expired
- EXPIRED: Session has exceeded its TTL and is no longer valid

## Relationships

- One Session has many Messages (one-to-many)
- One Instance can have many Sessions (one-to-many)
- One Topic can have many Messages (one-to-many)

## JSON Serialization Schema

### Message JSON Format
```json
{
  "instanceId": "string",
  "sessionId": "string",
  "sequenceNo": "integer",
  "payload": "object",
  "timestamp": "long"
}
```

### Session JSON Format
```json
{
  "sessionId": "string",
  "instanceId": "string",
  "state": "string",
  "createdAt": "long",
  "lastActivityAt": "long",
  "ttl": "long"
}
```