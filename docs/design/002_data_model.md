# 数据模型设计

## 1. 核心消息模型

### 1.1 StreamMessage (消息基类)
```java
public class StreamMessage {
    private String instanceId;    // 实例标识符
    private String sessionId;     // 会话标识符
    private Long sequenceNo;      // 序列号
    private Object payload;       // 业务数据
    private MessageType type;     // 消息类型
    private Long timestamp;       // 时间戳
    
    // 构造函数、getter/setter省略
}
```

### 1.2 StreamRequest (请求消息)
```java
public class StreamRequest extends StreamMessage {
    private String interfaceName; // 接口名称
    private String methodName;    // 方法名称
    private RequestType requestType; // 请求类型
    
    // 构造函数、getter/setter省略
}
```

### 1.3 StreamResponse (响应消息)
```java
public class StreamResponse extends StreamMessage {
    private ResponseStatus status; // 响应状态
    private String errorMessage;  // 错误信息
    private boolean isLast;       // 是否为最后一条
    
    // 构造函数、getter/setter省略
}
```

## 2. 枚举类型定义

### 2.1 MessageType (消息类型)
```java
public enum MessageType {
    REQUEST,    // 请求消息
    RESPONSE,   // 响应消息
    HEARTBEAT,  // 心跳消息
    ERROR       // 错误消息
}
```

### 2.2 RequestType (请求类型)
```java
public enum RequestType {
    ONE_TO_MANY,  // 一对多
    MANY_TO_MANY, // 多对多
    MANY_TO_ONE   // 多对一
}
```

### 2.3 ResponseStatus (响应状态)
```java
public enum ResponseStatus {
    SUCCESS,      // 成功
    ERROR,        // 错误
    IN_PROGRESS,  // 处理中
    COMPLETED     // 完成
}
```

## 3. 配置模型

### 3.1 ClientConfig (客户端配置)
```java
public class ClientConfig {
    private String nameServer;    // NameServer地址
    private String instanceId;    // 实例ID
    private String groupName;     // 消费者组名
    private int timeout;          // 超时时间(ms)
    private int retryTimes;       // 重试次数
    
    // 构造函数、getter/setter省略
}
```

### 3.2 HandlerConfig (处理器配置)
```java
public class HandlerConfig {
    private String interfaceTopic; // 接口Topic
    private String groupName;      // 消费者组名
    private int threadCount;       // 线程数
    
    // 构造函数、getter/setter省略
}
```

## 4. 回调接口

### 4.1 ResponseHandler (响应处理器)
```java
public interface ResponseHandler {
    void onMessage(StreamResponse response);
    void onError(String sessionId, String errorMessage);
    void onComplete(String sessionId);
}
```

### 4.2 ResponseSender (响应发送器)
```java
public interface ResponseSender {
    void send(StreamResponse response);
    void sendError(String sessionId, String errorMessage);
    void complete(String sessionId);
}
```

## 5. 会话管理模型

### 5.1 SessionInfo (会话信息)
```java
public class SessionInfo {
    private String sessionId;     // 会话ID
    private String instanceId;    // 实例ID
    private Long createTime;      // 创建时间
    private SessionStatus status; // 会话状态
    private Long lastSequenceNo;  // 最后序列号
    
    // 构造函数、getter/setter省略
}
```

### 5.2 SessionStatus (会话状态)
```java
public enum SessionStatus {
    ACTIVE,      // 活跃
    CLOSED,      // 已关闭
    TIMEOUT      // 超时
}
```

## 6. 异常模型

### 6.1 StreamException (流式异常)
```java
public class StreamException extends RuntimeException {
    private String sessionId;     // 会话ID
    private ErrorCode errorCode;  // 错误码
    
    // 构造函数、getter/setter省略
}
```

### 6.2 ErrorCode (错误码)
```java
public enum ErrorCode {
    TIMEOUT,           // 超时
    NETWORK_ERROR,     // 网络错误
    MESSAGE_LOST,      // 消息丢失
    SESSION_EXPIRED,   // 会话过期
    INVALID_MESSAGE    // 无效消息
}
```