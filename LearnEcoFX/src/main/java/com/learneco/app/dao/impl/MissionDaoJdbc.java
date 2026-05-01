package com.learneco.app.dao.impl;

import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.impl.mapper.UtilitaireMappingJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.model.Mission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MissionDaoJdbc implements MissionDao {
    private final GestionnaireConnexion connectionManager;

    public MissionDaoJdbc(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Mission> trouverParId(long id) {
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, created_by_user_id, is_custom, is_active
            FROM missions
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
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture d'une mission.", exception);
        }
    }

    @Override
    public List<Mission> findActiveForPremium(boolean premium) {
        String sql = """
            SELECT id, title, description, icon_key, points, is_premium, created_by_user_id, is_custom, is_active
            FROM missions
            WHERE is_active = 1 AND (? = 1 OR is_premium = 0)
            ORDER BY is_premium, id
            """;
        List<Mission> missions = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql)) {
            requete.setInt(1, premium ? 1 : 0);
            try (ResultSet rs = requete.executeQuery()) {
                while (rs.next()) {
                    missions.add(map(rs));
                }
            }
            return missions;
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de lecture des missions.", exception);
        }
    }

    @Override
    public long creerMissionPersonnalisee(Mission mission) {
        String sql = """
            INSERT INTO missions (title, description, icon_key, points, is_premium, created_by_user_id, is_custom, is_active)
            VALUES (?, ?, ?, ?, ?, ?, 1, 1)
            """;
        try (Connection connection = connectionManager.getConnection();
             PreparedStatement requete = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setString(1, mission.getTitre());
            requete.setString(2, mission.getDescription());
            requete.setString(3, mission.getCleIcone());
            requete.setInt(4, mission.getPoints());
            requete.setInt(5, mission.isPremium() ? 1 : 0);
            if (mission.getIdUtilisateurCreateur() == null) {
                requete.setNull(6, java.sql.Types.BIGINT);
            } else {
                requete.setLong(6, mission.getIdUtilisateurCreateur());
            }
            requete.executeUpdate();
            try (ResultSet keys = requete.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new IllegalStateException("Impossible de recuperer l'identifiant mission.");
        } catch (Exception exception) {
            throw new IllegalStateException("Erreur de creation de mission personnalisée.", exception);
        }
    }

    private Mission map(ResultSet rs) throws SQLException {
        return new Mission(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("icon_key"),
            rs.getInt("points"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_premium"),
            UtilitaireMappingJdbc.nullableLong(rs, "created_by_user_id"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_custom"),
            UtilitaireMappingJdbc.toBoolean(rs, "is_active")
        );
    }
}
