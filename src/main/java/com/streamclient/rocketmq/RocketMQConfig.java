package com.streamclient.rocketmq;

/**
 * Configuration management for RocketMQ client.
 */
public class RocketMQConfig {

    private String namesrvAddr;
    private String producerGroup;
    private String consumerGroup;
    private int sendMsgTimeout = 3000;
    private int consumeTimeout = 15;
    private long sessionTtl = 300000; // 5 minutes default

    public RocketMQConfig() {
    }

    public RocketMQConfig(String namesrvAddr, String producerGroup, String consumerGroup) {
        this.namesrvAddr = namesrvAddr;
        this.producerGroup = producerGroup;
        this.consumerGroup = consumerGroup;
    }

    // Getters and setters

    public String getNamesrvAddr() {
        return namesrvAddr;
    }

    public void setNamesrvAddr(String namesrvAddr) {
        this.namesrvAddr = namesrvAddr;
    }

    public String getProducerGroup() {
        return producerGroup;
    }

    public void setProducerGroup(String producerGroup) {
        this.producerGroup = producerGroup;
    }

    public String getConsumerGroup() {
        return consumerGroup;
    }

    public void setConsumerGroup(String consumerGroup) {
        this.consumerGroup = consumerGroup;
    }

    public int getSendMsgTimeout() {
        return sendMsgTimeout;
    }

    public void setSendMsgTimeout(int sendMsgTimeout) {
        this.sendMsgTimeout = sendMsgTimeout;
    }

    public int getConsumeTimeout() {
        return consumeTimeout;
    }

    public void setConsumeTimeout(int consumeTimeout) {
        this.consumeTimeout = consumeTimeout;
    }

    public long getSessionTtl() {
        return sessionTtl;
    }

    public void setSessionTtl(long sessionTtl) {
        this.sessionTtl = sessionTtl;
    }

    @Override
    public String toString() {
        return "RocketMQConfig{" +
                "namesrvAddr='" + namesrvAddr + '\'' +
                ", producerGroup='" + producerGroup + '\'' +
                ", consumerGroup='" + consumerGroup + '\'' +
                ", sendMsgTimeout=" + sendMsgTimeout +
                ", consumeTimeout=" + consumeTimeout +
                ", sessionTtl=" + sessionTtl +
                '}';
    }
}