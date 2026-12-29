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
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    @Transactional
    public Wallet createWallet(User user) {

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setType(WalletType.USER);
        wallet.setStatus(WalletStatus.ACTIVE);
        wallet.setBalance(BigDecimal.ZERO);
        return walletRepository.save(wallet);
    }

    @Transactional(readOnly = true)
    public WalletResponse getMyWallet(String email) {
        Wallet wallet = walletRepository.findByUserEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "WALLET_NOT_FOUND", "Wallet not found"));
        return WalletResponse.from(wallet);
    }

    @Transactional
    public WalletResponse addMoney(String email, BigDecimal amount) {

        // 1. load and lock both wallets , System First
        Wallet system = walletRepository.findForUpdateByType(WalletType.SYSTEM)
                .orElseThrow(() -> new IllegalStateException("System wallet missing"));
        Wallet wallet = walletRepository.findForUpdateByUserEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "WALLET_NOT_FOUND", "Wallet not found"));

        // check it can receive money
        if (wallet.getStatus() != WalletStatus.ACTIVE)
            throw new BusinessException(HttpStatus.FORBIDDEN, "WALLET_NOT_ACTIVE", "wallet is frozen");

        // move the money
        system.setBalance(system.getBalance().subtract(amount));
        wallet.setBalance(wallet.getBalance().add(amount));

        // record the event
        Transaction tx = transactionRepository.save(
                new Transaction(TransactionType.ADD_MONEY, amount));

        // record both sides
        ledgerEntryRepository.save(new LedgerEntry(amount, tx, system, Direction.DEBIT));
        ledgerEntryRepository.save(new LedgerEntry(amount, tx, wallet, Direction.CREDIT));

        // return the new balance
        return WalletResponse.from(wallet);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WalletResponse transfer(String email, String recipientPhone,
                                   BigDecimal amount, String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 64)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", " Idempotency-Key is missing or too long");

        // . find sender wallet id and recipient wallet id
        Long senderWalletId = walletRepository.findWalletIdByUserEmail(email)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", " wallet not found"));

        Long recipientWalletId = walletRepository.findWalletIdByUserPhoneNumber(recipientPhone)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", " recipient phone number not found"));

        // reject sending to yourself
        if (Objects.equals(senderWalletId, recipientWalletId))
            throw new BusinessException(HttpStatus.BAD_REQUEST, "SELF_TRANSFER", " Cannot transfer to same account");

        // . Lock in ascending ID order to prevent deadlocks
        Long firstId = Math.min(senderWalletId, recipientWalletId);
        Long secondId = Math.max(senderWalletId, recipientWalletId);

        Wallet first = walletRepository.findForUpdateById(firstId)
                .orElseThrow(() -> new IllegalStateException("Wallet missing"));
        Wallet second = walletRepository.findForUpdateById(secondId)
                .orElseThrow(() -> new IllegalStateException("Wallet missing"));

        // 3. Map locked rows back to sender and recipient
        Wallet sender = first.getId().equals(senderWalletId) ? first : second;

        Wallet recipient = first.getId().equals(recipientWalletId) ? first : second;

        // look up
        Optional<Transaction> existing = transactionRepository
                .findTransactionByInitiatorWalletIdAndIdempotencyKey(senderWalletId, idempotencyKey);
        if (existing.isPresent()) {
            // if previous amount is different from this amount -> throw
            Transaction previous = existing.get();

            boolean differentAmount = previous.getAmount().compareTo(amount)!=0;
            boolean differentRecipient = !ledgerEntryRepository.existsByTransactionIdAndWalletId(previous.getId(),recipientWalletId);

            if (differentAmount || differentRecipient){
                throw new BusinessException(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED",
                        " This key was already used for a different amount");
            }
            // real retry : move no money
            return WalletResponse.from(sender);
        }

        // validate : sender active , recipient active , sender has enough balance
        if (sender.getStatus() != WalletStatus.ACTIVE)
            throw new BusinessException(HttpStatus.FORBIDDEN, "ACCOUNT_IS_NOT_ACTIVE", "sender account is not active");

        if (recipient.getStatus() != WalletStatus.ACTIVE)
            throw new BusinessException(HttpStatus.FORBIDDEN, "ACCOUNT_IS_NOT_ACTIVE", " receiver account is not active");

        if (sender.getBalance().compareTo(amount) < 0)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "LOW_BALANCE", "Your balance is less than amount you want to transfer");

        // move the money
        sender.setBalance(sender.getBalance().subtract(amount));
        recipient.setBalance(recipient.getBalance().add(amount));

        // transfer record
        Transaction tx = transactionRepository.save(
                new Transaction(TransactionType.TRANSFER, amount, idempotencyKey, senderWalletId));

        // ledger record
        ledgerEntryRepository.save(new LedgerEntry(amount, tx, sender, Direction.DEBIT));
        ledgerEntryRepository.save(new LedgerEntry(amount, tx, recipient, Direction.CREDIT));

        return WalletResponse.from(sender);
    }
}
