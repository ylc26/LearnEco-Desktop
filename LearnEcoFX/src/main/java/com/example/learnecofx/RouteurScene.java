package com.example.learnecofx;

import com.learneco.app.config.AppConfig;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RouteurScene {

    private static Stage stage;

    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void goTo(String fxmlFile) {
        if (stage == null) {
            throw new IllegalStateException("Stage non initialise pour le routeur.");
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    RouteurScene.class.getResource("/fxml/" + fxmlFile)
            );

            Parent root = loader.load();

            Scene currentScene = stage.getScene();

            if (currentScene == null) {
                Scene scene = new Scene(root, AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
                scene.getStylesheets().add(
                        RouteurScene.class.getResource("/css/app.css").toExternalForm()
                );
                stage.setScene(scene);
            } else {
                currentScene.setRoot(root);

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
