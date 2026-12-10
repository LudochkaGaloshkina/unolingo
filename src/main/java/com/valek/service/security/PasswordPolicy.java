package com.valek.service.security;

public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;

    private PasswordPolicy() {
    }

    public static void requireValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                    "Пароль должен содержать минимум " + MIN_LENGTH + " символов."
            );
        }
    }
}
