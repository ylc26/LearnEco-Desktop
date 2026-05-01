package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Événement d'activité affiché dans l'historique : mission, quiz ou mini-jeu.
 */
public class ActivityEvent {
    private final long id;
    private final long childProfileId;
    private final String eventType;
    private final String description;
    private final int points;
    private final LocalDateTime createdAt;

    public ActivityEvent(long id, long childProfileId, String eventType, String description, int points, LocalDateTime createdAt) {
        this.id = id;
        this.childProfileId = childProfileId;
        this.eventType = eventType;
        this.description = description;
        this.points = points;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public long getChildProfileId() {
        return childProfileId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getDescription() {
        return description;
    }

    public int getPoints() {
        return points;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Date formatée pour les tableaux : "YYYY-MM-DD HH:mm". */
    public String getFormattedDate() {
        if (createdAt == null) return "—";
        String s = createdAt.toString().replace('T', ' ');
        return s.length() > 16 ? s.substring(0, 16) : s;
    }

    /** Libellé lisible du type d'événement pour l'affichage. */
    public String getFormattedType() {
        return switch (eventType) {
            case "MISSION_VALIDATED" -> "Mission validée";
            case "QUIZ_COMPLETED"    -> "Quiz terminé";
            case "MINI_GAME_PLAYED"  -> "Mini-jeu joue";
            default -> eventType;
        };
    }
}
