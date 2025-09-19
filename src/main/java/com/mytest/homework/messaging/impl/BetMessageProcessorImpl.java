package com.mytest.homework.messaging.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.messaging.BetMessageProcessor;
import com.mytest.homework.service.BetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Implementation of BetMessageProcessor.
 * Handles Kafka message consumption only - delegates business logic to BetService.
 * Follows Single Responsibility Principle - only handles messaging concerns.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BetMessageProcessorImpl implements BetMessageProcessor {

    private final BetService betService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "jackpot-bets", groupId = "jackpot-group")
    public void consumeBetMessage(String message) {
        try {
            log.info("Received bet message: {}", message);

            BetDto betDto = objectMapper.readValue(message, BetDto.class);
            processBet(betDto);

        } catch (Exception e) {
            log.error("Error processing bet message: {}", message, e);
            throw new RuntimeException("Failed to process bet message", e);
        }
    }

    @Override
    public void processBet(BetDto betDto) {
        // Delegate to BetService for all business logic
        betService.processBet(betDto);
    }
}
