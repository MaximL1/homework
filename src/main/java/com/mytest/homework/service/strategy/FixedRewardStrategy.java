package com.mytest.homework.service.strategy;

import com.mytest.homework.data.entity.Jackpot;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Fixed reward chance strategy.
 */
@Component
public class FixedRewardStrategy implements RewardStrategy {

    @Override
    public BigDecimal calculateRewardChance(Jackpot jackpot) {
        return jackpot.getRewardChancePercentage();
    }

    @Override
    public boolean supports(Jackpot.RewardType rewardType) {
        return Jackpot.RewardType.FIXED.equals(rewardType);
    }
}
