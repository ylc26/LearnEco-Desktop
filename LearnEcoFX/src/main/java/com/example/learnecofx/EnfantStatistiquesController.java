package com.example.learnecofx;

import com.learneco.app.model.VueEnsembleStatistiques;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;

public class EnfantStatistiquesController {

    @FXML private Label scoreLabel;
    @FXML private Label levelLabel;
    @FXML private Label badgesLabel;
    @FXML private PieChart activityPieChart;

    private Utilisateur utilisateurCourant;

    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() != RoleUtilisateur.CHILD) {
                RouteurScene.goTo("statistiques.fxml");
                return;
            }

            VueEnsembleStatistiques overview = EtatApplication.context().getStatisticsService().buildOverviewForChild(utilisateurCourant.getId());
            long miniGames = EtatApplication.context().getStatisticsService().miniGamesPlayedForChild(utilisateurCourant.getId());

            scoreLabel.setText(String.valueOf(overview.getScoreTotal()));
            levelLabel.setText(String.valueOf(overview.getNiveau()));
            badgesLabel.setText(String.valueOf(overview.getNombreBadges()));

            activityPieChart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Missions", overview.getMissionsValidees()),
                new PieChart.Data("Quiz", overview.getQuizJoues()),
                new PieChart.Data("Mini-jeux", miniGames)
            ));
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Chargement impossible", "Les statistiques enfant ne peuvent pas etre chargees.", exception.getMessage());
        }
    }

    @FXML private void goAccueil()    { RouteurScene.goTo("tableau_bord_enfant.fxml"); }
    @FXML private void goMissions()   { RouteurScene.goTo("enfant_missions.fxml"); }
    @FXML private void goJeux()       { RouteurScene.goTo("enfant_jeux.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("enfant_classement.fxml"); }

    @FXML
    private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }
}
