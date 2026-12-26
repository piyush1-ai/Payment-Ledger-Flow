package com.ledgerFlow.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record RegisterRequest(

        @NotBlank
        @Size(max = 100, message = "name must be at most 100 chars")
        String fullName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
        String phoneNumber,

        @NotBlank
        @Size(min = 8, max = 72, message = "password must contains 8 to 72 chars")
        String password
) {
    // compact constructor: no ( ) after the name
    //A record builds its constructor automatically, and a compact constructor
    // lets you change the values just before they're saved.
    public RegisterRequest {
        fullName = fullName == null ? null : fullName.trim();
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
        phoneNumber = phoneNumber == null ? null : phoneNumber.trim();
    }
}
