package com.learneco.app.dao.impl;

import com.learneco.app.dao.AbonnementDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.Abonnement;
import com.learneco.app.model.enums.StatutAbonnement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class AbonnementDaoJdbc implements AbonnementDao {
    private final GestionnaireConnexion connectionManager;

    public AbonnementDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void create(long userId, double montant) {
        String sql = """
            INSERT INTO subscriptions (user_id, start_date, end_date, amount, status)
            VALUES (?, CURRENT_TIMESTAMP, datetime('now', '+1 month'), ?, 'ACTIVE')
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, userId);
            requete.setDouble(2, montant);
            requete.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation d'abonnement.", exception);
        }
    }

    @Override
    public Optional<Abonnement> findActiveByUser(long userId) {
        String sql = """
            SELECT id, user_id, start_date, end_date, amount, status
            FROM subscriptions
            WHERE user_id = ? AND status = 'ACTIVE'
            ORDER BY start_date DESC
            LIMIT 1
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, userId);
            try (ResultSet rs = requete.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Abonnement(
                        rs.getLong("id"),
                        rs.getLong("user_id"),
                        UtilitaireMappingJdbc.toDateTime(rs, "start_date"),
                        UtilitaireMappingJdbc.toDateTime(rs, "end_date"),
                        rs.getDouble("amount"),
                        StatutAbonnement.valueOf(rs.getString("status"))
                    ));
                }
            }
            return Optional.empty();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture d'abonnement.", exception);
        }
    }
}
