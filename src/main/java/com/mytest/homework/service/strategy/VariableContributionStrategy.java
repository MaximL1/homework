package com.mytest.homework.service.strategy;

import com.mytest.homework.data.entity.Jackpot;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Variable percentage contribution strategy.
 * Contribution decreases as jackpot pool increases.
 */
@Component
public class VariableContributionStrategy implements ContributionStrategy {

    @Override
    public BigDecimal calculateContribution(Jackpot jackpot, BigDecimal betAmount) {
        // Variable contribution decreases as pool increases
        BigDecimal poolRatio = jackpot.getCurrentPoolValue()
                .divide(jackpot.getInitialPoolValue(), 4, RoundingMode.HALF_UP);
        BigDecimal decayFactor = BigDecimal.ONE.subtract(
                poolRatio.multiply(jackpot.getContributionDecayRate().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP))
        );
        BigDecimal adjustedPercentage = jackpot.getContributionPercentage().multiply(decayFactor);

        return betAmount.multiply(adjustedPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean supports(Jackpot.ContributionType contributionType) {
        return Jackpot.ContributionType.VARIABLE.equals(contributionType);
    }
}
