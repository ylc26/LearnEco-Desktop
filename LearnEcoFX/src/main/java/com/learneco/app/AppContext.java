package com.learneco.app;

import com.learneco.app.config.DatabaseConfig;
import com.learneco.app.dao.ActivityLogDao;
import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.ChildBadgeDao;
import com.learneco.app.dao.ChildProfileDao;
import com.learneco.app.dao.MiniGameDao;
import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.MissionValidationDao;
import com.learneco.app.dao.QuizAnswerDao;
import com.learneco.app.dao.QuizAttemptDao;
import com.learneco.app.dao.QuizDao;
import com.learneco.app.dao.QuizQuestionDao;
import com.learneco.app.dao.SettingsDao;
import com.learneco.app.dao.StatisticsSnapshotDao;
import com.learneco.app.dao.SubscriptionDao;
import com.learneco.app.dao.UserDao;
import com.learneco.app.dao.impl.ActivityLogDaoJdbc;
import com.learneco.app.dao.impl.BadgeDaoJdbc;
import com.learneco.app.dao.impl.ChildBadgeDaoJdbc;
import com.learneco.app.dao.impl.ChildProfileDaoJdbc;
import com.learneco.app.dao.impl.MiniGameDaoJdbc;
import com.learneco.app.dao.impl.MissionDaoJdbc;
import com.learneco.app.dao.impl.MissionValidationDaoJdbc;
import com.learneco.app.dao.impl.QuizAnswerDaoJdbc;
import com.learneco.app.dao.impl.QuizAttemptDaoJdbc;
import com.learneco.app.dao.impl.QuizDaoJdbc;
import com.learneco.app.dao.impl.QuizQuestionDaoJdbc;
import com.learneco.app.dao.impl.SettingsDaoJdbc;
import com.learneco.app.dao.impl.StatisticsSnapshotDaoJdbc;
import com.learneco.app.dao.impl.SubscriptionDaoJdbc;
import com.learneco.app.dao.impl.UserDaoJdbc;
import com.learneco.app.db.ConnectionManager;
import com.learneco.app.db.DatabaseInitializer;
import com.learneco.app.service.AccessControlService;
import com.learneco.app.service.AuthService;
import com.learneco.app.service.BadgeService;
import com.learneco.app.service.ChildProfileService;
import com.learneco.app.service.CsvExportService;
import com.learneco.app.service.MiniGameService;
import com.learneco.app.service.MissionService;
import com.learneco.app.service.PdfExportService;
import com.learneco.app.service.QuizService;
import com.learneco.app.service.RankingService;
import com.learneco.app.service.SettingsService;
import com.learneco.app.service.StatisticsService;
import com.learneco.app.service.SubscriptionService;
import com.learneco.app.session.SessionManager;

/**
 * Classe principale qui regroupe tous les services et DAOs de l'application.
 * C'est le point d'entrée du backend : on l'initialise une fois au démarrage
 * et ensuite tous les controllers y accèdent via EtatApplication.context().
 *
 * On fait de l'injection de dépendances manuelle ici (sans Spring ou autre framework).
 * C'est un pattern qu'on apprend en L3 : éviter les "new" partout dans le code.
 */
public final class AppContext {

    // --- Couche infrastructure ---
    private final ConnectionManager connectionManager;
    private final DatabaseInitializer databaseInitializer;

    // --- Couche DAO (accès aux données) ---
    private final UserDao userDao;

    // --- Couche service (logique métier) ---
    private final ChildProfileService childProfileService;
    private final MissionService missionService;
    private final QuizService quizService;
    private final MiniGameService miniGameService;
    private final BadgeService badgeService;
    private final SettingsService settingsService;
    private final StatisticsService statisticsService;
    private final RankingService rankingService;
    private final CsvExportService csvExportService;
    private final PdfExportService pdfExportService;
    private final AuthService authService;
    private final SubscriptionService subscriptionService;

    // --- Session utilisateur ---
    private final SessionManager sessionManager;

    // Constructeur privé : on passe par bootstrap() pour créer un AppContext
    private AppContext(ConnectionManager connectionManager,
                       DatabaseInitializer databaseInitializer,
                       UserDao userDao,
                       ChildProfileService childProfileService,
                       MissionService missionService,
                       QuizService quizService,
                       MiniGameService miniGameService,
                       BadgeService badgeService,
                       SettingsService settingsService,
                       StatisticsService statisticsService,
                       RankingService rankingService,
                       CsvExportService csvExportService,
                       PdfExportService pdfExportService,
                       AuthService authService,
                       SubscriptionService subscriptionService,
                       SessionManager sessionManager) {
        this.connectionManager = connectionManager;
        this.databaseInitializer = databaseInitializer;
        this.userDao = userDao;
        this.childProfileService = childProfileService;
        this.missionService = missionService;
        this.quizService = quizService;
        this.miniGameService = miniGameService;
        this.badgeService = badgeService;
        this.settingsService = settingsService;
        this.statisticsService = statisticsService;
        this.rankingService = rankingService;
        this.csvExportService = csvExportService;
        this.pdfExportService = pdfExportService;
        this.authService = authService;
        this.subscriptionService = subscriptionService;
        this.sessionManager = sessionManager;
    }

    /**
     * Crée et initialise toute l'application : BDD, DAOs, services...
     * À appeler une seule fois au démarrage de l'application.
     *
     * L'ordre de création est important : les services dépendent des DAOs,
     * et les DAOs dépendent du ConnectionManager.
     */
    public static AppContext bootstrap() {
        // 1. On configure la connexion à la BDD SQLite
        ConnectionManager connectionManager = new ConnectionManager(DatabaseConfig.defaultUrl());
        DatabaseInitializer initializer = new DatabaseInitializer(connectionManager);
        initializer.initialize(); // Crée les tables si elles n'existent pas encore

        // 2. On crée les DAOs (un par table principale)
        UserDao userDao                             = new UserDaoJdbc(connectionManager);
        ChildProfileDao childProfileDao             = new ChildProfileDaoJdbc(connectionManager);
        MissionDao missionDao                       = new MissionDaoJdbc(connectionManager);
        MissionValidationDao missionValidationDao   = new MissionValidationDaoJdbc(connectionManager);
        QuizDao quizDao                             = new QuizDaoJdbc(connectionManager);
        QuizQuestionDao quizQuestionDao             = new QuizQuestionDaoJdbc(connectionManager);
        QuizAnswerDao quizAnswerDao                 = new QuizAnswerDaoJdbc(connectionManager);
        QuizAttemptDao quizAttemptDao               = new QuizAttemptDaoJdbc(connectionManager);
        MiniGameDao miniGameDao                     = new MiniGameDaoJdbc(connectionManager);
        BadgeDao badgeDao                           = new BadgeDaoJdbc(connectionManager);
        ChildBadgeDao childBadgeDao                 = new ChildBadgeDaoJdbc(connectionManager);
        SettingsDao settingsDao                     = new SettingsDaoJdbc(connectionManager);
        StatisticsSnapshotDao statisticsSnapshotDao = new StatisticsSnapshotDaoJdbc(connectionManager);
        ActivityLogDao activityLogDao               = new ActivityLogDaoJdbc(connectionManager);
        SubscriptionDao subscriptionDao             = new SubscriptionDaoJdbc(connectionManager);

        // 3. On crée les services en leur injectant les DAOs dont ils ont besoin
        AccessControlService accessControlService = new AccessControlService();
        AuthService authService                   = new AuthService(userDao);
        ChildProfileService childProfileService   = new ChildProfileService(childProfileDao, badgeDao, childBadgeDao, accessControlService);
        MissionService missionService             = new MissionService(missionDao, missionValidationDao, childProfileService, accessControlService);
        QuizService quizService                   = new QuizService(quizDao, quizQuestionDao, quizAnswerDao, quizAttemptDao, childProfileService, accessControlService);
        MiniGameService miniGameService           = new MiniGameService(miniGameDao, childProfileService);
        BadgeService badgeService                 = new BadgeService(badgeDao, childBadgeDao, childProfileService, accessControlService);
        SettingsService settingsService           = new SettingsService(settingsDao);
        StatisticsService statisticsService       = new StatisticsService(
            statisticsSnapshotDao, missionValidationDao, quizAttemptDao, miniGameDao,
            badgeService, childProfileService, accessControlService, activityLogDao
        );
        RankingService rankingService             = new RankingService(childProfileService, accessControlService);
        CsvExportService csvExportService         = new CsvExportService();
        PdfExportService pdfExportService         = new PdfExportService();
        SubscriptionService subscriptionService   = new SubscriptionService(subscriptionDao, authService);
        SessionManager sessionManager             = new SessionManager();

        // 4. On regroupe tout dans un AppContext et on retourne
        return new AppContext(
            connectionManager, initializer, userDao, childProfileService, missionService, quizService,
            miniGameService, badgeService, settingsService, statisticsService, rankingService,
            csvExportService, pdfExportService, authService, subscriptionService, sessionManager
        );
    }

    // --- Getters pour accéder aux services depuis les controllers ---

    public ConnectionManager getConnectionManager() { return connectionManager; }
    public DatabaseInitializer getDatabaseInitializer() { return databaseInitializer; }
    public UserDao getUserDao() { return userDao; }
    public ChildProfileService getChildProfileService() { return childProfileService; }
    public MissionService getMissionService() { return missionService; }
    public QuizService getQuizService() { return quizService; }
    public MiniGameService getMiniGameService() { return miniGameService; }
    public BadgeService getBadgeService() { return badgeService; }
    public SettingsService getSettingsService() { return settingsService; }
    public StatisticsService getStatisticsService() { return statisticsService; }
    public RankingService getRankingService() { return rankingService; }
    public CsvExportService getCsvExportService() { return csvExportService; }
    public PdfExportService getPdfExportService() { return pdfExportService; }
    public AuthService getAuthService() { return authService; }
    public SubscriptionService getSubscriptionService() { return subscriptionService; }
    public SessionManager getSessionManager() { return sessionManager; }

    // Fermeture propre de la connexion BDD quand l'appli se termine
    public void shutdown() {
        connectionManager.close();
    }
}
