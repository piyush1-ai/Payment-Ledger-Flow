package com.ledgerFlow.wallet.service;

import com.ledgerFlow.common.exception.BusinessException;
import com.ledgerFlow.user.entity.User;
import com.ledgerFlow.wallet.dto.WalletResponse;
import com.ledgerFlow.wallet.entity.Wallet;
import com.ledgerFlow.wallet.entity.WalletStatus;
import com.ledgerFlow.wallet.entity.WalletType;
import com.ledgerFlow.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;

    @Transactional
    public Wallet createWallet(User user){

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setType(WalletType.USER);
        wallet.setStatus(WalletStatus.ACTIVE);
        wallet.setBalance(BigDecimal.ZERO);
       return   walletRepository.save(wallet);
    }

    @Transactional(readOnly = true)
    public WalletResponse getMyWallet(String email){
         Wallet wallet = walletRepository.findByUserEmail(email)
                 .orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","Wallet not found"));
         return  WalletResponse.from(wallet);
    }

}
