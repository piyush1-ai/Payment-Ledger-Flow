package com.ledgerFlow.wallet.service;

import com.ledgerFlow.common.exception.BusinessException;
import com.ledgerFlow.ledger.entity.Direction;
import com.ledgerFlow.ledger.entity.LedgerEntry;
import com.ledgerFlow.ledger.entity.Transaction;
import com.ledgerFlow.ledger.entity.TransactionType;
import com.ledgerFlow.ledger.repository.LedgerEntryRepository;
import com.ledgerFlow.ledger.repository.TransactionRepository;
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
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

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

    @Transactional
    public WalletResponse addMoney(String email , BigDecimal amount){

        // 1. load and lock both wallets , System First
        Wallet system = walletRepository.findForUpdateBYType(WalletType.SYSTEM)
                .orElseThrow(()->new IllegalStateException("System wallet missing"));
        Wallet wallet = walletRepository.findForUpdateUserEmail(email)
                .orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","Wallet not found"));

        // check it can receive money
        if (wallet.getStatus()!=WalletStatus.ACTIVE)
            throw new BusinessException(HttpStatus.FORBIDDEN,"WALLET_NOT_ACTIVE","wallet is frozen");

        // move the money
        system.setBalance(system.getBalance().subtract(amount));
        wallet.setBalance(wallet.getBalance().add(amount));

        // record the event
        Transaction tx = transactionRepository.save(
                new Transaction(TransactionType.ADD_MONEY,amount));

        // record both sides
        ledgerEntryRepository.save(new LedgerEntry(amount,tx,system, Direction.DEBIT));
        ledgerEntryRepository.save(new LedgerEntry(amount,tx,wallet, Direction.CREDIT));

        // return the new balance
        return WalletResponse.from(wallet);
    }
}
