package com.learneco.app.dao.impl;

import com.learneco.app.dao.UtilisateurDao;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireMotDePasse;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UtilisateurDaoJdbc implements UtilisateurDao {
    private final GestionnaireConnexion connectionManager;

    public UtilisateurDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Utilisateur> trouverAdulteParIdentifiants(String nomUtilisateur, String motDePasse, RoleUtilisateur role) {
        String sql = """
            SELECT id, username, role, is_premium, is_active, password_hash
            FROM users
            WHERE username = ? AND role = ? AND is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, nomUtilisateur);
            requete.setString(2, role.name());
            try (ResultSet resultat = requete.executeQuery()) {
                if (resultat.next() && UtilitaireMotDePasse.verify(motDePasse, resultat.getString("password_hash"))) {
                    return Optional.of(mapUser(resultat));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur lors de la lecture de l'utilisateur adulte.", exception);
        }
    }

    @Override
    public Optional<Utilisateur> trouverEnfantParIdentifiants(String nomUtilisateur, String motDePasse) {
        String sql = """
            SELECT cp.id AS id, cp.login_username AS username, 'CHILD' AS role,
                   COALESCE(u.is_premium, 0) AS is_premium, cp.is_active AS is_active, cp.password_hash
            FROM child_profiles cp
            JOIN users u ON u.id = cp.adult_owner_id
            WHERE cp.login_username = ? AND cp.is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, nomUtilisateur);
            try (ResultSet resultat = requete.executeQuery()) {
                if (resultat.next() && UtilitaireMotDePasse.verify(motDePasse, resultat.getString("password_hash"))) {
                    return Optional.of(mapUser(resultat));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur lors de la lecture du profil enfant.", exception);
        }
    }

    @Override
    public boolean existeNomUtilisateurAdulte(String nomUtilisateur) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, nomUtilisateur);
            try (ResultSet resultat = requete.executeQuery()) {
                return resultat.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de vérification du nom d'utilisateur.", exception);
        }
    }

    @Override
    public long creerUtilisateurAdulte(String nomUtilisateur, String motDePasse, RoleUtilisateur role, boolean premium) {
        String sql = """
            INSERT INTO users (username, password_hash, role, is_premium, is_active)
            VALUES (?, ?, ?, ?, 1)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setString(1, nomUtilisateur);
            requete.setString(2, motDePasse);
            requete.setString(3, role.name());
            requete.setInt(4, premium ? 1 : 0);
            requete.executeUpdate();

            try (ResultSet keys = requete.getGeneratedKeys()) {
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
    public boolean mettreAJourPremium(long userId, boolean premium) {
        String sql = """
            UPDATE users
            SET is_premium = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ? AND is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setInt(1, premium ? 1 : 0);
            requete.setLong(2, userId);
            return requete.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de mise a jour du statut premium.", exception);
        }
    }

    @Override
    public Optional<Utilisateur> trouverParId(long userId) {
        String sql = """
            SELECT id, username, role, is_premium, is_active
            FROM users
            WHERE id = ? AND is_active = 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, userId);
            try (ResultSet resultat = requete.executeQuery()) {
                if (resultat.next()) {
                    return Optional.of(mapUser(resultat));
                }
            }
            return Optional.empty();
        } catch (SQLException exception) {
            throw new IllegalStateException("Erreur de lecture de l'utilisateur par id.", exception);
        }
    }

    private Utilisateur mapUser(ResultSet resultat) throws SQLException {
        return new Utilisateur(
            resultat.getLong("id"),
            resultat.getString("username"),
            RoleUtilisateur.valueOf(resultat.getString("role")),
            resultat.getInt("is_premium") == 1,
            resultat.getInt("is_active") == 1
        );
    }
}
