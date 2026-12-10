package com.valek.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


public enum EnglishLevel {
    A1,
    A2,
    B1,
    B2,
    C1,
    C2;

    public Optional<EnglishLevel> next() {
        int nextIndex = ordinal() + 1;

        if (nextIndex >= values().length) {
            return Optional.empty();
        }

        return Optional.of(values()[nextIndex]);
    }

    public static EnglishLevel from(String rawLevel) {
        if (rawLevel == null || rawLevel.isBlank()) {
            throw new IllegalArgumentException("Уровень английского не задан");
        }

        String normalized = rawLevel.trim().toUpperCase(Locale.ROOT);

        for (EnglishLevel level : values()) {
            if (level.name().equals(normalized)) {
                return level;
            }
        }

        throw new IllegalArgumentException("Неизвестный уровень английского: " + rawLevel);
    }

    public static List<String> names() {
        return Arrays.stream(values())
                .map(EnglishLevel::name)
                .toList();
    }
}
