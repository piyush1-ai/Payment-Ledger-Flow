package com.ledgerFlow.wallet.dto;

import com.ledgerFlow.wallet.entity.Wallet;
import com.ledgerFlow.wallet.entity.WalletStatus;

import java.math.BigDecimal;

public record WalletResponse(Long id,
                             BigDecimal balance,
                             WalletStatus status) {
    public static WalletResponse from(Wallet wallet){
        return new WalletResponse(wallet.getId(),wallet.getBalance(),wallet.getStatus());
    }
}
