package com.mytest.homework.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Response DTO for bet publishing operations.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BetPublishResponse {

    private UUID betId;
    private boolean success;
    private String message;

    public static BetPublishResponse success(UUID betId) {
        return new BetPublishResponse(betId, true, "Bet published successfully");
    }

    public static BetPublishResponse failure(UUID betId, String errorMessage) {
        return new BetPublishResponse(betId, false, errorMessage);
    }
}
