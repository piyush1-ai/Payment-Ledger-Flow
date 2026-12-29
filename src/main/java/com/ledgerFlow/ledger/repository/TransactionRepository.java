package com.ledgerFlow.ledger.repository;

import com.ledgerFlow.ledger.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository <Transaction,Long>{

    @Query("select t from Transaction t where t.initiatorWalletId = :initiatorWalletId and t.idempotencyKey = :idempotencyKey")
    Optional<Transaction> findTransactionByInitiatorWalletIdAndIdempotencyKey(@Param("initiatorWalletId")
                                                             Long initiatorWalletId,
                                                             @Param("idempotencyKey")String idempotencyKey);
}
