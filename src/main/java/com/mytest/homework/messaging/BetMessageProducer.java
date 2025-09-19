package com.mytest.homework.messaging;

import com.mytest.homework.data.dto.BetDto;

/**
 * Interface for sending bet messages to Kafka.
 * Follows Interface Segregation Principle by defining only producer-related operations.
 */
public interface BetMessageProducer {

    /**
     * Sends a bet to the Kafka topic
     * @param betDto the bet data to send
     */
    void sendToKafka(BetDto betDto);
}
