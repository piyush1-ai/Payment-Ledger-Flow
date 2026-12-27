package com.ledgerFlow.wallet.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AddMoneyRequest(
        @NotNull
        @DecimalMin("1.00")
        @DecimalMax("100000.00")
        @Digits(integer = 6,fraction = 2)
        BigDecimal amount
) {
}
