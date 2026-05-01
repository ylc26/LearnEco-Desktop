package com.learneco.app.dao;

import com.learneco.app.model.Mission;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux missions écologiques, communes ou personnalisées.
 */
public interface MissionDao {
    Optional<Mission> trouverParId(long id);

    List<Mission> findActiveForPremium(boolean premium);

    long creerMissionPersonnalisee(Mission mission);
}
