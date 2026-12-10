package com.valek.service.progress;

import com.valek.domain.ExerciseType;
import com.valek.model.User;
import com.valek.model.attempts.ExerciseAttempt;
import com.valek.model.attempts.LessonAttempt;
import com.valek.model.learningmodels.Exercise;
import com.valek.model.learningmodels.ExerciseOption;
import com.valek.model.learningmodels.Lesson;
import com.valek.repository.attemptreps.ExerciseAttemptRepository;
import com.valek.repository.attemptreps.LessonAttemptRepository;
import com.valek.repository.learningreps.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;


@Service
@RequiredArgsConstructor
public class LessonAttemptService {

    private final LessonAttemptRepository lessonAttemptRepository;
    private final ExerciseAttemptRepository exerciseAttemptRepository;
    private final ExerciseRepository exerciseRepository;

    @Transactional
    public LessonAttempt startLessonAttempt(User user, Lesson lesson, int totalCount) {
        LessonAttempt attempt = new LessonAttempt();

        attempt.setUser(user);
        attempt.setLesson(lesson);
        attempt.setStartedAt(OffsetDateTime.now());

        attempt.setScore(0);
        attempt.setCorrectCount(0);
        attempt.setTotalCount(totalCount);

        return lessonAttemptRepository.save(attempt);
    }

    @Transactional
    public void recordExerciseAttempt(
            LessonAttempt lessonAttempt,
            Long exerciseId,
            String userAnswer,
            boolean correct
    ) {
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new IllegalArgumentException("Упражнение не найдено"));

        if (!exercise.getLesson().getId().equals(lessonAttempt.getLesson().getId())) {
            throw new IllegalArgumentException("Упражнение не принадлежит текущему уроку");
        }

        if (lessonAttempt.getFinishedAt() != null) {
            throw new IllegalStateException("Попытка прохождения уже завершена");
        }

        ExerciseAttempt exerciseAttempt = new ExerciseAttempt();

        exerciseAttempt.setLessonAttempt(lessonAttempt);
        exerciseAttempt.setExercise(exercise);
        exerciseAttempt.setCorrect(correct);
        exerciseAttempt.setAnsweredAt(OffsetDateTime.now());

        int earnedPoints = correct ? exercise.getPoints() : 0;
        exerciseAttempt.setEarnedPoints(earnedPoints);

        switch (ExerciseType.from(exercise.getType())) {
            case MULTIPLE_CHOICE, FILL_IN_BLANK -> {
                Long selectedOptionId;

                try {
                    selectedOptionId = Long.parseLong(userAnswer);
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Некорректный вариант ответа");
                }

                ExerciseOption selectedOption = exercise.getOptions().stream()
                        .filter(option -> option.getId().equals(selectedOptionId))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Вариант ответа не найден"));

                exerciseAttempt.setSelectedOption(selectedOption);
            }

            case TRANSLATION, WORD_ORDER -> exerciseAttempt.setUserAnswer(userAnswer);
        }

        exerciseAttemptRepository.save(exerciseAttempt);

        lessonAttempt.setScore(lessonAttempt.getScore() + earnedPoints);

        if (correct) {
            lessonAttempt.setCorrectCount(lessonAttempt.getCorrectCount() + 1);
        }

        lessonAttemptRepository.save(lessonAttempt);
    }

    @Transactional
    public void finishLessonAttempt(LessonAttempt lessonAttempt) {
        lessonAttempt.setFinishedAt(OffsetDateTime.now());

        lessonAttemptRepository.save(lessonAttempt);
    }
}
