package com.learneco.app.dao.impl;

import com.learneco.app.dao.MiniGameDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.MiniGame;
import com.learneco.app.model.MiniGameAttempt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation JDBC du repository des mini-jeux.
 * Les requêtes restent simples pour respecter la structure SQLite existante.
 */
public class MiniGameDaoJdbc implements MiniGameDao {
    private final ConnectionManager connectionManager;

    public MiniGameDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<MiniGame> findActiveForPremium(boolean premium) {
        // Le filtre premium évite d'afficher à un compte standard un jeu réservé.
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
                    games.add(mapGame(rs));
                }
            }
            return games;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture mini-jeux.", exception);
        }
    }

    @Override
    public Optional<MiniGame> findById(long id) {
        // Lecture unitaire utilisée par le service avant de valider les droits de jeu.
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, is_active
            FROM mini_games
            WHERE id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapGame(rs));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture mini-jeu.", exception);
        }
    }

    @Override
    public long createAttempt(MiniGameAttempt attempt) {
        // Une tentative garde le score brut, le score maximal, le résultat et les points attribués.
        String sql = """
            INSERT INTO mini_game_attempts
            (mini_game_id, child_profile_id, score, max_score, points_awarded, won, attempted_at)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, attempt.getMiniGameId());
            statement.setLong(2, attempt.getChildProfileId());
            statement.setInt(3, attempt.getScore());
            statement.setInt(4, attempt.getMaxScore());
            statement.setInt(5, attempt.getPointsAwarded());
            statement.setInt(6, attempt.isWon() ? 1 : 0);
            statement.setString(7, attempt.getAttemptedAt() == null ? null : attempt.getAttemptedAt().toString());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant tentative mini-jeu.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'enregistrement de la tentative mini-jeu.", exception);
        }
    }

    @Override
    public long countAttemptsByChild(long childProfileId) {
        // Les statistiques s'appuient sur l'historique réel des tentatives enregistrées.
        String sql = "SELECT COUNT(*) FROM mini_game_attempts WHERE child_profile_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage des mini-jeux.", exception);
        }
    }

    private MiniGame mapGame(ResultSet rs) throws Exception {
        // Mapping centralisé pour éviter les divergences entre les requêtes.
        return new MiniGame(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("icon_key"),
            rs.getInt("points"),
            JdbcMapperUtil.toBoolean(rs, "is_premium"),
            JdbcMapperUtil.toBoolean(rs, "is_active")
        );
    }
}
