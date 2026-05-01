package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Photo statistique historisée d'un enfant à un instant donné.
 */
public class StatisticsSnapshot {
    private final long id;
    private final long childProfileId;
    private final int totalScore;
    private final int level;
    private final int missionsCompleted;
    private final int quizzesCompleted;
    private final int miniGamesPlayed;
    private final LocalDateTime snapshotAt;

    public StatisticsSnapshot(long id,
                              long childProfileId,
                              int totalScore,
                              int level,
                              int missionsCompleted,
                              int quizzesCompleted,
                              int miniGamesPlayed,
                              LocalDateTime snapshotAt) {
        this.id = id;
        this.childProfileId = childProfileId;
        this.totalScore = totalScore;
        this.level = level;
        this.missionsCompleted = missionsCompleted;
        this.quizzesCompleted = quizzesCompleted;
        this.miniGamesPlayed = miniGamesPlayed;
        this.snapshotAt = snapshotAt;
    }

    public long getId() {
        return id;
    }

    public long getChildProfileId() {
        return childProfileId;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getLevel() {
        return level;
    }

    public int getMissionsCompleted() {
        return missionsCompleted;
    }

    public int getQuizzesCompleted() {
        return quizzesCompleted;
    }

    public int getMiniGamesPlayed() {
        return miniGamesPlayed;
    }

    public LocalDateTime getSnapshotAt() {
        return snapshotAt;
    }
}
