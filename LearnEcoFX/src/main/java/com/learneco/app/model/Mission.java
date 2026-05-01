package com.learneco.app.model;

/**
 * Mission écologique proposée à l'enfant, avec ses points et son état actif.
 */
public class Mission {
    private final long id;
    private final String title;
    private final String description;
    private final String iconKey;
    private final int points;
    private final boolean premium;
    private final Long createdByUserId;
    private final boolean custom;
    private final boolean active;

    public Mission(long id,
                   String title,
                   String description,
                   String iconKey,
                   int points,
                   boolean premium,
                   Long createdByUserId,
                   boolean custom,
                   boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconKey = iconKey;
        this.points = points;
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

    public String getIconKey() {
        return iconKey;
    }

    public int getPoints() {
        return points;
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
