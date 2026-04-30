package com.learneco.app.dao.impl;

import com.learneco.app.dao.UserDao;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UserDaoJdbc implements UserDao {
    private final ConnectionManager connectionManager;

    public UserDaoJdbc(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<User> findAdultByCredentials(String username, String password, UserRole role) {
        String sql = """
            SELECT id, username, role, is_premium, is_active, password_hash
            FROM users
            WHERE username = ? AND role = ? AND is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, role.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && PasswordUtil.verify(password, resultSet.getString("password_hash"))) {
                    return Optional.of(mapUser(resultSet));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur lors de la lecture de l'utilisateur adulte.", exception);
        }
    }

    @Override
    public Optional<User> findChildByCredentials(String username, String password) {
        String sql = """
            SELECT cp.id AS id, cp.login_username AS username, 'CHILD' AS role,
                   COALESCE(u.is_premium, 0) AS is_premium, cp.is_active AS is_active, cp.password_hash
            FROM child_profiles cp
            JOIN users u ON u.id = cp.adult_owner_id
            WHERE cp.login_username = ? AND cp.is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && PasswordUtil.verify(password, resultSet.getString("password_hash"))) {
                    return Optional.of(mapUser(resultSet));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur lors de la lecture du profil enfant.", exception);
        }
    }

    @Override
    public boolean existsAdultUsername(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de vérification du nom d'utilisateur.", exception);
        }
    }

    @Override
    public long createAdultUser(String username, String password, UserRole role, boolean premium) {
        String sql = """
            INSERT INTO users (username, password_hash, role, is_premium, is_active)
            VALUES (?, ?, ?, ?, 1)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, role.name());
            statement.setInt(4, premium ? 1 : 0);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant du nouvel utilisateur.");
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur lors de la création du compte adulte.", exception);
        }
    }

    @Override
    public boolean updatePremium(long userId, boolean premium) {
        String sql = """
            UPDATE users
            SET is_premium = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, premium ? 1 : 0);
            statement.setLong(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour du statut premium.", exception);
        }
    }

    @Override
    public Optional<User> findById(long userId) {
        String sql = """
            SELECT id, username, role, is_premium, is_active
            FROM users
            WHERE id = ? AND is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture de l'utilisateur par id.", exception);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
            resultSet.getLong("id"),
            resultSet.getString("username"),
            UserRole.valueOf(resultSet.getString("role")),
            resultSet.getInt("is_premium") == 1,
            resultSet.getInt("is_active") == 1
        );
    }
}
