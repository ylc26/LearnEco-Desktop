package com.example.learnecofx;

import com.learneco.app.config.AppConfig;
import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        SceneRouter.setStage(stage);
        stage.setTitle(AppConfig.APP_TITLE);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        SceneRouter.goTo("login.fxml");
    }

    @Override
    public void stop() {
        AppState.shutdown();
    }

    public static void main(String[] args) {
        launch();
    }
}
