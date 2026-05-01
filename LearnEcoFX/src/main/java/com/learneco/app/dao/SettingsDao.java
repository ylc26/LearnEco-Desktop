package com.learneco.app.dao;

import com.learneco.app.model.Settings;
import com.learneco.app.model.enums.SettingsOwnerType;

import java.util.Optional;

/**
 * Accès aux préférences utilisateur et enfant.
 */
public interface SettingsDao {
    Optional<Settings> findByOwner(SettingsOwnerType ownerType, long ownerId);

    void upsert(Settings settings);
}
