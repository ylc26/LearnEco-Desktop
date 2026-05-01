package com.learneco.app.model;

/**
 * Résumé statistique courant affiché dans les tableaux de bord et vues statistiques.
 */
public class StatisticsOverview {
    private final long childProfileId;
    private final String childName;
    private final int totalScore;
    private final int level;
    private final long missionsValidated;
    private final long quizzesPlayed;
    private final long badgesCount;

    public StatisticsOverview(long childProfileId, String childName, int totalScore, int level, long missionsValidated, long quizzesPlayed, long badgesCount) {
        this.childProfileId = childProfileId;
        this.childName = childName;
        this.totalScore = totalScore;
        this.level = level;
        this.missionsValidated = missionsValidated;
        this.quizzesPlayed = quizzesPlayed;
        this.badgesCount = badgesCount;
    }

    public long getChildProfileId() {
        return childProfileId;
    }

    public String getChildName() {
        return childName;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getLevel() {
        return level;
    }

    public long getMissionsValidated() {
        return missionsValidated;
    }

    public long getQuizzesPlayed() {
        return quizzesPlayed;
    }

    public long getBadgesCount() {
        return badgesCount;
    }
}
