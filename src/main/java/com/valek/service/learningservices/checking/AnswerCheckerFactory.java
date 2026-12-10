package com.valek.service.learningservices.checking;

import com.valek.domain.ExerciseType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class AnswerCheckerFactory {

    private final Map<ExerciseType, AnswerChecker> checkersByType;

    public AnswerCheckerFactory(List<AnswerChecker> checkers) {
        this.checkersByType = new EnumMap<>(ExerciseType.class);

        for (AnswerChecker checker : checkers) {
            for (ExerciseType type : ExerciseType.values()) {
                if (checker.supports(type)) {
                    checkersByType.put(type, checker);
                }
            }
        }
    }

    public AnswerChecker getChecker(ExerciseType type) {
        AnswerChecker checker = checkersByType.get(type);

        if (checker == null) {
            throw new IllegalArgumentException("Нет стратегии проверки для типа: " + type);
        }

        return checker;
    }
}
