package com.valek.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnglishLevelTest {

    @Test
    void parsesLevelIgnoringCaseAndSpaces() {
        assertEquals(EnglishLevel.A2, EnglishLevel.from(" a2 "));
    }

    @Test
    void returnsNextLevel() {
        assertEquals(EnglishLevel.A2, EnglishLevel.A1.next().orElseThrow());
        assertEquals(EnglishLevel.C2, EnglishLevel.C1.next().orElseThrow());
    }

    @Test
    void hasNoNextLevelAfterC2() {
        assertTrue(EnglishLevel.C2.next().isEmpty());
    }

    @Test
    void exposesAllLevelsInOrder() {
        assertEquals(
                java.util.List.of("A1", "A2", "B1", "B2", "C1", "C2"),
                EnglishLevel.names()
        );
    }

    @Test
    void rejectsUnknownLevel() {
        assertThrows(IllegalArgumentException.class, () -> EnglishLevel.from("D1"));
        assertThrows(IllegalArgumentException.class, () -> EnglishLevel.from(" "));
        assertThrows(IllegalArgumentException.class, () -> EnglishLevel.from(null));
    }
}
