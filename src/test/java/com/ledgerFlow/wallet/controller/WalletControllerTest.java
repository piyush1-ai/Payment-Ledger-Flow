package com.ledgerFlow.wallet.controller;

import com.ledgerFlow.common.exception.BusinessException;
import com.ledgerFlow.common.security.JwtService;
import com.ledgerFlow.wallet.dto.WalletResponse;
import com.ledgerFlow.wallet.entity.WalletStatus;
import com.ledgerFlow.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WalletController.class)
@AutoConfigureMockMvc(addFilters = false)   // skip security filters here
class WalletControllerTest {

    private static final String URL = "/api/v1/wallets/me/transfer";
    private static final String EMAIL = "sender@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WalletService walletService;
    // needed only so that JwtAuthenticationFilter can be created
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void transfer_returns200_andNewBalance() throws Exception {
        when(walletService.transfer(EMAIL, "9876543210", new BigDecimal("300"), "key-1"))
                .thenReturn(new WalletResponse(1L, new BigDecimal("700"), WalletStatus.ACTIVE));

        mockMvc.perform(post(URL)
                        .principal(new TestingAuthenticationToken(EMAIL, null))
                        .header("Idempotency-key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 300, "recipientPhone": "9876543210"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700));
    }

    @Test
    void transfer_returns400_whenPhoneIsInvalid() throws Exception {
        mockMvc.perform(post(URL)
                        .principal(new TestingAuthenticationToken(EMAIL, null))
                        .header("Idempotency-key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 300, "recipientPhone": "12345"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(walletService);   // the service was never reached
    }

    @Test
    void transfer_returns400_whenIdempotencyKeyIsMissing() throws Exception {
        mockMvc.perform(post(URL)
                        .principal(new TestingAuthenticationToken(EMAIL, null))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 300, "recipientPhone": "9876543210"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
        verifyNoInteractions(walletService);
    }

    @Test
    void transfer_return400_whenLowBalance() throws Exception {
        // Arrange: script the mock to reject the transfer
        when(walletService.transfer(any(),any(),any(),any()))
                .thenThrow(new BusinessException(HttpStatus.BAD_REQUEST,
                                "LOW_BALANCE","Low Balance"));

        // Act + assert
        mockMvc.perform(post(URL)
                        .principal(new TestingAuthenticationToken(EMAIL, null))
                        .header("Idempotency-key","key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 300, "recipientPhone": "9876543210"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("LOW_BALANCE"));
    }
}