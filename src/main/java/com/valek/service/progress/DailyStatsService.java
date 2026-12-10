package com.valek.service.progress;

import com.valek.model.UserDailyStats;
import com.valek.model.UserDailyStatsId;
import com.valek.model.attempts.LessonAttempt;
import com.valek.repository.UserDailyStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Начисление ежедневной статистики пользователя (XP и количество уроков).
 */
@Service
@RequiredArgsConstructor
public class DailyStatsService {

    private final UserDailyStatsRepository userDailyStatsRepository;

    @Transactional
    public void recordCompletedLesson(LessonAttempt lessonAttempt) {
        Long userId = lessonAttempt.getUser().getId();
        LocalDate today = LocalDate.now();

        UserDailyStatsId statsId = new UserDailyStatsId();
        statsId.setUserId(userId);
        statsId.setActivityDate(today);

        UserDailyStats stats = userDailyStatsRepository.findById(statsId)
                .orElseGet(() -> {
                    UserDailyStats newStats = new UserDailyStats();
                    newStats.setId(statsId);
                    newStats.setUser(lessonAttempt.getUser());
                    newStats.setXpEarned(0);
                    newStats.setLessonsCompleted(0);
                    return newStats;
                });

        stats.setXpEarned(stats.getXpEarned() + lessonAttempt.getScore());
        stats.setLessonsCompleted(stats.getLessonsCompleted() + 1);

        userDailyStatsRepository.save(stats);
    }
}
