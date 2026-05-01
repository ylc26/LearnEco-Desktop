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

/**
 * Controller de la page statistiques pour les enfants.
 * Affiche le score, le niveau, le nombre de badges, et un graphique camembert
 * qui montre la répartition des activités (missions / quiz / mini-jeux).
 */
public class EnfantStatistiquesController {

    @FXML private Label scoreLabel;
    @FXML private Label levelLabel;
    @FXML private Label badgesLabel;

    // Graphique en camembert pour visualiser la répartition des activités
    @FXML private PieChart activityPieChart;

    private User currentUser;

    /**
     * Chargement des stats de l'enfant et remplissage du camembert.
     * Les données du mini-jeu viennent du dernier snapshot (historique) et pas du overview.
     */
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

            // Le nombre de mini-jeux joués est dans le snapshot le plus récent
            int miniGames = snapshots.isEmpty() ? 0 : snapshots.get(0).getMiniGamesPlayed();

            scoreLabel.setText(String.valueOf(overview.getTotalScore()));
            levelLabel.setText(String.valueOf(overview.getLevel()));
            badgesLabel.setText(String.valueOf(overview.getBadgesCount()));

            // On alimente le camembert avec les 3 types d'activités
            activityPieChart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Missions", overview.getMissionsValidated()),
                new PieChart.Data("Quiz", overview.getQuizzesPlayed()),
                new PieChart.Data("Mini-jeux", miniGames)
            ));
        } catch (Exception exception) {
            AlertUtil.showWarning("Chargement impossible", "Les statistiques enfant ne peuvent pas etre chargees.", exception.getMessage());
        }
    }

    // Boutons de navigation du menu enfant
    @FXML private void goAccueil()    { RouteurScene.goTo("enfant_dashboard.fxml"); }
    @FXML private void goMissions()   { RouteurScene.goTo("enfant_missions.fxml"); }
    @FXML private void goJeux()       { RouteurScene.goTo("enfant_jeux.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("enfant_classement.fxml"); }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }
}
