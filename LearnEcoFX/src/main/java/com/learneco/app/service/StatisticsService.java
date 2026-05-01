package com.learneco.app.service;

import com.learneco.app.dao.ActivityLogDao;
import com.learneco.app.dao.MiniGameDao;
import com.learneco.app.dao.MissionValidationDao;
import com.learneco.app.dao.QuizAttemptDao;
import com.learneco.app.dao.StatisticsSnapshotDao;
import com.learneco.app.model.ActivityEvent;
import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.StatisticsOverview;
import com.learneco.app.model.StatisticsSnapshot;
import com.learneco.app.model.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de statistiques.
 * Il agrège les données provenant des missions, quiz, mini-jeux et badges.
 */
public class StatisticsService {
    private final StatisticsSnapshotDao statisticsSnapshotDao;
    private final MissionValidationDao missionValidationDao;
    private final QuizAttemptDao quizAttemptDao;
    private final MiniGameDao miniGameDao;
    private final BadgeService badgeService;
    private final ChildProfileService childProfileService;
    private final AccessControlService accessControlService;
    private final ActivityLogDao activityLogDao;

    public StatisticsService(StatisticsSnapshotDao statisticsSnapshotDao,
                             MissionValidationDao missionValidationDao,
                             QuizAttemptDao quizAttemptDao,
                             MiniGameDao miniGameDao,
                             BadgeService badgeService,
                             ChildProfileService childProfileService,
                             AccessControlService accessControlService,
                             ActivityLogDao activityLogDao) {
        this.statisticsSnapshotDao = statisticsSnapshotDao;
        this.missionValidationDao = missionValidationDao;
        this.quizAttemptDao = quizAttemptDao;
        this.miniGameDao = miniGameDao;
        this.badgeService = badgeService;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
        this.activityLogDao = activityLogDao;
    }

    public long captureSnapshot(long childProfileId, int totalScore, int miniGamesPlayed) {
        // Le compteur de mini-jeux vient désormais des tentatives réelles enregistrées.
        long missionsCompleted = missionValidationDao.countValidatedByChild(childProfileId);
        long quizzesCompleted = quizAttemptDao.countByChild(childProfileId);
        int level = ChildProfileService.levelForScore(totalScore);
        StatisticsSnapshot snapshot = new StatisticsSnapshot(
            0L,
            childProfileId,
            totalScore,
            level,
            Math.toIntExact(missionsCompleted),
            Math.toIntExact(quizzesCompleted),
                Math.toIntExact(miniGameDao.countAttemptsByChild(childProfileId)),
            LocalDateTime.now()
        );
        return statisticsSnapshotDao.create(snapshot);
    }

    public List<StatisticsSnapshot> historyForChild(long childProfileId) {
        return statisticsSnapshotDao.findByChild(childProfileId);
    }

    public StatisticsSnapshot latestForChild(long childProfileId) {
        return statisticsSnapshotDao.findLatestByChild(childProfileId)
            .orElseThrow(() -> new BusinessException("Aucune statistique disponible."));
    }

    public long miniGamesPlayedForChild(long childProfileId) {
        // Utilisé par les écrans statistiques pour éviter une dépendance aux anciens snapshots.
        return miniGameDao.countAttemptsByChild(childProfileId);
    }

    /**
     * Retourne l'historique combiné d'un enfant, du plus récent au plus ancien.
     * L'appelant garde la responsabilité de réserver cet affichage aux comptes premium.
     */
    public List<ActivityEvent> activityHistoryForChild(long childProfileId) {
        return activityLogDao.findByChild(childProfileId);
    }

    public List<StatisticsSnapshot> forAdult(User adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.requireOwnedChild(adultUser, selectedChildId);
        }
        return statisticsSnapshotDao.findForAdultBySelectedChild(adultUser.getId(), selectedChildId);
    }

    public StatisticsOverview buildOverviewForChild(long childProfileId) {
        // Synchronise les badges de niveau avant d'afficher le tableau de bord statistique.
        childProfileService.synchronizeLevelBadges(childProfileId);
        ChildProfile child = childProfileService.requireById(childProfileId);
        long missionsCompleted = missionValidationDao.countValidatedByChild(childProfileId);
        long quizzesCompleted = quizAttemptDao.countByChild(childProfileId);
        long badges = badgeService.listChildBadges(childProfileId).size();
        return new StatisticsOverview(
            child.getId(),
            child.getDisplayName(),
            child.getScore(),
            child.getLevel(),
            missionsCompleted,
            quizzesCompleted,
            badges
        );
    }
}
