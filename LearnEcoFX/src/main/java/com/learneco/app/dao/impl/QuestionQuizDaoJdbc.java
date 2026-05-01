package com.learneco.app.dao.impl;

import com.learneco.app.dao.QuestionQuizDao;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.QuestionQuiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuestionQuizDaoJdbc implements QuestionQuizDao {
    private final GestionnaireConnexion connectionManager;

    public QuestionQuizDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<QuestionQuiz> findByQuiz(long idQuiz) {
        String sql = """
            SELECT id, quiz_id, question_text, question_order
            FROM quiz_questions
            WHERE quiz_id = ?
            ORDER BY question_order
            """;
        List<QuestionQuiz> questions = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idQuiz);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    questions.add(new QuestionQuiz(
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
    public long create(QuestionQuiz question) {
        String sql = """
            INSERT INTO quiz_questions (quiz_id, question_text, question_order)
            VALUES (?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setLong(1, question.getIdQuiz());
            requete.setString(2, question.getTexteQuestion());
            requete.setInt(3, question.getOrdreQuestion());
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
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
