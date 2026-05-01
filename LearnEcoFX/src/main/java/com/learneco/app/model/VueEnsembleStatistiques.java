package com.learneco.app.model;

/**
 * Résumé statistique courant affiché dans les tableaux de bord et vues statistiques.
 */
public class VueEnsembleStatistiques {
    private final long idProfilEnfant;
    private final String nomEnfant;
    private final int scoreTotal;
    private final int niveau;
    private final long missionsValidees;
    private final long quizJoues;
    private final long nombreBadges;

    public VueEnsembleStatistiques(long idProfilEnfant, String nomEnfant, int scoreTotal, int niveau, long missionsValidees, long quizJoues, long nombreBadges) {
        this.idProfilEnfant = idProfilEnfant;
        this.nomEnfant = nomEnfant;
        this.scoreTotal = scoreTotal;
        this.niveau = niveau;
        this.missionsValidees = missionsValidees;
        this.quizJoues = quizJoues;
        this.nombreBadges = nombreBadges;
    }

    public long getIdProfilEnfant() {
        return idProfilEnfant;
    }

    public String getNomEnfant() {
        return nomEnfant;
    }

    public int getScoreTotal() {
        return scoreTotal;
    }

    public int getNiveau() {
        return niveau;
    }

    public long getMissionsValidees() {
        return missionsValidees;
    }

    public long getQuizJoues() {
        return quizJoues;
    }

    public long getNombreBadges() {
        return nombreBadges;
    }
}
