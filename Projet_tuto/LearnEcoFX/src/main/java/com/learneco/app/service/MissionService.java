package com.learneco.app.service;

import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.MissionValidationDao;
import com.learneco.app.model.Mission;
import com.learneco.app.model.MissionValidation;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.MissionStatus;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.InputValidator;

import java.util.List;

public class MissionService {
    private final MissionDao missionDao;
    private final MissionValidationDao missionValidationDao;
    private final ChildProfileService childProfileService;
    private final AccessControlService accessControlService;

    public MissionService(MissionDao missionDao,
                          MissionValidationDao missionValidationDao,
                          ChildProfileService childProfileService,
                          AccessControlService accessControlService) {
        this.missionDao = missionDao;
        this.missionValidationDao = missionValidationDao;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    public List<Mission> listAvailableMissions(User user) {
        return missionDao.findActiveForPremium(user.isPremium());
    }

    public List<MissionValidation> listChildMissionStates(long childProfileId) {
        return missionValidationDao.findByChild(childProfileId);
    }

    public void markCompletedByChild(User childUser, long missionId) {
        if (childUser.getRole() != UserRole.CHILD) {
            throw new BusinessException("Seul un enfant peut marquer une mission comme completee.");
        }
        Mission mission = missionDao.findById(missionId)
            .orElseThrow(() -> new BusinessException("Mission introuvable."));
        if (mission.isPremium() && !childUser.isPremium()) {
            throw new BusinessException("Cette mission est reservee aux comptes Premium.");
        }
        missionValidationDao.upsertStatus(missionId, childUser.getId(), MissionStatus.PENDING_VALIDATION, null, null);
    }

    public List<MissionValidation> listPendingForAdult(User adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.requireOwnedChild(adultUser, selectedChildId);
        }
        return missionValidationDao.findPendingForAdult(adultUser.getId(), selectedChildId);
    }

    public void validateByAdult(User adultUser, long missionId, long childProfileId) {
        accessControlService.requireAdult(adultUser);
        childProfileService.requireOwnedChild(adultUser, childProfileId);
        Mission mission = missionDao.findById(missionId).orElseThrow(() -> new BusinessException("Mission introuvable."));
        MissionValidation current = missionValidationDao.findByMissionAndChild(missionId, childProfileId)
            .orElseThrow(() -> new BusinessException("La mission n'est pas en attente pour cet enfant."));
        if (current.getStatus() != MissionStatus.PENDING_VALIDATION) {
            throw new BusinessException("Seules les missions en attente peuvent etre validees.");
        }
        missionValidationDao.upsertStatus(missionId, childProfileId, MissionStatus.VALIDATED, adultUser.getId(), "Validee");
        childProfileService.addScore(childProfileId, mission.getPoints());
    }

    public void rejectByAdult(User adultUser, long missionId, long childProfileId) {
        accessControlService.requireAdult(adultUser);
        childProfileService.requireOwnedChild(adultUser, childProfileId);
        MissionValidation current = missionValidationDao.findByMissionAndChild(missionId, childProfileId)
            .orElseThrow(() -> new BusinessException("La mission n'est pas en attente pour cet enfant."));
        if (current.getStatus() != MissionStatus.PENDING_VALIDATION) {
            throw new BusinessException("Seules les missions en attente peuvent etre rejetees.");
        }
        missionValidationDao.upsertStatus(missionId, childProfileId, MissionStatus.NOT_COMPLETED, adultUser.getId(), "Rejetee");
    }

    public long createCustomMission(User adultUser, String title, String description, String iconKey, int points, boolean premiumMission) {
        accessControlService.requireAdult(adultUser);
        accessControlService.requirePremium(adultUser, "Creation de mission personnalisee");
        InputValidator.requireNonBlank(title, "Le titre mission est requis.");
        InputValidator.requireNonBlank(description, "La description mission est requise.");
        InputValidator.requireNonBlank(iconKey, "L'icone mission est requise.");
        if (points <= 0) {
            throw new BusinessException("Les points mission doivent etre strictement positifs.");
        }
        Mission mission = new Mission(0L, title.trim(), description.trim(), iconKey.trim(), points, premiumMission, adultUser.getId(), true, true);
        return missionDao.createCustomMission(mission);
    }
}
