package com.webank.streaming.util;

/**
 * Topic Utility Class
 */
public class TopicUtils {
    
    /**
     * Generate interface topic name
     * @param serviceName service name
     * @param methodName method name
     * @return interface topic name
     */
    public static String generateInterfaceTopic(String serviceName, String methodName) {
        return String.format("interface_%s_%s", serviceName, methodName);
    }
    
    /**
     * Generate response topic name
     * @param instanceId instance ID
     * @return response topic name
     */
    public static String generateResponseTopic(String instanceId) {
        return String.format("response_%s", instanceId);
    }
    
    /**
     * Validate if topic name is valid
     * @param topic topic name
     * @return true if valid
     */
    public static boolean isValidTopic(String topic) {
        if (topic == null || topic.trim().isEmpty()) {
            return false;
        }
        
        // RocketMQ Topic naming rules: length 1-255, can only contain letters, numbers, underscores, hyphens
        return topic.matches("^[a-zA-Z0-9_-]{1,255}$");
    }
    
    /**
     * Extract service name from interface topic
     * @param interfaceTopic interface topic
     * @return service name
     */
    public static String extractServiceName(String interfaceTopic) {
        if (interfaceTopic == null || !interfaceTopic.startsWith("interface_")) {
            return null;
        }
        
        String[] parts = interfaceTopic.split("_");
        if (parts.length >= 3) {
            return parts[1];
        }
        return null;
    }
    
    /**
     * Extract method name from interface topic
     * @param interfaceTopic interface topic
     * @return method name
     */
    public static String extractMethodName(String interfaceTopic) {
        if (interfaceTopic == null || !interfaceTopic.startsWith("interface_")) {
            return null;
        }
        
        String[] parts = interfaceTopic.split("_");
        if (parts.length >= 3) {
            return parts[2];
        }
        return null;
    }
    
    /**
     * Extract instance ID from response topic
     * @param responseTopic response topic
     * @return instance ID
     */
    public static String extractInstanceId(String responseTopic) {
        if (responseTopic == null || !responseTopic.startsWith("response_")) {
            return null;
        }
        
        return responseTopic.substring("response_".length());
    }
}