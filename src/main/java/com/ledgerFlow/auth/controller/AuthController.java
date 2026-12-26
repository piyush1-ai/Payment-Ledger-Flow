package com.ledgerFlow.auth.controller;

import com.ledgerFlow.auth.dto.LoginRequest;
import com.ledgerFlow.auth.dto.LoginResponse;
import com.ledgerFlow.auth.service.AuthService;
import com.ledgerFlow.user.dto.RegisterRequest;
import com.ledgerFlow.user.dto.UserResponse;
import com.ledgerFlow.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
     public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req){
         return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
     }
     @PostMapping("/login")
     public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req){
        return  ResponseEntity.status(HttpStatus.OK).body(authService.login(req));
     }
}

