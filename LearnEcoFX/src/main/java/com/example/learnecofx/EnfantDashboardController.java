package com.example.learnecofx;

import com.learneco.app.model.StatisticsOverview;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class EnfantDashboardController {
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label missionsLabel;
    @FXML
    private Label quizLabel;
    @FXML
    private Label pointsLabel;
    @FXML
    private Label levelLabel;
    @FXML
    private Label tipLabel;

    private User currentUser;

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("parent_dashboard.fxml");
                return;
            }

            StatisticsOverview overview = EtatApplication.context().getStatisticsService().buildOverviewForChild(currentUser.getId());
            welcomeLabel.setText("Bienvenue " + currentUser.getUsername());
            subtitleLabel.setText(currentUser.isPremium() ? "Mode premium actif" : "Continue tes missions pour progresser");
            missionsLabel.setText(String.valueOf(overview.getMissionsValidated()));
            quizLabel.setText(String.valueOf(overview.getQuizzesPlayed()));
            pointsLabel.setText(String.valueOf(overview.getTotalScore()));
            levelLabel.setText("Niveau " + overview.getLevel());
            tipLabel.setText("Astuce: chaque quiz reussi augmente ton score et ton niveau.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Chargement impossible", "Le tableau enfant ne peut pas etre charge.", exception.getMessage());
        }
    }

    @FXML
    private void goMissions() {
        RouteurScene.goTo("enfant_missions.fxml");
    }

    @FXML
    private void goJeux() {
        RouteurScene.goTo("enfant_jeux.fxml");
    }

    @FXML
    private void goStats() {
        RouteurScene.goTo("enfant_statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        RouteurScene.goTo("enfant_classement.fxml");
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }
}
