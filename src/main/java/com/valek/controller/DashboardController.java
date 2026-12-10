package com.valek.controller;

import com.valek.dto.learningdto.ExerciseCatalogDto;
import com.valek.dto.learningdto.ExerciseDto;
import com.valek.dto.progressdto.ProgressSummaryDto;
import com.valek.model.User;
import com.valek.model.learningmodels.Course;
import com.valek.model.learningmodels.Lesson;
import com.valek.service.learning.LearningFlowService;
import com.valek.service.learning.LessonLaunchResult;
import com.valek.service.learning.LessonOutcome;
import com.valek.service.learning.LessonSession;
import com.valek.view.dashboard.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

import java.util.Set;

/**
 * Роутер дашборда: переключает экраны и связывает их с прикладными сервисами.
 * Состояние прохождения хранится в {@link LessonSession},
 * сценарии обучения — в {@link LearningFlowService},
 * диалоги — в {@link DashboardDialogs}.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final HomeView homeView;
    private final CourseCatalogView courseCatalogView;
    private final CourseDetailsView courseDetailsView;
    private final LessonView lessonView;
    private final ExerciseView exerciseView;
    private final ExerciseCatalogView exerciseCatalogView;
    private final ProgressView progressView;
    private final DashboardDialogs dialogs;

    private final LearningFlowService learningFlowService;

    private final LessonSession session = new LessonSession();

    private User user;

    @FXML
    private Button homeButton;

    @FXML
    private Button learningButton;

    @FXML
    private Button exercisesButton;

    @FXML
    private VBox contentBox;

    @FXML
    private Button progressButton;

    @FXML
    private void handleHome() {
        setActiveButton(homeButton);
        showHome();
    }

    @FXML
    private void handleLearning() {
        setActiveButton(learningButton);
        showLearning();
    }

    @FXML
    private void handleExercises() {
        setActiveButton(exercisesButton);
        showExercises();
    }

    @FXML
    private void handleProgress() {
        setActiveButton(progressButton);

        ProgressSummaryDto summary =
                learningFlowService.getProgressSummary(user);

        contentBox.getChildren().setAll(
                progressView.create(summary)
        );
    }

    public void setUser(User user) {
        this.user = user;
        showHome();
    }

    private void setActiveButton(Button button) {
        homeButton.getStyleClass().remove("active");
        learningButton.getStyleClass().remove("active");
        exercisesButton.getStyleClass().remove("active");
        progressButton.getStyleClass().remove("active");

        button.getStyleClass().add("active");
    }

    private void showHome() {
        contentBox.getChildren().setAll(homeView.create(
                user,
                learningFlowService.getCompletedLessonsCount(user),
                this::continueLearning
        ));
    }

    private void showLearning() {
        contentBox.getChildren().setAll(
                courseCatalogView.create(this::showCourseDetails)
        );
    }

    private void showExercises() {
        contentBox.getChildren().setAll(
                exerciseCatalogView.create(this::startPracticeLesson)
        );
    }

    private void showCourseDetails(Course course) {
        session.openCourse(course);

        Set<Long> completedLessonIds =
                learningFlowService.getCompletedLessonIds(user);

        contentBox.getChildren().setAll(
                courseDetailsView.create(
                        course,
                        completedLessonIds,
                        this::showLearning,
                        this::showLesson
                )
        );
    }

    private void continueLearning() {
        Course currentLevelCourse = learningFlowService
                .findCurrentLevelCourse(user)
                .orElse(null);

        if (currentLevelCourse == null) {
            showLearning();
            return;
        }

        Lesson nextLesson = learningFlowService
                .findNextLesson(user, currentLevelCourse)
                .orElse(null);

        if (nextLesson == null) {
            dialogs.showCourseCompleted(user.getLevel());
            return;
        }

        session.openCourse(currentLevelCourse);

        showLesson(nextLesson);
    }

    private void showLesson(Lesson lesson) {
        if (!learningFlowService.isLessonUnlocked(user, lesson)) {
            dialogs.showLockedLesson();
            return;
        }

        session.openLesson(lesson, learningFlowService.isFinalExam(lesson));

        contentBox.getChildren().setAll(
                lessonView.create(
                        lesson,
                        () -> showCourseDetails(session.getCourse()),
                        this::startLesson
                )
        );
    }

    private void startPracticeLesson(ExerciseCatalogDto selectedLesson) {
        Lesson lesson = learningFlowService.getPublishedLesson(
                selectedLesson.lessonId()
        );

        session.openPracticeLesson(lesson, learningFlowService.isFinalExam(lesson));

        startLesson();
    }

    private void startLesson() {
        LessonLaunchResult result = learningFlowService.launch(user, session);

        switch (result) {
            case LOCKED -> {
                dialogs.showLockedLesson();

                if (session.getCourse() != null) {
                    showCourseDetails(session.getCourse());
                } else {
                    showLearning();
                }
            }
            case NO_EXERCISES -> {
                if (session.isPracticeMode()) {
                    showExercises();
                }
            }
            case STARTED -> showExercise();
        }
    }

    private void showExercise() {
        ExerciseDto exercise = session.getCurrentExercise();

        if (exercise == null) {
            return;
        }

        Runnable onBack = session.isPracticeMode()
                ? this::showExercises
                : () -> showLesson(session.getLesson());

        contentBox.getChildren().setAll(exerciseView.create(
                exercise,
                onBack,
                answer -> learningFlowService.submitAnswer(
                        session,
                        exercise.id(),
                        answer
                ),
                this::nextExercise,
                session.isFinalExam(),
                session.getQuestionNumber(),
                session.getTotalQuestions()
        ));
    }

    private void nextExercise() {
        if (session.advance()) {
            showExercise();
            return;
        }

        finishLesson();
    }

    private void finishLesson() {
        LessonOutcome outcome = learningFlowService.complete(session);

        if (outcome.isExam()) {
            dialogs.showExamResult(outcome, user);

            if (outcome.passed()) {
                if (session.getCourse() != null) {
                    showCourseDetails(session.getCourse());
                } else {
                    showLearning();
                }
            } else {
                startLesson();
            }

            return;
        }

        if (session.isPracticeMode()) {
            showExercises();
        } else if (session.getCourse() != null) {
            showCourseDetails(session.getCourse());
        }
    }
}
