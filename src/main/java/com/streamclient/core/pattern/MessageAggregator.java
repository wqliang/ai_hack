package com.streamclient.core.pattern;

import com.streamclient.exception.MessageProcessingException;
import com.streamclient.model.Message;
import com.streamclient.serializer.JsonSerializer;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Utility class for pattern-specific message aggregation.
 */
public class MessageAggregator {

    /**
     * Aggregates messages by concatenating their payloads as strings.
     *
     * @param messages list of messages to aggregate
     * @return aggregated message with concatenated payload
     * @throws MessageProcessingException if aggregation fails
     */
    public static Message aggregateByConcatenation(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Cannot aggregate empty message list");
        }

        System.out.println("MessageAggregator concatenating " + messages.size() + " messages");

        // Use the first message as template for metadata
        Message template = messages.get(0);
        StringBuilder concatenatedPayload = new StringBuilder();

        // Concatenate all payloads
        for (int i = 0; i < messages.size(); i++) {
            Message message = messages.get(i);
            if (message.getPayload() != null) {
                concatenatedPayload.append(message.getPayload().toString());
                if (i < messages.size() - 1) {
                    concatenatedPayload.append("|"); // Separator
                }
            }
        }

        // Create aggregated message
        Message aggregatedMessage = new Message(
                template.getInstanceId(),
                template.getSessionId(),
                template.getSequenceNo() + messages.size(), // New sequence number
                concatenatedPayload.toString()
        );

        System.out.println("MessageAggregator concatenation completed, result length: " +
                          concatenatedPayload.length());

        return aggregatedMessage;
    }

    /**
     * Aggregates messages by collecting them into a list.
     *
     * @param messages list of messages to aggregate
     * @return aggregated message with list payload
     * @throws MessageProcessingException if aggregation fails
     */
    public static Message aggregateToList(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Cannot aggregate empty message list");
        }

        System.out.println("MessageAggregator collecting " + messages.size() + " messages into list");

        // Use the first message as template for metadata
        Message template = messages.get(0);
        List<Object> payloadList = messages.stream()
                .map(Message::getPayload)
                .collect(Collectors.toList());

        // Create aggregated message
        Message aggregatedMessage = new Message(
                template.getInstanceId(),
                template.getSessionId(),
                template.getSequenceNo() + messages.size(), // New sequence number
                payloadList
        );

        System.out.println("MessageAggregator list collection completed");

        return aggregatedMessage;
    }

    /**
     * Aggregates messages by merging their JSON payloads into a single JSON object.
     *
     * @param messages list of messages to aggregate
     * @return aggregated message with merged JSON payload
     * @throws MessageProcessingException if aggregation fails
     */
    public static Message aggregateByJsonMerge(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Cannot aggregate empty message list");
        }

        System.out.println("MessageAggregator merging JSON payloads from " + messages.size() + " messages");

        // Use the first message as template for metadata
        Message template = messages.get(0);
        Map<String, Object> mergedPayload = new HashMap<>();

        // Merge JSON payloads
        for (Message message : messages) {
            if (message.getPayload() != null) {
                try {
                    // If payload is already a Map, merge it directly
                    if (message.getPayload() instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> payloadMap = (Map<String, Object>) message.getPayload();
                        mergedPayload.putAll(payloadMap);
                    } else {
                        // Try to deserialize as JSON and merge
                        String jsonPayload = message.getPayload().toString();
                        @SuppressWarnings("unchecked")
                        Map<String, Object> payloadMap = JsonSerializer.deserialize(jsonPayload, Map.class);
                        mergedPayload.putAll(payloadMap);
                    }
                } catch (Exception e) {
                    // If parsing fails, add as a generic entry
                    mergedPayload.put("message_" + message.getSequenceNo(), message.getPayload());
                }
            }
        }

        // Create aggregated message
        Message aggregatedMessage = new Message(
                template.getInstanceId(),
                template.getSessionId(),
                template.getSequenceNo() + messages.size(), // New sequence number
                mergedPayload
        );

        System.out.println("MessageAggregator JSON merge completed, merged fields: " + mergedPayload.size());

        return aggregatedMessage;
    }

    /**
     * Aggregates messages by summing numeric payloads.
     *
     * @param messages list of messages to aggregate
     * @return aggregated message with summed payload
     * @throws MessageProcessingException if aggregation fails
     */
    public static Message aggregateBySum(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Cannot aggregate empty message list");
        }

        System.out.println("MessageAggregator summing numeric payloads from " + messages.size() + " messages");

        // Use the first message as template for metadata
        Message template = messages.get(0);
        double sum = 0.0;

        // Sum numeric payloads
        for (Message message : messages) {
            if (message.getPayload() != null) {
                try {
                    if (message.getPayload() instanceof Number) {
                        sum += ((Number) message.getPayload()).doubleValue();
                    } else {
                        sum += Double.parseDouble(message.getPayload().toString());
                    }
                } catch (NumberFormatException e) {
                    System.err.println("MessageAggregator skipping non-numeric payload: " + message.getPayload());
                }
            }
        }

        // Create aggregated message
        Message aggregatedMessage = new Message(
                template.getInstanceId(),
                template.getSessionId(),
                template.getSequenceNo() + messages.size(), // New sequence number
                sum
        );

        System.out.println("MessageAggregator summation completed, result: " + sum);

        return aggregatedMessage;
    }

    /**
     * Selects the message with the highest sequence number as the aggregated result.
     *
     * @param messages list of messages to aggregate
     * @return the message with the highest sequence number
     * @throws MessageProcessingException if aggregation fails
     */
    public static Message aggregateByLatest(List<Message> messages) throws MessageProcessingException {
        if (messages == null || messages.isEmpty()) {
            throw new MessageProcessingException("Cannot aggregate empty message list");
        }

        System.out.println("MessageAggregator selecting latest message from " + messages.size() + " messages");

        // Find message with highest sequence number
        Message latestMessage = messages.stream()
                .max((m1, m2) -> Integer.compare(m1.getSequenceNo(), m2.getSequenceNo()))
                .orElseThrow(() -> new MessageProcessingException("Failed to find latest message"));

        System.out.println("MessageAggregator latest selection completed, sequence: " +
                          latestMessage.getSequenceNo());

        return latestMessage;
    }
}