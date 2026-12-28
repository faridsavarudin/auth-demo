package com.amprok.auth.repository;

import com.amprok.auth.model.Account;

import java.util.Optional;

/**
 * Port (outbound) untuk penyimpanan akun.
 * Implementasi konkret boleh in-memory, DB, dsb tanpa mengubah service.
 */
public interface AccountRepository {

    boolean existsByEmail(String email);

    Account save(String email, String passwordHash);

    Optional<Account> findByEmail(String email);

    void clear();
}
