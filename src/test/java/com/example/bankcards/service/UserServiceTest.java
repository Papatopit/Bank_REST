package com.example.bankcards.service;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private org.springframework.context.MessageSource messageSource;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("loadUserByUsername - returns user when found")
    void loadUserByUsername_found() {
        User user = User.builder().email("user@bank.com").role(Role.USER).build();
        when(userRepository.findByEmail("user@bank.com")).thenReturn(Optional.of(user));

        assertNotNull(userService.loadUserByUsername("user@bank.com"));
    }

    @Test
    @DisplayName("loadUserByUsername - throws when not found")
    void loadUserByUsername_notFound() {
        when(userRepository.findByEmail("missing@bank.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("missing@bank.com"));
    }

    @Test
    @DisplayName("getUserById - throws when not found")
    void getUserById_notFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        when(messageSource.getMessage(any(), any(), any())).thenReturn("Пользователь не найден");
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(id));
    }

    @Test
    @DisplayName("updateUserPassword - encodes and saves")
    void updateUserPassword_encodesAndSaves() {
        UUID id = UUID.randomUUID();
        User existing = User.builder().id(id).email("user@bank.com").password("old").role(Role.USER).build();
        when(userRepository.findById(id)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newpass")).thenReturn("ENC(newpass)");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.updateUserPassword(id, "newpass");

        assertEquals("ENC(newpass)", saved.getPassword());
        verify(userRepository, times(1)).save(any(User.class));
    }
}