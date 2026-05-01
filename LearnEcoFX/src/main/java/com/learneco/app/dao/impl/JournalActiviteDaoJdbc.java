package com.learneco.app.dao.impl;

import com.learneco.app.dao.JournalActiviteDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.EvenementActivite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class JournalActiviteDaoJdbc implements JournalActiviteDao {
    private final GestionnaireConnexion connectionManager;

    public JournalActiviteDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    /**
     * Reconstruit l'historique d'activité à partir des tables existantes :
     * missions validées, tentatives de quiz et parties de mini-jeux.
     * Une table activity_log séparée n'est donc pas nécessaire.
     */
    @Override
    public List<EvenementActivite> trouverParEnfant(long idProfilEnfant) {
        String sql = """
            SELECT 0                   AS id,
                   mv.child_profile_id AS child_profile_id,
                   'MISSION_VALIDATED' AS event_type,
                   m.title             AS description,
                   m.points            AS points,
                   mv.reviewed_at      AS created_at
            FROM mission_validations mv
            JOIN missions m ON m.id = mv.mission_id
            WHERE mv.child_profile_id = ?
              AND mv.status = 'VALIDATED'
              AND mv.reviewed_at IS NOT NULL

            UNION ALL

            SELECT qa.id              AS id,
                   qa.child_profile_id AS child_profile_id,
                   'QUIZ_COMPLETED'   AS event_type,
                   q.title            AS description,
                   qa.score           AS points,
                   qa.attempted_at    AS created_at
            FROM quiz_attempts qa
            JOIN quizzes q ON q.id = qa.quiz_id
            WHERE qa.child_profile_id = ?

            UNION ALL

            -- Ajoute les mini-jeux terminés à l'historique premium.
            SELECT mga.id              AS id,
                   mga.child_profile_id AS child_profile_id,
                   'MINI_GAME_PLAYED'  AS event_type,
                   mg.title            AS description,
                   mga.points_awarded  AS points,
                   mga.attempted_at    AS created_at
            FROM mini_game_attempts mga
            JOIN mini_games mg ON mg.id = mga.mini_game_id
            WHERE mga.child_profile_id = ?

            ORDER BY created_at DESC
            """;
        List<EvenementActivite> events = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            requete.setLong(2, idProfilEnfant);
            requete.setLong(3, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    events.add(new EvenementActivite(
                        rs.getLong("id"),
                        rs.getLong("child_profile_id"),
                        rs.getString("event_type"),
                        rs.getString("description"),
                        rs.getInt("points"),
                        UtilitaireMappingJdbc.toDateTime(rs, "created_at")
                    ));
                }
            }
            return events;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture de l'historique d'activite.", exception);
        }
    }
}
