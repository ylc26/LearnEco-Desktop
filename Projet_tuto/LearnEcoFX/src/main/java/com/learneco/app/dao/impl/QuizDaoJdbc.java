package com.learneco.app.dao.impl;

import com.learneco.app.dao.QuizDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.Quiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizDaoJdbc implements QuizDao {
    private final ConnectionManager connectionManager;

    public QuizDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Quiz> findById(long id) {
        String sql = """
            SELECT id, title, description, is_premium, created_by_user_id, is_custom, is_active
            FROM quizzes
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
            throw new IllegalStateException("Erreur de lecture quiz.", exception);
        }
    }

    @Override
    public List<Quiz> findActiveForPremium(boolean premium) {
        String sql = """
            SELECT id, title, description, is_premium, created_by_user_id, is_custom, is_active
            FROM quizzes
            WHERE is_active = 1 AND (? = 1 OR is_premium = 0)
            ORDER BY id
            """;
        List<Quiz> quizzes = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, premium ? 1 : 0);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    quizzes.add(map(rs));
                }
            }
            return quizzes;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture liste quiz.", exception);
        }
    }

    /**
     * Returns quizzes visible to a user:
     *  - non-custom quizzes filtered by premium tier
     *  - custom quizzes ONLY created by creatorUserId (strict creator isolation)
     *
     * SQL logic:
     *   is_active = 1
     *   AND (premium=1 OR is_premium=0)           -- premium tier filter
     *   AND (is_custom=0 OR created_by_user_id=?) -- custom quiz creator filter
     */
    @Override
    public List<Quiz> findAvailableForUser(boolean premium, Long creatorUserId) {
        String sql = """
            SELECT id, title, description, is_premium, created_by_user_id, is_custom, is_active
            FROM quizzes
            WHERE is_active = 1
              AND (? = 1 OR is_premium = 0)
              AND (is_custom = 0 OR created_by_user_id = ?)
            ORDER BY id
            """;
        List<Quiz> quizzes = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, premium ? 1 : 0);
            if (creatorUserId == null) {
                statement.setNull(2, java.sql.Types.BIGINT);
            } else {
                statement.setLong(2, creatorUserId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    quizzes.add(map(rs));
                }
            }
            return quizzes;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture liste quiz.", exception);
        }
    }

    @Override
    public long createCustomQuiz(Quiz quiz) {
        String sql = """
            INSERT INTO quizzes (title, description, is_premium, created_by_user_id, is_custom, is_active)
            VALUES (?, ?, ?, ?, 1, 1)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, quiz.getTitle());
            statement.setString(2, quiz.getDescription());
            statement.setInt(3, quiz.isPremium() ? 1 : 0);
            if (quiz.getCreatedByUserId() == null) {
                statement.setNull(4, java.sql.Types.BIGINT);
            } else {
                statement.setLong(4, quiz.getCreatedByUserId());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant quiz.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation quiz.", exception);
        }
    }

    /**
     * Deletes a quiz and all its questions/answers (via ON DELETE CASCADE).
     * Used as rollback when full quiz creation fails mid-way.
     */
    @Override
    public void deleteById(long quizId) {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, quizId);
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de suppression du quiz.", exception);
        }
    }

    private Quiz map(ResultSet rs) throws Exception {
        return new Quiz(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            JdbcMapperUtil.toBoolean(rs, "is_premium"),
            JdbcMapperUtil.nullableLong(rs, "created_by_user_id"),
            JdbcMapperUtil.toBoolean(rs, "is_custom"),
            JdbcMapperUtil.toBoolean(rs, "is_active")
        );
    }
}
