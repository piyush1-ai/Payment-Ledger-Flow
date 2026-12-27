package com.ledgerFlow.wallet.controller;

import com.ledgerFlow.wallet.dto.WalletResponse;
import com.ledgerFlow.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/wallets")
public class WalletController {
    private final WalletService walletService;

    @GetMapping("/me")
    public WalletResponse getMyWallet(Authentication authentication){
        return walletService.getMyWallet(authentication.getName());
    }
}
