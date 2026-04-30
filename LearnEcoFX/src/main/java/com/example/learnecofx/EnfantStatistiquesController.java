package com.example.learnecofx;

import com.learneco.app.model.StatisticsOverview;
import com.learneco.app.model.StatisticsSnapshot;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;

import java.util.List;

public class EnfantStatistiquesController {
    @FXML
    private Label scoreLabel;
    @FXML
    private Label levelLabel;
    @FXML
    private Label badgesLabel;
    @FXML
    private PieChart activityPieChart;

    private User currentUser;

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("statistiques.fxml");
                return;
            }
            StatisticsOverview overview = EtatApplication.context().getStatisticsService().buildOverviewForChild(currentUser.getId());
            List<StatisticsSnapshot> snapshots = EtatApplication.context().getStatisticsService().historyForChild(currentUser.getId());
            int miniGames = snapshots.isEmpty() ? 0 : snapshots.get(0).getMiniGamesPlayed();

            scoreLabel.setText(String.valueOf(overview.getTotalScore()));
            levelLabel.setText(String.valueOf(overview.getLevel()));
            badgesLabel.setText(String.valueOf(overview.getBadgesCount()));

            activityPieChart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Missions", overview.getMissionsValidated()),
                new PieChart.Data("Quiz", overview.getQuizzesPlayed()),
                new PieChart.Data("Mini-jeux", miniGames)
            ));
        } catch (Exception exception) {
            AlertUtil.showWarning("Chargement impossible", "Les statistiques enfant ne peuvent pas etre chargees.", exception.getMessage());
        }
    }

    @FXML
    private void goAccueil() {
        RouteurScene.goTo("enfant_dashboard.fxml");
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
    private void goClassement() {
        RouteurScene.goTo("enfant_classement.fxml");
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }
}
