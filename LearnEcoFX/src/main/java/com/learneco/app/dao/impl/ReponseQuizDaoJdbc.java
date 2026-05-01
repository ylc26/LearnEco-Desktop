package com.learneco.app.dao.impl;

import com.learneco.app.dao.ReponseQuizDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.ReponseQuiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReponseQuizDaoJdbc implements ReponseQuizDao {
    private final GestionnaireConnexion connectionManager;

    public ReponseQuizDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public List<ReponseQuiz> findByQuestion(long idQuestion) {
        String sql = """
            SELECT id, question_id, answer_text, is_correct, answer_order
            FROM quiz_answers
            WHERE question_id = ?
            ORDER BY answer_order
            """;
        List<ReponseQuiz> answers = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idQuestion);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    answers.add(new ReponseQuiz(
                        rs.getLong("id"),
                        rs.getLong("question_id"),
                        rs.getString("answer_text"),
                        UtilitaireMappingJdbc.toBoolean(rs, "is_correct"),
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
    public long create(ReponseQuiz answer) {
        String sql = """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setLong(1, answer.getIdQuestion());
            requete.setString(2, answer.getTexteReponse());
            requete.setInt(3, answer.isCorrecte() ? 1 : 0);
            requete.setInt(4, answer.getOrdreReponse());
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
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
