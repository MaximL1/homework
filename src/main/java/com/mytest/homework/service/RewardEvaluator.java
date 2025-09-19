package com.mytest.homework.service;

import com.mytest.homework.data.entity.Jackpot;
import java.math.BigDecimal;

/**
 * Domain service for reward evaluation logic.
 * Separates reward calculation from randomization for better testability.
 */
public interface RewardEvaluator {

    /**
     * Evaluates if a reward should be given based on jackpot configuration
     * @param jackpot the jackpot configuration
     * @return true if reward should be given, false otherwise
     */
    boolean shouldAwardReward(Jackpot jackpot);
}
