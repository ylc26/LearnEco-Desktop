package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Événement d'activité affiché dans l'historique : mission, quiz ou mini-jeu.
 */
public class EvenementActivite {
    private final long id;
    private final long idProfilEnfant;
    private final String typeEvenement;
    private final String description;
    private final int points;
    private final LocalDateTime dateCreation;

    public EvenementActivite(long id, long idProfilEnfant, String typeEvenement, String description, int points, LocalDateTime dateCreation) {
        this.id = id;
        this.idProfilEnfant = idProfilEnfant;
        this.typeEvenement = typeEvenement;
        this.description = description;
        this.points = points;
        this.dateCreation = dateCreation;
    }

    public long getId() {
        return id;
    }

    public long getIdProfilEnfant() {
        return idProfilEnfant;
    }

    public String getTypeEvenement() {
        return typeEvenement;
    }

    public String getDescription() {
        return description;
    }

    public int getPoints() {
        return points;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    /** Date formatée pour les tableaux : "YYYY-MM-DD HH:mm". */
    public String getFormattedDate() {
        if (dateCreation == null) return "—";
        String s = dateCreation.toString().replace('T', ' ');
        return s.length() > 16 ? s.substring(0, 16) : s;
    }

    /** Libellé lisible du type d'événement pour l'affichage. */
    public String getFormattedType() {
        return switch (typeEvenement) {
            case "MISSION_VALIDATED" -> "Mission validée";
            case "QUIZ_COMPLETED"    -> "Quiz terminé";
            case "MINI_GAME_PLAYED"  -> "Mini-jeu joue";
            default -> typeEvenement;
        };
    }
}
