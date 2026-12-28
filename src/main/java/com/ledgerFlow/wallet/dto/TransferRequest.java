package com.ledgerFlow.wallet.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull
        @DecimalMin("1.00")
        @DecimalMax("100000.00")
        @Digits(integer = 6,fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
        String recipientPhone
) {}
