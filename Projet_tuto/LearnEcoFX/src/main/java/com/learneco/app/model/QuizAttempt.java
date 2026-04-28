package com.learneco.app.model;

import java.time.LocalDateTime;

public class QuizAttempt {
    private final long id;
    private final long quizId;
    private final long childProfileId;
    private final int score;
    private final int maxScore;
    private final LocalDateTime attemptedAt;

    public QuizAttempt(long id, long quizId, long childProfileId, int score, int maxScore, LocalDateTime attemptedAt) {
        this.id = id;
        this.quizId = quizId;
        this.childProfileId = childProfileId;
        this.score = score;
        this.maxScore = maxScore;
        this.attemptedAt = attemptedAt;
    }

    public long getId() {
        return id;
    }

    public long getQuizId() {
        return quizId;
    }

    public long getChildProfileId() {
        return childProfileId;
    }

    public int getScore() {
        return score;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }
}
