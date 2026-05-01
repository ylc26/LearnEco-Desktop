package com.example.learnecofx;

import com.learneco.app.model.VueEnsembleStatistiques;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller du tableau de bord pour les enfants.
 * Affiche un résumé des activités : missions faites, quiz joués, points, niveau.
 * C'est la première page que voit un enfant après connexion.
 */
public class TableauBordEnfantController {

    // Labels affichés dans le dashboard enfant
    @FXML private Label welcomeLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label missionsLabel;  // nombre de missions validées
    @FXML private Label quizLabel;      // nombre de quiz joués
    @FXML private Label pointsLabel;    // score total
    @FXML private Label levelLabel;     // niveau actuel
    @FXML private Label tipLabel;       // conseil du jour

    private Utilisateur utilisateurCourant;

    /**
     * Chargement de la page : on récupère les stats de l'enfant et on remplit les labels.
     * Si c'est un adulte qui arrive ici par erreur, on le renvoie vers son dashboard.
     */
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() != RoleUtilisateur.CHILD) {
                RouteurScene.goTo("tableau_bord_parent.fxml");
                return;
            }

            // On charge le résumé statistique de l'enfant depuis le service
            VueEnsembleStatistiques overview = EtatApplication.context().getStatisticsService().buildOverviewForChild(utilisateurCourant.getId());
            welcomeLabel.setText("Bienvenue " + utilisateurCourant.getNomUtilisateur());
            subtitleLabel.setText(utilisateurCourant.isPremium() ? "Mode premium actif" : "Continue tes missions pour progresser");

            // Remplissage des chiffres clés
            missionsLabel.setText(String.valueOf(overview.getMissionsValidees()));
            quizLabel.setText(String.valueOf(overview.getQuizJoues()));
            pointsLabel.setText(String.valueOf(overview.getScoreTotal()));
            levelLabel.setText("Niveau " + overview.getNiveau());
            tipLabel.setText("Astuce: chaque quiz reussi augmente ton score et ton niveau.");

        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Chargement impossible", "Le tableau enfant ne peut pas etre charge.", exception.getMessage());
        }
    }

    // Navigation vers les différentes sections du dashboard enfant
    @FXML private void goMissions()   { RouteurScene.goTo("enfant_missions.fxml"); }
    @FXML private void goJeux()       { RouteurScene.goTo("enfant_jeux.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("enfant_statistiques.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("enfant_classement.fxml"); }

    @FXML
    private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }
}
