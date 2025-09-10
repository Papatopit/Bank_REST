package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.service.CardService;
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

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CardController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CardControllerTest.Config.class)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CardService cardService;

    @Test
    @DisplayName("POST /cards - create card returns 200")
    void createCard_success() throws Exception {
        CardCreateRequest req = new CardCreateRequest();
        req.setCardNumber("1234567890123456");
        req.setCardHolder("User");
        req.setUserId(UUID.randomUUID());

        CardResponse resp = new CardResponse();
        resp.setId(UUID.randomUUID());
        resp.setCardHolder("User");

        Mockito.when(cardService.createCard(any(CardCreateRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardHolder", is("User")));
    }

    @Test
    @DisplayName("GET /cards/user/{userId} - returns paged cards")
    void getUserCards_success() throws Exception {
        UUID userId = UUID.randomUUID();
        CardResponse card = new CardResponse();
        card.setId(UUID.randomUUID());
        Page<CardResponse> page = new PageImpl<>(List.of(card), PageRequest.of(0, 10), 1);

        Mockito.when(cardService.getUserCards(eq(userId), any())).thenReturn(page);

        mockMvc.perform(get("/cards/user/{userId}", userId))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /cards/{id}/block - returns card")
    void blockCard_success() throws Exception {
        UUID id = UUID.randomUUID();
        CardResponse card = new CardResponse();
        card.setId(id);

        Mockito.when(cardService.blockCard(id)).thenReturn(card);

        mockMvc.perform(patch("/cards/{id}/block", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.toString())));
    }

    @Test
    @DisplayName("PATCH /cards/{id}/activate - returns card")
    void activateCard_success() throws Exception {
        UUID id = UUID.randomUUID();
        CardResponse card = new CardResponse();
        card.setId(id);

        Mockito.when(cardService.activateCard(id)).thenReturn(card);

        mockMvc.perform(patch("/cards/{id}/activate", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.toString())));
    }

    @Test
    @DisplayName("DELETE /cards/{id} - returns 204")
    void deleteCard_success() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(delete("/cards/{id}", id))
                .andExpect(status().isNoContent());
    }

    @TestConfiguration
    class Config {
        @Bean
        CardService cardService() {
            return Mockito.mock(CardService.class);
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return Mockito.mock(JwtAuthenticationFilter.class);
        }
    }
}