package com.learneco.app.dao.impl;

import com.learneco.app.dao.ChildProfileDao;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.ChildProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChildProfileDaoJdbc implements ChildProfileDao {
    private final ConnectionManager connectionManager;

    public ChildProfileDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(ChildProfile profile, String password) {
        String sql = """
            INSERT INTO child_profiles
            (adult_owner_id, display_name, age, avatar, login_username, password_hash, theme_color, score, level, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, profile.getAdultOwnerId());
            statement.setString(2, profile.getDisplayName());
            statement.setInt(3, profile.getAge());
            statement.setString(4, profile.getAvatar());
            statement.setString(5, profile.getLoginUsername());
            statement.setString(6, password);
            statement.setString(7, profile.getThemeColor());
            statement.setInt(8, profile.getScore());
            statement.setInt(9, profile.getLevel());
            statement.setInt(10, profile.isActive() ? 1 : 0);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant du profil enfant.");
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de creation du profil enfant.", exception);
        }
    }

    @Override
    public Optional<ChildProfile> findById(long id) {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture du profil enfant.", exception);
        }
    }

    @Override
    public Optional<ChildProfile> findByLoginUsername(String loginUsername) {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE login_username = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loginUsername);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture du login enfant.", exception);
        }
    }

    @Override
    public List<ChildProfile> findByAdultOwner(long adultOwnerId) {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE adult_owner_id = ? AND is_active = 1
            ORDER BY display_name
            """;
        List<ChildProfile> children = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, adultOwnerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    children.add(map(rs));
                }
            }
            return children;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture des profils enfants.", exception);
        }
    }

    @Override
    public List<ChildProfile> findAllActive() {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE is_active = 1
            ORDER BY score DESC, display_name ASC
            """;
        List<ChildProfile> children = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                children.add(map(rs));
            }
            return children;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture globale des profils enfants.", exception);
        }
    }

    @Override
    public long countByAdultOwner(long adultOwnerId) {
        String sql = "SELECT COUNT(*) FROM child_profiles WHERE adult_owner_id = ? AND is_active = 1";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, adultOwnerId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de comptage des profils enfants.", exception);
        }
    }

    @Override
    public boolean update(ChildProfile profile) {
        String sql = """
            UPDATE child_profiles
            SET display_name = ?, age = ?, avatar = ?, theme_color = ?, login_username = ?, score = ?, level = ?, is_active = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND adult_owner_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, profile.getDisplayName());
            statement.setInt(2, profile.getAge());
            statement.setString(3, profile.getAvatar());
            statement.setString(4, profile.getThemeColor());
            statement.setString(5, profile.getLoginUsername());
            statement.setInt(6, profile.getScore());
            statement.setInt(7, profile.getLevel());
            statement.setInt(8, profile.isActive() ? 1 : 0);
            statement.setLong(9, profile.getId());
            statement.setLong(10, profile.getAdultOwnerId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour du profil enfant.", exception);
        }
    }

    @Override
    public boolean updateCredentials(long childId, long adultOwnerId, String loginUsername, String passwordHash) {
        String sql = """
            UPDATE child_profiles
            SET login_username = ?, password_hash = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND adult_owner_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loginUsername);
            statement.setString(2, passwordHash);
            statement.setLong(3, childId);
            statement.setLong(4, adultOwnerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour des identifiants enfant.", exception);
        }
    }

    @Override
    public void addScoreAndRefreshLevel(long childId, int deltaScore) {
        String sql = """
            UPDATE child_profiles
            SET score = score + ?,
                level = ((score + ?) / 100) + 1,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, deltaScore);
            statement.setInt(2, deltaScore);
            statement.setLong(3, childId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour score/niveau enfant.", exception);
        }
    }

    @Override
    public boolean deleteByIdAndOwner(long id, long adultOwnerId) {
        String sql = "DELETE FROM child_profiles WHERE id = ? AND adult_owner_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.setLong(2, adultOwnerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de suppression du profil enfant.", exception);
        }
    }

    private ChildProfile map(ResultSet rs) throws SQLException {
        return new ChildProfile(
            rs.getLong("id"),
            rs.getLong("adult_owner_id"),
            rs.getString("display_name"),
            rs.getInt("age"),
            rs.getString("avatar"),
            rs.getString("theme_color"),
            rs.getString("login_username"),
            rs.getInt("score"),
            rs.getInt("level"),
            rs.getInt("is_active") == 1
        );
    }
}
