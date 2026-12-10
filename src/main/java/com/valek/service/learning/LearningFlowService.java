package com.valek.service.learning;

import com.valek.dto.learningdto.ExerciseDto;
import com.valek.dto.progressdto.ProgressSummaryDto;
import com.valek.model.User;
import com.valek.model.attempts.LessonAttempt;
import com.valek.model.learningmodels.Course;
import com.valek.model.learningmodels.Lesson;
import com.valek.service.learningservices.CourseService;
import com.valek.service.learningservices.CourseUnitService;
import com.valek.service.learningservices.ExerciseService;
import com.valek.service.learningservices.LessonService;
import com.valek.service.progress.LessonAttemptService;
import com.valek.service.progress.LessonProgressService;
import com.valek.service.progress.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Прикладной сервис сценариев обучения: какой урок открыть дальше,
 * можно ли его запустить, как проверить ответ и завершить прохождение.
 * Не зависит от JavaFX и не показывает диалоги.
 */
@Service
@RequiredArgsConstructor
public class LearningFlowService {

    private final CourseService courseService;
    private final CourseUnitService courseUnitService;
    private final LessonService lessonService;
    private final ExerciseService exerciseService;
    private final LessonAttemptService lessonAttemptService;
    private final LessonProgressService lessonProgressService;
    private final ProgressService progressService;

    public Optional<Course> findCurrentLevelCourse(User user) {
        return courseService.getPublishedCourses()
                .stream()
                .filter(course -> course.getLevel().equalsIgnoreCase(user.getLevel()))
                .findFirst();
    }

    public Optional<Lesson> findNextLesson(User user, Course course) {
        Set<Long> completedLessonIds = getCompletedLessonIds(user);

        return courseUnitService.getUnitsByCourse(course.getId())
                .stream()
                .flatMap(unit -> lessonService
                        .getPublishedLessonsByUnit(unit.getId())
                        .stream())
                .filter(lesson -> !completedLessonIds.contains(lesson.getId()))
                .findFirst();
    }

    public Set<Long> getCompletedLessonIds(User user) {
        return progressService.getCompletedLessonIds(user);
    }

    public long getCompletedLessonsCount(User user) {
        return progressService.getCompletedLessons(user);
    }

    public ProgressSummaryDto getProgressSummary(User user) {
        return progressService.getProgressSummary(user);
    }

    public boolean isLessonUnlocked(User user, Lesson lesson) {
        return lessonService.isLessonUnlocked(lesson.getId(), getCompletedLessonIds(user));
    }

    public Lesson getPublishedLesson(Long lessonId) {
        return lessonService.getPublishedLessonById(lessonId);
    }

    public boolean isFinalExam(Lesson lesson) {
        return lessonService.isFinalExam(lesson.getId());
    }

    public LessonLaunchResult launch(User user, LessonSession session) {
        if (!session.isPracticeMode()
                && !isLessonUnlocked(user, session.getLesson())) {
            return LessonLaunchResult.LOCKED;
        }

        List<ExerciseDto> exercises = exerciseService
                .getExercisesByLesson(session.getLesson().getId());

        if (exercises.isEmpty()) {
            return LessonLaunchResult.NO_EXERCISES;
        }

        LessonAttempt attempt = lessonAttemptService.startLessonAttempt(
                user,
                session.getLesson(),
                exercises.size()
        );

        session.begin(exercises, attempt);

        return LessonLaunchResult.STARTED;
    }

    public boolean submitAnswer(LessonSession session, Long exerciseId, String answer) {
        boolean correct = exerciseService.checkAnswer(exerciseId, answer);

        lessonAttemptService.recordExerciseAttempt(
                session.getAttempt(),
                exerciseId,
                answer,
                correct
        );

        return correct;
    }

    public LessonOutcome complete(LessonSession session) {
        LessonAttempt attempt = session.getAttempt();

        if (session.isFinalExam()) {
            boolean passed = lessonProgressService.completeExam(attempt);
            LessonOutcome outcome = LessonOutcome.exam(passed, attempt);

            session.clearAttempt();

            return outcome;
        }

        lessonProgressService.completeLesson(attempt);
        session.clearAttempt();

        return LessonOutcome.lesson();
    }
}
