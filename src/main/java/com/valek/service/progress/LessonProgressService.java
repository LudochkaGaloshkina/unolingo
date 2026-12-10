package com.valek.service.progress;

import com.valek.domain.EnglishLevel;
import com.valek.domain.ExamPolicy;
import com.valek.domain.ProgressStatus;
import com.valek.model.attempts.LessonAttempt;
import com.valek.model.attempts.UserLessonProgress;
import com.valek.repository.attemptreps.UserLessonProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

/**
 * Завершение урока или экзамена и сохранение итогового прогресса.
 * Координирует попытку, ежедневную статистику и повышение уровня.
 */
@Service
@RequiredArgsConstructor
public class LessonProgressService {

    private final LessonAttemptService lessonAttemptService;
    private final DailyStatsService dailyStatsService;
    private final UserLevelService userLevelService;
    private final UserLessonProgressRepository userLessonProgressRepository;

    @Transactional
    public void updateLessonProgress(LessonAttempt lessonAttempt) {
        UserLessonProgress progress = userLessonProgressRepository.findByUser_IdAndLesson_Id(
                        lessonAttempt.getUser().getId(),
                        lessonAttempt.getLesson().getId()
                ).orElseGet(UserLessonProgress::new);

        progress.setUser(lessonAttempt.getUser());
        progress.setLesson(lessonAttempt.getLesson());
        progress.setStatus(ProgressStatus.COMPLETED);

        if (lessonAttempt.getScore() > progress.getBestScore()) {
            progress.setBestScore(lessonAttempt.getScore());
        }

        progress.setCompletedAt(OffsetDateTime.now());

        userLessonProgressRepository.save(progress);
    }

    @Transactional
    public void completeLesson(LessonAttempt lessonAttempt) {
        if (lessonAttempt.getFinishedAt() != null) {
            return;
        }

        lessonAttemptService.finishLessonAttempt(lessonAttempt);
        updateLessonProgress(lessonAttempt);
        dailyStatsService.recordCompletedLesson(lessonAttempt);
    }

    @Transactional
    public boolean completeExam(LessonAttempt lessonAttempt) {

        if (lessonAttempt.getFinishedAt() != null) {
            return ExamPolicy.isPassed(
                    lessonAttempt.getCorrectCount(),
                    lessonAttempt.getTotalCount()
            );
        }

        if (lessonAttempt.getTotalCount() <= 0) {
            throw new IllegalStateException("В экзамене нет вопросов");
        }

        lessonAttemptService.finishLessonAttempt(lessonAttempt);

        boolean passed = ExamPolicy.isPassed(
                lessonAttempt.getCorrectCount(),
                lessonAttempt.getTotalCount()
        );

        if (!passed) {
            return false;
        }

        EnglishLevel examLevel = EnglishLevel.from(
                lessonAttempt.getLesson().getUnit().getCourse().getLevel()
        );

        updateLessonProgress(lessonAttempt);
        dailyStatsService.recordCompletedLesson(lessonAttempt);
        userLevelService.upgradeAfterExam(lessonAttempt.getUser(), examLevel);

        return true;
    }
}
