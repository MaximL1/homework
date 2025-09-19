package com.mytest.homework.controller;

import com.mytest.homework.data.dto.BetDto;
import com.mytest.homework.data.dto.BetPublishResponse;
import com.mytest.homework.messaging.BetMessageProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

/**
 * REST controller for bet operations.
 * Follows Single Responsibility Principle - only handles HTTP requests.
 * Follows Dependency Inversion Principle - depends on abstraction (BetMessageProducer).
 */
@RestController
@RequestMapping("/bets")
@RequiredArgsConstructor
@Validated
@Tag(name = "Bet Management", description = "API for managing and publishing bets")
public class BetController {

    private final BetMessageProducer betMessageProducer;

    @PostMapping("/publish")
    @Operation(summary = "Publish a bet", description = "Publishes a new bet to the Kafka messaging system")
    public ResponseEntity<BetPublishResponse> publishBet(@RequestBody @Valid BetDto betDto) {
        try {
            betMessageProducer.sendToKafka(betDto);
            return ResponseEntity.ok(BetPublishResponse.success(betDto.getBetId()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(BetPublishResponse.failure(betDto.getBetId(), "Failed to publish bet: " + e.getMessage()));
        }
    }
}
