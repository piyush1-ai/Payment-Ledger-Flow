package com.ledgerFlow.ledger.entity;

import com.ledgerFlow.wallet.entity.Wallet;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ledger_entries")
@Getter
@RequiredArgsConstructor
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(updatable = false,length = 20)
    private Direction direction;

    @Column(precision =19,scale = 4,nullable = false,updatable = false)
    private BigDecimal amount;

    @ManyToOne(fetch =FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "transaction_id",nullable = false
    )
    private Transaction transaction;

    @ManyToOne(fetch =FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "wallet_id",nullable = false
    )
    private Wallet wallet;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public LedgerEntry(BigDecimal amount,Transaction transaction ,Wallet wallet
    , Direction direction) {
        this.amount = amount;
        this.transaction = transaction;
        this.wallet = wallet;
        this.direction = direction;
    }
}

