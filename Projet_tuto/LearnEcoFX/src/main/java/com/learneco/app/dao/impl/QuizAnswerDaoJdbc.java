package com.learneco.app.dao.impl;

import com.learneco.app.dao.QuizAnswerDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.QuizAnswer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuizAnswerDaoJdbc implements QuizAnswerDao {
    private final ConnectionManager connectionManager;

    public QuizAnswerDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<QuizAnswer> findByQuestion(long questionId) {
        String sql = """
            SELECT id, question_id, answer_text, is_correct, answer_order
            FROM quiz_answers
            WHERE question_id = ?
            ORDER BY answer_order
            """;
        List<QuizAnswer> answers = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, questionId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    answers.add(new QuizAnswer(
                        rs.getLong("id"),
                        rs.getLong("question_id"),
                        rs.getString("answer_text"),
                        JdbcMapperUtil.toBoolean(rs, "is_correct"),
                        rs.getInt("answer_order")
                    ));
                }
            }
            return answers;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des reponses quiz.", exception);
        }
    }

    @Override
    public long create(QuizAnswer answer) {
        String sql = """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, answer.getQuestionId());
            statement.setString(2, answer.getAnswerText());
            statement.setInt(3, answer.isCorrect() ? 1 : 0);
            statement.setInt(4, answer.getAnswerOrder());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant reponse.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation reponse quiz.", exception);
        }
    }
}
