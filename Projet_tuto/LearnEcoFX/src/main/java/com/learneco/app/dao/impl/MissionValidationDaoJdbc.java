package com.learneco.app.dao.impl;

import com.learneco.app.dao.MissionValidationDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.MissionValidation;
import com.learneco.app.model.enums.MissionStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MissionValidationDaoJdbc implements MissionValidationDao {
    private final ConnectionManager connectionManager;

    public MissionValidationDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<MissionValidation> findByMissionAndChild(long missionId, long childProfileId) {
        String sql = """
            SELECT id, mission_id, child_profile_id, status, requested_at, reviewed_at, reviewed_by_user_id, note
            FROM mission_validations
            WHERE mission_id = ? AND child_profile_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, missionId);
            statement.setLong(2, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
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
    public List<MissionValidation> findByChild(long childProfileId) {
        String sql = """
            SELECT id, mission_id, child_profile_id, status, requested_at, reviewed_at, reviewed_by_user_id, note
            FROM mission_validations
            WHERE child_profile_id = ?
            ORDER BY id
            """;
        List<MissionValidation> items = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(map(rs));
                }
            }
            return items;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des validations missions.", exception);
        }
    }

    @Override
    public List<MissionValidation> findPendingForAdult(long adultUserId, Long selectedChildId) {
        String sql = """
            SELECT mv.id, mv.mission_id, mv.child_profile_id, mv.status, mv.requested_at, mv.reviewed_at, mv.reviewed_by_user_id, mv.note
            FROM mission_validations mv
            JOIN child_profiles cp ON cp.id = mv.child_profile_id
            WHERE cp.adult_owner_id = ? AND mv.status = 'PENDING_VALIDATION'
              AND (? IS NULL OR mv.child_profile_id = ?)
            ORDER BY mv.requested_at DESC
            """;
        List<MissionValidation> items = new ArrayList<>();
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
                    items.add(map(rs));
                }
            }
            return items;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des demandes en attente.", exception);
        }
    }

    @Override
    public void upsertStatus(long missionId, long childProfileId, MissionStatus status, Long reviewedByUserId, String note) {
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
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, missionId);
            statement.setLong(2, childProfileId);
            statement.setString(3, status.name());
            statement.setString(4, status.name());
            statement.setString(5, status.name());
            statement.setString(6, status.name());
            if (reviewedByUserId == null) {
                statement.setNull(7, Types.BIGINT);
            } else {
                statement.setLong(7, reviewedByUserId);
            }
            statement.setString(8, note);
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'enregistrement du statut mission.", exception);
        }
    }

    @Override
    public long countValidatedByChild(long childProfileId) {
        String sql = "SELECT COUNT(*) FROM mission_validations WHERE child_profile_id = ? AND status = 'VALIDATED'";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage des missions validees.", exception);
        }
    }

    private MissionValidation map(ResultSet rs) throws Exception {
        return new MissionValidation(
            rs.getLong("id"),
            rs.getLong("mission_id"),
            rs.getLong("child_profile_id"),
            MissionStatus.valueOf(rs.getString("status")),
            JdbcMapperUtil.toDateTime(rs, "requested_at"),
            JdbcMapperUtil.toDateTime(rs, "reviewed_at"),
            JdbcMapperUtil.nullableLong(rs, "reviewed_by_user_id"),
            rs.getString("note")
        );
    }
}
