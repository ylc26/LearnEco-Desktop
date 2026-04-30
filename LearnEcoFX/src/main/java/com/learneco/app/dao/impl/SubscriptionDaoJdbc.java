package com.learneco.app.dao.impl;

import com.learneco.app.dao.SubscriptionDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.Subscription;
import com.learneco.app.model.enums.SubscriptionStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class SubscriptionDaoJdbc implements SubscriptionDao {
    private final ConnectionManager connectionManager;

    public SubscriptionDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void create(long userId, double amount) {
        String sql = """
            INSERT INTO subscriptions (user_id, start_date, end_date, amount, status)
            VALUES (?, CURRENT_TIMESTAMP, datetime('now', '+1 month'), ?, 'ACTIVE')
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setDouble(2, amount);
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation d'abonnement.", exception);
        }
    }

    @Override
    public Optional<Subscription> findActiveByUser(long userId) {
        String sql = """
            SELECT id, user_id, start_date, end_date, amount, status
            FROM subscriptions
            WHERE user_id = ? AND status = 'ACTIVE'
            ORDER BY start_date DESC
            LIMIT 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Subscription(
                        rs.getLong("id"),
                        rs.getLong("user_id"),
                        JdbcMapperUtil.toDateTime(rs, "start_date"),
                        JdbcMapperUtil.toDateTime(rs, "end_date"),
                        rs.getDouble("amount"),
                        SubscriptionStatus.valueOf(rs.getString("status"))
                    ));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture d'abonnement.", exception);
        }
    }
}
