package com.ledgerFlow.user.controller;

import com.ledgerFlow.user.dto.UserResponse;
import com.ledgerFlow.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse get(Authentication authentication){
        return userService.getUser(authentication.getName());
    }
}
