# 交互模式说明文档

## 1. 概述

本系统支持三种主要的交互模式，满足不同的业务场景需求。

## 2. 交互模式详解

### 2.1 One-to-Many (一对多)

**模式特点：**
- 请求方单次发送数据至服务端
- 服务端分块多次返回响应数据
- 适用于需要流式响应的场景

**适用场景：**
- AI大模型交互
- 文件下载
- 大数据查询结果返回

**代码示例：**

```java
// 客户端
StreamRequest request = new StreamRequest();
request.setRequestType(RequestType.ONE_TO_MANY);
request.setSessionId("session_001");
request.setInterfaceName("ai");
request.setMethodName("chat");
request.setPayload("请介绍一下人工智能");

// 注册响应处理器处理流式响应
client.registerHandler("session_001", new ResponseHandler() {
    private StringBuilder responseBuilder = new StringBuilder();
    
    @Override
    public void onMessage(StreamResponse response) {
        responseBuilder.append(response.getPayload());
        System.out.println("收到部分响应: " + response.getPayload());
    }
    
    @Override
    public void onComplete(String sessionId) {
        System.out.println("完整响应: " + responseBuilder.toString());
    }
    
    @Override
    public void onError(String sessionId, String errorMessage) {
        System.err.println("处理错误: " + errorMessage);
    }
});

// 发送请求
StreamResponse finalResponse = client.request(request);
```

### 2.2 Many-to-Many (多对多)

**模式特点：**
- 请求方分块多次发送数据至服务端
- 服务端分块多次返回响应数据
- 适用于实时双向流式交互

**适用场景：**
- 实时语音流传输
- 视频流处理
- 实时协作编辑

**代码示例：**

```java
// 客户端 - 发送流式数据
for (int i = 0; i < dataChunks.length; i++) {
    StreamRequest chunkRequest = new StreamRequest();
    chunkRequest.setRequestType(RequestType.MANY_TO_MANY);
    chunkRequest.setSessionId("session_002");
    chunkRequest.setInterfaceName("audio");
    chunkRequest.setMethodName("process");
    chunkRequest.setPayload(dataChunks[i]);
    
    // 发送数据块
    client.send(chunkRequest.getSessionId(), chunkRequest.getPayload());
}

// 注册处理器接收实时响应
client.registerHandler("session_002", new ResponseHandler() {
    @Override
    public void onMessage(StreamResponse response) {
        // 处理实时响应
        processAudioResponse(response.getPayload());
    }
    
    @Override
    public void onComplete(String sessionId) {
        System.out.println("音频处理完成");
    }
});
```

### 2.3 Many-to-One (多对一)

**模式特点：**
- 请求方分块多次发送数据至服务端
- 服务端聚合数据后单次返回响应
- 适用于数据聚合处理场景

**适用场景：**
- 大文件上传处理
- 批量数据处理
- 数据聚合分析

**代码示例：**

```java
// 客户端 - 发送数据块
String sessionId = "upload_session_001";

for (int i = 0; i < fileChunks.length; i++) {
    StreamRequest uploadRequest = new StreamRequest();
    uploadRequest.setRequestType(RequestType.MANY_TO_ONE);
    uploadRequest.setSessionId(sessionId);
    uploadRequest.setInterfaceName("file");
    uploadRequest.setMethodName("upload");
    uploadRequest.setPayload(fileChunks[i]);
    
    // 发送数据块
    client.send(uploadRequest.getSessionId(), uploadRequest.getPayload());
}

// 发送完成标志
StreamRequest completeRequest = new StreamRequest();
completeRequest.setSessionId(sessionId);
completeRequest.setInterfaceName("file");
completeRequest.setMethodName("complete");
completeRequest.setPayload("UPLOAD_COMPLETE");

// 等待聚合响应
StreamResponse finalResponse = client.request(completeRequest);
System.out.println("文件上传结果: " + finalResponse.getPayload());
```

## 3. 消息顺序保证机制

### 3.1 序列号管理

系统通过sequenceNo字段保证消息顺序：

```java
// 发送方为每条消息分配递增序列号
Long sequenceNo = sessionManager.updateSequenceNo(sessionId);
request.setSequenceNo(sequenceNo);

// 接收方按序列号顺序处理消息
while (messageOrderManager.hasPendingMessages(sessionId)) {
    StreamResponse response = messageOrderManager.getNextMessage(sessionId);
    if (response != null) {
        processMessage(response);
    }
}
```

### 3.2 乱序处理

- 接收方缓存乱序到达的消息
- 按序列号顺序处理消息
- 支持消息重传和重复检测

## 4. 会话管理

### 4.1 会话生命周期

1. **创建会话** - 首次请求时创建
2. **活跃状态** - 处理请求和响应
3. **完成状态** - 收到最终响应
4. **清理会话** - 超时或主动清理

### 4.2 会话超时机制

```java
// 配置会话超时时间
SessionManager sessionManager = new SessionManager(300000); // 5分钟超时

// 自动清理过期会话
sessionManager.cleanupExpiredSessions();
```

## 5. 错误处理

### 5.1 错误类型

- **网络错误** - 连接断开、消息丢失
- **超时错误** - 请求响应超时
- **业务错误** - 处理逻辑错误
- **序列错误** - 消息顺序错误

### 5.2 重试机制

```java
// 配置重试次数
ClientConfig config = new ClientConfig();
config.setRetryTimes(3);

// 自动重试失败的消息
producer.setRetryTimesWhenSendAsyncFailed(3);
```

## 6. 性能优化建议

### 6.1 线程池配置

```java
// 合理配置处理线程数
HandlerConfig handlerConfig = new HandlerConfig();
handlerConfig.setThreadCount(8); // 根据CPU核心数调整
```

### 6.2 消息大小优化

- 控制单条消息大小（建议 < 1MB）
- 对于大文件，使用分块传输
- 压缩消息体减少网络传输

### 6.3 连接管理

- 复用RocketMQ连接
- 合理设置连接超时时间
- 监控连接健康状态

## 7. 监控和调试

### 7.1 监控指标

- 活跃会话数量
- 消息处理延迟
- 错误率统计
- 吞吐量监控

### 7.2 调试工具

```java
// 获取会话统计信息
int activeSessions = sessionManager.getActiveSessionCount();
int totalSessions = sessionManager.getTotalSessionCount();

// 检查消息队列状态
boolean hasPending = messageOrderManager.hasPendingMessages(sessionId);
```