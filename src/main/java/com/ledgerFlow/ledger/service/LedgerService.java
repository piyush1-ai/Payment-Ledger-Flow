package com.ledgerFlow.ledger.service;

import com.ledgerFlow.common.exception.BusinessException;
import com.ledgerFlow.ledger.dto.TransactionHistoryResponse;
import com.ledgerFlow.ledger.repository.LedgerEntryRepository;
import com.ledgerFlow.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final LedgerEntryRepository ledgerEntryRepository;
    private final WalletRepository walletRepository;
    private static final int MAX_PAGE_SIZE = 50;


    @Transactional(readOnly = true)
     public Page<TransactionHistoryResponse> getHistory(String email, int page, int size){
         if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
             throw new BusinessException(HttpStatus.BAD_REQUEST,"INVALID_PAGINATION",
                     "page must be >= 0 and size must be between 1 and " + MAX_PAGE_SIZE);
         }
         Long walletId = walletRepository.findWalletIdByUserEmail(email)
                 .orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND"," Wallet not found"));

         Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return ledgerEntryRepository.findByWalletId(walletId,pageable)
                .map(TransactionHistoryResponse::from);

     }
}
