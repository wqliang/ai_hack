# 系统概览

## 1. 项目简介

Stream Client 是一个基于 RocketMQ 的双向流式通信客户端库，旨在为分布式系统提供高效、可靠的消息传递机制。该库支持多种交互模式，包括一对一、一对多、多对一和多对多的通信模式，满足不同业务场景的需求。

## 2. 核心功能

### 2.1 双向流式通信
- 支持基于 RocketMQ 的消息队列通信
- 实现请求-响应模式的双向通信
- 提供消息顺序性保证机制

### 2.2 多种交互模式
- **One-to-Many (一对多)**: 单个请求对应多个响应
- **Many-to-One (多对一)**: 多个请求聚合为单个响应
- **Many-to-Many (多对多)**: 多个请求对应多个响应

### 2.3 会话管理
- 会话生命周期管理
- 会话超时机制
- 会话状态跟踪

### 2.4 消息处理
- 消息序列化/反序列化
- 消息验证机制
- 消息顺序性保证

## 3. 技术栈

### 3.1 核心技术
- **编程语言**: Java
- **消息中间件**: Apache RocketMQ
- **构建工具**: Gradle

### 3.2 依赖组件
- RocketMQ Client SDK
- JSON 序列化库
- 并发处理工具类

## 4. 系统架构

```mermaid
graph TD
    A[StreamClient Application] --> B[StreamClient Core]
    B --> C[RocketMQ Producer]
    B --> D[RocketMQ Consumer]
    B --> E[Session Manager]
    B --> F[Thread Pool Manager]
    B --> G[Message Ordering Manager]
    B --> H[Pattern Handlers]

    H --> H1[One-to-Many Handler]
    H --> H2[Many-to-One Handler]
    H --> H3[Many-to-Many Handler]

    C --> I[RocketMQ Broker]
    D --> I

    E --> J[Session Storage]
    G --> K[Message Queue]
```

## 5. 核心概念

### 5.1 消息 (Message)
表示数据传输的基本单位，包含实例ID、会话ID、序列号和负载数据。

### 5.2 会话 (Session)
表示客户端和服务端之间的持续交互，具有唯一标识符和生命周期管理。

### 5.3 交互模式 (Interaction Pattern)
定义通信双方的消息交换模式，包括一对一、一对多、多对一和多对多。

## 6. 项目结构

```
src/
├── main/java/com/streamclient/
│   ├── core/                 # 核心组件
│   │   ├── StreamClient.java # 主客户端实现
│   │   ├── SessionManager.java
│   │   ├── ThreadPoolManager.java
│   │   ├── MessageOrderingManager.java
│   │   └── MessageHandler.java
│   ├── model/                # 数据模型
│   │   ├── Message.java
│   │   ├── Session.java
│   │   ├── SessionState.java
│   │   └── InteractionPattern.java
│   ├── exception/            # 异常定义
│   │   ├── StreamClientException.java
│   │   └── MessageProcessingException.java
│   ├── serializer/           # 序列化器
│   │   └── JsonSerializer.java
│   ├── rocketmq/             # RocketMQ集成
│   │   ├── RocketMQConfig.java
│   │   ├── RocketMQProducer.java
│   │   └── RocketMQConsumer.java
│   └── pattern/              # 交互模式处理器
│       ├── OneToManyHandler.java
│       ├── ManyToOneHandler.java
│       ├── ManyToManyHandler.java
│       └── MessageAggregator.java
└── test/java/com/streamclient/
    ├── core/
    ├── model/
    ├── serializer/
    ├── rocketmq/
    └── pattern/
```

## 7. 部署架构

```mermaid
graph LR
    A[Client Application] --> B[Stream Client Library]
    B --> C[RocketMQ Cluster]
    D[Service Provider] --> C
```