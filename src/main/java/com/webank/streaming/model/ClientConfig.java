package com.webank.streaming.model;

/**
 * Client Configuration
 */
public class ClientConfig {
    private String nameServer;    // NameServer address
    private String instanceId;    // Instance ID
    private String groupName;     // Consumer group name
    private int timeout;          // Timeout in milliseconds
    private int retryTimes;       // Retry times
    
    public ClientConfig() {
        this.timeout = 30000; // Default 30 seconds
        this.retryTimes = 3;  // Default retry 3 times
    }
    
    public ClientConfig(String nameServer, String instanceId, String groupName) {
        this();
        this.nameServer = nameServer;
        this.instanceId = instanceId;
        this.groupName = groupName;
    }
    
    // Getter and Setter methods
    public String getNameServer() {
        return nameServer;
    }
    
    public void setNameServer(String nameServer) {
        this.nameServer = nameServer;
    }
    
    public String getInstanceId() {
        return instanceId;
    }
    
    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    public int getTimeout() {
        return timeout;
    }
    
    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }
    
    public int getRetryTimes() {
        return retryTimes;
    }
    
    public void setRetryTimes(int retryTimes) {
        this.retryTimes = retryTimes;
    }
    
    @Override
    public String toString() {
        return "ClientConfig{" +
                "nameServer='" + nameServer + '\'' +
                ", instanceId='" + instanceId + '\'' +
                ", groupName='" + groupName + '\'' +
                ", timeout=" + timeout +
                ", retryTimes=" + retryTimes +
                '}';
    }
}