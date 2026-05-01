package com.example.learnecofx;

import com.learneco.app.model.StatisticsOverview;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller du tableau de bord pour les enfants.
 * Affiche un résumé des activités : missions faites, quiz joués, points, niveau.
 * C'est la première page que voit un enfant après connexion.
 */
public class EnfantDashboardController {

    // Labels affichés dans le dashboard enfant
    @FXML private Label welcomeLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label missionsLabel;  // nombre de missions validées
    @FXML private Label quizLabel;      // nombre de quiz joués
    @FXML private Label pointsLabel;    // score total
    @FXML private Label levelLabel;     // niveau actuel
    @FXML private Label tipLabel;       // conseil du jour

    private User currentUser;

    /**
     * Chargement de la page : on récupère les stats de l'enfant et on remplit les labels.
     * Si c'est un adulte qui arrive ici par erreur, on le renvoie vers son dashboard.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("parent_dashboard.fxml");
                return;
            }

            // On charge le résumé statistique de l'enfant depuis le service
            StatisticsOverview overview = EtatApplication.context().getStatisticsService().buildOverviewForChild(currentUser.getId());
            welcomeLabel.setText("Bienvenue " + currentUser.getUsername());
            subtitleLabel.setText(currentUser.isPremium() ? "Mode premium actif" : "Continue tes missions pour progresser");

            // Remplissage des chiffres clés
            missionsLabel.setText(String.valueOf(overview.getMissionsValidated()));
            quizLabel.setText(String.valueOf(overview.getQuizzesPlayed()));
            pointsLabel.setText(String.valueOf(overview.getTotalScore()));
            levelLabel.setText("Niveau " + overview.getLevel());
            tipLabel.setText("Astuce: chaque quiz reussi augmente ton score et ton niveau.");

        } catch (Exception exception) {
            AlertUtil.showWarning("Chargement impossible", "Le tableau enfant ne peut pas etre charge.", exception.getMessage());
        }
    }

    // Navigation vers les différentes sections du dashboard enfant
    @FXML private void goMissions()   { RouteurScene.goTo("enfant_missions.fxml"); }
    @FXML private void goJeux()       { RouteurScene.goTo("enfant_jeux.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("enfant_statistiques.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("enfant_classement.fxml"); }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }
}
