package com.streamclient.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.streamclient.exception.MessageProcessingException;

/**
 * JSON serializer for message payloads using Jackson library.
 */
public class JsonSerializer {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Serialize an object to JSON string.
     *
     * @param object the object to serialize
     * @return JSON string representation of the object
     * @throws MessageProcessingException if serialization fails
     */
    public static String serialize(Object object) throws MessageProcessingException {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new MessageProcessingException("Failed to serialize object to JSON", e);
        }
    }

    /**
     * Deserialize a JSON string to an object of the specified type.
     *
     * @param json the JSON string to deserialize
     * @param clazz the class of the target object
     * @param <T> the type of the target object
     * @return the deserialized object
     * @throws MessageProcessingException if deserialization fails
     */
    public static <T> T deserialize(String json, Class<T> clazz) throws MessageProcessingException {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new MessageProcessingException("Failed to deserialize JSON to object", e);
        }
    }
}