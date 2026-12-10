package com.valek.view.dashboard;

import com.valek.domain.ExamPolicy;
import com.valek.model.User;
import com.valek.service.learning.LessonOutcome;
import javafx.scene.control.Alert;
import org.springframework.stereotype.Component;

/**
 * Диалоговые окна дашборда.
 * Вынесены из контроллера, чтобы он занимался только навигацией и состоянием.
 */
@Component
public class DashboardDialogs {

    public void showLockedLesson() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Урок заблокирован");
        alert.setHeaderText("Этот урок пока недоступен");
        alert.setContentText(
                "Чтобы открыть этот урок, сначала заверши предыдущий урок курса."
        );
        alert.showAndWait();
    }

    public void showCourseCompleted(String level) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Обучение завершено");
        alert.setHeaderText("Поздравляем!");
        alert.setContentText(
                "Ты завершил все доступные уроки уровня " + level + "!"
        );
        alert.showAndWait();
    }

    public void showExamResult(LessonOutcome outcome, User user) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Результат экзамена");
        alert.setHeaderText(
                outcome.passed() ? "Поздравляем! Экзамен сдан!" : "Экзамен не сдан"
        );

        String nextLevelMessage = outcome.passed()
                ? "\n\nТвой уровень английского повышен до " + user.getLevel() + "!"
                : "\n\nДля перехода на следующий уровень нужно набрать не менее "
                        + ExamPolicy.PASSING_PERCENT + "%.";

        alert.setContentText(
                "Правильных ответов: " + outcome.correctAnswers()
                        + " из " + outcome.totalQuestions()
                        + "\nРезультат: " + outcome.percentage() + "%"
                        + "\nПроходной балл: " + ExamPolicy.PASSING_PERCENT + "%"
                        + nextLevelMessage
        );

        alert.showAndWait();
    }
}
