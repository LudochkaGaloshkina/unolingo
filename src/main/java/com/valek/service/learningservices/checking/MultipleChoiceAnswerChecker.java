package com.valek.service.learningservices.checking;

import com.valek.domain.ExerciseType;
import com.valek.model.learningmodels.Exercise;
import com.valek.model.learningmodels.ExerciseOption;
import org.springframework.stereotype.Component;

@Component
public class MultipleChoiceAnswerChecker implements AnswerChecker {

    @Override
    public boolean supports(ExerciseType type) {
        return type == ExerciseType.MULTIPLE_CHOICE
                || type == ExerciseType.FILL_IN_BLANK;
    }

    @Override
    public boolean check(Exercise exercise, String userAnswer) {
        Long selectedId;

        try {
            selectedId = Long.parseLong(userAnswer);
        } catch (NumberFormatException exception) {
            return false;
        }

        for (ExerciseOption option : exercise.getOptions()) {
            if (option.getId().equals(selectedId) && option.isCorrect()) {
                return true;
            }
        }

        return false;
    }
}
