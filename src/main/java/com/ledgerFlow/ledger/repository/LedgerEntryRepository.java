package com.ledgerFlow.ledger.repository;

import com.ledgerFlow.ledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository <LedgerEntry,Long>{
}
