package com.learneco.app.service;

import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.ValidationMissionDao;
import com.learneco.app.model.Mission;
import com.learneco.app.model.ValidationMission;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.StatutMission;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.CatalogueRessources;
import com.learneco.app.util.ValidateurSaisie;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Service qui gère toute la logique métier des missions écologiques.
 * Une mission = une tâche que l'enfant doit accomplir (ex: recycler, économiser l'eau...).
 *
 * Workflow : enfant marque comme faite → parent valide → enfant gagne des points.
 */
public class ServiceMission {

    // Nombre de missions proposées par jour à chaque enfant
    private static final int DAILY_STANDARD_MISSIONS = 5;
    private static final int DAILY_PREMIUM_MISSIONS = 5;  // missions premium en plus

    // Les DAOs pour accéder aux tables missions et mission_validations en BDD
    private final MissionDao missionDao;
    private final ValidationMissionDao missionValidationDao;

    // Services dont on a besoin pour certaines vérifications
    private final ServiceProfilEnfant childProfileService;
    private final ServiceControleAcces accessControlService;

    public ServiceMission(MissionDao missionDao,
                          ValidationMissionDao missionValidationDao,
                          ServiceProfilEnfant childProfileService,
                          ServiceControleAcces accessControlService) {
        this.missionDao = missionDao;
        this.missionValidationDao = missionValidationDao;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    /**
     * Retourne toutes les missions disponibles pour un utilisateur.
     * Les utilisateurs premium voient aussi les missions premium en plus.
     */
    public List<Mission> listAvailableMissions(Utilisateur utilisateur) {
        return missionDao.findActiveForPremium(utilisateur.isPremium());
    }

    /**
     * Retourne les missions du jour pour un enfant donné.
     * On tire une sélection pseudo-aléatoire basée sur la date + l'ID de l'enfant
     * pour que chaque enfant ait des missions différentes mais cohérentes dans la journée.
     */
    public List<Mission> listDailyMissions(Utilisateur utilisateur, long idProfilEnfant) {
        // Un enfant ne peut voir que ses propres missions, pas celles des autres
        if (utilisateur.getRole() == RoleUtilisateur.CHILD && utilisateur.getId() != idProfilEnfant) {
            throw new ExceptionMetier("Un enfant ne peut voir que ses propres missions.");
        }
        // Un adulte doit posséder l'enfant pour accéder à ses missions
        if (utilisateur.getRole() != RoleUtilisateur.CHILD) {
            childProfileService.exigerEnfantPossede(utilisateur, idProfilEnfant);
        }

        List<Mission> available = missionDao.findActiveForPremium(utilisateur.isPremium());

        // On prend les missions standard (accessibles à tous)
        List<Mission> standard = pickDaily(
            available.stream().filter(mission -> !mission.isPremium()).toList(),
            idProfilEnfant,
            false,
            DAILY_STANDARD_MISSIONS
        );

        // Si pas premium, on s'arrête là
        if (!utilisateur.isPremium()) {
            return standard;
        }

        // Sinon on ajoute aussi les missions premium
        List<Mission> premium = pickDaily(
            available.stream().filter(Mission::isPremium).toList(),
            idProfilEnfant,
            true,
            DAILY_PREMIUM_MISSIONS
        );
        return java.util.stream.Stream.concat(standard.stream(), premium.stream()).toList();
    }

    /**
     * Retourne l'état des missions d'un enfant pour aujourd'hui.
     * Utile pour savoir lesquelles sont faites, en attente, validées...
     */
    public List<ValidationMission> listChildMissionStates(long idProfilEnfant) {
        LocalDate today = LocalDate.now();
        // On filtre pour ne garder que les validations d'aujourd'hui
        return missionValidationDao.trouverParEnfant(idProfilEnfant).stream()
            .filter(validation -> isFromDate(validation, today))
            .toList();
    }

    /**
     * L'enfant déclare qu'il a terminé une mission.
     * Elle passe en statut PENDING_VALIDATION : un adulte doit encore valider.
     */
    public void marquerTermineeParEnfant(Utilisateur childUser, long missionId) {
        // Seul un enfant peut marquer une mission comme faite
        if (childUser.getRole() != RoleUtilisateur.CHILD) {
            throw new ExceptionMetier("Seul un enfant peut marquer une mission comme completee.");
        }
        Mission mission = missionDao.trouverParId(missionId)
            .orElseThrow(() -> new ExceptionMetier("Mission introuvable."));

        // On vérifie qu'un enfant non-premium n'accède pas à une mission premium
        if (mission.isPremium() && !childUser.isPremium()) {
            throw new ExceptionMetier("Cette mission est reservee aux comptes Premium.");
        }
        // On enregistre en BDD que la mission est en attente de validation
        missionValidationDao.upsertStatus(missionId, childUser.getId(), StatutMission.PENDING_VALIDATION, null, null);
    }

    /**
     * Retourne les missions en attente de validation pour un adulte.
     * Si un enfant est sélectionné, on filtre uniquement ses missions.
     */
    public List<ValidationMission> listPendingForAdult(Utilisateur adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.exigerEnfantPossede(adultUser, selectedChildId);
        }
        return missionValidationDao.trouverEnAttentePourAdulte(adultUser.getId(), selectedChildId);
    }

    /**
     * Un adulte valide une mission complétée par un enfant.
     * L'enfant gagne ses points suite à la validation.
     */
    public void validateByAdult(Utilisateur adultUser, long missionId, long idProfilEnfant) {
        accessControlService.requireAdult(adultUser);
        childProfileService.exigerEnfantPossede(adultUser, idProfilEnfant);

        Mission mission = missionDao.trouverParId(missionId).orElseThrow(() -> new ExceptionMetier("Mission introuvable."));
        ValidationMission current = missionValidationDao.trouverParMissionEtEnfant(missionId, idProfilEnfant)
            .orElseThrow(() -> new ExceptionMetier("La mission n'est pas en attente pour cet enfant."));

        // On peut seulement valider une mission qui est bien en attente
        if (current.getStatut() != StatutMission.PENDING_VALIDATION) {
            throw new ExceptionMetier("Seules les missions en attente peuvent etre validees.");
        }

        missionValidationDao.upsertStatus(missionId, idProfilEnfant, StatutMission.VALIDATED, adultUser.getId(), "Validee");

        // L'enfant reçoit ses points de récompense
        childProfileService.ajouterScore(idProfilEnfant, mission.getPoints());
    }

    /**
     * Un adulte rejette une mission (l'enfant l'a mal faite ou l'a pas faite).
     * La mission repasse en NOT_COMPLETED.
     */
    public void rejectByAdult(Utilisateur adultUser, long missionId, long idProfilEnfant) {
        accessControlService.requireAdult(adultUser);
        childProfileService.exigerEnfantPossede(adultUser, idProfilEnfant);

        ValidationMission current = missionValidationDao.trouverParMissionEtEnfant(missionId, idProfilEnfant)
            .orElseThrow(() -> new ExceptionMetier("La mission n'est pas en attente pour cet enfant."));

        if (current.getStatut() != StatutMission.PENDING_VALIDATION) {
            throw new ExceptionMetier("Seules les missions en attente peuvent etre rejetees.");
        }
        missionValidationDao.upsertStatus(missionId, idProfilEnfant, StatutMission.NOT_COMPLETED, adultUser.getId(), "Rejetee");
    }

    /**
     * Permet à un adulte premium de créer une mission personnalisée.
     * Réservé aux comptes premium : fonctionnalité avancée.
     */
    public long creerMissionPersonnalisee(Utilisateur adultUser, String titre, String description, String cleIcone, int points) {
        accessControlService.requireAdult(adultUser);
        accessControlService.exigerPremium(adultUser, "Creation de mission personnalisee");

        // Validation des champs obligatoires
        ValidateurSaisie.requireNonBlank(titre, "Le titre mission est requis.");
        ValidateurSaisie.requireNonBlank(description, "La description mission est requise.");
        ValidateurSaisie.requireNonBlank(cleIcone, "L'icone mission est requise.");
        if (points <= 0) {
            throw new ExceptionMetier("Les points mission doivent etre strictement positifs.");
        }

        Mission mission = new Mission(0L, titre.trim(), description.trim(),
            CatalogueRessources.normalizeMissionIconKey(cleIcone), points, true, adultUser.getId(), true, true);
        return missionDao.creerMissionPersonnalisee(mission);
    }

    /**
     * Sélectionne un sous-ensemble de missions pour la journée d'un enfant.
     * L'ordre est déterministe mais varie selon la date et l'ID de l'enfant
     * (même enfant = mêmes missions dans la journée, différent le lendemain).
     */
    private List<Mission> pickDaily(List<Mission> missions, long idProfilEnfant, boolean premium, int limit) {
        LocalDate today = LocalDate.now();
        return missions.stream()
            .sorted(Comparator.comparingLong(mission -> dailyOrder(mission, idProfilEnfant, today, premium)))
            .limit(limit)
            .toList();
    }

    /**
     * Calcule un "ordre" pseudo-aléatoire pour une mission.
     * On hash une chaîne qui combine la date + l'ID enfant + l'ID mission,
     * ce qui donne un ordre différent chaque jour mais cohérent dans la même journée.
     */
    private long dailyOrder(Mission mission, long idProfilEnfant, LocalDate date, boolean premium) {
        String seed = date + ":" + idProfilEnfant + ":" + premium + ":" + mission.getId();
        return Integer.toUnsignedLong(seed.hashCode());
    }

    /**
     * Vérifie si une validation de mission date d'aujourd'hui.
     * On regarde soit la date de demande, soit la date de review.
     */
    private boolean isFromDate(ValidationMission validation, LocalDate date) {
        if (validation.getDateDemande() != null && validation.getDateDemande().toLocalDate().equals(date)) {
            return true;
        }
        return validation.getDateTraitement() != null && validation.getDateTraitement().toLocalDate().equals(date);
    }
}
