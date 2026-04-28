package com.learneco.app.dao.impl;

import com.learneco.app.dao.SettingsDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.Settings;
import com.learneco.app.model.enums.SettingsOwnerType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class SettingsDaoJdbc implements SettingsDao {
    private final ConnectionManager connectionManager;

    public SettingsDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Settings> findByOwner(SettingsOwnerType ownerType, long ownerId) {
        String sql = """
            SELECT id, owner_type, owner_id, notifications_missions, notifications_validation,
                   notifications_ranking, privacy_mode, parental_control_enabled
            FROM settings
            WHERE owner_type = ? AND owner_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ownerType.name());
            statement.setLong(2, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Settings(
                        rs.getLong("id"),
                        SettingsOwnerType.valueOf(rs.getString("owner_type")),
                        rs.getLong("owner_id"),
                        JdbcMapperUtil.toBoolean(rs, "notifications_missions"),
                        JdbcMapperUtil.toBoolean(rs, "notifications_validation"),
                        JdbcMapperUtil.toBoolean(rs, "notifications_ranking"),
                        JdbcMapperUtil.toBoolean(rs, "privacy_mode"),
                        JdbcMapperUtil.toBoolean(rs, "parental_control_enabled")
                    ));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des parametres.", exception);
        }
    }

    @Override
    public void upsert(Settings settings) {
        String sql = """
            INSERT INTO settings
            (owner_type, owner_id, notifications_missions, notifications_validation, notifications_ranking, privacy_mode, parental_control_enabled)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(owner_type, owner_id)
            DO UPDATE SET
              notifications_missions = excluded.notifications_missions,
              notifications_validation = excluded.notifications_validation,
              notifications_ranking = excluded.notifications_ranking,
              privacy_mode = excluded.privacy_mode,
              parental_control_enabled = excluded.parental_control_enabled,
              updated_at = CURRENT_TIMESTAMP
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, settings.getOwnerType().name());
            statement.setLong(2, settings.getOwnerId());
            statement.setInt(3, settings.isNotificationsMissions() ? 1 : 0);
            statement.setInt(4, settings.isNotificationsValidation() ? 1 : 0);
            statement.setInt(5, settings.isNotificationsRanking() ? 1 : 0);
            statement.setInt(6, settings.isPrivacyMode() ? 1 : 0);
            statement.setInt(7, settings.isParentalControlEnabled() ? 1 : 0);
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'enregistrement des parametres.", exception);
        }
    }
}
