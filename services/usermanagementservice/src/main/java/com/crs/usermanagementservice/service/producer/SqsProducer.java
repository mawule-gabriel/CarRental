package com.crs.usermanagementservice.service.producer;

import com.crs.usermanagementservice.exception.SqsMessageProductionException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service for sending JSON messages to AWS SQS queues.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SqsProducer {
    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Serializes the given payload to JSON and sends it to the specified SQS queue.
     *
     * @param queueName the name of the SQS queue
     * @param payload   the object to send as a message
     * @throws SqsMessageProductionException if JSON serialization fails
     */
    public void produce(String queueName, Object payload) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);
            sqsTemplate.send(to -> to.queue(queueName).payload(jsonPayload));
            log.info("Message sent to queue {}: {}", queueName, jsonPayload);

        } catch (JsonProcessingException e) {
            log.error("Failed to send message to queue {}: {}", queueName, e.getMessage(), e);
            throw new SqsMessageProductionException("Failed to serialize payload for SQS", e, queueName);
        }
    }

}