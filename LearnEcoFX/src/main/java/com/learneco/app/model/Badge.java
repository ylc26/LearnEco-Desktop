package com.learneco.app.model;

/**
 * Badge pouvant être attribué à un enfant après progression ou action adulte.
 */
public class Badge {
    private final long id;
    private final String name;
    private final String description;
    private final String icon;
    private final Long createdByUserId;
    private final Long missionId;
    private final boolean custom;
    private final boolean active;

    public Badge(long id,
                 String name,
                 String description,
                 String icon,
                 Long createdByUserId,
                 Long missionId,
                 boolean custom,
                 boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.createdByUserId = createdByUserId;
        this.missionId = missionId;
        this.custom = custom;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }

    public Long getCreatedByUserId() {
        return createdByUserId;
    }

    public Long getMissionId() {
        return missionId;
    }

    public boolean isCustom() {
        return custom;
    }

    public boolean isActive() {
        return active;
    }
}
