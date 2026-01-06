# 流式客户端 (Streaming Client)

基于Apache RocketMQ实现的双向流式交互客户端，支持点对点通信，确保同一会话的数据流在对应的实例间准确传递。

## 🚀 特性

- ✅ **三种交互模式**: One-to-Many, Many-to-Many, Many-to-One
- ✅ **消息顺序保证**: 自动处理乱序消息，确保数据流顺序
- ✅ **会话管理**: 完整的会话生命周期管理
- ✅ **错误处理**: 完善的异常处理和重试机制
- ✅ **高性能**: 基于RocketMQ的高性能消息传输
- ✅ **易于使用**: 简洁的API设计，快速上手

## 📋 需求概述

基于消息发布订阅的方式实现点对点双向流式交互的客户端：

- 服务方每个接口对应一个Topic，用于接收请求方的请求数据流
- 支持"one-to-many"、"many-to-many"、"many-to-one"的交互模式
- 请求方通过instanceId标识身份，服务方根据sessionId维护会话状态
- 响应方必须根据instanceId将响应数据发送至正确的响应Topic

## 📁 项目结构

```
streaming-client-2/
├── src/main/java/com/webank/streaming/
│   ├── client/          # 客户端实现
│   ├── handler/         # 服务端处理器实现
│   ├── model/           # 数据模型
│   ├── callback/        # 回调接口
│   ├── manager/         # 管理器（会话、消息顺序）
│   ├── util/            # 工具类
│   ├── exception/       # 异常类
│   └── example/         # 使用示例
├── docs/                # 文档目录
│   ├── requirements/    # 需求文档
│   ├── design/          # 设计文档
│   └── user/            # 用户文档
└── build.gradle         # 构建配置
```

## 🏃‍♂️ 快速开始

### 环境要求

- Java 8+
- Apache RocketMQ 4.9.7+
- Gradle

### 构建项目

```bash
# 克隆项目
git clone <repository-url>
cd streaming-client-2

# 构建项目
./gradlew build

# 运行测试
./gradlew test
```

### 运行示例

1. **启动RocketMQ** (确保NameServer和Broker运行在localhost:9876)

2. **启动聊天服务端**
```bash
./gradlew run --args="chat server"
```

3. **启动聊天客户端** (新终端)
```bash
./gradlew run --args="chat client"
```

## 📚 文档

- [快速开始](./docs/user/001_quick_start.md) - 快速上手指南
- [API参考](./docs/user/002_api_reference.md) - 完整的API文档
- [交互模式](./docs/user/003_interaction_patterns.md) - 三种交互模式详解
- [系统架构](./docs/design/001_system_architecture.md) - 系统架构设计
- [数据模型](./docs/design/002_data_model.md) - 数据模型设计
- [需求规格](./docs/requirements/001_optimized_stream_client_requirements.md) - 详细需求说明

## 🔧 核心组件

### 流式客户端 (StreamClient)

```java
// 创建客户端
ClientConfig config = new ClientConfig();
config.setNameServer("localhost:9876");
config.setInstanceId("my_client_001");
config.setGroupName("my_client_group");

StreamClient client = new DefaultStreamClient(config);

// 发送请求
StreamRequest request = new StreamRequest();
request.setSessionId("session_001");
request.setInterfaceName("chat");
request.setMethodName("sendMessage");
request.setPayload("Hello, World!");

StreamResponse response = client.request(request);
```

### 流式处理器 (StreamHandler)

```java
// 创建处理器
HandlerConfig handlerConfig = new HandlerConfig();
handlerConfig.setGroupName("my_service_group");

StreamHandler handler = new DefaultStreamHandler(handlerConfig);

// 订阅Topic并处理请求
handler.subscribe("interface_chat_sendMessage");
```

## 🔄 交互模式

### 1. One-to-Many (一对多)
- 请求方单次发送，服务方多次响应
- 适用于AI大模型交互、文件下载

### 2. Many-to-Many (多对多)
- 请求方多次发送，服务方多次响应  
- 适用于实时语音/视频流传输

### 3. Many-to-One (多对一)
- 请求方多次发送，服务方单次响应
- 适用于数据聚合处理

## 📊 监控和调试

系统提供以下监控指标：
- 活跃会话数量
- 消息处理延迟
- 错误率统计
- 吞吐量监控

## 🐛 问题排查

### 常见问题

1. **连接失败**: 检查RocketMQ NameServer和Broker是否正常运行
2. **消息发送失败**: 确认Topic存在且权限正确
3. **响应超时**: 适当增加超时时间配置

### 日志查看

启用详细日志查看系统运行状态：
```java
// 配置日志级别
System.setProperty("rocketmq.client.logLevel", "DEBUG");
```

## 🤝 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 📄 许可证

本项目基于Apache 2.0许可证开源。

## 📞 联系我们

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 发送邮件至开发团队

---

**注意**: 在生产环境使用前，请确保充分测试并配置适当的监控和告警机制。