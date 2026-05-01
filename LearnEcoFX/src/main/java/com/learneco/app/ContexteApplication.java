package com.learneco.app;

import com.learneco.app.config.ConfigurationBaseDonnees;
import com.learneco.app.dao.JournalActiviteDao;
import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.BadgeEnfantDao;
import com.learneco.app.dao.ProfilEnfantDao;
import com.learneco.app.dao.MiniJeuDao;
import com.learneco.app.dao.MissionDao;
import com.learneco.app.dao.ValidationMissionDao;
import com.learneco.app.dao.ReponseQuizDao;
import com.learneco.app.dao.TentativeQuizDao;
import com.learneco.app.dao.QuizDao;
import com.learneco.app.dao.QuestionQuizDao;
import com.learneco.app.dao.ParametresDao;
import com.learneco.app.dao.InstantaneStatistiquesDao;
import com.learneco.app.dao.AbonnementDao;
import com.learneco.app.dao.UtilisateurDao;
import com.learneco.app.dao.impl.JournalActiviteDaoJdbc;
import com.learneco.app.dao.impl.BadgeDaoJdbc;
import com.learneco.app.dao.impl.BadgeEnfantDaoJdbc;
import com.learneco.app.dao.impl.ProfilEnfantDaoJdbc;
import com.learneco.app.dao.impl.MiniJeuDaoJdbc;
import com.learneco.app.dao.impl.MissionDaoJdbc;
import com.learneco.app.dao.impl.ValidationMissionDaoJdbc;
import com.learneco.app.dao.impl.ReponseQuizDaoJdbc;
import com.learneco.app.dao.impl.TentativeQuizDaoJdbc;
import com.learneco.app.dao.impl.QuizDaoJdbc;
import com.learneco.app.dao.impl.QuestionQuizDaoJdbc;
import com.learneco.app.dao.impl.ParametresDaoJdbc;
import com.learneco.app.dao.impl.InstantaneStatistiquesDaoJdbc;
import com.learneco.app.dao.impl.AbonnementDaoJdbc;
import com.learneco.app.dao.impl.UtilisateurDaoJdbc;
import com.learneco.app.db.GestionnaireConnexion;
import com.learneco.app.db.InitialiseurBaseDonnees;
import com.learneco.app.service.ServiceControleAcces;
import com.learneco.app.service.ServiceAuthentification;
import com.learneco.app.service.ServiceBadge;
import com.learneco.app.service.ServiceProfilEnfant;
import com.learneco.app.service.ServiceExportCsv;
import com.learneco.app.service.ServiceMiniJeu;
import com.learneco.app.service.ServiceMission;
import com.learneco.app.service.ServiceExportPdf;
import com.learneco.app.service.ServiceQuiz;
import com.learneco.app.service.ServiceClassement;
import com.learneco.app.service.ServiceParametres;
import com.learneco.app.service.ServiceStatistiques;
import com.learneco.app.service.ServiceAbonnement;
import com.learneco.app.session.GestionnaireSession;

/**
 * Classe principale qui regroupe tous les services et DAOs de l'application.
 * C'est le point d'entrée du backend : on l'initialise une fois au démarrage
 * et ensuite tous les controllers y accèdent via EtatApplication.context().
 *
 * On fait de l'injection de dépendances manuelle ici (sans Spring ou autre framework).
 * C'est un pattern qu'on apprend en L3 : éviter les "new" partout dans le code.
 */
public final class ContexteApplication {

    // --- Couche infrastructure ---
    private final GestionnaireConnexion connectionManager;
    private final InitialiseurBaseDonnees databaseInitializer;

    // --- Couche DAO (accès aux données) ---
    private final UtilisateurDao userDao;

    // --- Couche service (logique métier) ---
    private final ServiceProfilEnfant childProfileService;
    private final ServiceMission missionService;
    private final ServiceQuiz quizService;
    private final ServiceMiniJeu miniGameService;
    private final ServiceBadge badgeService;
    private final ServiceParametres settingsService;
    private final ServiceStatistiques statisticsService;
    private final ServiceClassement rankingService;
    private final ServiceExportCsv csvExportService;
    private final ServiceExportPdf pdfExportService;
    private final ServiceAuthentification authService;
    private final ServiceAbonnement subscriptionService;

    // --- Session utilisateur ---
    private final GestionnaireSession sessionManager;

    // Constructeur privé : on passe par bootstrap() pour créer un ContexteApplication
    private ContexteApplication(GestionnaireConnexion connectionManager,
                       InitialiseurBaseDonnees databaseInitializer,
                       UtilisateurDao userDao,
                       ServiceProfilEnfant childProfileService,
                       ServiceMission missionService,
                       ServiceQuiz quizService,
                       ServiceMiniJeu miniGameService,
                       ServiceBadge badgeService,
                       ServiceParametres settingsService,
                       ServiceStatistiques statisticsService,
                       ServiceClassement rankingService,
                       ServiceExportCsv csvExportService,
                       ServiceExportPdf pdfExportService,
                       ServiceAuthentification authService,
                       ServiceAbonnement subscriptionService,
                       GestionnaireSession sessionManager) {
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
     * et les DAOs dépendent du GestionnaireConnexion.
     */
    public static ContexteApplication bootstrap() {
        // 1. On configure la connexion à la BDD SQLite
        GestionnaireConnexion connectionManager = new GestionnaireConnexion(ConfigurationBaseDonnees.defaultUrl());
        InitialiseurBaseDonnees initializer = new InitialiseurBaseDonnees(connectionManager);
        initializer.initialize(); // Crée les tables si elles n'existent pas encore

        // 2. On crée les DAOs (un par table principale)
        UtilisateurDao userDao                             = new UtilisateurDaoJdbc(connectionManager);
        ProfilEnfantDao childProfileDao             = new ProfilEnfantDaoJdbc(connectionManager);
        MissionDao missionDao                       = new MissionDaoJdbc(connectionManager);
        ValidationMissionDao missionValidationDao   = new ValidationMissionDaoJdbc(connectionManager);
        QuizDao quizDao                             = new QuizDaoJdbc(connectionManager);
        QuestionQuizDao quizQuestionDao             = new QuestionQuizDaoJdbc(connectionManager);
        ReponseQuizDao quizAnswerDao                 = new ReponseQuizDaoJdbc(connectionManager);
        TentativeQuizDao quizAttemptDao               = new TentativeQuizDaoJdbc(connectionManager);
        MiniJeuDao miniGameDao                     = new MiniJeuDaoJdbc(connectionManager);
        BadgeDao badgeDao                           = new BadgeDaoJdbc(connectionManager);
        BadgeEnfantDao childBadgeDao                 = new BadgeEnfantDaoJdbc(connectionManager);
        ParametresDao settingsDao                     = new ParametresDaoJdbc(connectionManager);
        InstantaneStatistiquesDao statisticsSnapshotDao = new InstantaneStatistiquesDaoJdbc(connectionManager);
        JournalActiviteDao activityLogDao               = new JournalActiviteDaoJdbc(connectionManager);
        AbonnementDao subscriptionDao             = new AbonnementDaoJdbc(connectionManager);

        // 3. On crée les services en leur injectant les DAOs dont ils ont besoin
        ServiceControleAcces accessControlService = new ServiceControleAcces();
        ServiceAuthentification authService                   = new ServiceAuthentification(userDao);
        ServiceProfilEnfant childProfileService   = new ServiceProfilEnfant(childProfileDao, badgeDao, childBadgeDao, accessControlService);
        ServiceMission missionService             = new ServiceMission(missionDao, missionValidationDao, childProfileService, accessControlService);
        ServiceQuiz quizService                   = new ServiceQuiz(quizDao, quizQuestionDao, quizAnswerDao, quizAttemptDao, childProfileService, accessControlService);
        ServiceMiniJeu miniGameService           = new ServiceMiniJeu(miniGameDao, childProfileService);
        ServiceBadge badgeService                 = new ServiceBadge(badgeDao, childBadgeDao, childProfileService, accessControlService);
        ServiceParametres settingsService           = new ServiceParametres(settingsDao);
        ServiceStatistiques statisticsService       = new ServiceStatistiques(
            statisticsSnapshotDao, missionValidationDao, quizAttemptDao, miniGameDao,
            badgeService, childProfileService, accessControlService, activityLogDao
        );
        ServiceClassement rankingService             = new ServiceClassement(childProfileService, accessControlService);
        ServiceExportCsv csvExportService         = new ServiceExportCsv();
        ServiceExportPdf pdfExportService         = new ServiceExportPdf();
        ServiceAbonnement subscriptionService   = new ServiceAbonnement(subscriptionDao, authService);
        GestionnaireSession sessionManager             = new GestionnaireSession();

        // 4. On regroupe tout dans un ContexteApplication et on retourne
        return new ContexteApplication(
            connectionManager, initializer, userDao, childProfileService, missionService, quizService,
            miniGameService, badgeService, settingsService, statisticsService, rankingService,
            csvExportService, pdfExportService, authService, subscriptionService, sessionManager
        );
    }

    // --- Getters pour accéder aux services depuis les controllers ---

    public GestionnaireConnexion getConnectionManager() { return connectionManager; }
    public InitialiseurBaseDonnees getDatabaseInitializer() { return databaseInitializer; }
    public UtilisateurDao getUserDao() { return userDao; }
    public ServiceProfilEnfant getChildProfileService() { return childProfileService; }
    public ServiceMission getMissionService() { return missionService; }
    public ServiceQuiz getQuizService() { return quizService; }
    public ServiceMiniJeu getMiniGameService() { return miniGameService; }
    public ServiceBadge getBadgeService() { return badgeService; }
    public ServiceParametres getSettingsService() { return settingsService; }
    public ServiceStatistiques getStatisticsService() { return statisticsService; }
    public ServiceClassement getRankingService() { return rankingService; }
    public ServiceExportCsv getCsvExportService() { return csvExportService; }
    public ServiceExportPdf getPdfExportService() { return pdfExportService; }
    public ServiceAuthentification getAuthService() { return authService; }
    public ServiceAbonnement getSubscriptionService() { return subscriptionService; }
    public GestionnaireSession getSessionManager() { return sessionManager; }

    // Fermeture propre de la connexion BDD quand l'appli se termine
    public void shutdown() {
        connectionManager.close();
    }
}
