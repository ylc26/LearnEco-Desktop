package com.learneco.app.model;

/**
 * Profil enfant rattaché à un adulte, utilisé pour le score, le niveau et la connexion enfant.
 */
public class ChildProfile {
    private final long id;
    private final long adultOwnerId;
    private final String displayName;
    private final int age;
    private final String avatar;
    private final String themeColor;
    private final String loginUsername;
    private final int score;
    private final int level;
    private final boolean active;

    public ChildProfile(long id,
                        long adultOwnerId,
                        String displayName,
                        int age,
                        String avatar,
                        String themeColor,
                        String loginUsername,
                        int score,
                        int level,
                        boolean active) {
        this.id = id;
        this.adultOwnerId = adultOwnerId;
        this.displayName = displayName;
        this.age = age;
        this.avatar = avatar;
        this.themeColor = themeColor;
        this.loginUsername = loginUsername;
        this.score = score;
        this.level = level;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public long getAdultOwnerId() {
        return adultOwnerId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getAge() {
        return age;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public String getLoginUsername() {
        return loginUsername;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public boolean isActive() {
        return active;
    }
}
