package com.valek.service.learningservices.checking;

import com.valek.domain.ExerciseType;
import com.valek.model.learningmodels.Exercise;

public interface AnswerChecker {

    boolean supports(ExerciseType type);

    boolean check(Exercise exercise, String userAnswer);
}
