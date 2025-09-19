package com.mytest.homework.service.strategy;

import com.mytest.homework.data.entity.Jackpot;
import java.math.BigDecimal;

/**
 * Strategy pattern for different contribution calculation methods.
 */
public interface ContributionStrategy {
    BigDecimal calculateContribution(Jackpot jackpot, BigDecimal betAmount);
    boolean supports(Jackpot.ContributionType contributionType);
}
