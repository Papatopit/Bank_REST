package com.example.bankcards.controller;

import com.example.bankcards.dto.UserCreateRequest;
import com.example.bankcards.dto.UserUpdateRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.security.PasswordUpdateRequest;
import com.example.bankcards.service.UserService;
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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UserControllerTest.Config.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("POST /users - create user returns 200")
    void createUser_success() throws Exception {
        UserCreateRequest req = new UserCreateRequest();
        req.setEmail("new@bank.com");
        req.setPassword("password");
        req.setFirstName("New");
        req.setLastName("User");
        req.setRole(Role.USER);

        User created = User.builder()
                .id(UUID.randomUUID())
                .email("new@bank.com")
                .firstName("New")
                .lastName("User")
                .role(Role.USER)
                .build();

        Mockito.when(userService.createUser(any(User.class))).thenReturn(created);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("new@bank.com")))
                .andExpect(jsonPath("$.firstName", is("New")));
    }

    @Test
    @DisplayName("PATCH /users/{id}/password - updates password and returns 204")
    void updatePassword_success() throws Exception {
        UUID userId = UUID.randomUUID();
        PasswordUpdateRequest req = new PasswordUpdateRequest();
        req.setCurrentPassword("old");
        req.setNewPassword("new");

        User principal = User.builder().id(userId).email("u@b.com").role(Role.USER).password("ENC").build();

        Mockito.when(userService.loadUserByUsername("u@b.com")).thenReturn(principal);
        Mockito.when(passwordEncoder.matches(eq("old"), any())).thenReturn(true);

        mockMvc.perform(patch("/users/{userId}/password", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req))
                        .requestAttr("org.springframework.security.core.annotation.AuthenticationPrincipal", principal))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("PUT /users/{id} - update user returns 200")
    void updateUser_success() throws Exception {
        UUID userId = UUID.randomUUID();
        UserUpdateRequest req = new UserUpdateRequest();
        req.setEmail("upd@bank.com");
        req.setFirstName("Upd");
        req.setLastName("User");
        req.setRole(Role.ADMIN);

        User updated = User.builder().id(userId).email("upd@bank.com").firstName("Upd").lastName("User").role(Role.ADMIN).build();
        Mockito.when(userService.updateUser(eq(userId), any(User.class))).thenReturn(updated);

        mockMvc.perform(put("/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("upd@bank.com")))
                .andExpect(jsonPath("$.role", is("ADMIN")));
    }

    @TestConfiguration
    class Config {
        @Bean
        UserService userService() {
            return Mockito.mock(UserService.class);
        }

        @Bean
        PasswordEncoder passwordEncoder() {
            return Mockito.mock(PasswordEncoder.class);
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return Mockito.mock(JwtAuthenticationFilter.class);
        }
    }
}