package com.mytest.homework.messaging.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.messaging.BetMessageProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Implementation of BetMessageProducer.
 * Handles sending bet messages to Kafka.
 * Follows Single Responsibility Principle - only produces messages.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BetMessageProducerImpl implements BetMessageProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final String TOPIC = "jackpot-bets";

    @Override
    public void sendToKafka(BetDto betDto) {
        try {
            String message = objectMapper.writeValueAsString(betDto);
            kafkaTemplate.send(TOPIC, betDto.getBetId().toString(), message);
            log.info("Sent bet message to Kafka: {}", betDto.getBetId());
        } catch (Exception e) {
            log.error("Error sending bet message to Kafka: {}", betDto.getBetId(), e);
            throw new RuntimeException("Failed to send bet message", e);
        }
    }
}
