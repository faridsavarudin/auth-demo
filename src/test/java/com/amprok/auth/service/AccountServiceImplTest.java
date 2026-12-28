package com.amprok.auth.service;

import com.amprok.auth.exception.DuplicateEmailException;
import com.amprok.auth.exception.InvalidCredentialsException;
import com.amprok.auth.model.Account;
import com.amprok.auth.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    private AccountServiceImpl accountService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        accountService = new AccountServiceImpl(accountRepository, passwordEncoder);
    }

    @Test
    void register_encodesPasswordAndSaves() {
        when(accountRepository.existsByEmail("test@example.com")).thenReturn(false);

        accountService.register("Test@Example.com", "mypassword");

        verify(accountRepository).save(
                org.mockito.ArgumentMatchers.eq("test@example.com"),
                anyString());
    }

    @Test
    void register_doesNotStorePlainPassword() {
        when(accountRepository.existsByEmail("test@example.com")).thenReturn(false);

        accountService.register("test@example.com", "mypassword");

        verify(accountRepository).save(
                org.mockito.ArgumentMatchers.eq("test@example.com"),
                org.mockito.ArgumentMatchers.argThat(hash -> !hash.equals("mypassword") && hash.startsWith("$2")));
    }

    @Test
    void register_duplicateEmail_throws() {
        when(accountRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> accountService.register("test@example.com", "mypassword"))
                .isInstanceOf(DuplicateEmailException.class);

        verify(accountRepository, never()).save(anyString(), anyString());
    }

    @Test
    void login_validCredentials_returnsAccount() {
        String hash = passwordEncoder.encode("mypassword");
        Account account = new Account(1L, "test@example.com", hash);
        when(accountRepository.findByEmail("test@example.com")).thenReturn(Optional.of(account));

        Account result = accountService.login("Test@Example.com", "mypassword");

        assertThat(result.email()).isEqualTo("test@example.com");
    }

    @Test
    void login_wrongPassword_throws() {
        String hash = passwordEncoder.encode("mypassword");
        Account account = new Account(1L, "test@example.com", hash);
        when(accountRepository.findByEmail("test@example.com")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> accountService.login("test@example.com", "wrongpass"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_unknownEmail_throws() {
        when(accountRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.login("nobody@example.com", "mypassword"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
