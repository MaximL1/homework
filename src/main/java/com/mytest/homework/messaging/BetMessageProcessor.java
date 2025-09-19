package com.mytest.homework.messaging;

import com.mytest.homework.data.dto.BetDto;

/**
 * Interface for processing bet messages.
 * Follows Single Responsibility Principle by defining only processing operations.
 */
public interface BetMessageProcessor {

    /**
     * Processes a received bet message
     * @param betDto the bet data to process
     */
    void processBet(BetDto betDto);
}
