package com.example.learnecofx;

import com.learneco.app.config.AppConfig;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe qui gère la navigation entre les pages de l'application.
 * C'est le "routeur" : au lieu d'ouvrir une nouvelle fenêtre à chaque fois,
 * on change juste le contenu de la fenêtre principale (plus fluide pour l'utilisateur).
 *
 * Toutes les méthodes sont static car il n'y a qu'un seul Stage dans toute l'appli.
 */
public class RouteurScene {

    // La fenêtre principale JavaFX, partagée par toute l'application
    private static Stage stage;

    /**
     * À appeler une seule fois au démarrage pour donner le Stage au routeur.
     * Sans ça, goTo() va planter.
     */
    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
    }

    /**
     * Navigue vers une page FXML.
     * Exemple : goTo("connexion.fxml") charge et affiche la page de login.
     *
     * Si la scene n'existe pas encore, on la crée avec le CSS.
     * Sinon on change juste le contenu pour éviter de recréer toute la fenêtre.
     */
    public static void goTo(String fxmlFile) {
        if (stage == null) {
            throw new IllegalStateException("Stage non initialise pour le routeur.");
        }
        try {
            // On charge le fichier FXML depuis les ressources
            FXMLLoader loader = new FXMLLoader(
                    RouteurScene.class.getResource("/fxml/" + fxmlFile)
            );
            Parent root = loader.load();

            Scene currentScene = stage.getScene();

            if (currentScene == null) {
                // Première navigation : on crée la Scene avec les dimensions de l'appli
                Scene scene = new Scene(root, AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
                scene.getStylesheets().add(
                        RouteurScene.class.getResource("/css/app.css").toExternalForm()
                );
                stage.setScene(scene);
            } else {
                // Navigation suivante : on réutilise la même Scene et on change juste le root
                currentScene.setRoot(root);

                // On ajoute le CSS seulement s'il n'est pas déjà là
                String stylesheet = RouteurScene.class.getResource("/css/app.css").toExternalForm();
                if (!currentScene.getStylesheets().contains(stylesheet)) {
                    currentScene.getStylesheets().add(stylesheet);
                }
            }

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
