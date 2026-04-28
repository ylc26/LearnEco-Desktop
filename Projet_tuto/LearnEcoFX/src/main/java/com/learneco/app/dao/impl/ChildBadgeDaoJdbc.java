package com.learneco.app.dao.impl;

import com.learneco.app.dao.ChildBadgeDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.ChildBadge;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ChildBadgeDaoJdbc implements ChildBadgeDao {
    private final ConnectionManager connectionManager;

    public ChildBadgeDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void assign(long childProfileId, long badgeId) {
        String sql = """
            INSERT OR IGNORE INTO child_badges (child_profile_id, badge_id, awarded_at)
            VALUES (?, ?, CURRENT_TIMESTAMP)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            statement.setLong(2, badgeId);
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'attribution du badge.", exception);
        }
    }

    @Override
    public List<ChildBadge> findByChild(long childProfileId) {
        String sql = """
            SELECT child_profile_id, badge_id, awarded_at
            FROM child_badges
            WHERE child_profile_id = ?
            ORDER BY awarded_at DESC
            """;
        List<ChildBadge> items = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(new ChildBadge(
                        rs.getLong("child_profile_id"),
                        rs.getLong("badge_id"),
                        JdbcMapperUtil.toDateTime(rs, "awarded_at")
                    ));
                }
            }
            return items;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des badges enfant.", exception);
        }
    }

    @Override
    public long countByChild(long childProfileId) {
        String sql = "SELECT COUNT(*) FROM child_badges WHERE child_profile_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage des badges enfant.", exception);
        }
    }
}
