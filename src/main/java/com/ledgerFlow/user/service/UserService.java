package com.ledgerFlow.user.service;

import com.ledgerFlow.common.exception.DuplicateResourceException;
import com.ledgerFlow.user.dto.RegisterRequest;
import com.ledgerFlow.user.dto.UserResponse;
import com.ledgerFlow.user.entity.Role;
import com.ledgerFlow.user.entity.User;
import com.ledgerFlow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @Transactional
    public User createUser(RegisterRequest req){
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)){
            throw new DuplicateResourceException(HttpStatus.CONFLICT,
                    "EMAIL_ALREADY_EXISTS","Email already registered");
        }
        String phoneNumber = req.phoneNumber().trim();
        if (userRepository.existsByPhoneNumber(phoneNumber)){
            throw new DuplicateResourceException(HttpStatus.CONFLICT,
                    "NUMBER_ALREADY_EXISTS","Mobile number already registered");
        }
        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(Role.USER);
        return userRepository.save(user);
    }
}
