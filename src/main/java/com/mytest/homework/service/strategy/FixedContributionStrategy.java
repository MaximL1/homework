package com.mytest.homework.service.strategy;

import com.mytest.homework.data.entity.Jackpot;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Fixed percentage contribution strategy.
 */
@Component
public class FixedContributionStrategy implements ContributionStrategy {

    @Override
    public BigDecimal calculateContribution(Jackpot jackpot, BigDecimal betAmount) {
        return betAmount.multiply(jackpot.getContributionPercentage())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean supports(Jackpot.ContributionType contributionType) {
        return Jackpot.ContributionType.FIXED.equals(contributionType);
    }
}
