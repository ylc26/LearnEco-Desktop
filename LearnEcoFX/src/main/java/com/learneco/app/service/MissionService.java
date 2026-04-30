package com.learneco.app.service;

import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.MissionValidationDao;
import com.learneco.app.model.Mission;
import com.learneco.app.model.MissionValidation;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.MissionStatus;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.InputValidator;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class MissionService {
    private static final int DAILY_STANDARD_MISSIONS = 5;
    private static final int DAILY_PREMIUM_MISSIONS = 5;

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

    public List<Mission> listDailyMissions(User user, long childProfileId) {
        if (user.getRole() == UserRole.CHILD && user.getId() != childProfileId) {
            throw new BusinessException("Un enfant ne peut voir que ses propres missions.");
        }
        if (user.getRole() != UserRole.CHILD) {
            childProfileService.requireOwnedChild(user, childProfileId);
        }

        List<Mission> available = missionDao.findActiveForPremium(user.isPremium());
        List<Mission> standard = pickDaily(
            available.stream().filter(mission -> !mission.isPremium()).toList(),
            childProfileId,
            false,
            DAILY_STANDARD_MISSIONS
        );
        if (!user.isPremium()) {
            return standard;
        }

        List<Mission> premium = pickDaily(
            available.stream().filter(Mission::isPremium).toList(),
            childProfileId,
            true,
            DAILY_PREMIUM_MISSIONS
        );
        return java.util.stream.Stream.concat(standard.stream(), premium.stream()).toList();
    }

    public List<MissionValidation> listChildMissionStates(long childProfileId) {
        LocalDate today = LocalDate.now();
        return missionValidationDao.findByChild(childProfileId).stream()
            .filter(validation -> isFromDate(validation, today))
            .toList();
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

    public long createCustomMission(User adultUser, String title, String description, String iconKey, int points) {
        accessControlService.requireAdult(adultUser);
        accessControlService.requirePremium(adultUser, "Creation de mission personnalisee");
        InputValidator.requireNonBlank(title, "Le titre mission est requis.");
        InputValidator.requireNonBlank(description, "La description mission est requise.");
        InputValidator.requireNonBlank(iconKey, "L'icone mission est requise.");
        if (points <= 0) {
            throw new BusinessException("Les points mission doivent etre strictement positifs.");
        }
        Mission mission = new Mission(0L, title.trim(), description.trim(), AssetCatalog.normalizeMissionIconKey(iconKey), points, true, adultUser.getId(), true, true);
        return missionDao.createCustomMission(mission);
    }

    private List<Mission> pickDaily(List<Mission> missions, long childProfileId, boolean premium, int limit) {
        LocalDate today = LocalDate.now();
        return missions.stream()
            .sorted(Comparator.comparingLong(mission -> dailyOrder(mission, childProfileId, today, premium)))
            .limit(limit)
            .toList();
    }

    private long dailyOrder(Mission mission, long childProfileId, LocalDate date, boolean premium) {
        String seed = date + ":" + childProfileId + ":" + premium + ":" + mission.getId();
        return Integer.toUnsignedLong(seed.hashCode());
    }

    private boolean isFromDate(MissionValidation validation, LocalDate date) {
        if (validation.getRequestedAt() != null && validation.getRequestedAt().toLocalDate().equals(date)) {
            return true;
        }
        return validation.getReviewedAt() != null && validation.getReviewedAt().toLocalDate().equals(date);
    }
}
