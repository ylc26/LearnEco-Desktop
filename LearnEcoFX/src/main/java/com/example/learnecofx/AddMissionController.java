package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.List;

public class AddMissionController {

    @FXML
    private TextField titleField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private TextField pointsField;
    @FXML
    private FlowPane iconCatalogPane;

    private String selectedIcon = "leaf";
    private User currentUser;
    private final List<Button> iconButtons = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                SceneRouter.goTo("enfant_missions.fxml");
                return;
            }
            if (pointsField != null) {
                pointsField.setText("10");
            }
            renderIconCatalog();
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void createMission() {
        try {
            if (!currentUser.isPremium()) {
                AlertUtil.showWarning("Premium requis", "Creation reservee au premium.", "Activez premium pour creer une mission personnalisee.");
                return;
            }
            int points = Integer.parseInt(pointsField.getText().trim());
            AppState.context().getMissionService().createCustomMission(
                currentUser,
                titleField.getText(),
                descriptionArea.getText(),
                selectedIcon,
                points
            );
            DialogUtil.showInfo("Mission creee", "Creation reussie", "La mission personnalisee est disponible.");
            SceneRouter.goTo("missions.fxml");
        } catch (NumberFormatException exception) {
            AlertUtil.showWarning("Points invalides", "Valeur numerique requise.", "Le nombre de points doit etre un entier positif.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "La mission ne peut pas etre creee.", exception.getMessage());
        }
    }

    @FXML
    private void cancel() {
        SceneRouter.goTo("missions.fxml");
    }

    @FXML
    private void back() {
        SceneRouter.goTo("missions.fxml");
    }

    private void renderIconCatalog() {
        iconButtons.clear();
        iconCatalogPane.getChildren().clear();
        for (AssetCatalog.CatalogItem item : AssetCatalog.missionIcons()) {
            Button button = new Button(item.glyph());
            button.setUserData(item.key());
            button.getStyleClass().add("avatar-btn");
            button.setOnAction(event -> selectIcon(item.key()));
            iconButtons.add(button);
            iconCatalogPane.getChildren().add(button);
        }
        selectIcon(selectedIcon);
    }

    private void selectIcon(String iconKey) {
        selectedIcon = AssetCatalog.normalizeMissionIconKey(iconKey);
        for (Button button : iconButtons) {
            button.getStyleClass().remove("selected-avatar-btn");
            if (selectedIcon.equals(button.getUserData())) {
                button.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
