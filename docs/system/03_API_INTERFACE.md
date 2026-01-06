# API接口文档

## 1. 概述

本文档详细描述了 Stream Client 提供的所有公共 API 接口，包括核心客户端接口、会话管理接口、消息发送接收接口以及各种交互模式的专用接口。

## 2. 核心客户端接口

### 2.1 StreamClient 类

StreamClient 是整个库的主要入口点，提供了所有核心功能的访问接口。

#### 构造函数

```java
/**
 * 初始化 StreamClient 实例
 * @param config RocketMQ 配置信息
 * @throws StreamClientException 如果初始化失败
 */
public StreamClient(RocketMQConfig config) throws StreamClientException
```

#### 消息发送接口

```java
/**
 * 发送消息到指定主题
 * @param topic 目标主题
 * @param message 要发送的消息
 * @throws StreamClientException 如果发送失败
 */
public void sendMessage(String topic, Message message) throws StreamClientException
```

#### 消息接收接口

```java
/**
 * 从指定主题接收消息
 * @param topic 源主题
 * @return 接收到的消息，如果没有可用消息则返回 null
 * @throws StreamClientException 如果接收失败
 */
public Message receiveMessage(String topic) throws StreamClientException
```

#### 会话管理接口

```java
/**
 * 启动一个新的流式会话（默认使用 ONE_TO_MANY 模式）
 * @param instanceId 客户端实例标识符
 * @param serviceName 服务名称（用于主题命名）
 * @param methodName 方法名称（用于主题命名）
 * @return 创建的会话对象
 * @throws StreamClientException 如果会话创建失败
 */
public Session startSession(String instanceId, String serviceName, String methodName) throws StreamClientException

/**
 * 启动一个新的流式会话（指定交互模式）
 * @param instanceId 客户端实例标识符
 * @param serviceName 服务名称（用于主题命名）
 * @param methodName 方法名称（用于主题命名）
 * @param pattern 交互模式
 * @return 创建的会话对象
 * @throws StreamClientException 如果会话创建失败
 */
public Session startSession(String instanceId, String serviceName, String methodName, InteractionPattern pattern) throws StreamClientException

/**
 * 关闭指定的会话
 * @param sessionId 会话标识符
 * @throws StreamClientException 如果会话关闭失败
 */
public void closeSession(String sessionId) throws StreamClientException
```

#### 交互模式专用接口

##### One-to-Many 模式接口

```java
/**
 * 发送一对多模式的请求消息
 * @param sessionId 会话ID
 * @param message 请求消息
 * @throws StreamClientException 如果发送失败
 */
public void sendOneToManyRequest(String sessionId, Message message) throws StreamClientException

/**
 * 接收一对多模式的响应消息列表
 * @param sessionId 会话ID
 * @return 接收到的响应消息列表
 * @throws StreamClientException 如果接收失败
 */
public List<Message> receiveOneToManyResponses(String sessionId) throws StreamClientException
```

##### Many-to-One 模式接口

```java
/**
 * 发送多对一模式的请求消息列表
 * @param sessionId 会话ID
 * @param messages 请求消息列表
 * @throws StreamClientException 如果发送失败
 */
public void sendManyToOneRequests(String sessionId, List<Message> messages) throws StreamClientException

/**
 * 接收多对一模式的聚合响应消息
 * @param sessionId 会话ID
 * @return 聚合的响应消息，如果没有可用消息则返回 null
 * @throws StreamClientException 如果接收失败
 */
public Message receiveManyToOneResponse(String sessionId) throws StreamClientException
```

##### Many-to-Many 模式接口

```java
/**
 * 发送多对多模式的请求消息列表
 * @param sessionId 会话ID
 * @param messages 请求消息列表
 * @throws StreamClientException 如果发送失败
 */
public void sendManyToManyRequests(String sessionId, List<Message> messages) throws StreamClientException

/**
 * 接收多对多模式的响应消息列表
 * @param sessionId 会话ID
 * @return 接收到的响应消息列表
 * @throws StreamClientException 如果接收失败
 */
public List<Message> receiveManyToManyResponses(String sessionId) throws StreamClientException
```

#### 系统管理接口

```java
/**
 * 关闭流客户端并释放所有资源
 */
public void shutdown()
```

## 3. 数据模型接口

### 3.1 Message 类

表示数据传输的基本单位。

#### 构造函数

```java
/**
 * 默认构造函数
 */
public Message()

/**
 * 带参数的构造函数
 * @param instanceId 实例ID
 * @param sessionId 会话ID
 * @param sequenceNo 序列号
 * @param payload 负载数据
 */
public Message(String instanceId, String sessionId, Integer sequenceNo, Object payload)
```

#### 核心方法

```java
/**
 * 验证消息字段
 * @throws MessageProcessingException 如果验证失败
 */
public void validate() throws MessageProcessingException

// Getter 和 Setter 方法
public String getInstanceId()
public void setInstanceId(String instanceId)
public String getSessionId()
public void setSessionId(String sessionId)
public Integer getSequenceNo()
public void setSequenceNo(Integer sequenceNo)
public Object getPayload()
public void setPayload(Object payload)
public Long getTimestamp()
public void setTimestamp(Long timestamp)
```

### 3.2 Session 类

表示客户端和服务端之间的持续交互。

#### 构造函数

```java
/**
 * 默认构造函数
 */
public Session()

/**
 * 带基本参数的构造函数
 * @param sessionId 会话ID
 * @param instanceId 实例ID
 * @param ttl 生存时间（毫秒）
 */
public Session(String sessionId, String instanceId, Long ttl)

/**
 * 带完整参数的构造函数
 * @param sessionId 会话ID
 * @param instanceId 实例ID
 * @param ttl 生存时间（毫秒）
 * @param interactionPattern 交互模式
 */
public Session(String sessionId, String instanceId, Long ttl, InteractionPattern interactionPattern)
```

#### 核心方法

```java
/**
 * 验证会话字段
 * @throws MessageProcessingException 如果验证失败
 */
public void validate() throws MessageProcessingException

/**
 * 更新最后活动时间戳
 */
public void updateLastActivity()

/**
 * 检查会话是否已过期
 * @return 如果会话已过期返回 true，否则返回 false
 */
public boolean isExpired()

// Getter 和 Setter 方法
public String getSessionId()
public void setSessionId(String sessionId)
public String getInstanceId()
public void setInstanceId(String instanceId)
public SessionState getState()
public void setState(SessionState state)
public Long getCreatedAt()
public void setCreatedAt(Long createdAt)
public Long getLastActivityAt()
public void setLastActivityAt(Long lastActivityAt)
public Long getTtl()
public void setTtl(Long ttl)
public InteractionPattern getInteractionPattern()
public void setInteractionPattern(InteractionPattern interactionPattern)
```

## 4. 配置管理接口

### 4.1 RocketMQConfig 类

RocketMQ 客户端配置管理。

#### 构造函数

```java
/**
 * 默认构造函数
 */
public RocketMQConfig()

/**
 * 带基本参数的构造函数
 * @param namesrvAddr NameServer 地址
 * @param producerGroup 生产者组
 * @param consumerGroup 消费者组
 */
public RocketMQConfig(String namesrvAddr, String producerGroup, String consumerGroup)
```

#### 核心方法

```java
// Getter 和 Setter 方法
public String getNamesrvAddr()
public void setNamesrvAddr(String namesrvAddr)
public String getProducerGroup()
public void setProducerGroup(String producerGroup)
public String getConsumerGroup()
public void setConsumerGroup(String consumerGroup)
public int getSendMsgTimeout()
public void setSendMsgTimeout(int sendMsgTimeout)
public int getConsumeTimeout()
public void setConsumeTimeout(int consumeTimeout)
public long getSessionTtl()
public void setSessionTtl(long sessionTtl)
```

## 5. 异常处理接口

### 5.1 StreamClientException 类

所有流客户端相关异常的基类。

#### 构造函数

```java
/**
 * 带消息的构造函数
 * @param message 异常消息
 */
public StreamClientException(String message)

/**
 * 带消息和原因的构造函数
 * @param message 异常消息
 * @param cause 异常原因
 */
public StreamClientException(String message, Throwable cause)

/**
 * 带原因的构造函数
 * @param cause 异常原因
 */
public StreamClientException(Throwable cause)
```

### 5.2 MessageProcessingException 类

消息处理异常，继承自 StreamClientException。

#### 构造函数

```java
/**
 * 带消息的构造函数
 * @param message 异常消息
 */
public MessageProcessingException(String message)

/**
 * 带消息和原因的构造函数
 * @param message 异常消息
 * @param cause 异常原因
 */
public MessageProcessingException(String message, Throwable cause)

/**
 * 带原因的构造函数
 * @param cause 异常原因
 */
public MessageProcessingException(Throwable cause)
```

## 6. 枚举类型接口

### 6.1 SessionState 枚举

会话状态枚举。

```java
public enum SessionState {
    CREATED,    // 已创建
    ACTIVE,     // 活动中
    EXPIRED,    // 已过期
    CLOSED      // 已关闭
}
```

### 6.2 InteractionPattern 枚举

交互模式枚举。

```java
public enum InteractionPattern {
    ONE_TO_MANY,   // 一对多
    MANY_TO_ONE,   // 多对一
    MANY_TO_MANY   // 多对多
}
```

## 7. 序列化接口

### 7.1 JsonSerializer 类

JSON 序列化器。

#### 核心方法

```java
/**
 * 将对象序列化为 JSON 字符串
 * @param obj 要序列化的对象
 * @return JSON 字符串
 * @throws StreamClientException 如果序列化失败
 */
public static String serialize(Object obj) throws StreamClientException

/**
 * 将 JSON 字符串反序列化为对象
 * @param json JSON 字符串
 * @param clazz 目标类类型
 * @param <T> 泛型类型
 * @return 反序列化后的对象
 * @throws StreamClientException 如果反序列化失败
 */
public static <T> T deserialize(String json, Class<T> clazz) throws StreamClientException
```

## 8. 使用示例

### 8.1 基本使用示例

```java
// 创建配置
RocketMQConfig config = new RocketMQConfig("localhost:9876", "PRODUCER_GROUP", "CONSUMER_GROUP");

// 初始化客户端
StreamClient client = new StreamClient(config);

// 启动会话
Session session = client.startSession("instance1", "UserService", "getUserInfo", InteractionPattern.ONE_TO_MANY);

// 发送消息
Message request = new Message("instance1", session.getSessionId(), 0, "request data");
client.sendOneToManyRequest(session.getSessionId(), request);

// 接收响应
List<Message> responses = client.receiveOneToManyResponses(session.getSessionId());

// 关闭会话
client.closeSession(session.getSessionId());

// 关闭客户端
client.shutdown();
```

### 8.2 多对一模式示例

```java
// 启动会话
Session session = client.startSession("instance1", "DataService", "batchProcess", InteractionPattern.MANY_TO_ONE);

// 创建多个请求消息
List<Message> requests = Arrays.asList(
    new Message("instance1", session.getSessionId(), 0, "data1"),
    new Message("instance1", session.getSessionId(), 1, "data2"),
    new Message("instance1", session.getSessionId(), 2, "data3")
);

// 发送多个请求
client.sendManyToOneRequests(session.getSessionId(), requests);

// 接收聚合响应
Message response = client.receiveManyToOneResponse(session.getSessionId());

// 关闭会话
client.closeSession(session.getSessionId());
```

## 9. 错误处理

所有公共接口都可能抛出 StreamClientException 或其子类异常。调用方应适当处理这些异常：

```java
try {
    StreamClient client = new StreamClient(config);
    Session session = client.startSession("instance1", "service", "method");
    // ... 执行操作
} catch (StreamClientException e) {
    System.err.println("Stream client error: " + e.getMessage());
    e.printStackTrace();
}
```