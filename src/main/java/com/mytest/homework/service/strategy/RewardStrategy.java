package com.mytest.homework.service.strategy;

import com.mytest.homework.data.entity.Jackpot;
import java.math.BigDecimal;

/**
 * Strategy pattern for different reward calculation methods.
 */
public interface RewardStrategy {
    BigDecimal calculateRewardChance(Jackpot jackpot);
    boolean supports(Jackpot.RewardType rewardType);
}
