package com.learneco.app.service;

import com.learneco.app.dao.JournalActiviteDao;
import com.learneco.app.dao.MiniJeuDao;
import com.learneco.app.dao.ValidationMissionDao;
import com.learneco.app.dao.TentativeQuizDao;
import com.learneco.app.dao.InstantaneStatistiquesDao;
import com.learneco.app.model.EvenementActivite;
import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.VueEnsembleStatistiques;
import com.learneco.app.model.InstantaneStatistiques;
import com.learneco.app.model.Utilisateur;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de statistiques.
 * Il agrège les données provenant des missions, quiz, mini-jeux et badges.
 */
public class ServiceStatistiques {
    private final InstantaneStatistiquesDao statisticsSnapshotDao;
    private final ValidationMissionDao missionValidationDao;
    private final TentativeQuizDao quizAttemptDao;
    private final MiniJeuDao miniGameDao;
    private final ServiceBadge badgeService;
    private final ServiceProfilEnfant childProfileService;
    private final ServiceControleAcces accessControlService;
    private final JournalActiviteDao activityLogDao;

    public ServiceStatistiques(InstantaneStatistiquesDao statisticsSnapshotDao,
                             ValidationMissionDao missionValidationDao,
                             TentativeQuizDao quizAttemptDao,
                             MiniJeuDao miniGameDao,
                             ServiceBadge badgeService,
                             ServiceProfilEnfant childProfileService,
                             ServiceControleAcces accessControlService,
                             JournalActiviteDao activityLogDao) {
        this.statisticsSnapshotDao = statisticsSnapshotDao;
        this.missionValidationDao = missionValidationDao;
        this.quizAttemptDao = quizAttemptDao;
        this.miniGameDao = miniGameDao;
        this.badgeService = badgeService;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
        this.activityLogDao = activityLogDao;
    }

    public long captureSnapshot(long idProfilEnfant, int scoreTotal, int miniJeuxJoues) {
        // Le compteur de mini-jeux vient désormais des tentatives réelles enregistrées.
        long missionsTerminees = missionValidationDao.compterValideesParEnfant(idProfilEnfant);
        long quizTermines = quizAttemptDao.compterParEnfant(idProfilEnfant);
        int niveau = ServiceProfilEnfant.levelForScore(scoreTotal);
        InstantaneStatistiques snapshot = new InstantaneStatistiques(
            0L,
            idProfilEnfant,
            scoreTotal,
            niveau,
            Math.toIntExact(missionsTerminees),
            Math.toIntExact(quizTermines),
                Math.toIntExact(miniGameDao.countAttemptsByChild(idProfilEnfant)),
            LocalDateTime.now()
        );
        return statisticsSnapshotDao.create(snapshot);
    }

    public List<InstantaneStatistiques> historyForChild(long idProfilEnfant) {
        return statisticsSnapshotDao.trouverParEnfant(idProfilEnfant);
    }

    public InstantaneStatistiques latestForChild(long idProfilEnfant) {
        return statisticsSnapshotDao.trouverDernierParEnfant(idProfilEnfant)
            .orElseThrow(() -> new ExceptionMetier("Aucune statistique disponible."));
    }

    public long miniGamesPlayedForChild(long idProfilEnfant) {
        // Utilisé par les écrans statistiques pour éviter une dépendance aux anciens snapshots.
        return miniGameDao.countAttemptsByChild(idProfilEnfant);
    }

    /**
     * Retourne l'historique combiné d'un enfant, du plus récent au plus ancien.
     * L'appelant garde la responsabilité de réserver cet affichage aux comptes premium.
     */
    public List<EvenementActivite> activityHistoryForChild(long idProfilEnfant) {
        return activityLogDao.trouverParEnfant(idProfilEnfant);
    }

    public List<InstantaneStatistiques> forAdult(Utilisateur adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.exigerEnfantPossede(adultUser, selectedChildId);
        }
        return statisticsSnapshotDao.trouverPourAdulteParEnfantSelectionne(adultUser.getId(), selectedChildId);
    }

    public VueEnsembleStatistiques buildOverviewForChild(long idProfilEnfant) {
        // Synchronise les badges de niveau avant d'afficher le tableau de bord statistique.
        childProfileService.synchronizeLevelBadges(idProfilEnfant);
        ProfilEnfant child = childProfileService.exigerParId(idProfilEnfant);
        long missionsTerminees = missionValidationDao.compterValideesParEnfant(idProfilEnfant);
        long quizTermines = quizAttemptDao.compterParEnfant(idProfilEnfant);
        long badges = badgeService.listChildBadges(idProfilEnfant).size();
        return new VueEnsembleStatistiques(
            child.getId(),
            child.getNomAffiche(),
            child.getScore(),
            child.getNiveau(),
            missionsTerminees,
            quizTermines,
            badges
        );
    }
}
