package com.valek.service.learning;

import com.valek.dto.learningdto.ExerciseDto;
import com.valek.model.attempts.LessonAttempt;
import com.valek.model.learningmodels.Lesson;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LessonSessionTest {

    @Test
    void beginsWithFirstExercise() {
        LessonSession session = new LessonSession();
        session.openLesson(new Lesson(), false);

        session.begin(List.of(exercise(1L), exercise(2L)), new LessonAttempt());

        assertTrue(session.hasCurrentExercise());
        assertEquals(1L, session.getCurrentExercise().id());
        assertEquals(1, session.getQuestionNumber());
        assertEquals(2, session.getTotalQuestions());
    }

    @Test
    void advancesUntilExercisesRunOut() {
        LessonSession session = new LessonSession();
        session.begin(List.of(exercise(1L), exercise(2L)), new LessonAttempt());

        assertTrue(session.advance());
        assertEquals(2L, session.getCurrentExercise().id());

        assertFalse(session.advance());
        assertFalse(session.hasCurrentExercise());
        assertNull(session.getCurrentExercise());
    }

    @Test
    void practiceLessonClearsCourseContext() {
        LessonSession session = new LessonSession();

        session.openPracticeLesson(new Lesson(), true);

        assertTrue(session.isPracticeMode());
        assertTrue(session.isFinalExam());
        assertNull(session.getCourse());
    }

    @Test
    void completeClearsAttempt() {
        LessonSession session = new LessonSession();
        session.begin(List.of(exercise(1L)), new LessonAttempt());

        session.clearAttempt();

        assertNull(session.getAttempt());
    }

    private ExerciseDto exercise(Long id) {
        return new ExerciseDto(
                id,
                null,
                null,
                null,
                0,
                0,
                List.of()
        );
    }
}
