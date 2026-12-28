package com.ledgerFlow.wallet.repository;

import com.ledgerFlow.wallet.entity.Wallet;
import com.ledgerFlow.wallet.entity.WalletType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet,Long> {
    Optional<Wallet> findByUserEmail(String email);

    //A pessimistic lock makes the second request wait until the first one finishes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.user.email = :email" )
    Optional<Wallet> findForUpdateByUserEmail(@Param("email")String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.type = :type")
    Optional<Wallet> findForUpdateByType(@Param("type")WalletType type);

    @Query("select w.id from Wallet w where w.user.email = :email")
    Optional<Long> findWalletIdByUserEmail(@Param("email")String email);

    @Query("select w.id from Wallet w where w.user.phoneNumber = :phoneNumber")
    Optional<Long> findWalletIdByUserPhoneNumber(@Param("phoneNumber")String phoneNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.id = :id")
    Optional<Wallet> findForUpdateById(@Param("id")Long id);

}
