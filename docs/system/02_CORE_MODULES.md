# 核心模块文档

## 1. 概述

本文档详细描述了 Stream Client 的核心模块及其功能。核心模块构成了整个系统的骨架，负责处理会话管理、消息排序、线程池管理以及各种交互模式的具体实现。

## 2. 模块结构

```
core/
├── StreamClient.java              # 主客户端实现
├── SessionManager.java            # 会话管理器
├── ThreadPoolManager.java         # 线程池管理器
├── MessageOrderingManager.java    # 消息排序管理器
├── MessageHandler.java            # 消息处理器
└── pattern/                       # 交互模式处理器
    ├── OneToManyHandler.java      # 一对多模式处理器
    ├── ManyToOneHandler.java      # 多对一模式处理器
    ├── ManyToManyHandler.java     # 多对多模式处理器
    └── MessageAggregator.java     # 消息聚合器
```

## 3. 核心模块详解

### 3.1 StreamClient 主客户端

**功能描述**:
StreamClient 是整个库的核心入口点，负责协调各个子模块的工作，提供统一的 API 接口供外部调用。

**主要职责**:
- 初始化和配置 RocketMQ 生产者和消费者
- 管理会话生命周期
- 协调消息发送和接收
- 处理不同的交互模式
- 管理线程池和消息排序

**关键方法**:
- `sendMessage()`: 发送消息
- `receiveMessage()`: 接收消息
- `startSession()`: 启动会话
- `closeSession()`: 关闭会话
- `shutdown()`: 关闭客户端

### 3.2 SessionManager 会话管理器

**功能描述**:
SessionManager 负责管理所有活动会话的生命周期，包括创建、验证、更新和清理过期会话。

**主要职责**:
- 创建和存储会话对象
- 验证会话有效性
- 更新会话活动时间戳
- 定期清理过期会话
- 管理会话状态转换

**核心特性**:
- 使用 ConcurrentHashMap 存储会话，支持并发访问
- 定时任务定期清理过期会话
- 支持不同的交互模式

**关键方法**:
- `createSession()`: 创建新会话
- `getSession()`: 获取会话
- `updateSessionActivity()`: 更新会话活动时间
- `removeSession()`: 移除会话
- `isValidSession()`: 验证会话有效性

### 3.3 ThreadPoolManager 线程池管理器

**功能描述**:
ThreadPoolManager 管理用于并发处理的线程池资源，确保系统能够高效处理多个会话的并发操作。

**主要职责**:
- 创建和管理固定大小的线程池
- 提供自定义线程工厂
- 优雅关闭线程池

**核心特性**:
- 使用 Executors.newFixedThreadPool 创建线程池
- 自定义 ThreadFactory 设置线程名称和属性
- 支持配置线程池大小

**关键方法**:
- `getExecutorService()`: 获取线程池执行器
- `shutdown()`: 关闭线程池

### 3.4 MessageOrderingManager 消息排序管理器

**功能描述**:
MessageOrderingManager 确保消息按照正确的顺序处理，特别是在分布式环境中保证消息的顺序性。

**主要职责**:
- 维护每个会话的消息队列
- 跟踪期望的序列号
- 按顺序提供消息
- 清理会话消息

**核心特性**:
- 使用 PriorityBlockingQueue 保证消息按序列号排序
- 为每个会话维护独立的消息队列
- 原子操作确保线程安全

**关键方法**:
- `addMessage()`: 添加消息到排序队列
- `getNextOrderedMessage()`: 获取下一个有序消息
- `hasWaitingMessages()`: 检查是否有等待消息
- `clearSessionMessages()`: 清理会话消息

### 3.5 MessageHandler 消息处理器

**功能描述**:
MessageHandler 负责处理消息的基本操作，包括验证、会话更新和消息排序管理。

**主要职责**:
- 验证消息格式和内容
- 更新会话活动状态
- 管理消息排序
- 处理消息异常

**核心特性**:
- 与 SessionManager 和 MessageOrderingManager 紧密协作
- 提供统一的消息处理接口
- 支持消息处理链

**关键方法**:
- `processMessage()`: 处理消息
- `validateMessage()`: 验证消息
- `updateSessionAndOrdering()`: 更新会话和排序信息

### 3.6 交互模式处理器

#### 3.6.1 OneToManyHandler 一对多处理器

**功能描述**:
处理一对多交互模式，即单个请求对应多个响应消息的场景。

**主要职责**:
- 发送单个请求消息
- 接收多个响应消息块
- 等待所有响应完成
- 处理响应消息流

**核心特性**:
- 支持流式响应处理
- 提供响应消息消费者回调
- 支持超时等待机制

**关键方法**:
- `sendRequest()`: 发送请求
- `receiveResponses()`: 接收响应
- `waitForAllResponses()`: 等待所有响应

#### 3.6.2 ManyToOneHandler 多对一处理器

**功能描述**:
处理多对一交互模式，即将多个请求消息聚合为单个响应的场景。

**主要职责**:
- 发送多个请求消息
- 接收聚合响应
- 管理请求消息聚合
- 处理响应验证

**核心特性**:
- 使用 MessageAggregator 进行消息聚合
- 支持批量请求处理
- 提供聚合状态管理

**关键方法**:
- `sendRequests()`: 发送多个请求
- `receiveAggregatedResponse()`: 接收聚合响应
- `aggregateMessages()`: 聚合消息

#### 3.6.3 ManyToManyHandler 多对多处理器

**功能描述**:
处理多对多交互模式，即多个请求对应多个响应的复杂场景。

**主要职责**:
- 发送多个请求消息
- 接收多个响应消息
- 管理复杂的请求-响应映射
- 处理双向流式通信

**核心特性**:
- 结合一对多和多对一的功能
- 支持复杂的交互模式
- 提供灵活的消息处理机制

**关键方法**:
- `sendRequests()`: 发送多个请求
- `receiveResponses()`: 接收多个响应

### 3.7 MessageAggregator 消息聚合器

**功能描述**:
MessageAggregator 负责将多个消息聚合成单个响应，主要用于多对一交互模式。

**主要职责**:
- 聚合多个消息负载
- 管理聚合状态
- 生成聚合响应
- 处理聚合异常

**核心特性**:
- 支持不同类型的消息聚合
- 提供聚合进度跟踪
- 支持自定义聚合策略

**关键方法**:
- `aggregate()`: 聚合消息
- `isAggregationComplete()`: 检查聚合是否完成
- `reset()`: 重置聚合状态

## 4. 模块间关系

```mermaid
graph TD
    A[StreamClient] --> B[SessionManager]
    A --> C[ThreadPoolManager]
    A --> D[MessageOrderingManager]
    A --> E[MessageHandler]
    A --> F[OneToManyHandler]
    A --> G[ManyToOneHandler]
    A --> H[ManyToManyHandler]

    E --> B
    E --> D

    F --> B
    F --> D
    F --> E

    G --> B
    G --> D
    G --> E
    G --> I[MessageAggregator]

    H --> B
    H --> D
    H --> E
    H --> I
```

## 5. 设计原则

### 5.1 职责分离
每个模块都有明确的职责，避免功能重叠，提高代码可维护性。

### 5.2 松耦合
模块间通过接口和依赖注入进行交互，降低模块间的耦合度。

### 5.3 可扩展性
设计支持新的交互模式和功能扩展，无需修改现有核心代码。

### 5.4 线程安全
所有核心模块都考虑了并发访问的安全性，确保在多线程环境下的稳定性。

## 6. 性能考虑

### 6.1 内存管理
- 使用 ConcurrentHashMap 提供高效的并发访问
- 定期清理过期会话释放内存
- 合理设置线程池大小避免资源浪费

### 6.2 消息处理
- 使用 PriorityBlockingQueue 保证消息排序的同时提供良好的并发性能
- 避免不必要的对象创建减少 GC 压力
- 提供批量处理接口提高处理效率