package com.mytest.homework.service;

import com.mytest.homework.data.dto.BetDto;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Service interface for jackpot operations.
 * Follows Interface Segregation Principle by defining only jackpot-related operations.
 */
public interface JackpotService {

    /**
     * Processes jackpot contribution for a bet
     * @param betDto the bet data to process
     */
    void processJackpotContribution(BetDto betDto);

    /**
     * Evaluates if a bet wins the jackpot reward
     * @param betId the bet ID to evaluate
     * @return the reward amount if won, null if no reward
     */
    BigDecimal evaluateJackpotReward(UUID betId);
}
