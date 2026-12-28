package com.amprok.auth.service;

import com.amprok.auth.exception.DuplicateEmailException;
import com.amprok.auth.exception.InvalidCredentialsException;
import com.amprok.auth.model.Account;
import com.amprok.auth.repository.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountServiceImpl(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void register(String email, String password) {
        String normalizedEmail = normalize(email);
        if (accountRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("Email already registered.");
        }
        String passwordHash = passwordEncoder.encode(password);
        accountRepository.save(normalizedEmail, passwordHash);
    }

    @Override
    public Account login(String email, String password) {
        String normalizedEmail = normalize(email);
        Account account = accountRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));
        if (!passwordEncoder.matches(password, account.passwordHash())) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }
        return account;
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
