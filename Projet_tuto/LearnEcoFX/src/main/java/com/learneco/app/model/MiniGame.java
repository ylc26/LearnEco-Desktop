package com.learneco.app.model;

public class MiniGame {
    private final long id;
    private final String title;
    private final String description;
    private final String iconKey;
    private final int points;
    private final boolean premium;
    private final boolean active;

    public MiniGame(long id, String title, String description, String iconKey, int points, boolean premium, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconKey = iconKey;
        this.points = points;
        this.premium = premium;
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

    public boolean isActive() {
        return active;
    }
}
