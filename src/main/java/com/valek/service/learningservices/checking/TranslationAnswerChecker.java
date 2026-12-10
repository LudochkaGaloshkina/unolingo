package com.valek.service.learningservices.checking;

import com.valek.domain.ExerciseType;
import com.valek.model.learningmodels.Exercise;
import com.valek.model.learningmodels.ExerciseAcceptedAnswer;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class TranslationAnswerChecker implements AnswerChecker {

    @Override
    public boolean supports(ExerciseType type) {
        return type == ExerciseType.TRANSLATION;
    }

    @Override
    public boolean check(Exercise exercise, String userAnswer) {
        String normalizedAnswer = normalize(userAnswer);

        for (ExerciseAcceptedAnswer answer : exercise.getAcceptedAnswers()) {
            if (normalizedAnswer.equals(normalize(answer.getAnswerText()))) {
                return true;
            }
        }

        return false;
    }

    private String normalize(String answer) {
        return answer.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}
