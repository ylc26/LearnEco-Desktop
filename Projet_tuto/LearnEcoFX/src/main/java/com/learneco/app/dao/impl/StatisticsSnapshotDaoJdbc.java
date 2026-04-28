package com.learneco.app.dao.impl;

import com.learneco.app.dao.StatisticsSnapshotDao;
import com.learneco.app.dao.impl.mapper.JdbcMapperUtil;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.StatisticsSnapshot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StatisticsSnapshotDaoJdbc implements StatisticsSnapshotDao {
    private final ConnectionManager connectionManager;

    public StatisticsSnapshotDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(StatisticsSnapshot snapshot) {
        String sql = """
            INSERT INTO statistics_snapshots
            (child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played, snapshot_at)
            VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, snapshot.getChildProfileId());
            statement.setInt(2, snapshot.getTotalScore());
            statement.setInt(3, snapshot.getLevel());
            statement.setInt(4, snapshot.getMissionsCompleted());
            statement.setInt(5, snapshot.getQuizzesCompleted());
            statement.setInt(6, snapshot.getMiniGamesPlayed());
            if (snapshot.getSnapshotAt() == null) {
                statement.setNull(7, Types.VARCHAR);
            } else {
                statement.setString(7, snapshot.getSnapshotAt().toString());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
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
    public Optional<StatisticsSnapshot> findLatestByChild(long childProfileId) {
        String sql = """
            SELECT id, child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played, snapshot_at
            FROM statistics_snapshots
            WHERE child_profile_id = ?
            ORDER BY snapshot_at DESC
            LIMIT 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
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
    public List<StatisticsSnapshot> findByChild(long childProfileId) {
        String sql = """
            SELECT id, child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played, snapshot_at
            FROM statistics_snapshots
            WHERE child_profile_id = ?
            ORDER BY snapshot_at DESC
            """;
        List<StatisticsSnapshot> rows = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, childProfileId);
            try (ResultSet rs = statement.executeQuery()) {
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
    public List<StatisticsSnapshot> findForAdultBySelectedChild(long adultUserId, Long selectedChildId) {
        String sql = """
            SELECT ss.id, ss.child_profile_id, ss.total_score, ss.level, ss.missions_completed,
                   ss.quizzes_completed, ss.mini_games_played, ss.snapshot_at
            FROM statistics_snapshots ss
            JOIN child_profiles cp ON cp.id = ss.child_profile_id
            WHERE cp.adult_owner_id = ? AND (? IS NULL OR ss.child_profile_id = ?)
            ORDER BY ss.snapshot_at DESC
            """;
        List<StatisticsSnapshot> rows = new ArrayList<>();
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
                    rows.add(map(rs));
                }
            }
            return rows;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture statistiques adultes.", exception);
        }
    }

    private StatisticsSnapshot map(ResultSet rs) throws Exception {
        return new StatisticsSnapshot(
            rs.getLong("id"),
            rs.getLong("child_profile_id"),
            rs.getInt("total_score"),
            rs.getInt("level"),
            rs.getInt("missions_completed"),
            rs.getInt("quizzes_completed"),
            rs.getInt("mini_games_played"),
            JdbcMapperUtil.toDateTime(rs, "snapshot_at")
        );
    }
}
