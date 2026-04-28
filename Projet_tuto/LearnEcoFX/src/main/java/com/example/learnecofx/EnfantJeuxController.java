package com.example.learnecofx;

import com.learneco.app.model.MiniGame;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

public class EnfantJeuxController {
    @FXML
    private VBox gameCard1;
    @FXML
    private VBox gameCard2;
    @FXML
    private VBox gameCard3;
    @FXML
    private Label game1Title;
    @FXML
    private Label game2Title;
    @FXML
    private Label game3Title;
    @FXML
    private Label game1Description;
    @FXML
    private Label game2Description;
    @FXML
    private Label game3Description;
    @FXML
    private Label game1Points;
    @FXML
    private Label game2Points;
    @FXML
    private Label game3Points;

    private User currentUser;
    private List<MiniGame> games = List.of();

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                SceneRouter.goTo("games_mini.fxml");
                return;
            }
            games = AppState.context().getMiniGameService().listAvailableGames(currentUser);
            bindGame(0, gameCard1, game1Title, game1Description, game1Points);
            bindGame(1, gameCard2, game2Title, game2Description, game2Points);
            bindGame(2, gameCard3, game3Title, game3Description, game3Points);
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void goAccueil() {
        SceneRouter.goTo("enfant_dashboard.fxml");
    }

    @FXML
    private void goMissions() {
        SceneRouter.goTo("enfant_missions.fxml");
    }

    @FXML
    private void goStats() {
        SceneRouter.goTo("enfant_statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        SceneRouter.goTo("enfant_classement.fxml");
    }

    @FXML
    private void playTri() {
        playGameAt(0);
    }

    @FXML
    private void playEau() {
        playGameAt(1);
    }

    @FXML
    private void playEnergie() {
        playGameAt(2);
    }

    @FXML
    private void logout() {
        AppState.logout();
        SceneRouter.goTo("login.fxml");
    }

    private void bindGame(int index, VBox card, Label title, Label description, Label points) {
        if (index >= games.size()) {
            card.setVisible(false);
            card.setManaged(false);
            return;
        }
        MiniGame game = games.get(index);
        title.setText(game.getTitle());
        description.setText(game.getDescription());
        points.setText("+" + game.getPoints() + " pts");
    }

    private void playGameAt(int index) {
        if (index >= games.size()) {
            return;
        }
        MiniGame game = games.get(index);
        if (game.isPremium() && !currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Jeu reserve au premium.", "Ce mini-jeu n'est pas accessible en standard.");
            return;
        }
        try {
            AppState.context().getChildProfileService().addScore(currentUser.getId(), game.getPoints());
            DialogUtil.showInfo("Mini-jeu lance", game.getTitle(), "Session enregistree (+ " + game.getPoints() + " pts).");
        } catch (Exception exception) {
            AlertUtil.showWarning("Action impossible", "Le mini-jeu ne peut pas etre lance.", exception.getMessage());
        }
    }
}
