package com.learneco.app.dao;

import com.learneco.app.model.MissionValidation;
import com.learneco.app.model.enums.MissionStatus;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux demandes de validation des missions enfant.
 */
public interface MissionValidationDao {
    Optional<MissionValidation> findByMissionAndChild(long missionId, long childProfileId);

    List<MissionValidation> findByChild(long childProfileId);

    List<MissionValidation> findPendingForAdult(long adultUserId, Long selectedChildId);

    void upsertStatus(long missionId, long childProfileId, MissionStatus status, Long reviewedByUserId, String note);

    long countValidatedByChild(long childProfileId);
}
