# API参考文档

## 1. 核心接口

### 1.1 StreamClient (流式客户端接口)

流式客户端接口，用于发送请求和接收响应。

```java
public interface StreamClient {
    // 发送单向请求（不等待响应）
    void send(String sessionId, Object payload);
    
    // 发送流式请求并等待响应
    StreamResponse request(StreamRequest request);
    
    // 注册响应处理器
    void registerHandler(String sessionId, ResponseHandler handler);
    
    // 取消响应处理器
    void unregisterHandler(String sessionId);
    
    // 获取客户端配置
    ClientConfig getConfig();
    
    // 检查客户端是否连接
    boolean isConnected();
    
    // 关闭客户端
    void close();
}
```

### 1.2 StreamHandler (流式处理器接口)

流式处理器接口，用于处理请求并发送响应。

```java
public interface StreamHandler {
    // 订阅接口Topic
    void subscribe(String interfaceTopic);
    
    // 取消订阅接口Topic
    void unsubscribe(String interfaceTopic);
    
    // 获取处理器配置
    HandlerConfig getConfig();
    
    // 检查处理器是否运行
    boolean isRunning();
    
    // 关闭处理器
    void close();
}
```

## 2. 数据模型

### 2.1 StreamRequest (请求消息)

| 字段 | 类型 | 说明 |
|------|------|------|
| instanceId | String | 实例标识符 |
| sessionId | String | 会话标识符 |
| sequenceNo | Long | 序列号 |
| payload | Object | 业务数据 |
| type | MessageType | 消息类型 |
| timestamp | Long | 时间戳 |
| interfaceName | String | 接口名称 |
| methodName | String | 方法名称 |
| requestType | RequestType | 请求类型 |

### 2.2 StreamResponse (响应消息)

| 字段 | 类型 | 说明 |
|------|------|------|
| instanceId | String | 实例标识符 |
| sessionId | String | 会话标识符 |
| sequenceNo | Long | 序列号 |
| payload | Object | 业务数据 |
| type | MessageType | 消息类型 |
| timestamp | Long | 时间戳 |
| status | ResponseStatus | 响应状态 |
| errorMessage | String | 错误信息 |
| isLast | boolean | 是否为最后一条 |

## 3. 回调接口

### 3.1 ResponseHandler (响应处理器)

```java
public interface ResponseHandler {
    // 接收到消息时的回调
    void onMessage(StreamResponse response);
    
    // 发生错误时的回调
    void onError(String sessionId, String errorMessage);
    
    // 会话完成时的回调
    void onComplete(String sessionId);
}
```

### 3.2 ResponseSender (响应发送器)

```java
public interface ResponseSender {
    // 发送响应消息
    void send(StreamResponse response);
    
    // 发送错误消息
    void sendError(String sessionId, String errorMessage);
    
    // 完成会话
    void complete(String sessionId);
}
```

## 4. 配置类

### 4.1 ClientConfig (客户端配置)

| 字段 | 类型 | 说明 | 默认值 |
|------|------|------|--------|
| nameServer | String | NameServer地址 | 必填 |
| instanceId | String | 实例ID | 必填 |
| groupName | String | 消费者组名 | 必填 |
| timeout | int | 超时时间(ms) | 30000 |
| retryTimes | int | 重试次数 | 3 |

### 4.2 HandlerConfig (处理器配置)

| 字段 | 类型 | 说明 | 默认值 |
|------|------|------|--------|
| interfaceTopic | String | 接口Topic | 必填 |
| groupName | String | 消费者组名 | 必填 |
| threadCount | int | 线程数 | 4 |

## 5. 工具类

### 5.1 TopicUtils (Topic工具类)

```java
// 生成接口Topic名称
String interfaceTopic = TopicUtils.generateInterfaceTopic("chat", "sendMessage");
// 结果: "interface_chat_sendMessage"

// 生成响应Topic名称
String responseTopic = TopicUtils.generateResponseTopic("192.168.1.100");
// 结果: "response_192.168.1.100"

// 验证Topic名称是否合法
boolean isValid = TopicUtils.isValidTopic("interface_chat_sendMessage");
// 结果: true
```

### 5.2 JsonUtils (JSON工具类)

```java
// 对象转JSON字符串
String json = JsonUtils.toJson(request);

// JSON字符串转对象
StreamRequest request = JsonUtils.fromJson(json, StreamRequest.class);

// 检查是否为有效JSON
boolean valid = JsonUtils.isValidJson(json);
```

## 6. 枚举类型

### 6.1 MessageType (消息类型)

- `REQUEST` - 请求消息
- `RESPONSE` - 响应消息
- `HEARTBEAT` - 心跳消息
- `ERROR` - 错误消息

### 6.2 RequestType (请求类型)

- `ONE_TO_MANY` - 一对多：请求方单次发送，服务方多次响应
- `MANY_TO_MANY` - 多对多：请求方多次发送，服务方多次响应
- `MANY_TO_ONE` - 多对一：请求方多次发送，服务方单次响应

### 6.3 ResponseStatus (响应状态)

- `SUCCESS` - 成功
- `ERROR` - 错误
- `IN_PROGRESS` - 处理中
- `COMPLETED` - 完成

## 7. 异常处理

### 7.1 StreamException (流式异常)

```java
try {
    StreamResponse response = client.request(request);
} catch (StreamException e) {
    System.err.println("错误码: " + e.getErrorCode());
    System.err.println("会话ID: " + e.getSessionId());
    System.err.println("错误信息: " + e.getMessage());
}
```

### 7.2 ErrorCode (错误码)

- `TIMEOUT` - 超时
- `NETWORK_ERROR` - 网络错误
- `MESSAGE_LOST` - 消息丢失
- `SESSION_EXPIRED` - 会话过期
- `INVALID_MESSAGE` - 无效消息

## 8. 最佳实践

### 8.1 会话管理

- 每个会话应有唯一的sessionId
- 及时清理已完成或超时的会话
- 合理设置会话超时时间

### 8.2 错误处理

- 实现完整的异常处理逻辑
- 提供有意义的错误信息
- 支持重试机制

### 8.3 性能优化

- 合理配置线程池大小
- 使用连接池管理RocketMQ连接
- 优化消息序列化性能