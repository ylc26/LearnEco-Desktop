package com.learneco.app.dao.impl;

import com.learneco.app.dao.ProfilEnfantDao;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.ProfilEnfant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProfilEnfantDaoJdbc implements ProfilEnfantDao {
    private final GestionnaireConnexion connectionManager;

    public ProfilEnfantDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(ProfilEnfant profile, String motDePasse) {
        String sql = """
            INSERT INTO child_profiles
            (adult_owner_id, display_name, age, avatar, login_username, password_hash, theme_color, score, level, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setLong(1, profile.getIdAdulteResponsable());
            requete.setString(2, profile.getNomAffiche());
            requete.setInt(3, profile.getAge());
            requete.setString(4, profile.getAvatar());
            requete.setString(5, profile.getIdentifiantConnexion());
            requete.setString(6, motDePasse);
            requete.setString(7, profile.getCouleurTheme());
            requete.setInt(8, profile.getScore());
            requete.setInt(9, profile.getNiveau());
            requete.setInt(10, profile.isActif() ? 1 : 0);
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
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
    public Optional<ProfilEnfant> trouverParId(long id) {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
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
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture du profil enfant.", exception);
        }
    }

    @Override
    public Optional<ProfilEnfant> findByLoginUsername(String identifiantConnexion) {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE login_username = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, identifiantConnexion);
            try (ResultSet rs = requete.executeQuery()) {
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
    public List<ProfilEnfant> findByAdultOwner(long idAdulteResponsable) {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE adult_owner_id = ? AND is_active = 1
            ORDER BY display_name
            """;
        List<ProfilEnfant> children = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idAdulteResponsable);
            try (ResultSet rs = requete.executeQuery()) {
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
    public List<ProfilEnfant> trouverTousActifs() {
        String sql = """
            SELECT id, adult_owner_id, display_name, age, avatar, theme_color, login_username, score, level, is_active
            FROM child_profiles
            WHERE is_active = 1
            ORDER BY score DESC, display_name ASC
            """;
        List<ProfilEnfant> children = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql);
             ResultSet rs = requete.executeQuery()) {
            while (rs.next()) {
                children.add(map(rs));
            }
            return children;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture globale des profils enfants.", exception);
        }
    }

    @Override
    public long countByAdultOwner(long idAdulteResponsable) {
        String sql = "SELECT COUNT(*) FROM child_profiles WHERE adult_owner_id = ? AND is_active = 1";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idAdulteResponsable);
            try (ResultSet rs = requete.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de comptage des profils enfants.", exception);
        }
    }

    @Override
    public boolean update(ProfilEnfant profile) {
        String sql = """
            UPDATE child_profiles
            SET display_name = ?, age = ?, avatar = ?, theme_color = ?, login_username = ?, score = ?, level = ?, is_active = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND adult_owner_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, profile.getNomAffiche());
            requete.setInt(2, profile.getAge());
            requete.setString(3, profile.getAvatar());
            requete.setString(4, profile.getCouleurTheme());
            requete.setString(5, profile.getIdentifiantConnexion());
            requete.setInt(6, profile.getScore());
            requete.setInt(7, profile.getNiveau());
            requete.setInt(8, profile.isActif() ? 1 : 0);
            requete.setLong(9, profile.getId());
            requete.setLong(10, profile.getIdAdulteResponsable());
            return requete.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour du profil enfant.", exception);
        }
    }

    @Override
    public boolean updateCredentials(long childId, long idAdulteResponsable, String identifiantConnexion, String hashMotDePasse) {
        String sql = """
            UPDATE child_profiles
            SET login_username = ?, password_hash = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND adult_owner_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, identifiantConnexion);
            requete.setString(2, hashMotDePasse);
            requete.setLong(3, childId);
            requete.setLong(4, idAdulteResponsable);
            return requete.executeUpdate() > 0;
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
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setInt(1, deltaScore);
            requete.setInt(2, deltaScore);
            requete.setLong(3, childId);
            requete.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour score/niveau enfant.", exception);
        }
    }

    @Override
    public boolean deleteByIdAndOwner(long id, long idAdulteResponsable) {
        String sql = "DELETE FROM child_profiles WHERE id = ? AND adult_owner_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, id);
            requete.setLong(2, idAdulteResponsable);
            return requete.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de suppression du profil enfant.", exception);
        }
    }

    private ProfilEnfant map(ResultSet rs) throws SQLException {
        return new ProfilEnfant(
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
