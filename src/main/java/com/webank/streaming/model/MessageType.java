package com.webank.streaming.model;

/**
 * 消息类型枚举
 */
public enum MessageType {
    REQUEST,    // 请求消息
    RESPONSE,   // 响应消息
    HEARTBEAT,  // 心跳消息
    ERROR       // 错误消息
}