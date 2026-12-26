package com.ledgerFlow.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        Long expiresInSeconds
) {}
