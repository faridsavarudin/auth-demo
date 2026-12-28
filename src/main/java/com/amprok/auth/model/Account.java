package com.amprok.auth.model;

public record Account(Long id, String email, String passwordHash) {
}
