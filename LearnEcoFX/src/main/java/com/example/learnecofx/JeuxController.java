package com.example.learnecofx;

import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;

/**
 * Ancien controller de la page jeux (vue legacy).
 * Cette classe existait avant qu'on sépare les jeux en deux vues distinctes
 * (jeux_quiz.fxml pour les quiz et jeux_mini.fxml pour les mini-jeux).
 * Aujourd'hui, toutes les actions redirigent vers jeux_mini.fxml après
 * avoir affiché un message d'information expliquant la redirection.
 */
public class JeuxController {

    // Retourne à la page d'accueil adaptée au rôle de l'utilisateur connecté
    @FXML
    private void goAccueil() {
        EtatApplication.goToHomeForCurrentUser();
    }

    @FXML private void goMissions()   { RouteurScene.goTo("missions.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("classement.fxml"); }
    @FXML private void goParametres() { RouteurScene.goTo("parametres.fxml"); }

    /**
     * Ces trois méthodes correspondent aux anciens boutons "Jouer" pour chaque mini-jeu.
     * Maintenant elles affichent juste un message informatif avant de rediriger
     * vers la nouvelle page mini-jeux (jeux_mini.fxml).
     */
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
