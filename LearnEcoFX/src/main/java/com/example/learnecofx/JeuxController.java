package com.example.learnecofx;

import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;

public class JeuxController {

    @FXML
    private void goAccueil() {
        AppState.goToHomeForCurrentUser();
    }

    @FXML
    private void goMissions() {
        SceneRouter.goTo("missions.fxml");
    }

    @FXML
    private void goStats() {
        SceneRouter.goTo("statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        SceneRouter.goTo("classement.fxml");
    }

    @FXML
    private void goParametres() {
        SceneRouter.goTo("parametres.fxml");
    }

    @FXML
    private void jouerTri() {
        DialogUtil.showInfo("Mini-jeu", "Tri des dechets", "Cette vue legacy redirige vers la nouvelle section jeux.");
        SceneRouter.goTo("games_mini.fxml");
    }

    @FXML
    private void jouerEau() {
        DialogUtil.showInfo("Mini-jeu", "Economie d'eau", "Cette vue legacy redirige vers la nouvelle section jeux.");
        SceneRouter.goTo("games_mini.fxml");
    }

    @FXML
    private void jouerEnergie() {
        DialogUtil.showInfo("Mini-jeu", "Puzzle ecolo", "Cette vue legacy redirige vers la nouvelle section jeux.");
        SceneRouter.goTo("games_mini.fxml");
    }

    @FXML
    private void logout() {
        AppState.logout();
        SceneRouter.goTo("login.fxml");
    }
}
