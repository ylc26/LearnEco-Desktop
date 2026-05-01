package com.learneco.app.dao.impl;

import com.learneco.app.dao.BadgeEnfantDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.BadgeEnfant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BadgeEnfantDaoJdbc implements BadgeEnfantDao {
    private final GestionnaireConnexion connectionManager;

    public BadgeEnfantDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public void assign(long idProfilEnfant, long badgeId) {
        String sql = """
            INSERT OR IGNORE INTO child_badges (child_profile_id, badge_id, awarded_at)
            VALUES (?, ?, CURRENT_TIMESTAMP)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            requete.setLong(2, badgeId);
            requete.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur d'attribution du badge.", exception);
        }
    }

    @Override
    public List<BadgeEnfant> trouverParEnfant(long idProfilEnfant) {
        String sql = """
            SELECT child_profile_id, badge_id, awarded_at
            FROM child_badges
            WHERE child_profile_id = ?
            ORDER BY awarded_at DESC
            """;
        List<BadgeEnfant> elements = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    elements.add(new BadgeEnfant(
                        rs.getLong("child_profile_id"),
                        rs.getLong("badge_id"),
                        UtilitaireMappingJdbc.toDateTime(rs, "awarded_at")
                    ));
                }
            }
            return elements;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des badges enfant.", exception);
        }
    }

    @Override
    public long compterParEnfant(long idProfilEnfant) {
        String sql = "SELECT COUNT(*) FROM child_badges WHERE child_profile_id = ?";
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setLong(1, idProfilEnfant);
            try (ResultSet rs = requete.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de comptage des badges enfant.", exception);
        }
    }
}
