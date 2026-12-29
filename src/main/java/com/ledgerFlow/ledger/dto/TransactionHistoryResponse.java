package com.ledgerFlow.ledger.dto;

import com.ledgerFlow.ledger.entity.Direction;
import com.ledgerFlow.ledger.entity.LedgerEntry;
import com.ledgerFlow.ledger.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionHistoryResponse(
        Long transactionId,
        TransactionType type,
        Direction direction,
        BigDecimal amount,
        LocalDateTime createdAt

) {
    public  static TransactionHistoryResponse from(LedgerEntry entry) {
       return new TransactionHistoryResponse(
               entry.getTransaction().getId(),
               entry.getTransaction().getType(),
               entry.getDirection(),
               entry.getAmount(),
               entry.getCreatedAt()
       );
    }
}
