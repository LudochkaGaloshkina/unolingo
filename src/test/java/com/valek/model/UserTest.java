package com.valek.model;

import com.valek.domain.EnglishLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void upgradesToNextLevelAfterPassingCurrentLevelExam() {
        User user = userWithLevel("B1");

        assertTrue(user.upgradeLevelIfPassed(EnglishLevel.B1));
        assertEquals("B2", user.getLevel());
    }

    @Test
    void doesNotUpgradeForAnotherLevelExam() {
        User user = userWithLevel("B1");

        assertFalse(user.upgradeLevelIfPassed(EnglishLevel.A2));
        assertEquals("B1", user.getLevel());
    }

    @Test
    void doesNotUpgradeAboveC2() {
        User user = userWithLevel("C2");

        assertFalse(user.upgradeLevelIfPassed(EnglishLevel.C2));
        assertEquals("C2", user.getLevel());
    }

    private User userWithLevel(String level) {
        User user = new User();
        user.setLevel(level);
        return user;
    }
}
