package com.valek.domain;

public enum ExerciseType {
    TRANSLATION("ПЕРЕВОД"),
    MULTIPLE_CHOICE("ВЫБОР ОТВЕТА"),
    FILL_IN_BLANK("ЗАПОЛНИ ПРОПУСК"),
    WORD_ORDER("ПОРЯДОК СЛОВ");

    private final String displayName;

    ExerciseType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ExerciseType from(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            throw new IllegalArgumentException("Тип упражнения не задан");
        }

        try {
            return ExerciseType.valueOf(rawType.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Неизвестный тип упражнения: " + rawType);
        }
    }
}
