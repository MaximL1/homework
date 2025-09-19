package com.mytest.homework.service.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.mytest.homework.data.entity.Jackpot;
import java.util.List;

/**
 * Factory pattern for reward strategies.
 * Follows Open/Closed Principle - new reward strategies can be added without modifying existing code.
 */
@Component
@RequiredArgsConstructor
public class RewardStrategyFactory {

    private final List<RewardStrategy> strategies;

    public RewardStrategy getStrategy(Jackpot.RewardType rewardType) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(rewardType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No strategy found for reward type: " + rewardType));
    }
}
