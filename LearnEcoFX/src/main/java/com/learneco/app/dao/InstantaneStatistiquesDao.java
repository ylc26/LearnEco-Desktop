package com.learneco.app.dao;

import com.learneco.app.model.InstantaneStatistiques;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux instantanés statistiques historisés.
 */
public interface InstantaneStatistiquesDao {
    long create(InstantaneStatistiques snapshot);

    Optional<InstantaneStatistiques> trouverDernierParEnfant(long idProfilEnfant);

    List<InstantaneStatistiques> trouverParEnfant(long idProfilEnfant);

    List<InstantaneStatistiques> trouverPourAdulteParEnfantSelectionne(long adultUserId, Long selectedChildId);
}
