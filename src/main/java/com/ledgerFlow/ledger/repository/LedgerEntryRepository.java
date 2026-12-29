package com.ledgerFlow.ledger.repository;

import com.ledgerFlow.ledger.entity.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository <LedgerEntry,Long>{

    boolean existsByTransactionIdAndWalletId(Long transactionId, Long walletId);
    Page<LedgerEntry> findByWalletId(Long walletId, Pageable pageable);
}
