package com.learneco.app.dao.impl;

import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.Mission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MissionDaoJdbc implements MissionDao {
    private final ConnectionManager connectionManager;

    public MissionDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Mission> findById(long id) {
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, created_by_user_id, is_custom, is_active
            FROM missions
            WHERE id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture d'une mission.", exception);
        }
    }

    @Override
    public List<Mission> findActiveForPremium(boolean premium) {
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, created_by_user_id, is_custom, is_active
            FROM missions
            WHERE is_active = 1 AND (? = 1 OR is_premium = 0)
            ORDER BY is_premium, id
            """;
        List<Mission> missions = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, premium ? 1 : 0);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    missions.add(map(rs));
                }
            }
            return missions;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des missions.", exception);
        }
    }

    @Override
    public long createCustomMission(Mission mission) {
        String sql = """
            INSERT INTO missions (title, description, icon_key, points, is_premium, created_by_user_id, is_custom, is_active)
            VALUES (?, ?, ?, ?, ?, ?, 1, 1)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, mission.getTitle());
            statement.setString(2, mission.getDescription());
            statement.setString(3, mission.getIconKey());
            statement.setInt(4, mission.getPoints());
            statement.setInt(5, mission.isPremium() ? 1 : 0);
            if (mission.getCreatedByUserId() == null) {
                statement.setNull(6, java.sql.Types.BIGINT);
            } else {
                statement.setLong(6, mission.getCreatedByUserId());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant mission.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation de mission personnalisée.", exception);
        }
    }

    private Mission map(ResultSet rs) throws Exception {
        return new Mission(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("icon_key"),
            rs.getInt("points"),
            JdbcMapperUtil.toBoolean(rs, "is_premium"),
            JdbcMapperUtil.nullableLong(rs, "created_by_user_id"),
            JdbcMapperUtil.toBoolean(rs, "is_custom"),
            JdbcMapperUtil.toBoolean(rs, "is_active")
        );
    }
}
