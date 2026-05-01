package com.learneco.app.model;

import java.time.LocalDateTime;

/**
 * Association entre un enfant et un badge obtenu, avec sa date d'attribution.
 */
public class BadgeEnfant {
    private final long idProfilEnfant;
    private final long badgeId;
    private final LocalDateTime awardedAt;

    public BadgeEnfant(long idProfilEnfant, long badgeId, LocalDateTime awardedAt) {
        this.idProfilEnfant = idProfilEnfant;
        this.badgeId = badgeId;
        this.awardedAt = awardedAt;
    }

    public long getIdProfilEnfant() {
        return idProfilEnfant;
    }

    public long getBadgeId() {
        return badgeId;
    }

    public LocalDateTime getAwardedAt() {
        return awardedAt;
    }
}
