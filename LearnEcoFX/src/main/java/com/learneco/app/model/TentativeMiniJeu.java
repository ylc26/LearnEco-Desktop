package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Représente une partie de mini-jeu terminée.
 * Cette entité sert à historiser les résultats sans mélanger les tentatives
 * avec le catalogue des mini-jeux disponibles.
 */
public class TentativeMiniJeu {
    // Identifiant technique de la tentative en base.
    private final long id;
    // Mini-jeu joué par l'enfant.
    private final long idMiniJeu;
    // Profil enfant concerné par la tentative.
    private final long idProfilEnfant;
    // Score métier du jeu (ex: bonnes réponses ou paires trouvées).
    private final int score;
    // Score maximal possible pour cette partie.
    private final int scoreMax;
    // Points réellement ajoutés au profil enfant.
    private final int pointsAttribues;
    // Indique si la condition de victoire du mini-jeu est atteinte.
    private final boolean gagne;
    // Date de fin/enregistrement de la partie.
    private final LocalDateTime dateTentative;

    public TentativeMiniJeu(long id, long idMiniJeu, long idProfilEnfant, int score, int scoreMax,
                           int pointsAttribues, boolean gagne, LocalDateTime dateTentative) {
        this.id = id;
        this.idMiniJeu = idMiniJeu;
        this.idProfilEnfant = idProfilEnfant;
        this.score = score;
        this.scoreMax = scoreMax;
        this.pointsAttribues = pointsAttribues;
        this.gagne = gagne;
        this.dateTentative = dateTentative;
    }

    public long getId() {
        return id;
    }

    public long getIdMiniJeu() {
        return idMiniJeu;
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

    public int getPointsAttribues() {
        return pointsAttribues;
    }

    public boolean isGagne() {
        return gagne;
    }

    public LocalDateTime getDateTentative() {
        return dateTentative;
    }
}
