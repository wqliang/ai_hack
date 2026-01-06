# 流式客户端系统架构设计

## 1. 系统概述

基于Apache RocketMQ实现的双向流式交互客户端，支持点对点通信，确保同一会话的数据流在对应的实例间准确传递。

## 2. 架构设计

### 2.1 核心组件

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   请求方客户端    │    │   RocketMQ      │    │   服务方客户端    │
│                 │    │                 │    │                 │
│ • StreamClient  │◄──►│ • 接口Topic     │◄──►│ • StreamHandler │
│ • 消息发送器     │    │ • 响应Topic     │    │ • 消息处理器     │
│ • 响应监听器     │    │                 │    │ • 响应发送器     │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 2.2 消息流转

1. **请求流程**：
   - 请求方创建StreamClient实例
   - 客户端订阅与instanceId匹配的响应Topic
   - 发送请求到接口Topic
   - 消息包含instanceId、sessionId、sequenceNo

2. **响应流程**：
   - 服务方订阅接口Topic
   - 处理请求并发送响应到对应的响应Topic
   - 请求方收到响应并进行顺序整合

## 3. 核心接口设计

### 3.1 StreamClient (请求方)
```java
public interface StreamClient {
    // 发送单向请求
    void send(String sessionId, Object payload);
    
    // 发送流式请求并等待响应
    StreamResponse request(StreamRequest request);
    
    // 注册响应处理器
    void registerHandler(String sessionId, ResponseHandler handler);
    
    // 关闭客户端
    void close();
}
```

### 3.2 StreamHandler (服务方)
```java
public interface StreamHandler {
    // 处理请求并返回响应
    void handleRequest(StreamMessage message, ResponseSender sender);
    
    // 订阅接口Topic
    void subscribe(String interfaceTopic);
    
    // 关闭处理器
    void close();
}
```

## 4. Topic命名规范

### 4.1 接口Topic
- 格式：`interface_{service_name}_{method_name}`
- 示例：`interface_chat_service_sendMessage`

### 4.2 响应Topic
- 格式：`response_{instanceId}`
- 示例：`response_192.168.1.100_8080`

## 5. 交互模式支持

### 5.1 One-to-Many (一对多)
- 请求方单次发送，服务方多次响应
- 适用于AI大模型交互、文件下载

### 5.2 Many-to-Many (多对多)  
- 请求方多次发送，服务方多次响应
- 适用于实时语音/视频流传输

### 5.3 Many-to-One (多对一)
- 请求方多次发送，服务方单次响应
- 适用于数据聚合处理

## 6. 消息顺序保证

- 使用sequenceNo保证消息顺序
- 接收方按sequenceNo整合数据流
- 支持乱序消息的重新排序