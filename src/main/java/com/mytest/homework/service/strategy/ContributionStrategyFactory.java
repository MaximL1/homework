package com.mytest.homework.service.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.mytest.homework.data.entity.Jackpot;
import java.util.List;

/**
 * Factory pattern for contribution strategies.
 * Follows Open/Closed Principle - new strategies can be added without modifying existing code.
 */
@Component
@RequiredArgsConstructor
public class ContributionStrategyFactory {

    private final List<ContributionStrategy> strategies;

    public ContributionStrategy getStrategy(Jackpot.ContributionType contributionType) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(contributionType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No strategy found for contribution type: " + contributionType));
    }
}
