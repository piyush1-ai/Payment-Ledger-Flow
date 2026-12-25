package com.ledgerFlow.user.repository;

import com.ledgerFlow.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository <User,Long> {

    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}
