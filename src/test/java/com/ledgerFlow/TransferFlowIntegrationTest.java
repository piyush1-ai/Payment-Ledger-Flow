package com.ledgerFlow;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransferFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void transfer_movesMoneyOnlyOnce_whenRetried() throws Exception {
        String recipientPhone = newPhone();
        String sender = registerAndLogin(newEmail(), newPhone());
        String recipient = registerAndLogin(newEmail(), recipientPhone);
        addMoney(sender, 1000);

        String key = UUID.randomUUID().toString();
        for (int i = 0; i < 2; i++) {          // same request twice
            transfer(sender, recipientPhone, 300, key)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.balance").value(700.0));
        }

        assertBalance(recipient, 300.0);
    }

    @Test
    void transfer_returns400_whenLowBalance() throws Exception {
        String recipientPhone = newPhone();
        String sender = registerAndLogin(newEmail(), newPhone());
        String recipient = registerAndLogin(newEmail(), recipientPhone);
        addMoney(sender, 1000);

        transfer(sender, recipientPhone, 1500, UUID.randomUUID().toString())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("LOW_BALANCE"));

        assertBalance(sender, 1000.0);
        assertBalance(recipient, 0.0);
    }

    @Test
    void getWallet_returns401_withoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/me"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- helpers ----------

    private String newEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    private String newPhone() {
        return "9" + String.format("%09d",
                ThreadLocalRandom.current().nextInt(1_000_000_000));
    }

    private String registerAndLogin(String email, String phone) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName": "Test User", "email": "%s",
                                 "phoneNumber": "%s", "password": "password123"}
                                """.formatted(email, phone)))
                .andExpect(status().isCreated());

        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "password123"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(body, "$.accessToken");
        return "Bearer " + token;
    }

    private void addMoney(String auth, int amount) throws Exception {
        mockMvc.perform(post("/api/v1/wallets/me/add-money")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": %d}".formatted(amount)))
                .andExpect(status().isOk());
    }

    private ResultActions transfer(String auth, String phone, int amount, String key)
            throws Exception {
        return mockMvc.perform(post("/api/v1/wallets/me/transfer")
                .header("Authorization", auth)
                .header("Idempotency-key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"amount": %d, "recipientPhone": "%s"}
                        """.formatted(amount, phone)));
    }

    private void assertBalance(String auth, double expected) throws Exception {
        mockMvc.perform(get("/api/v1/wallets/me").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(expected));
    }
}