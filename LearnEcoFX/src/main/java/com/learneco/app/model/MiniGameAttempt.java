package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Représente une partie de mini-jeu terminée.
 * Cette entité sert à historiser les résultats sans mélanger les tentatives
 * avec le catalogue des mini-jeux disponibles.
 */
public class MiniGameAttempt {
    // Identifiant technique de la tentative en base.
    private final long id;
    // Mini-jeu joué par l'enfant.
    private final long miniGameId;
    // Profil enfant concerné par la tentative.
    private final long childProfileId;
    // Score métier du jeu (ex: bonnes réponses ou paires trouvées).
    private final int score;
    // Score maximal possible pour cette partie.
    private final int maxScore;
    // Points réellement ajoutés au profil enfant.
    private final int pointsAwarded;
    // Indique si la condition de victoire du mini-jeu est atteinte.
    private final boolean won;
    // Date de fin/enregistrement de la partie.
    private final LocalDateTime attemptedAt;

    public MiniGameAttempt(long id, long miniGameId, long childProfileId, int score, int maxScore,
                           int pointsAwarded, boolean won, LocalDateTime attemptedAt) {
        this.id = id;
        this.miniGameId = miniGameId;
        this.childProfileId = childProfileId;
        this.score = score;
        this.maxScore = maxScore;
        this.pointsAwarded = pointsAwarded;
        this.won = won;
        this.attemptedAt = attemptedAt;
    }

    public long getId() {
        return id;
    }

    public long getMiniGameId() {
        return miniGameId;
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

    public int getPointsAwarded() {
        return pointsAwarded;
    }

    public boolean isWon() {
        return won;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }
}
