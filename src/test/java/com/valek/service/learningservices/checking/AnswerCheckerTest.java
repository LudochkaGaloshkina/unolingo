package com.valek.service.learningservices.checking;

import com.valek.model.learningmodels.Exercise;
import com.valek.model.learningmodels.ExerciseAcceptedAnswer;
import com.valek.model.learningmodels.ExerciseOption;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnswerCheckerTest {

    private final TranslationAnswerChecker translationChecker = new TranslationAnswerChecker();
    private final MultipleChoiceAnswerChecker multipleChoiceChecker = new MultipleChoiceAnswerChecker();
    private final WordOrderAnswerChecker wordOrderChecker = new WordOrderAnswerChecker();

    @Test
    void translationIgnoresCaseAndExtraSpaces() {
        Exercise exercise = new Exercise();

        ExerciseAcceptedAnswer acceptedAnswer = new ExerciseAcceptedAnswer();
        acceptedAnswer.setAnswerText("I am a student");

        exercise.setAcceptedAnswers(List.of(acceptedAnswer));

        assertTrue(translationChecker.check(exercise, "  i AM   a student "));
        assertFalse(translationChecker.check(exercise, "I am a teacher"));
    }

    @Test
    void multipleChoiceAcceptsOnlyCorrectOption() {
        Exercise exercise = new Exercise();

        ExerciseOption correctOption = option(1L, true);
        ExerciseOption wrongOption = option(2L, false);

        exercise.setOptions(List.of(correctOption, wrongOption));

        assertTrue(multipleChoiceChecker.check(exercise, "1"));
        assertFalse(multipleChoiceChecker.check(exercise, "2"));
        assertFalse(multipleChoiceChecker.check(exercise, "not-a-number"));
    }

    @Test
    void wordOrderRequiresCorrectSequenceOfOptions() {
        Exercise exercise = new Exercise();

        ExerciseOption first = option(1L, false);
        first.setPosition(1);

        ExerciseOption second = option(2L, false);
        second.setPosition(2);

        ExerciseOption third = option(3L, false);
        third.setPosition(3);

        exercise.setOptions(List.of(third, first, second));

        assertTrue(wordOrderChecker.check(exercise, "1,2,3"));
        assertFalse(wordOrderChecker.check(exercise, "2,1,3"));
        assertFalse(wordOrderChecker.check(exercise, "1,2"));
    }

    private ExerciseOption option(Long id, boolean correct) {
        ExerciseOption option = new ExerciseOption();
        option.setId(id);
        option.setCorrect(correct);
        return option;
    }
}
