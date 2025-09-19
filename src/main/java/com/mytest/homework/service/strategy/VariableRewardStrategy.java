package com.mytest.homework.service.strategy;

import com.mytest.homework.data.entity.Jackpot;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Variable reward chance strategy.
 * Chance increases as jackpot pool grows.
 */
@Component
public class VariableRewardStrategy implements RewardStrategy {

    @Override
    public BigDecimal calculateRewardChance(Jackpot jackpot) {
        // Variable chance increases as pool increases
        if (jackpot.getRewardChancePoolLimit() != null &&
            jackpot.getCurrentPoolValue().compareTo(jackpot.getRewardChancePoolLimit()) >= 0) {
            return BigDecimal.valueOf(100); // 100% chance if limit reached
        }

        BigDecimal poolRatio = jackpot.getCurrentPoolValue()
                .divide(jackpot.getInitialPoolValue(), 4, RoundingMode.HALF_UP);
        BigDecimal increaseAmount = poolRatio.multiply(jackpot.getRewardChanceIncreaseRate());

        return jackpot.getRewardChancePercentage().add(increaseAmount)
                .min(BigDecimal.valueOf(100)); // Cap at 100%
    }

    @Override
    public boolean supports(Jackpot.RewardType rewardType) {
        return Jackpot.RewardType.VARIABLE.equals(rewardType);
    }
}
