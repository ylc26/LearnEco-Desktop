package com.example.learnecofx;

import com.learneco.app.config.ConfigurationApplication;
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
    private static Stage fenetre;

    /**
     * À appeler une seule fois au démarrage pour donner le Stage au routeur.
     * Sans ça, goTo() va planter.
     */
    public static void setStage(Stage fenetrePrincipale) {
        fenetre = fenetrePrincipale;
    }

    /**
     * Navigue vers une page FXML.
     * Exemple : goTo("connexion.fxml") charge et affiche la page de login.
     *
     * Si la scene n'existe pas encore, on la crée avec le CSS.
     * Sinon on change juste le contenu pour éviter de recréer toute la fenêtre.
     */
    public static void goTo(String fichierFxml) {
        if (fenetre == null) {
            throw new IllegalStateException("Stage non initialise pour le routeur.");
        }
        try {
            // On charge le fichier FXML depuis les ressources
            FXMLLoader chargeur = new FXMLLoader(
                    RouteurScene.class.getResource("/fxml/" + fichierFxml)
            );
            Parent racine = chargeur.load();

            Scene sceneCourante = fenetre.getScene();

            if (sceneCourante == null) {
                // Première navigation : on crée la Scene avec les dimensions de l'appli
                Scene scene = new Scene(racine, ConfigurationApplication.WINDOW_WIDTH, ConfigurationApplication.WINDOW_HEIGHT);
                scene.getStylesheets().add(
                        RouteurScene.class.getResource("/css/app.css").toExternalForm()
                );
                fenetre.setScene(scene);
            } else {
                // Navigation suivante : on réutilise la même Scene et on change juste le root
                sceneCourante.setRoot(racine);

                // On ajoute le CSS seulement s'il n'est pas déjà là
                String feuilleStyle = RouteurScene.class.getResource("/css/app.css").toExternalForm();
                if (!sceneCourante.getStylesheets().contains(feuilleStyle)) {
                    sceneCourante.getStylesheets().add(feuilleStyle);
                }
            }

            fenetre.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
