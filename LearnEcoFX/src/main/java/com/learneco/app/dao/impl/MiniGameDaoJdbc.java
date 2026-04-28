package com.learneco.app.dao.impl;

import com.learneco.app.dao.MiniGameDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.MiniGame;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MiniGameDaoJdbc implements MiniGameDao {
    private final ConnectionManager connectionManager;

    public MiniGameDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<MiniGame> findActiveForPremium(boolean premium) {
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, is_active
            FROM mini_games
            WHERE is_active = 1 AND (? = 1 OR is_premium = 0)
            ORDER BY id
            """;
        List<MiniGame> games = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, premium ? 1 : 0);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    games.add(new MiniGame(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("icon_key"),
                        rs.getInt("points"),
                        JdbcMapperUtil.toBoolean(rs, "is_premium"),
                        JdbcMapperUtil.toBoolean(rs, "is_active")
                    ));
                }
            }
            return games;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture mini-jeux.", exception);
        }
    }
}
