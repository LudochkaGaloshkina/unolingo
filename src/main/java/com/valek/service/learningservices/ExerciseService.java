
package com.valek.service.learningservices;

import com.valek.domain.ExerciseType;
import com.valek.dto.learningdto.ExerciseDto;
import com.valek.dto.learningdto.ExerciseOptionDto;
import com.valek.model.learningmodels.Exercise;
import com.valek.repository.learningreps.ExerciseRepository;
import com.valek.service.learningservices.checking.AnswerCheckerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final AnswerCheckerFactory answerCheckerFactory;

    // Получение упражнений урока
    @Transactional(readOnly = true)
    public List<ExerciseDto> getExercisesByLesson(Long lessonId) {

        List<Exercise> exercises = exerciseRepository.findByLesson_IdAndActiveTrueOrderByPositionAsc(lessonId);

        return exercises.stream()
                .map(exercise -> new ExerciseDto(
                        exercise.getId(),
                        exercise.getType(),
                        exercise.getQuestion(),
                        exercise.getExplanation(),
                        exercise.getPoints(),
                        exercise.getPosition(),
                        exercise.getOptions().stream()
                                .map(option -> new ExerciseOptionDto(
                                        option.getId(),
                                        option.getOptionText()
                                ))
                                .toList()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean checkAnswer(Long exerciseId, String userAnswer) {

        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Упражнение не найдено")
                );

        if (userAnswer == null || userAnswer.isBlank()) {
            return false;
        }

        ExerciseType type = ExerciseType.from(exercise.getType());

        return answerCheckerFactory.getChecker(type).check(exercise, userAnswer);
    }
}
