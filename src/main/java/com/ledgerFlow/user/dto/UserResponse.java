package com.ledgerFlow.user.dto;

import com.ledgerFlow.user.entity.User;

public record UserResponse(
        Long id, String fullName, String email, String phoneNumber
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(),
                user.getEmail(), user.getPhoneNumber());
    }
}
/*
User is your database object and contains passwordHash.
 UserResponse is what you send back, without it. Copying from one
 to the other is called mapping.
You wrote that copy twice, in register and in getUser:
new UserResponse(user.getId(), user.getFullName(),
        user.getEmail(), user.getPhoneNumber());
If you add a field later, you must change both places. Instead, let UserResponse build itself:
static means you call it on UserResponse itself, without creating an object first:
*/
