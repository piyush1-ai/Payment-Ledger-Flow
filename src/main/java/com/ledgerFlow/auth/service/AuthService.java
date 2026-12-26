package com.ledgerFlow.auth.service;

import com.ledgerFlow.auth.dto.LoginRequest;
import com.ledgerFlow.auth.dto.LoginResponse;
import com.ledgerFlow.common.exception.ErrorResponse;
import com.ledgerFlow.common.security.JwtService;
import com.ledgerFlow.user.dto.RegisterRequest;
import com.ledgerFlow.user.dto.UserResponse;
import com.ledgerFlow.user.entity.User;
import com.ledgerFlow.user.repository.UserRepository;
import com.ledgerFlow.user.service.UserService;
import com.ledgerFlow.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class
AuthService {
    private final UserService userService;
    private final WalletService walletService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    @Transactional
    public UserResponse register(RegisterRequest req){
        User user = userService.createUser(req);
        walletService.createWallet(user);
        return new UserResponse(user.getId(),user.getFullName(),
                user.getEmail(),user.getPhoneNumber());
    }

    public LoginResponse login(LoginRequest req){
        String email = req.email().trim().toLowerCase();

        // throws AuthenticationException if the email or password is wrong
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email,req.password()));
        String token = jwtService.generateToken(email);
        return new LoginResponse(token,"Bearer", jwtService.getExpirationSeconds());
    }


}
