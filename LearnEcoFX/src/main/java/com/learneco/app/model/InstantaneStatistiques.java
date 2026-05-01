package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Photo statistique historisée d'un enfant à un instant donné.
 */
public class InstantaneStatistiques {
    private final long id;
    private final long idProfilEnfant;
    private final int scoreTotal;
    private final int niveau;
    private final int missionsTerminees;
    private final int quizTermines;
    private final int miniJeuxJoues;
    private final LocalDateTime dateInstantane;

    public InstantaneStatistiques(long id,
                              long idProfilEnfant,
                              int scoreTotal,
                              int niveau,
                              int missionsTerminees,
                              int quizTermines,
                              int miniJeuxJoues,
                              LocalDateTime dateInstantane) {
        this.id = id;
        this.idProfilEnfant = idProfilEnfant;
        this.scoreTotal = scoreTotal;
        this.niveau = niveau;
        this.missionsTerminees = missionsTerminees;
        this.quizTermines = quizTermines;
        this.miniJeuxJoues = miniJeuxJoues;
        this.dateInstantane = dateInstantane;
    }

    public long getId() {
        return id;
    }

    public long getIdProfilEnfant() {
        return idProfilEnfant;
    }

    public int getScoreTotal() {
        return scoreTotal;
    }

    public int getNiveau() {
        return niveau;
    }

    public int getMissionsTerminees() {
        return missionsTerminees;
    }

    public int getQuizTermines() {
        return quizTermines;
    }

    public int getMiniJeuxJoues() {
        return miniJeuxJoues;
    }

    public LocalDateTime getDateInstantane() {
        return dateInstantane;
    }
}
