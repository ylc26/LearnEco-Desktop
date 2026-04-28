package com.learneco.app.dao.impl;

import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.Badge;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BadgeDaoJdbc implements BadgeDao {
    private final ConnectionManager connectionManager;

    public BadgeDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(Badge badge) {
        String sql = """
            INSERT INTO badges (name, description, icon, created_by_user_id, mission_id, is_custom, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, badge.getName());
            statement.setString(2, badge.getDescription());
            statement.setString(3, badge.getIcon());
            if (badge.getCreatedByUserId() == null) {
                statement.setNull(4, Types.BIGINT);
            } else {
                statement.setLong(4, badge.getCreatedByUserId());
            }
            if (badge.getMissionId() == null) {
                statement.setNull(5, Types.BIGINT);
            } else {
                statement.setLong(5, badge.getMissionId());
            }
            statement.setInt(6, badge.isCustom() ? 1 : 0);
            statement.setInt(7, badge.isActive() ? 1 : 0);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant badge.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation badge.", exception);
        }
    }

    @Override
    public List<Badge> findActive() {
        String sql = """
            SELECT id, name, description, icon, created_by_user_id, mission_id, is_custom, is_active
            FROM badges
            WHERE is_active = 1
            ORDER BY id
            """;
        List<Badge> badges = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                badges.add(new Badge(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("icon"),
                    JdbcMapperUtil.nullableLong(rs, "created_by_user_id"),
                    JdbcMapperUtil.nullableLong(rs, "mission_id"),
                    JdbcMapperUtil.toBoolean(rs, "is_custom"),
                    JdbcMapperUtil.toBoolean(rs, "is_active")
                ));
            }
            return badges;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture badges.", exception);
        }
    }
}
