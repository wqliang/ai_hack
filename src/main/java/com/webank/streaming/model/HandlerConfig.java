package com.webank.streaming.model;

/**
 * Handler Configuration
 */
public class HandlerConfig {
    private String interfaceTopic; // Interface topic
    private String groupName;      // Consumer group name
    private int threadCount;       // Thread count
    
    public HandlerConfig() {
        this.threadCount = 4; // Default 4 threads
    }
    
    public HandlerConfig(String interfaceTopic, String groupName) {
        this();
        this.interfaceTopic = interfaceTopic;
        this.groupName = groupName;
    }
    
    // Getter and Setter methods
    public String getInterfaceTopic() {
        return interfaceTopic;
    }
    
    public void setInterfaceTopic(String interfaceTopic) {
        this.interfaceTopic = interfaceTopic;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    public int getThreadCount() {
        return threadCount;
    }
    
    public void setThreadCount(int threadCount) {
        this.threadCount = threadCount;
    }
    
    @Override
    public String toString() {
        return "HandlerConfig{" +
                "interfaceTopic='" + interfaceTopic + '\'' +
                ", groupName='" + groupName + '\'' +
                ", threadCount=" + threadCount +
                '}';
    }
}