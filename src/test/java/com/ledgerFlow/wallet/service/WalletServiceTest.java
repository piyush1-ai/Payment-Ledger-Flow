package com.ledgerFlow.wallet.service;

import com.ledgerFlow.common.exception.BusinessException;
import com.ledgerFlow.ledger.entity.LedgerEntry;
import com.ledgerFlow.ledger.entity.Transaction;
import com.ledgerFlow.ledger.entity.TransactionType;
import com.ledgerFlow.ledger.repository.LedgerEntryRepository;
import com.ledgerFlow.ledger.repository.TransactionRepository;
import com.ledgerFlow.wallet.entity.Wallet;
import com.ledgerFlow.wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    private static final String EMAIL = "sender@example.com";
    private static final String PHONE = "9876543210";

    @Mock
    private WalletRepository walletRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @InjectMocks
    private WalletService walletService;

    private Wallet sender;
    private Wallet recipient;

    // helper: a real Wallet object , not a mock

    private Wallet wallet(Long id, String balance) {
        Wallet wallet = new Wallet();
        wallet.setId(id);
        wallet.setBalance(new BigDecimal(balance));
        return wallet;
    }

    // helper: script the lookups for sender (id 1) and recipient (id 2)
    private void givenTwoWallets(String senderBalance) {
        sender = wallet(1L, senderBalance);
        recipient = wallet(2L, "0");
        when(walletRepository.findWalletIdByUserEmail(EMAIL)).thenReturn(Optional.of(1L));
        when(walletRepository.findWalletIdByUserPhoneNumber(PHONE)).thenReturn(Optional.of(2L));
        when(walletRepository.findForUpdateById(1L)).thenReturn(Optional.of(sender));
        when(walletRepository.findForUpdateById(2L)).thenReturn(Optional.of(recipient));
    }

    @Test
    void transfer_movesMoney_whenBalanceIsEnough() {
        givenTwoWallets("1000");

        walletService.transfer(EMAIL, PHONE, new BigDecimal("300"), "key-1");

        assertThat(sender.getBalance()).isEqualByComparingTo("700");
        assertThat(recipient.getBalance()).isEqualByComparingTo("300");
        verify(ledgerEntryRepository, times(2)).save(any(LedgerEntry.class));
    }

    @Test
    void transfer_throwsLowBalance_whenBalanceISNotEnough() {
        givenTwoWallets("100");

        assertThatThrownBy(() ->
                walletService.transfer(EMAIL, PHONE, new BigDecimal("300"), "key-1"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertEquals("LOW_BALANCE", ex.getCode()));
        assertThat(sender.getBalance()).isEqualByComparingTo("100");
        assertThat(recipient.getBalance()).isEqualByComparingTo("0");
        verify(transactionRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transfer_throwSelfTransfer_whenRecipientIsSender() {
        when(walletRepository.findWalletIdByUserEmail(EMAIL)).thenReturn(Optional.of(1L));
        when(walletRepository.findWalletIdByUserPhoneNumber(PHONE)).thenReturn(Optional.of(1L));
        assertThatThrownBy(() ->
                walletService.transfer(EMAIL, PHONE, new BigDecimal("100"), "key-1"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertEquals("SELF_TRANSFER", ex.getCode()));

        verify(walletRepository, never()).findForUpdateById(any());
        verify(walletRepository,never()).save(any());
    }

    @Test
    void transfer_movesNoMoney_whenSameRequestIsRetried(){
        givenTwoWallets("1000");
        Transaction previous = new Transaction(
                TransactionType.TRANSFER,new BigDecimal("300"),"key-1",1L);
        when(transactionRepository.findTransactionByInitiatorWalletIdAndIdempotencyKey(1L,"key-1"))
                .thenReturn(Optional.of(previous));
        when(ledgerEntryRepository.existsByTransactionIdAndWalletId(any(),eq(2L)))
                .thenReturn(true);
        walletService.transfer(EMAIL, PHONE, new BigDecimal("300"), "key-1");
        assertThat(sender.getBalance()).isEqualByComparingTo("1000");
        assertThat(recipient.getBalance()).isEqualByComparingTo("0");
        verify(transactionRepository, never()).save(any());
        verify(ledgerEntryRepository, never()).save(any());
    }

}

