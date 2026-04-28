package com.learneco.app.dao.impl;

import com.learneco.app.dao.QuizQuestionDao;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.QuizQuestion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuizQuestionDaoJdbc implements QuizQuestionDao {
    private final ConnectionManager connectionManager;

    public QuizQuestionDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<QuizQuestion> findByQuiz(long quizId) {
        String sql = """
            SELECT id, quiz_id, question_text, question_order
            FROM quiz_questions
            WHERE quiz_id = ?
            ORDER BY question_order
            """;
        List<QuizQuestion> questions = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, quizId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    questions.add(new QuizQuestion(
                        rs.getLong("id"),
                        rs.getLong("quiz_id"),
                        rs.getString("question_text"),
                        rs.getInt("question_order")
                    ));
                }
            }
            return questions;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des questions quiz.", exception);
        }
    }

    @Override
    public long create(QuizQuestion question) {
        String sql = """
            INSERT INTO quiz_questions (quiz_id, question_text, question_order)
            VALUES (?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, question.getQuizId());
            statement.setString(2, question.getQuestionText());
            statement.setInt(3, question.getQuestionOrder());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant question.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation question quiz.", exception);
        }
    }
}
