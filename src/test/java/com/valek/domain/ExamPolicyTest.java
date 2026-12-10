package com.valek.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExamPolicyTest {

    @Test
    void acceptsExactlyPassingScore() {
        assertTrue(ExamPolicy.isPassed(7, 10));
        assertTrue(ExamPolicy.isPassed(70, 100));
    }

    @Test
    void rejectsScoreBelowPassingPercent() {
        assertFalse(ExamPolicy.isPassed(2, 3));
        assertFalse(ExamPolicy.isPassed(69, 100));
    }

    @Test
    void rejectsEmptyExam() {
        assertFalse(ExamPolicy.isPassed(0, 0));
        assertFalse(ExamPolicy.isPassed(5, 0));
    }
}
