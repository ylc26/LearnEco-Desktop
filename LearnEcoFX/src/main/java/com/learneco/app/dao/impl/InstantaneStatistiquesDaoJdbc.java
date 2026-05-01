package com.learneco.app.dao.impl;

import com.learneco.app.dao.InstantaneStatistiquesDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.InstantaneStatistiques;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InstantaneStatistiquesDaoJdbc implements InstantaneStatistiquesDao {
    private final GestionnaireConnexion connectionManager;

    public InstantaneStatistiquesDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(InstantaneStatistiques snapshot) {
        String sql = """
            INSERT INTO statistics_snapshots
            (child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played, snapshot_at)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setLong(1, snapshot.getIdProfilEnfant());
            requete.setInt(2, snapshot.getScoreTotal());
            requete.setInt(3, snapshot.getNiveau());
            requete.setInt(4, snapshot.getMissionsTerminees());
            requete.setInt(5, snapshot.getQuizTermines());
            requete.setInt(6, snapshot.getMiniJeuxJoues());
            if (snapshot.getDateInstantane() == null) {
                requete.setNull(7, Types.VARCHAR);
            } else {
                requete.setString(7, snapshot.getDateInstantane().toString());
            }
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant snapshot.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation snapshot statistiques.", exception);
        }
    }

    @Override
    public Optional<InstantaneStatistiques> trouverDernierParEnfant(long idProfilEnfant) {
        String sql = """
            SELECT id, child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played, snapshot_at
            FROM statistics_snapshots
            WHERE child_profile_id = ?
            ORDER BY snapshot_at DESC
            LIMIT 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture snapshot courant.", exception);
        }
    }

    @Override
    public List<InstantaneStatistiques> trouverParEnfant(long idProfilEnfant) {
        String sql = """
            SELECT id, child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played, snapshot_at
            FROM statistics_snapshots
            WHERE child_profile_id = ?
            ORDER BY snapshot_at DESC
            """;
        List<InstantaneStatistiques> rows = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    rows.add(map(rs));
                }
            }
            return rows;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture historique statistiques.", exception);
        }
    }

    @Override
    public List<InstantaneStatistiques> trouverPourAdulteParEnfantSelectionne(long adultUserId, Long selectedChildId) {
        String sql = """
            SELECT ss.id, ss.child_profile_id, ss.total_score, ss.level, ss.missions_completed,
                   ss.quizzes_completed, ss.mini_games_played, ss.snapshot_at
            FROM statistics_snapshots ss
            JOIN child_profiles cp ON cp.id = ss.child_profile_id
            WHERE cp.adult_owner_id = ? AND (? IS NULL OR ss.child_profile_id = ?)
            ORDER BY ss.snapshot_at DESC
            """;
        List<InstantaneStatistiques> rows = new ArrayList<>();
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
                    rows.add(map(rs));
                }
            }
            return rows;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture statistiques adultes.", exception);
        }
    }

    private InstantaneStatistiques map(ResultSet rs) throws SQLException {
        return new InstantaneStatistiques(
            rs.getLong("id"),
            rs.getLong("child_profile_id"),
            rs.getInt("total_score"),
            rs.getInt("level"),
            rs.getInt("missions_completed"),
            rs.getInt("quizzes_completed"),
            rs.getInt("mini_games_played"),
            UtilitaireMappingJdbc.toDateTime(rs, "snapshot_at")
        );
    }
}
