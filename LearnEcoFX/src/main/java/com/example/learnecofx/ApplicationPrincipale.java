package com.example.learnecofx;

import com.learneco.app.config.AppConfig;
import javafx.application.Application;
import javafx.stage.Stage;

public class ApplicationPrincipale extends Application {
    @Override
    public void start(Stage stage) {
        RouteurScene.setStage(stage);
        stage.setTitle(AppConfig.APP_TITLE);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        RouteurScene.goTo("connexion.fxml");
    }

    @Override
    public void stop() {
        EtatApplication.shutdown();
    }

    public static void main(String[] args) {
        launch();
    }
}
