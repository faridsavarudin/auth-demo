package com.amprok.auth.repository;

import com.amprok.auth.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryAccountRepositoryTest {

    private InMemoryAccountRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAccountRepository();
    }

    @Test
    void saveThenFindByEmail_returnsAccount() {
        repository.save("test@example.com", "hashed");

        Optional<Account> found = repository.findByEmail("test@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().email()).isEqualTo("test@example.com");
        assertThat(found.get().passwordHash()).isEqualTo("hashed");
    }

    @Test
    void existsByEmail_trueAfterSave() {
        assertThat(repository.existsByEmail("test@example.com")).isFalse();

        repository.save("test@example.com", "hashed");

        assertThat(repository.existsByEmail("test@example.com")).isTrue();
    }

    @Test
    void clear_removesAll() {
        repository.save("test@example.com", "hashed");

        repository.clear();

        assertThat(repository.existsByEmail("test@example.com")).isFalse();
        assertThat(repository.findByEmail("test@example.com")).isEmpty();
    }
}
