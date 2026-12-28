package com.amprok.auth.repository;

import com.amprok.auth.model.Account;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    @Override
    public boolean existsByEmail(String email) {
        return store.containsKey(email);
    }

    @Override
    public Account save(String email, String passwordHash) {
        Account account = new Account(idSequence.incrementAndGet(), email, passwordHash);
        store.put(email, account);
        return account;
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return Optional.ofNullable(store.get(email));
    }

    @Override
    public void clear() {
        store.clear();
        idSequence.set(0);
    }
}
