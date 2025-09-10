package com.example.bankcards.controller;

import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(TransactionControllerTest.Config.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("POST /transactions/transfer - returns transaction")
    void transfer_success() throws Exception {
        TransferRequest req = new TransferRequest();
        req.setFromCardId(UUID.randomUUID());
        req.setToCardId(UUID.randomUUID());
        req.setAmount(BigDecimal.TEN);

        TransactionResponse resp = new TransactionResponse();
        resp.setAmount(BigDecimal.TEN);

        Mockito.when(transactionService.transferBetweenOwnCards(Mockito.any(TransferRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /transactions/user/{userId} - returns page")
    void getUserTransactions_success() throws Exception {
        UUID userId = UUID.randomUUID();
        Page<TransactionResponse> page = new PageImpl<>(List.of(new TransactionResponse()), PageRequest.of(0, 10), 1);

        Mockito.when(transactionService.getUserTransactions(Mockito.eq(userId), Mockito.any())).thenReturn(page);

        mockMvc.perform(get("/transactions/user/{userId}", userId))
                .andExpect(status().isOk());
    }

    @TestConfiguration
    class Config {
        @Bean
        TransactionService transactionService() {
            return Mockito.mock(TransactionService.class);
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return Mockito.mock(JwtAuthenticationFilter.class);
        }
    }
}