package com.ledgerFlow.wallet.repository;

import com.ledgerFlow.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet,Long> {
}
