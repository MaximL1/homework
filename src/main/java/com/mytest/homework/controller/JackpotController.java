package com.mytest.homework.controller;

import com.mytest.homework.data.dto.JackpotEvaluationResponse;
import com.mytest.homework.data.entity.Bet;
import com.mytest.homework.repository.BetRepository;
import com.mytest.homework.service.JackpotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for jackpot operations.
 * Follows Single Responsibility Principle - only handles jackpot HTTP requests.
 */
@RestController
@RequestMapping("/jackpots")
@RequiredArgsConstructor
@Tag(name = "Jackpot Management", description = "API for jackpot reward evaluation")
public class JackpotController {

    private final JackpotService jackpotService;
    private final BetRepository betRepository;

    @PostMapping("/evaluate/{betId}")
    @Operation(summary = "Evaluate jackpot reward", description = "Evaluates if a specific bet wins the jackpot reward")
    public ResponseEntity<JackpotEvaluationResponse> evaluateJackpotReward(@PathVariable UUID betId) {
        // Get bet info for response
        Optional<Bet> betOpt = betRepository.findById(betId);
        if (betOpt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(JackpotEvaluationResponse.betNotFound(betId));
        }

        Bet bet = betOpt.get();
        BigDecimal rewardAmount = jackpotService.evaluateJackpotReward(betId);

        if (rewardAmount != null) {
            return ResponseEntity.ok(
                JackpotEvaluationResponse.winner(betId, bet.getJackpotId(), rewardAmount)
            );
        } else {
            return ResponseEntity.ok(
                JackpotEvaluationResponse.noWin(betId, bet.getJackpotId())
            );
        }
    }
}
