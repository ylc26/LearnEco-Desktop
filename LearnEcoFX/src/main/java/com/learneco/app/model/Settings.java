package com.learneco.app.model;

import com.learneco.app.model.enums.SettingsOwnerType;

/**
 * Préférences d'affichage et de notifications associées à un utilisateur ou profil.
 */
public class Settings {
    private final long id;
    private final SettingsOwnerType ownerType;
    private final long ownerId;
    private final boolean notificationsMissions;
    private final boolean notificationsValidation;
    private final boolean notificationsRanking;
    private final boolean privacyMode;
    private final boolean parentalControlEnabled;

    public Settings(long id,
                    SettingsOwnerType ownerType,
                    long ownerId,
                    boolean notificationsMissions,
                    boolean notificationsValidation,
                    boolean notificationsRanking,
                    boolean privacyMode,
                    boolean parentalControlEnabled) {
        this.id = id;
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        this.notificationsMissions = notificationsMissions;
        this.notificationsValidation = notificationsValidation;
        this.notificationsRanking = notificationsRanking;
        this.privacyMode = privacyMode;
        this.parentalControlEnabled = parentalControlEnabled;
    }

    public long getId() {
        return id;
    }

    public SettingsOwnerType getOwnerType() {
        return ownerType;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public boolean isNotificationsMissions() {
        return notificationsMissions;
    }

    public boolean isNotificationsValidation() {
        return notificationsValidation;
    }

    public boolean isNotificationsRanking() {
        return notificationsRanking;
    }

    public boolean isPrivacyMode() {
        return privacyMode;
    }

    public boolean isParentalControlEnabled() {
        return parentalControlEnabled;
    }
}
