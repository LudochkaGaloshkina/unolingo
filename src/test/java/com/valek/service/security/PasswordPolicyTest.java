package com.valek.service.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordPolicyTest {

    @Test
    void acceptsPasswordOfMinimumLength() {
        assertDoesNotThrow(() -> PasswordPolicy.requireValid("12345678"));
    }

    @Test
    void rejectsShortOrMissingPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordPolicy.requireValid("1234567"));
        assertThrows(IllegalArgumentException.class, () -> PasswordPolicy.requireValid(null));
    }
}
