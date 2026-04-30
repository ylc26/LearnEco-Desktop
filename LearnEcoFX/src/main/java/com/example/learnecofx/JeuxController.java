package com.example.learnecofx;

import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;

public class JeuxController {

    @FXML
    private void goAccueil() {
        EtatApplication.goToHomeForCurrentUser();
    }

    @FXML
    private void goMissions() {
        RouteurScene.goTo("missions.fxml");
    }

    @FXML
    private void goStats() {
        RouteurScene.goTo("statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        RouteurScene.goTo("classement.fxml");
    }

    @FXML
    private void goParametres() {
        RouteurScene.goTo("parametres.fxml");
    }

    @FXML
    private void jouerTri() {
        DialogUtil.showInfo("Mini-jeu", "Tri des dechets", "Cette vue legacy redirige vers la nouvelle section jeux.");
        RouteurScene.goTo("jeux_mini.fxml");
    }

    @FXML
    private void jouerEau() {
        DialogUtil.showInfo("Mini-jeu", "Economie d'eau", "Cette vue legacy redirige vers la nouvelle section jeux.");
        RouteurScene.goTo("jeux_mini.fxml");
    }

    @FXML
    private void jouerEnergie() {
        DialogUtil.showInfo("Mini-jeu", "Puzzle ecolo", "Cette vue legacy redirige vers la nouvelle section jeux.");
        RouteurScene.goTo("jeux_mini.fxml");
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }
}
