# 流式客户端快速开始指南

## 1. 环境要求

- Java 8 或更高版本
- Apache RocketMQ 4.9.7 或更高版本
- Gradle 构建工具

## 2. 项目构建

```bash
# 克隆项目
git clone <repository-url>
cd streaming-client-2

# 构建项目
./gradlew build

# 运行测试
./gradlew test
```

## 3. 快速开始示例

### 3.1 启动RocketMQ

确保RocketMQ NameServer和Broker已启动：

```bash
# 启动NameServer
nohup sh mqnamesrv &

# 启动Broker
nohup sh mqbroker -n localhost:9876 &
```

### 3.2 运行聊天服务示例

#### 启动服务端
```bash
./gradlew run --args="server"
```

#### 启动客户端
```bash
./gradlew run --args="client"
```

## 4. 基本使用

### 4.1 创建客户端

```java
// 配置客户端
ClientConfig clientConfig = new ClientConfig();
clientConfig.setNameServer("localhost:9876");
clientConfig.setInstanceId("my_client_001");
clientConfig.setGroupName("my_client_group");

// 创建客户端
StreamClient client = new DefaultStreamClient(clientConfig);
```

### 4.2 发送请求

```java
// 创建请求
StreamRequest request = new StreamRequest();
request.setSessionId("session_001");
request.setInterfaceName("chat");
request.setMethodName("sendMessage");
request.setRequestType(RequestType.ONE_TO_MANY);
request.setPayload("Hello, World!");

// 发送请求并等待响应
StreamResponse response = client.request(request);
System.out.println("收到响应: " + response.getPayload());
```

### 4.3 注册响应处理器

```java
// 注册响应处理器
client.registerHandler("session_001", new ResponseHandler() {
    @Override
    public void onMessage(StreamResponse response) {
        System.out.println("收到流式响应: " + response.getPayload());
    }
    
    @Override
    public void onError(String sessionId, String errorMessage) {
        System.err.println("处理错误: " + errorMessage);
    }
    
    @Override
    public void onComplete(String sessionId) {
        System.out.println("会话完成: " + sessionId);
    }
});
```

### 4.4 创建服务端处理器

```java
// 配置处理器
HandlerConfig handlerConfig = new HandlerConfig();
handlerConfig.setGroupName("my_service_group");
handlerConfig.setThreadCount(4);

// 创建处理器
StreamHandler handler = new DefaultStreamHandler(handlerConfig);

// 订阅接口Topic
String topic = TopicUtils.generateInterfaceTopic("chat", "sendMessage");
handler.subscribe(topic);

// 注册消息处理器
((DefaultStreamHandler) handler).registerHandler(topic, (message, sender) -> {
    // 处理请求并发送响应
    StreamResponse response = new StreamResponse();
    response.setInstanceId(message.getInstanceId());
    response.setSessionId(message.getSessionId());
    response.setPayload("处理结果: " + message.getPayload());
    response.setLast(true);
    
    sender.send(response);
});
```

## 5. 配置说明

### 5.1 客户端配置

| 参数 | 说明 | 默认值 |
|------|------|--------|
| nameServer | RocketMQ NameServer地址 | 必填 |
| instanceId | 实例标识符 | 必填 |
| groupName | 消费者组名 | 必填 |
| timeout | 请求超时时间(ms) | 30000 |
| retryTimes | 重试次数 | 3 |

### 5.2 处理器配置

| 参数 | 说明 | 默认值 |
|------|------|--------|
| interfaceTopic | 接口Topic | 必填 |
| groupName | 消费者组名 | 必填 |
| threadCount | 处理线程数 | 4 |

## 6. 常见问题

### 6.1 连接失败

确保RocketMQ NameServer和Broker已正确启动，并检查网络连接。

### 6.2 消息发送失败

检查Topic是否存在，以及生产者和消费者的GroupName是否正确配置。

### 6.3 响应超时

适当增加超时时间配置，或检查网络延迟。

## 7. 下一步

- 查看[API文档](./002_api_reference.md)了解详细接口说明
- 阅读[设计文档](../design/001_system_architecture.md)了解系统架构
- 参考[交互模式文档](./003_interaction_patterns.md)了解不同交互模式的使用