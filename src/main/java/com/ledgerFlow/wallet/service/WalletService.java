package com.ledgerFlow.wallet.service;

import com.ledgerFlow.user.entity.User;
import com.ledgerFlow.user.repository.UserRepository;
import com.ledgerFlow.wallet.entity.Wallet;
import com.ledgerFlow.wallet.entity.WalletStatus;
import com.ledgerFlow.wallet.entity.WalletType;
import com.ledgerFlow.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;
    private final UserRepository user;

    @Transactional
    public Wallet createWallet(User user){

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setType(WalletType.USER);
        wallet.setStatus(WalletStatus.ACTIVE);
        wallet.setBalance(BigDecimal.ZERO);
       return   walletRepository.save(wallet);
    }

}
