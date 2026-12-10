package com.valek.service.learningservices.checking;

import com.valek.domain.ExerciseType;
import com.valek.model.learningmodels.Exercise;
import com.valek.model.learningmodels.ExerciseOption;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class WordOrderAnswerChecker implements AnswerChecker {

    @Override
    public boolean supports(ExerciseType type) {
        return type == ExerciseType.WORD_ORDER;
    }

    @Override
    public boolean check(Exercise exercise, String userAnswer) {
        String[] selectedWords = userAnswer.split(",");

        List<ExerciseOption> correctOptions = new ArrayList<>(exercise.getOptions());
        correctOptions.sort(Comparator.comparingInt(ExerciseOption::getPosition));

        if (selectedWords.length != correctOptions.size()) {
            return false;
        }

        for (int i = 0; i < selectedWords.length; i++) {
            Long selectedId;

            try {
                selectedId = Long.parseLong(selectedWords[i].trim());
            } catch (NumberFormatException exception) {
                return false;
            }

            if (!correctOptions.get(i).getId().equals(selectedId)) {
                return false;
            }
        }

        return true;
    }
}
