package com.ledgerFlow.auth.service;

import com.ledgerFlow.user.dto.RegisterRequest;
import com.ledgerFlow.user.dto.UserResponse;
import com.ledgerFlow.user.entity.User;
import com.ledgerFlow.user.service.UserService;
import com.ledgerFlow.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final WalletService walletService;


    @Transactional
    public UserResponse register(RegisterRequest req){
        User user = userService.createUser(req);
        walletService.createWallet(user);
        return new UserResponse(user.getId(),user.getFullName(),
                user.getEmail(),user.getPhoneNumber());
    }
}
