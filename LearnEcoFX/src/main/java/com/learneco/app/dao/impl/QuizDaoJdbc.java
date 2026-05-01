package com.learneco.app.dao.impl;

import com.learneco.app.dao.QuizDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.Quiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizDaoJdbc implements QuizDao {
    private final GestionnaireConnexion connectionManager;

    public QuizDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Quiz> trouverParId(long id) {
        String sql = """
            SELECT id, title, description, is_premium, created_by_user_id, is_custom, is_active
            FROM quizzes
            WHERE id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, id);
            try (ResultSet rs = requete.executeQuery()) {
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
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setInt(1, premium ? 1 : 0);
            try (ResultSet rs = requete.executeQuery()) {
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
     * Charge les quiz visibles pour un utilisateur :
     * - les quiz communs sont filtrés selon le statut premium ;
     * - les quiz personnalisés restent isolés par créateur.
     */
    @Override
    public List<Quiz> trouverDisponiblesPourUtilisateur(boolean premium, Long creatorUserId) {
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
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setInt(1, premium ? 1 : 0);
            if (creatorUserId == null) {
                requete.setNull(2, java.sql.Types.BIGINT);
            } else {
                requete.setLong(2, creatorUserId);
            }
            try (ResultSet rs = requete.executeQuery()) {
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
    public long creerQuizPersonnalise(Quiz quiz) {
        String sql = """
            INSERT INTO quizzes (title, description, is_premium, created_by_user_id, is_custom, is_active)
            VALUES (?, ?, ?, ?, 1, 1)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setString(1, quiz.getTitre());
            requete.setString(2, quiz.getDescription());
            requete.setInt(3, quiz.isPremium() ? 1 : 0);
            if (quiz.getIdUtilisateurCreateur() == null) {
                requete.setNull(4, java.sql.Types.BIGINT);
            } else {
                requete.setLong(4, quiz.getIdUtilisateurCreateur());
            }
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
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
     * Supprime le quiz et ses questions/réponses via les cascades SQL.
     * Sert aussi d'annulation si la création complète d'un quiz échoue.
     */
    @Override
    public void supprimerParId(long idQuiz) {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idQuiz);
            requete.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de suppression du quiz.", exception);
        }
    }

    private Quiz map(ResultSet rs) throws SQLException {
        return new Quiz(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_premium"),
            UtilitaireMappingJdbc.nullableLong(rs, "created_by_user_id"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_custom"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_active")
        );
    }
}
