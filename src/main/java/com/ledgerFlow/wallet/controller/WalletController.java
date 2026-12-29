package com.ledgerFlow.wallet.controller;

import com.ledgerFlow.wallet.dto.AddMoneyRequest;
import com.ledgerFlow.wallet.dto.TransferRequest;
import com.ledgerFlow.wallet.dto.WalletResponse;
import com.ledgerFlow.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/wallets")
public class WalletController {
    private final WalletService walletService;

    @GetMapping("/me")
    public WalletResponse getMyWallet(Authentication authentication) {
        return walletService.getMyWallet(authentication.getName());
    }

    @PostMapping("/me/add-money")
    public WalletResponse addMoney(Authentication authentication,
                                   @Valid @RequestBody AddMoneyRequest request) {
        return walletService.addMoney(authentication.getName(), request.amount());
    }

    @PostMapping("/me/transfer")
    public WalletResponse transfer(Authentication authentication,
                                   @RequestHeader("Idempotency-key")String idempotencyKey,
                                   @Valid @RequestBody TransferRequest request ){
        return walletService.transfer(authentication.getName(), request.recipientPhone(), request.amount(),idempotencyKey);
    }
}
