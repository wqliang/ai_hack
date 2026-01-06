package com.streamclient.rocketmq;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the RocketMQConfig.
 */
class RocketMQConfigTest {

    @Test
    void testDefaultConstructor() {
        // When
        RocketMQConfig config = new RocketMQConfig();

        // Then
        assertNotNull(config);
        assertNull(config.getNamesrvAddr());
        assertNull(config.getProducerGroup());
        assertNull(config.getConsumerGroup());
        assertEquals(3000, config.getSendMsgTimeout());
        assertEquals(15, config.getConsumeTimeout());
        assertEquals(300000L, config.getSessionTtl());
    }

    @Test
    void testParameterizedConstructor() {
        // Given
        String namesrvAddr = "localhost:9876";
        String producerGroup = "test-producer-group";
        String consumerGroup = "test-consumer-group";

        // When
        RocketMQConfig config = new RocketMQConfig(namesrvAddr, producerGroup, consumerGroup);

        // Then
        assertNotNull(config);
        assertEquals(namesrvAddr, config.getNamesrvAddr());
        assertEquals(producerGroup, config.getProducerGroup());
        assertEquals(consumerGroup, config.getConsumerGroup());
        assertEquals(3000, config.getSendMsgTimeout());
        assertEquals(15, config.getConsumeTimeout());
        assertEquals(300000L, config.getSessionTtl());
    }

    @Test
    void testSettersAndGetters() {
        // Given
        RocketMQConfig config = new RocketMQConfig();
        String namesrvAddr = "localhost:9876";
        String producerGroup = "test-producer-group";
        String consumerGroup = "test-consumer-group";
        int sendMsgTimeout = 5000;
        int consumeTimeout = 30;
        long sessionTtl = 600000L;

        // When
        config.setNamesrvAddr(namesrvAddr);
        config.setProducerGroup(producerGroup);
        config.setConsumerGroup(consumerGroup);
        config.setSendMsgTimeout(sendMsgTimeout);
        config.setConsumeTimeout(consumeTimeout);
        config.setSessionTtl(sessionTtl);

        // Then
        assertEquals(namesrvAddr, config.getNamesrvAddr());
        assertEquals(producerGroup, config.getProducerGroup());
        assertEquals(consumerGroup, config.getConsumerGroup());
        assertEquals(sendMsgTimeout, config.getSendMsgTimeout());
        assertEquals(consumeTimeout, config.getConsumeTimeout());
        assertEquals(sessionTtl, config.getSessionTtl());
    }

    @Test
    void testToString() {
        // Given
        RocketMQConfig config = new RocketMQConfig("localhost:9876", "test-producer", "test-consumer");

        // When
        String toStringResult = config.toString();

        // Then
        assertTrue(toStringResult.contains("localhost:9876"));
        assertTrue(toStringResult.contains("test-producer"));
        assertTrue(toStringResult.contains("test-consumer"));
    }

    @Test
    void testEquality() {
        // Given
        RocketMQConfig config1 = new RocketMQConfig("localhost:9876", "test-producer", "test-consumer");
        RocketMQConfig config2 = new RocketMQConfig("localhost:9876", "test-producer", "test-consumer");
        RocketMQConfig config3 = new RocketMQConfig("localhost:9877", "test-producer", "test-consumer");

        // When & Then
        assertEquals(config1, config2);
        assertNotEquals(config1, config3);
        assertEquals(config1.hashCode(), config2.hashCode());
        assertNotEquals(config1.hashCode(), config3.hashCode());
    }
}