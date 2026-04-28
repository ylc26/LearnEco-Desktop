package com.learneco.app.service;

import com.learneco.app.dao.SettingsDao;
import com.learneco.app.model.Settings;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.SettingsOwnerType;

public class SettingsService {
    private final SettingsDao settingsDao;

    public SettingsService(SettingsDao settingsDao) {
        this.settingsDao = settingsDao;
    }

    public Settings getForUser(User user) {
        return settingsDao.findByOwner(SettingsOwnerType.USER, user.getId())
            .orElseGet(() -> defaultForUser(user.getId()));
    }

    public Settings getForChild(long childProfileId) {
        return settingsDao.findByOwner(SettingsOwnerType.CHILD, childProfileId)
            .orElseGet(() -> defaultForChild(childProfileId));
    }

    public void save(Settings settings) {
        settingsDao.upsert(settings);
    }

    private Settings defaultForUser(long userId) {
        return new Settings(0L, SettingsOwnerType.USER, userId, true, true, false, true, true);
    }

    private Settings defaultForChild(long childProfileId) {
        return new Settings(0L, SettingsOwnerType.CHILD, childProfileId, true, true, false, true, true);
    }
}
