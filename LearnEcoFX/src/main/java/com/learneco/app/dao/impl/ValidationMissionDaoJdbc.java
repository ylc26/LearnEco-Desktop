package com.learneco.app.dao.impl;

import com.learneco.app.dao.ValidationMissionDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.ValidationMission;
import com.learneco.app.model.enums.StatutMission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ValidationMissionDaoJdbc implements ValidationMissionDao {
    private final GestionnaireConnexion connectionManager;

    public ValidationMissionDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<ValidationMission> trouverParMissionEtEnfant(long missionId, long idProfilEnfant) {
        String sql = """
            SELECT id, mission_id, child_profile_id, status, requested_at, reviewed_at, reviewed_by_user_id, note
            FROM mission_validations
            WHERE mission_id = ? AND child_profile_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, missionId);
            requete.setLong(2, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture de validation mission.", exception);
        }
    }

    @Override
    public List<ValidationMission> trouverParEnfant(long idProfilEnfant) {
        String sql = """
            SELECT id, mission_id, child_profile_id, status, requested_at, reviewed_at, reviewed_by_user_id, note
            FROM mission_validations
            WHERE child_profile_id = ?
            ORDER BY id
            """;
        List<ValidationMission> elements = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    elements.add(map(rs));
                }
            }
            return elements;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des validations missions.", exception);
        }
    }

    @Override
    public List<ValidationMission> trouverEnAttentePourAdulte(long adultUserId, Long selectedChildId) {
        String sql = """
            SELECT mv.id, mv.mission_id, mv.child_profile_id, mv.status, mv.requested_at, mv.reviewed_at, mv.reviewed_by_user_id, mv.note
            FROM mission_validations mv
            JOIN child_profiles cp ON cp.id = mv.child_profile_id
            WHERE cp.adult_owner_id = ? AND mv.status = 'PENDING_VALIDATION'
              AND (? IS NULL OR mv.child_profile_id = ?)
            ORDER BY mv.requested_at DESC
            """;
        List<ValidationMission> elements = new ArrayList<>();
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
                    elements.add(map(rs));
                }
            }
            return elements;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des demandes en attente.", exception);
        }
    }

    @Override
    public void upsertStatus(long missionId, long idProfilEnfant, StatutMission statut, Long idUtilisateurValidateur, String note) {
        String sql = """
            INSERT INTO mission_validations (mission_id, child_profile_id, status, requested_at, reviewed_at, reviewed_by_user_id, note)
            VALUES (?, ?, ?, CASE WHEN ? = 'PENDING_VALIDATION' THEN CURRENT_TIMESTAMP ELSE NULL END,
                    CASE WHEN ? = 'VALIDATED' OR ? = 'NOT_COMPLETED' THEN CURRENT_TIMESTAMP ELSE NULL END,
                    ?, ?)
            ON CONFLICT(mission_id, child_profile_id)
            DO UPDATE SET
              status = excluded.status,
              requested_at = CASE WHEN excluded.status = 'PENDING_VALIDATION' THEN CURRENT_TIMESTAMP ELSE mission_validations.requested_at END,
              reviewed_at = CASE WHEN excluded.status = 'VALIDATED' OR excluded.status = 'NOT_COMPLETED' THEN CURRENT_TIMESTAMP ELSE mission_validations.reviewed_at END,
              reviewed_by_user_id = excluded.reviewed_by_user_id,
              note = excluded.note
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, missionId);
            requete.setLong(2, idProfilEnfant);
            requete.setString(3, statut.name());
            requete.setString(4, statut.name());
            requete.setString(5, statut.name());
            requete.setString(6, statut.name());
            if (idUtilisateurValidateur == null) {
                requete.setNull(7, Types.BIGINT);
            } else {
                requete.setLong(7, idUtilisateurValidateur);
            }
            requete.setString(8, note);
            requete.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'enregistrement du statut mission.", exception);
        }
    }

    @Override
    public long compterValideesParEnfant(long idProfilEnfant) {
        String sql = "SELECT COUNT(*) FROM mission_validations WHERE child_profile_id = ? AND status = 'VALIDATED'";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage des missions validees.", exception);
        }
    }

    private ValidationMission map(ResultSet rs) throws SQLException {
        return new ValidationMission(
            rs.getLong("id"),
            rs.getLong("mission_id"),
            rs.getLong("child_profile_id"),
            StatutMission.valueOf(rs.getString("status")),
            UtilitaireMappingJdbc.toDateTime(rs, "requested_at"),
            UtilitaireMappingJdbc.toDateTime(rs, "reviewed_at"),
            UtilitaireMappingJdbc.nullableLong(rs, "reviewed_by_user_id"),
            rs.getString("note")
        );
    }
}
