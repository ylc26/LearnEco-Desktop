package com.example.learnecofx;

import com.learneco.app.config.AppConfig;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application JavaFX.
 * C'est cette classe qu'on lance : elle hérite de Application (obligatoire en JavaFX).
 * La méthode start() est appelée automatiquement par le framework au démarrage.
 */
public class ApplicationPrincipale extends Application {

    /**
     * Initialise la fenêtre principale et navigue vers la page de connexion.
     * C'est la première méthode appelée après le lancement de JavaFX.
     */
    @Override
    public void start(Stage stage) {
        // On donne le Stage au routeur pour qu'il puisse changer les pages
        RouteurScene.setStage(stage);
        stage.setTitle(AppConfig.APP_TITLE);

        // Taille minimale pour que l'interface reste lisible
        stage.setMinWidth(1024);
        stage.setMinHeight(680);

        // On commence toujours par la page de connexion
        RouteurScene.goTo("connexion.fxml");
    }

    /**
     * Appelée automatiquement quand l'utilisateur ferme la fenêtre.
     * On ferme proprement la connexion à la BDD ici.
     */
    @Override
    public void stop() {
        EtatApplication.shutdown();
    }

    // Point d'entrée Java classique, qui délègue à launch() de JavaFX
    public static void main(String[] args) {
        launch();
    }
}
