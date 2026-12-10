package com.valek.service.learning;

import com.valek.dto.learningdto.ExerciseDto;
import com.valek.model.attempts.LessonAttempt;
import com.valek.model.learningmodels.Course;
import com.valek.model.learningmodels.Lesson;

import java.util.List;

/**
 * Состояние текущего прохождения урока.
 * Инкапсулирует mutable-данные, которые раньше лежали полями в контроллере.
 */
public class LessonSession {

    private Course course;
    private Lesson lesson;
    private List<ExerciseDto> exercises = List.of();
    private int currentExerciseIndex;
    private LessonAttempt attempt;
    private boolean practiceMode;
    private boolean finalExam;

    public void openCourse(Course course) {
        this.course = course;
        this.practiceMode = false;
    }

    public void openLesson(Lesson lesson, boolean finalExam) {
        this.lesson = lesson;
        this.practiceMode = false;
        this.finalExam = finalExam;
    }

    public void openPracticeLesson(Lesson lesson, boolean finalExam) {
        this.lesson = lesson;
        this.course = null;
        this.practiceMode = true;
        this.finalExam = finalExam;
    }

    public void begin(List<ExerciseDto> exercises, LessonAttempt attempt) {
        this.exercises = List.copyOf(exercises);
        this.currentExerciseIndex = 0;
        this.attempt = attempt;
    }

    public boolean advance() {
        currentExerciseIndex++;
        return currentExerciseIndex < exercises.size();
    }

    public boolean hasCurrentExercise() {
        return currentExerciseIndex < exercises.size();
    }

    public ExerciseDto getCurrentExercise() {
        if (!hasCurrentExercise()) {
            return null;
        }

        return exercises.get(currentExerciseIndex);
    }

    public int getQuestionNumber() {
        return currentExerciseIndex + 1;
    }

    public int getTotalQuestions() {
        return exercises.size();
    }

    public Course getCourse() {
        return course;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public LessonAttempt getAttempt() {
        return attempt;
    }

    public void clearAttempt() {
        this.attempt = null;
    }

    public boolean isPracticeMode() {
        return practiceMode;
    }

    public boolean isFinalExam() {
        return finalExam;
    }
}
