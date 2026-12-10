package com.valek.service.learning;

import com.valek.model.attempts.LessonAttempt;

/**
 * Итог завершения урока или экзамена для отображения в UI.
 */
public record LessonOutcome(
        Type type,
        boolean passed,
        int correctAnswers,
        int totalQuestions
) {

    public enum Type {
        LESSON,
        EXAM
    }

    public static LessonOutcome lesson() {
        return new LessonOutcome(Type.LESSON, true, 0, 0);
    }

    public static LessonOutcome exam(boolean passed, LessonAttempt attempt) {
        return new LessonOutcome(
                Type.EXAM,
                passed,
                attempt.getCorrectCount(),
                attempt.getTotalCount()
        );
    }

    public boolean isExam() {
        return type == Type.EXAM;
    }

    public int percentage() {
        if (totalQuestions == 0) {
            return 0;
        }

        return (int) Math.round(correctAnswers * 100.0 / totalQuestions);
    }
}
