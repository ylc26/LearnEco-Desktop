package com.learneco.app.dao.impl;

import com.learneco.app.dao.TentativeQuizDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.TentativeQuiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TentativeQuizDaoJdbc implements TentativeQuizDao {
    private final GestionnaireConnexion connectionManager;

    public TentativeQuizDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(TentativeQuiz attempt) {
        String sql = """
            INSERT INTO quiz_attempts (quiz_id, child_profile_id, score, max_score, attempted_at)
            VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setLong(1, attempt.getIdQuiz());
            requete.setLong(2, attempt.getIdProfilEnfant());
            requete.setInt(3, attempt.getScore());
            requete.setInt(4, attempt.getScoreMax());
            if (attempt.getDateTentative() == null) {
                requete.setNull(5, Types.VARCHAR);
            } else {
                requete.setString(5, attempt.getDateTentative().toString());
            }
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant tentative quiz.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation tentative quiz.", exception);
        }
    }

    @Override
    public List<TentativeQuiz> trouverParEnfant(long idProfilEnfant) {
        String sql = """
            SELECT id, quiz_id, child_profile_id, score, max_score, attempted_at
            FROM quiz_attempts
            WHERE child_profile_id = ?
            ORDER BY attempted_at DESC
            """;
        List<TentativeQuiz> attempts = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    attempts.add(map(rs));
                }
            }
            return attempts;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture tentatives quiz.", exception);
        }
    }

    @Override
    public List<TentativeQuiz> trouverPourAdulteParEnfantSelectionne(long adultUserId, Long selectedChildId) {
        String sql = """
            SELECT qa.id, qa.quiz_id, qa.child_profile_id, qa.score, qa.max_score, qa.attempted_at
            FROM quiz_attempts qa
            JOIN child_profiles cp ON cp.id = qa.child_profile_id
            WHERE cp.adult_owner_id = ? AND (? IS NULL OR qa.child_profile_id = ?)
            ORDER BY qa.attempted_at DESC
            """;
        List<TentativeQuiz> attempts = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, adultUserId);
            if (selectedChildId == null) {
                requete.setNull(2, Types.BIGINT);
                requete.setNull(3, Types.BIGINT);
            } else {
                requete.setLong(2, selectedChildId);
                requete.setLong(3, selectedChildId);
            }
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    attempts.add(map(rs));
                }
            }
            return attempts;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture tentatives quiz adultes.", exception);
        }
    }

    @Override
    public long compterParEnfant(long idProfilEnfant) {
        String sql = "SELECT COUNT(*) FROM quiz_attempts WHERE child_profile_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage tentatives quiz.", exception);
        }
    }

    private TentativeQuiz map(ResultSet rs) throws SQLException {
        return new TentativeQuiz(
            rs.getLong("id"),
            rs.getLong("quiz_id"),
            rs.getLong("child_profile_id"),
            rs.getInt("score"),
            rs.getInt("max_score"),
            UtilitaireMappingJdbc.toDateTime(rs, "attempted_at")
        );
    }
}
