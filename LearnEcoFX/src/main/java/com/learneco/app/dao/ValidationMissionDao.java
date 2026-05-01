package com.learneco.app.dao;

import com.learneco.app.model.ValidationMission;
import com.learneco.app.model.enums.StatutMission;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux demandes de validation des missions enfant.
 */
public interface ValidationMissionDao {
    Optional<ValidationMission> trouverParMissionEtEnfant(long missionId, long idProfilEnfant);

    List<ValidationMission> trouverParEnfant(long idProfilEnfant);

    List<ValidationMission> trouverEnAttentePourAdulte(long adultUserId, Long selectedChildId);

    void upsertStatus(long missionId, long idProfilEnfant, StatutMission statut, Long idUtilisateurValidateur, String note);

    long compterValideesParEnfant(long idProfilEnfant);
}
