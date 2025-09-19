package com.mytest.homework.service.impl;

import com.mytest.homework.data.entity.Jackpot;
import com.mytest.homework.service.RewardEvaluator;
import com.mytest.homework.service.strategy.RewardStrategy;
import com.mytest.homework.service.strategy.RewardStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

/**
 * Implementation of RewardEvaluator.
 * Separates reward calculation from randomization for better testability.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RewardEvaluatorImpl implements RewardEvaluator {

    private final RewardStrategyFactory rewardStrategyFactory;
    private final Random randomGenerator = new Random(); // Use field initialization for production

    @Override
    public boolean shouldAwardReward(Jackpot jackpot) {
        // Use strategy pattern for reward calculation
        RewardStrategy strategy = rewardStrategyFactory.getStrategy(jackpot.getRewardType());
        BigDecimal rewardChance = strategy.calculateRewardChance(jackpot);

        // Generate random number between 0 and 100
        double randomValue = randomGenerator.nextDouble() * 100;

        boolean shouldAward = BigDecimal.valueOf(randomValue).compareTo(rewardChance) <= 0;

        log.debug("Reward evaluation - Chance: {}%, Random: {}, Award: {}",
                rewardChance, randomValue, shouldAward);

        return shouldAward;
    }
}
