package com.learneco.app.dao.impl;

import com.learneco.app.dao.ParametresDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.Parametres;
import com.learneco.app.model.enums.TypeProprietaireParametres;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class ParametresDaoJdbc implements ParametresDao {
    private final GestionnaireConnexion connectionManager;

    public ParametresDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Parametres> findByOwner(TypeProprietaireParametres typeProprietaire, long idProprietaire) {
        String sql = """
            SELECT id, owner_type, owner_id, notifications_missions, notifications_validation,
                   notifications_ranking, privacy_mode, parental_control_enabled
            FROM settings
            WHERE owner_type = ? AND owner_id = ?
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, typeProprietaire.name());
            requete.setLong(2, idProprietaire);
            try (ResultSet rs = requete.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Parametres(
                        rs.getLong("id"),
                        TypeProprietaireParametres.valueOf(rs.getString("owner_type")),
                        rs.getLong("owner_id"),
                        UtilitaireMappingJdbc.toBoolean(rs, "notifications_missions"),
                        UtilitaireMappingJdbc.toBoolean(rs, "notifications_validation"),
                        UtilitaireMappingJdbc.toBoolean(rs, "notifications_ranking"),
                        UtilitaireMappingJdbc.toBoolean(rs, "privacy_mode"),
                        UtilitaireMappingJdbc.toBoolean(rs, "parental_control_enabled")
                    ));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des parametres.", exception);
        }
    }

    @Override
    public void upsert(Parametres settings) {
        String sql = """
            INSERT INTO settings
            (owner_type, owner_id, notifications_missions, notifications_validation, notifications_ranking, privacy_mode, parental_control_enabled)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(owner_type, owner_id)
            DO UPDATE SET
              notifications_missions = excluded.notifications_missions,
              notifications_validation = excluded.notifications_validation,
              notifications_ranking = excluded.notifications_ranking,
              privacy_mode = excluded.privacy_mode,
              parental_control_enabled = excluded.parental_control_enabled,
              updated_at = CURRENT_TIMESTAMP
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setString(1, settings.getTypeProprietaire().name());
            requete.setLong(2, settings.getIdProprietaire());
            requete.setInt(3, settings.isNotificationsMissions() ? 1 : 0);
            requete.setInt(4, settings.isNotificationsValidation() ? 1 : 0);
            requete.setInt(5, settings.isNotificationsClassement() ? 1 : 0);
            requete.setInt(6, settings.isModeConfidentialite() ? 1 : 0);
            requete.setInt(7, settings.isControleParentalActif() ? 1 : 0);
            requete.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'enregistrement des parametres.", exception);
        }
    }
}
