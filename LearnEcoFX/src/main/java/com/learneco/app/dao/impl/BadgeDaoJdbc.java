package com.learneco.app.dao.impl;

import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.Badge;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BadgeDaoJdbc implements BadgeDao {
    private final GestionnaireConnexion connectionManager;

    public BadgeDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public long create(Badge badge) {
        String sql = """
            INSERT INTO badges (name, description, icon, created_by_user_id, mission_id, is_custom, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setString(1, badge.getName());
            requete.setString(2, badge.getDescription());
            requete.setString(3, badge.getIcon());
            if (badge.getIdUtilisateurCreateur() == null) {
                requete.setNull(4, Types.BIGINT);
            } else {
                requete.setLong(4, badge.getIdUtilisateurCreateur());
            }
            if (badge.getMissionId() == null) {
                requete.setNull(5, Types.BIGINT);
            } else {
                requete.setLong(5, badge.getMissionId());
            }
            requete.setInt(6, badge.isPersonnalise() ? 1 : 0);
            requete.setInt(7, badge.isActif() ? 1 : 0);
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant badge.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation badge.", exception);
        }
    }

    @Override
    public List<Badge> findActive() {
        String sql = """
            SELECT id, name, description, icon, created_by_user_id, mission_id, is_custom, is_active
            FROM badges
            WHERE is_active = 1
            ORDER BY id
            """;
        List<Badge> badges = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql);
             ResultSet rs = requete.executeQuery()) {
            while (rs.next()) {
                badges.add(new Badge(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("icon"),
                    UtilitaireMappingJdbc.nullableLong(rs, "created_by_user_id"),
                    UtilitaireMappingJdbc.nullableLong(rs, "mission_id"),
                    UtilitaireMappingJdbc.toBoolean(rs, "is_custom"),
                    UtilitaireMappingJdbc.toBoolean(rs, "is_active")
                ));
            }
            return badges;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture badges.", exception);
        }
    }
}
