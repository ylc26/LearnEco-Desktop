package com.example.learnecofx;

import com.learneco.app.model.Mission;
import com.learneco.app.model.MissionValidation;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.MissionStatus;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnfantMissionsController {
    @FXML
    private VBox missionsContainer;

    private User currentUser;
    private Map<Long, MissionStatus> statusByMission = new HashMap<>();

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("missions.fxml");
                return;
            }
            refreshMissions();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void goAccueil() {
        RouteurScene.goTo("enfant_dashboard.fxml");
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
    private void goClassement() {
        RouteurScene.goTo("enfant_classement.fxml");
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    private void refreshMissions() {
        statusByMission.clear();
        List<MissionValidation> states = EtatApplication.context().getMissionService().listChildMissionStates(currentUser.getId());
        for (MissionValidation state : states) {
            statusByMission.put(state.getMissionId(), state.getStatus());
        }

        List<Mission> missions = EtatApplication.context().getMissionService().listDailyMissions(currentUser, currentUser.getId());
        missionsContainer.getChildren().clear();
        if (missions.isEmpty()) {
            Label empty = new Label("Aucune mission disponible.");
            empty.getStyleClass().add("small-muted");
            missionsContainer.getChildren().add(empty);
            return;
        }
        for (Mission mission : missions) {
            MissionStatus status = statusByMission.getOrDefault(mission.getId(), MissionStatus.NOT_COMPLETED);
            missionsContainer.getChildren().add(buildMissionCard(mission, status));
        }
    }

    private VBox buildMissionCard(Mission mission, MissionStatus status) {
        VBox card = new VBox(10);
        card.getStyleClass().add("dashboard-card");
        card.setPadding(new Insets(20, 20, 20, 20));

        Label title = new Label(AssetCatalog.missionIconGlyph(mission.getIconKey()) + " " + mission.getTitle());
        title.getStyleClass().add("card-label");
        title.setWrapText(true);
        Label description = new Label(mission.getDescription());
        description.setWrapText(true);
        description.getStyleClass().add("page-subtitle");

        HBox meta = new HBox(10);
        Label points = new Label("â­ " + mission.getPoints() + " points");
        points.getStyleClass().add("row-score-green");
        Label state = new Label(toFrenchStatus(status));
        state.getStyleClass().add(status == MissionStatus.PENDING_VALIDATION ? "pending-text" : "small-muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        meta.getChildren().addAll(points, spacer, state);

        card.getChildren().addAll(title, description, meta);

        if (status == MissionStatus.NOT_COMPLETED) {
            Button completeButton = new Button("Marquer terminee");
            completeButton.getStyleClass().add("validate-btn");
            completeButton.setOnAction(event -> markCompleted(mission));
            card.getChildren().add(completeButton);
        }
        return card;
    }

    private void markCompleted(Mission mission) {
        try {
            EtatApplication.context().getMissionService().markCompletedByChild(currentUser, mission.getId());
            DialogUtil.showInfo("Mission envoyee", "Validation demandee", "Ta mission est en attente de validation.");
            refreshMissions();
        } catch (Exception exception) {
            AlertUtil.showWarning("Action impossible", "La mission ne peut pas etre envoyee.", exception.getMessage());
        }
    }

    private String toFrenchStatus(MissionStatus status) {
        return switch (status) {
            case NOT_COMPLETED -> "A faire";
            case PENDING_VALIDATION -> "En attente validation";
            case VALIDATED -> "Validee";
        };
    }

    private String iconForMission(String iconKey) {
        if (iconKey == null || iconKey.isBlank()) {
            return "ðŸŽ¯";
        }
        return switch (iconKey.toLowerCase()) {
            case "leaf", "ðŸƒ" -> "ðŸƒ";
            case "droplet", "drop", "ðŸ’§" -> "ðŸ’§";
            case "recycle", "â™»", "â™»ï¸" -> "â™»ï¸";
            case "sun", "â˜€" -> "â˜€ï¸";
            case "wind", "ðŸ’¨" -> "ðŸ’¨";
            default -> iconKey;
        };
    }
}
