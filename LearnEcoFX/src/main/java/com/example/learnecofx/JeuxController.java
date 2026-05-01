package com.example.learnecofx;

import javafx.fxml.FXML;

/**
 * Controller de compatibilite pour l'ancienne vue jeux.
 * Les parcours actifs utilisent maintenant jeux_quiz.fxml, mini_jeux.fxml et enfant_jeux.fxml.
 */
public class JeuxController {

    @FXML
    private void goAccueil() {
        EtatApplication.goToHomeForCurrentUser();
    }

    @FXML private void goMissions()   { RouteurScene.goTo("missions.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("classement.fxml"); }
    @FXML private void goParametres() { RouteurScene.goTo("parametres.fxml"); }

    @FXML
    private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }
}
