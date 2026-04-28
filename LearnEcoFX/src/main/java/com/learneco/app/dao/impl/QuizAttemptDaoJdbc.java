package com.learneco.app.dao.impl;

import com.learneco.app.dao.QuizAttemptDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.QuizAttempt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class QuizAttemptDaoJdbc implements QuizAttemptDao {
    private final ConnectionManager connectionManager;

    public QuizAttemptDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(QuizAttempt attempt) {
        String sql = """
            INSERT INTO quiz_attempts (quiz_id, child_profile_id, score, max_score, attempted_at)
            VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, attempt.getQuizId());
            statement.setLong(2, attempt.getChildProfileId());
            statement.setInt(3, attempt.getScore());
            statement.setInt(4, attempt.getMaxScore());
            if (attempt.getAttemptedAt() == null) {
                statement.setNull(5, Types.VARCHAR);
            } else {
                statement.setString(5, attempt.getAttemptedAt().toString());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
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
    public List<QuizAttempt> findByChild(long childProfileId) {
        String sql = """
            SELECT id, quiz_id, child_profile_id, score, max_score, attempted_at
            FROM quiz_attempts
            WHERE child_profile_id = ?
            ORDER BY attempted_at DESC
            """;
        List<QuizAttempt> attempts = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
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
    public List<QuizAttempt> findForAdultBySelectedChild(long adultUserId, Long selectedChildId) {
        String sql = """
            SELECT qa.id, qa.quiz_id, qa.child_profile_id, qa.score, qa.max_score, qa.attempted_at
            FROM quiz_attempts qa
            JOIN child_profiles cp ON cp.id = qa.child_profile_id
            WHERE cp.adult_owner_id = ? AND (? IS NULL OR qa.child_profile_id = ?)
            ORDER BY qa.attempted_at DESC
            """;
        List<QuizAttempt> attempts = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, adultUserId);
            if (selectedChildId == null) {
                statement.setNull(2, Types.BIGINT);
                statement.setNull(3, Types.BIGINT);
            } else {
                statement.setLong(2, selectedChildId);
                statement.setLong(3, selectedChildId);
            }
            try (ResultSet rs = statement.executeQuery()) {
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
    public long countByChild(long childProfileId) {
        String sql = "SELECT COUNT(*) FROM quiz_attempts WHERE child_profile_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage tentatives quiz.", exception);
        }
    }

    private QuizAttempt map(ResultSet rs) throws Exception {
        return new QuizAttempt(
            rs.getLong("id"),
            rs.getLong("quiz_id"),
            rs.getLong("child_profile_id"),
            rs.getInt("score"),
            rs.getInt("max_score"),
            JdbcMapperUtil.toDateTime(rs, "attempted_at")
        );
    }
}
