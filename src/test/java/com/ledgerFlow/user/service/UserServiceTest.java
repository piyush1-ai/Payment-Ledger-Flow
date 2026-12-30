package com.ledgerFlow.user.service;

import com.ledgerFlow.common.exception.BusinessException;
import com.ledgerFlow.user.dto.RegisterRequest;
import com.ledgerFlow.user.dto.UserResponse;
import com.ledgerFlow.user.entity.Role;
import com.ledgerFlow.user.entity.User;
import com.ledgerFlow.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)   // switches Mockito on
class UserServiceTest {

    @Mock
    private UserRepository userRepository;      // fake

    @Mock
    private PasswordEncoder passwordEncoder;    // fake

    @InjectMocks
    private UserService userService;            // real, with the fakes inside

    @Test
    void createUser_throwsConflict_whenEmailExists() {
        // Arrange
        RegisterRequest req = new RegisterRequest(
                "Test User", "test@example.com", "9876543210", "password123");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> userService.createUser(req))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertEquals("EMAIL_ALREADY_EXISTS", ex.getCode()));

        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_throwsConflict_whenPhoneNumberExists() {
        RegisterRequest req = new RegisterRequest(
                "Test User", "test@example",
                "9876543210", "password123");
        when(userRepository.existsByPhoneNumber("9876543210")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(req))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertEquals("NUMBER_ALREADY_EXISTS",ex.getCode()));

        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_successFul_registration() {
        RegisterRequest req = new RegisterRequest(
                "Test User", "test@example",
                "9876543210", "password123");
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));// return what was passed in
        // Act
        User saved = userService.createUser(req); // keep the return value
        // Assert
        assertEquals("hashed", saved.getPasswordHash());
        assertEquals(Role.USER,saved.getRole());
        assertEquals("9876543210",saved.getPhoneNumber());
        verify(userRepository).save(any(User.class));     // saved exactly once

    }
}

