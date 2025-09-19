package com.mytest.homework.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO for jackpot evaluation operations.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JackpotEvaluationResponse {

    private UUID betId;
    private UUID jackpotId;
    private boolean won;
    private BigDecimal rewardAmount;
    private String message;

    public static JackpotEvaluationResponse winner(UUID betId, UUID jackpotId, BigDecimal rewardAmount) {
        return new JackpotEvaluationResponse(
            betId,
            jackpotId,
            true,
            rewardAmount,
            "Congratulations! You won the jackpot!"
        );
    }

    public static JackpotEvaluationResponse noWin(UUID betId, UUID jackpotId) {
        return new JackpotEvaluationResponse(
            betId,
            jackpotId,
            false,
            null,
            "No jackpot reward for this bet"
        );
    }

    public static JackpotEvaluationResponse betNotFound(UUID betId) {
        return new JackpotEvaluationResponse(
            betId,
            null,
            false,
            null,
            "Bet not found"
        );
    }
}
