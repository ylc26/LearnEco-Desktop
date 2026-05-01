package com.learneco.app.dao.impl;

import com.learneco.app.dao.MiniJeuDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.MiniJeu;
import com.learneco.app.model.TentativeMiniJeu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation JDBC du repository des mini-jeux.
 * Les requêtes restent simples pour respecter la structure SQLite existante.
 */
public class MiniJeuDaoJdbc implements MiniJeuDao {
    private final GestionnaireConnexion connectionManager;

    public MiniJeuDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<MiniJeu> findActiveForPremium(boolean premium) {
        // Le filtre premium évite d'afficher à un compte standard un jeu réservé.
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, is_active
            FROM mini_games
            WHERE is_active = 1 AND (? = 1 OR is_premium = 0)
            ORDER BY id
            """;
        List<MiniJeu> games = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setInt(1, premium ? 1 : 0);
            try (ResultSet rs = requete.executeQuery()) {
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
    public Optional<MiniJeu> trouverParId(long id) {
        // Lecture unitaire utilisée par le service avant de valider les droits de jeu.
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, is_active
            FROM mini_games
            WHERE id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, id);
            try (ResultSet rs = requete.executeQuery()) {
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
    public long createAttempt(TentativeMiniJeu attempt) {
        // Une tentative garde le score brut, le score maximal, le résultat et les points attribués.
        String sql = """
            INSERT INTO mini_game_attempts
            (mini_game_id, child_profile_id, score, max_score, points_awarded, won, attempted_at)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setLong(1, attempt.getIdMiniJeu());
            requete.setLong(2, attempt.getIdProfilEnfant());
            requete.setInt(3, attempt.getScore());
            requete.setInt(4, attempt.getScoreMax());
            requete.setInt(5, attempt.getPointsAttribues());
            requete.setInt(6, attempt.isGagne() ? 1 : 0);
            requete.setString(7, attempt.getDateTentative() == null ? null : attempt.getDateTentative().toString());
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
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
    public long countAttemptsByChild(long idProfilEnfant) {
        // Les statistiques s'appuient sur l'historique réel des tentatives enregistrées.
        String sql = "SELECT COUNT(*) FROM mini_game_attempts WHERE child_profile_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage des mini-jeux.", exception);
        }
    }

    private MiniJeu mapGame(ResultSet rs) throws SQLException {
        // Mapping centralisé pour éviter les divergences entre les requêtes.
        return new MiniJeu(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("icon_key"),
            rs.getInt("points"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_premium"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_active")
        );
    }
}
