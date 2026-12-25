package com.ledgerFlow.user.dto;

public record UserResponse(
        Long id, String fullName , String email , String phoneNumber
) {}
