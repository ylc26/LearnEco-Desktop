package com.learneco.app.model;

/**
 * Quiz disponible dans le catalogue, standard ou premium, commun ou personnalisé.
 */
public class Quiz {
    private final long id;
    private final String title;
    private final String description;
    private final boolean premium;
    private final Long createdByUserId;
    private final boolean custom;
    private final boolean active;

    public Quiz(long id,
                String title,
                String description,
                boolean premium,
                Long createdByUserId,
                boolean custom,
                boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.premium = premium;
        this.createdByUserId = createdByUserId;
        this.custom = custom;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPremium() {
        return premium;
    }

    public Long getCreatedByUserId() {
        return createdByUserId;
    }

    public boolean isCustom() {
        return custom;
    }

    public boolean isActive() {
        return active;
    }
}
