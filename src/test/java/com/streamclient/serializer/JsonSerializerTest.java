package com.streamclient.serializer;

import com.streamclient.exception.MessageProcessingException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the JsonSerializer.
 */
class JsonSerializerTest {

    @Test
    void testSerializeSimpleObject() throws MessageProcessingException {
        // Given
        TestObject testObject = new TestObject("test-value", 42);

        // When
        String json = JsonSerializer.serialize(testObject);

        // Then
        assertNotNull(json);
        assertTrue(json.contains("\"stringValue\":\"test-value\""));
        assertTrue(json.contains("\"intValue\":42"));
    }

    @Test
    void testSerializeMap() throws MessageProcessingException {
        // Given
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", 123);
        map.put("key3", true);

        // When
        String json = JsonSerializer.serialize(map);

        // Then
        assertNotNull(json);
        assertTrue(json.contains("\"key1\":\"value1\""));
        assertTrue(json.contains("\"key2\":123"));
        assertTrue(json.contains("\"key3\":true"));
    }

    @Test
    void testDeserializeSimpleObject() throws MessageProcessingException {
        // Given
        String json = "{\"stringValue\":\"test-value\",\"intValue\":42}";

        // When
        TestObject testObject = JsonSerializer.deserialize(json, TestObject.class);

        // Then
        assertNotNull(testObject);
        assertEquals("test-value", testObject.getStringValue());
        assertEquals(42, testObject.getIntValue());
    }

    @Test
    void testDeserializeMap() throws MessageProcessingException {
        // Given
        String json = "{\"key1\":\"value1\",\"key2\":123,\"key3\":true}";
        Class<Map> mapClass = Map.class;

        // When
        Map<String, Object> map = JsonSerializer.deserialize(json, mapClass);

        // Then
        assertNotNull(map);
        assertEquals("value1", map.get("key1"));
        assertEquals(123, map.get("key2"));
        assertEquals(true, map.get("key3"));
    }

    @Test
    void testSerializeNullObject() {
        // Given
        Object nullObject = null;

        // When & Then
        assertDoesNotThrow(() -> {
            String json = JsonSerializer.serialize(nullObject);
            assertEquals("null", json);
        });
    }

    @Test
    void testSerializeInvalidObject() {
        // Given
        InvalidObject invalidObject = new InvalidObject();

        // When & Then
        assertThrows(MessageProcessingException.class, () -> JsonSerializer.serialize(invalidObject));
    }

    @Test
    void testDeserializeInvalidJson() {
        // Given
        String invalidJson = "{\"invalid\": json}";

        // When & Then
        assertThrows(MessageProcessingException.class, () -> JsonSerializer.deserialize(invalidJson, TestObject.class));
    }

    @Test
    void testDeserializeMismatchedType() {
        // Given
        String json = "{\"stringValue\":\"test-value\",\"intValue\":42}";

        // When & Then
        assertThrows(MessageProcessingException.class, () -> JsonSerializer.deserialize(json, String.class));
    }

    // Helper classes for testing

    static class TestObject {
        private String stringValue;
        private int intValue;

        public TestObject() {
        }

        public TestObject(String stringValue, int intValue) {
            this.stringValue = stringValue;
            this.intValue = intValue;
        }

        public String getStringValue() {
            return stringValue;
        }

        public void setStringValue(String stringValue) {
            this.stringValue = stringValue;
        }

        public int getIntValue() {
            return intValue;
        }

        public void setIntValue(int intValue) {
            this.intValue = intValue;
        }
    }

    static class InvalidObject {
        public Object getSelfReference() {
            return this; // Creates circular reference
        }
    }
}