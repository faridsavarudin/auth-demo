package com.amprok.auth.controller;

import com.amprok.auth.dto.CredentialsRequest;
import com.amprok.auth.service.AccountService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
public class AuthController {

    private final AccountService accountService;
    private final Validator validator;

    public AuthController(AccountService accountService, Validator validator) {
        this.accountService = accountService;
        this.validator = validator;
    }

    @GetMapping("/")
    public ResponseEntity<String> home() {
        return ResponseEntity.ok("Auth service running. Use POST /register and POST /login.");
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> registerJson(@Valid @RequestBody CredentialsRequest request) {
        return register(request.email(), request.password());
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> registerForm(@RequestParam String email, @RequestParam String password) {
        validate(email, password);
        return register(email, password);
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> loginJson(@Valid @RequestBody CredentialsRequest request) {
        return login(request.email(), request.password());
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> loginForm(@RequestParam String email, @RequestParam String password) {
        validate(email, password);
        return login(email, password);
    }

    private ResponseEntity<String> register(String email, String password) {
        accountService.register(email, password);
        return ResponseEntity.ok("User registered successfully.");
    }

    private ResponseEntity<String> login(String email, String password) {
        accountService.login(email, password);
        return ResponseEntity.ok("Login successful");
    }

    private void validate(String email, String password) {
        var violations = validator.validate(new CredentialsRequest(email, password));
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(Set.copyOf(violations));
        }
    }
}
