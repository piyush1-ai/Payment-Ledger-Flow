package com.ledgerFlow.ledger.repository;

import com.ledgerFlow.ledger.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository <Transaction,Long>{

}
