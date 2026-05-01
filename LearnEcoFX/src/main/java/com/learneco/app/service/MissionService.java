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

/**
 * Service qui gère toute la logique métier des missions écologiques.
 * Une mission = une tâche que l'enfant doit accomplir (ex: recycler, économiser l'eau...).
 *
 * Workflow : enfant marque comme faite → parent valide → enfant gagne des points.
 */
public class MissionService {

    // Nombre de missions proposées par jour à chaque enfant
    private static final int DAILY_STANDARD_MISSIONS = 5;
    private static final int DAILY_PREMIUM_MISSIONS = 5;  // missions premium en plus

    // Les DAOs pour accéder aux tables missions et mission_validations en BDD
    private final MissionDao missionDao;
    private final MissionValidationDao missionValidationDao;

    // Services dont on a besoin pour certaines vérifications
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

    /**
     * Retourne toutes les missions disponibles pour un utilisateur.
     * Les utilisateurs premium voient aussi les missions premium en plus.
     */
    public List<Mission> listAvailableMissions(User user) {
        return missionDao.findActiveForPremium(user.isPremium());
    }

    /**
     * Retourne les missions du jour pour un enfant donné.
     * On tire une sélection pseudo-aléatoire basée sur la date + l'ID de l'enfant
     * pour que chaque enfant ait des missions différentes mais cohérentes dans la journée.
     */
    public List<Mission> listDailyMissions(User user, long childProfileId) {
        // Un enfant ne peut voir que ses propres missions, pas celles des autres
        if (user.getRole() == UserRole.CHILD && user.getId() != childProfileId) {
            throw new BusinessException("Un enfant ne peut voir que ses propres missions.");
        }
        // Un adulte doit posséder l'enfant pour accéder à ses missions
        if (user.getRole() != UserRole.CHILD) {
            childProfileService.requireOwnedChild(user, childProfileId);
        }

        List<Mission> available = missionDao.findActiveForPremium(user.isPremium());

        // On prend les missions standard (accessibles à tous)
        List<Mission> standard = pickDaily(
            available.stream().filter(mission -> !mission.isPremium()).toList(),
            childProfileId,
            false,
            DAILY_STANDARD_MISSIONS
        );

        // Si pas premium, on s'arrête là
        if (!user.isPremium()) {
            return standard;
        }

        // Sinon on ajoute aussi les missions premium
        List<Mission> premium = pickDaily(
            available.stream().filter(Mission::isPremium).toList(),
            childProfileId,
            true,
            DAILY_PREMIUM_MISSIONS
        );
        return java.util.stream.Stream.concat(standard.stream(), premium.stream()).toList();
    }

    /**
     * Retourne l'état des missions d'un enfant pour aujourd'hui.
     * Utile pour savoir lesquelles sont faites, en attente, validées...
     */
    public List<MissionValidation> listChildMissionStates(long childProfileId) {
        LocalDate today = LocalDate.now();
        // On filtre pour ne garder que les validations d'aujourd'hui
        return missionValidationDao.findByChild(childProfileId).stream()
            .filter(validation -> isFromDate(validation, today))
            .toList();
    }

    /**
     * L'enfant déclare qu'il a terminé une mission.
     * Elle passe en statut PENDING_VALIDATION : un adulte doit encore valider.
     */
    public void markCompletedByChild(User childUser, long missionId) {
        // Seul un enfant peut marquer une mission comme faite
        if (childUser.getRole() != UserRole.CHILD) {
            throw new BusinessException("Seul un enfant peut marquer une mission comme completee.");
        }
        Mission mission = missionDao.findById(missionId)
            .orElseThrow(() -> new BusinessException("Mission introuvable."));

        // On vérifie qu'un enfant non-premium n'accède pas à une mission premium
        if (mission.isPremium() && !childUser.isPremium()) {
            throw new BusinessException("Cette mission est reservee aux comptes Premium.");
        }
        // On enregistre en BDD que la mission est en attente de validation
        missionValidationDao.upsertStatus(missionId, childUser.getId(), MissionStatus.PENDING_VALIDATION, null, null);
    }

    /**
     * Retourne les missions en attente de validation pour un adulte.
     * Si un enfant est sélectionné, on filtre uniquement ses missions.
     */
    public List<MissionValidation> listPendingForAdult(User adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.requireOwnedChild(adultUser, selectedChildId);
        }
        return missionValidationDao.findPendingForAdult(adultUser.getId(), selectedChildId);
    }

    /**
     * Un adulte valide une mission complétée par un enfant.
     * L'enfant gagne ses points suite à la validation.
     */
    public void validateByAdult(User adultUser, long missionId, long childProfileId) {
        accessControlService.requireAdult(adultUser);
        childProfileService.requireOwnedChild(adultUser, childProfileId);

        Mission mission = missionDao.findById(missionId).orElseThrow(() -> new BusinessException("Mission introuvable."));
        MissionValidation current = missionValidationDao.findByMissionAndChild(missionId, childProfileId)
            .orElseThrow(() -> new BusinessException("La mission n'est pas en attente pour cet enfant."));

        // On peut seulement valider une mission qui est bien en attente
        if (current.getStatus() != MissionStatus.PENDING_VALIDATION) {
            throw new BusinessException("Seules les missions en attente peuvent etre validees.");
        }

        missionValidationDao.upsertStatus(missionId, childProfileId, MissionStatus.VALIDATED, adultUser.getId(), "Validee");

        // L'enfant reçoit ses points de récompense
        childProfileService.addScore(childProfileId, mission.getPoints());
    }

    /**
     * Un adulte rejette une mission (l'enfant l'a mal faite ou l'a pas faite).
     * La mission repasse en NOT_COMPLETED.
     */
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

    /**
     * Permet à un adulte premium de créer une mission personnalisée.
     * Réservé aux comptes premium : fonctionnalité avancée.
     */
    public long createCustomMission(User adultUser, String title, String description, String iconKey, int points) {
        accessControlService.requireAdult(adultUser);
        accessControlService.requirePremium(adultUser, "Creation de mission personnalisee");

        // Validation des champs obligatoires
        InputValidator.requireNonBlank(title, "Le titre mission est requis.");
        InputValidator.requireNonBlank(description, "La description mission est requise.");
        InputValidator.requireNonBlank(iconKey, "L'icone mission est requise.");
        if (points <= 0) {
            throw new BusinessException("Les points mission doivent etre strictement positifs.");
        }

        Mission mission = new Mission(0L, title.trim(), description.trim(),
            AssetCatalog.normalizeMissionIconKey(iconKey), points, true, adultUser.getId(), true, true);
        return missionDao.createCustomMission(mission);
    }

    /**
     * Sélectionne un sous-ensemble de missions pour la journée d'un enfant.
     * L'ordre est déterministe mais varie selon la date et l'ID de l'enfant
     * (même enfant = mêmes missions dans la journée, différent le lendemain).
     */
    private List<Mission> pickDaily(List<Mission> missions, long childProfileId, boolean premium, int limit) {
        LocalDate today = LocalDate.now();
        return missions.stream()
            .sorted(Comparator.comparingLong(mission -> dailyOrder(mission, childProfileId, today, premium)))
            .limit(limit)
            .toList();
    }

    /**
     * Calcule un "ordre" pseudo-aléatoire pour une mission.
     * On hash une chaîne qui combine la date + l'ID enfant + l'ID mission,
     * ce qui donne un ordre différent chaque jour mais cohérent dans la même journée.
     */
    private long dailyOrder(Mission mission, long childProfileId, LocalDate date, boolean premium) {
        String seed = date + ":" + childProfileId + ":" + premium + ":" + mission.getId();
        return Integer.toUnsignedLong(seed.hashCode());
    }

    /**
     * Vérifie si une validation de mission date d'aujourd'hui.
     * On regarde soit la date de demande, soit la date de review.
     */
    private boolean isFromDate(MissionValidation validation, LocalDate date) {
        if (validation.getRequestedAt() != null && validation.getRequestedAt().toLocalDate().equals(date)) {
            return true;
        }
        return validation.getReviewedAt() != null && validation.getReviewedAt().toLocalDate().equals(date);
    }
}
