package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Tentative de quiz terminée par un enfant, utilisée pour les points et statistiques.
 */
public class TentativeQuiz {
    private final long id;
    private final long idQuiz;
    private final long idProfilEnfant;
    private final int score;
    private final int scoreMax;
    private final LocalDateTime dateTentative;

    public TentativeQuiz(long id, long idQuiz, long idProfilEnfant, int score, int scoreMax, LocalDateTime dateTentative) {
        this.id = id;
        this.idQuiz = idQuiz;
        this.idProfilEnfant = idProfilEnfant;
        this.score = score;
        this.scoreMax = scoreMax;
        this.dateTentative = dateTentative;
    }

    public long getId() {
        return id;
    }

    public long getIdQuiz() {
        return idQuiz;
    }

    public long getIdProfilEnfant() {
        return idProfilEnfant;
    }

    public int getScore() {
        return score;
    }

    public int getScoreMax() {
        return scoreMax;
    }

    public LocalDateTime getDateTentative() {
        return dateTentative;
    }
}
