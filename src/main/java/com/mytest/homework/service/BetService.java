package com.mytest.homework.service;

import com.mytest.homework.data.dto.BetDto;

/**
 * Service interface for bet processing operations.
 * Follows Interface Segregation Principle by defining only bet-related operations.
 */
public interface BetService {

    /**
     * Processes a bet according to business requirements:
     * 1. Validates jackpot exists
     * 2. Calculates contribution using strategy pattern
     * 3. Saves bet to database
     * 4. Creates jackpot contribution record
     *
     * @param betDto the bet data to process
     * @throws JackpotException if jackpot doesn't exist
     */
    void processBet(BetDto betDto);
}
