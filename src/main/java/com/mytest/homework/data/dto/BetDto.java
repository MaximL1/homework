package com.mytest.homework.data.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BetDto {

    @NotNull(message = "betId must not be null")
    private UUID betId;

    @NotNull(message = "userId must not be null")
    private UUID userId;

    @NotNull(message = "jackpotId must not be null")
    private UUID jackpotId;

    @NotNull(message = "amount must not be null")
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    private BigDecimal amount;
}
