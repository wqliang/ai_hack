package com.webank.streaming.model;

/**
 * 请求消息
 */
public class StreamRequest extends StreamMessage {
    private String interfaceName; // 接口名称
    private String methodName;    // 方法名称
    private RequestType requestType; // 请求类型
    
    public StreamRequest() {
        super();
        this.setType(MessageType.REQUEST);
    }
    
    public StreamRequest(String instanceId, String sessionId, Long sequenceNo, Object payload, 
                        String interfaceName, String methodName, RequestType requestType) {
        super(instanceId, sessionId, sequenceNo, payload, MessageType.REQUEST);
        this.interfaceName = interfaceName;
        this.methodName = methodName;
        this.requestType = requestType;
    }
    
    // Getter and Setter methods
    public String getInterfaceName() {
        return interfaceName;
    }
    
    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }
    
    public String getMethodName() {
        return methodName;
    }
    
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }
    
    public RequestType getRequestType() {
        return requestType;
    }
    
    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }
    
    @Override
    public String toString() {
        return "StreamRequest{" +
                "interfaceName='" + interfaceName + '\'' +
                ", methodName='" + methodName + '\'' +
                ", requestType=" + requestType +
                ", " + super.toString() + '\'' +
                '}';
    }
}