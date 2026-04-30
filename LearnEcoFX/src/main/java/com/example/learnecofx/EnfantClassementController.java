package com.example.learnecofx;

import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class EnfantClassementController {
    @FXML
    private VBox rankingContainer;

    private User currentUser;

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("classement.fxml");
                return;
            }
            List<ChildProfile> ranking = EtatApplication.context().getRankingService().rankingForChild(currentUser);
            renderRanking(ranking);
        } catch (Exception exception) {
            AlertUtil.showWarning("Chargement impossible", "Le classement enfant ne peut pas etre charge.", exception.getMessage());
        }
    }

    @FXML
    private void goAccueil() {
        RouteurScene.goTo("enfant_dashboard.fxml");
    }

    @FXML
    private void goMissions() {
        RouteurScene.goTo("enfant_missions.fxml");
    }

    @FXML
    private void goJeux() {
        RouteurScene.goTo("enfant_jeux.fxml");
    }

    @FXML
    private void goStats() {
        RouteurScene.goTo("enfant_statistiques.fxml");
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    private void renderRanking(List<ChildProfile> ranking) {
        rankingContainer.getChildren().clear();
        if (ranking.isEmpty()) {
            Label empty = new Label("Aucun joueur classe pour le moment.");
            empty.getStyleClass().add("small-muted");
            rankingContainer.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < ranking.size(); i++) {
            ChildProfile child = ranking.get(i);
            rankingContainer.getChildren().add(buildRow(i + 1, child));
        }
    }

    private VBox buildRow(int rank, ChildProfile child) {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");
        card.setPadding(new Insets(18, 20, 18, 20));

        HBox row = new HBox(10);
        String rankPrefix = switch (rank) {
            case 1 -> "ðŸ¥‡";
            case 2 -> "ðŸ¥ˆ";
            case 3 -> "ðŸ¥‰";
            default -> "#" + rank;
        };

        Label nameLabel = new Label(rankPrefix + " " + AssetCatalog.avatarGlyph(child.getAvatar()) + " " + child.getDisplayName());
        nameLabel.getStyleClass().add("card-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label scoreLabel = new Label(child.getScore() + " pts");
        scoreLabel.getStyleClass().add("row-score-green");

        row.getChildren().addAll(nameLabel, spacer, scoreLabel);
        card.getChildren().add(row);
        return card;
    }
}
