package com.valek.domain;

public final class ExamPolicy {

    public static final int PASSING_PERCENT = 70;

    private ExamPolicy() {
    }

    public static boolean isPassed(int correctCount, int totalCount) {
        if (totalCount <= 0) {
            return false;
        }

        return correctCount * 100 >= totalCount * PASSING_PERCENT;
    }
}
