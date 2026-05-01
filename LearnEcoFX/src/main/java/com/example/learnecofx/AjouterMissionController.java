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

/**
 * Controller du formulaire de création de mission personnalisée.
 * Réservé aux adultes premium : permet de créer une nouvelle mission avec
 * un titre, une description, un nombre de points et une icône.
 */
public class AjouterMissionController {

    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField pointsField;

    // Galerie d'icônes cliquables pour choisir l'icône de la mission
    @FXML private FlowPane iconCatalogPane;

    // Icône sélectionnée par défaut (feuille verte)
    private String selectedIcon = "leaf";
    private User currentUser;
    private final List<Button> iconButtons = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_missions.fxml");
                return;
            }
            // Valeur par défaut : 10 points
            if (pointsField != null) {
                pointsField.setText("10");
            }
            renderIconCatalog();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Appelé quand l'utilisateur clique sur "Créer la mission".
     * Vérifie d'abord que l'utilisateur est premium, puis crée la mission.
     */
    @FXML
    private void createMission() {
        try {
            // Double vérification premium côté interface (le service vérifie aussi)
            if (!currentUser.isPremium()) {
                AlertUtil.showWarning("Premium requis", "Creation reservee au premium.", "Activez premium pour creer une mission personnalisee.");
                return;
            }
            int points = Integer.parseInt(pointsField.getText().trim());
            EtatApplication.context().getMissionService().createCustomMission(
                currentUser,
                titleField.getText(),
                descriptionArea.getText(),
                selectedIcon,
                points
            );
            DialogUtil.showInfo("Mission creee", "Creation reussie", "La mission personnalisee est disponible.");
            RouteurScene.goTo("missions.fxml");
        } catch (NumberFormatException exception) {
            AlertUtil.showWarning("Points invalides", "Valeur numerique requise.", "Le nombre de points doit etre un entier positif.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "La mission ne peut pas etre creee.", exception.getMessage());
        }
    }

    @FXML private void cancel() { RouteurScene.goTo("missions.fxml"); }
    @FXML private void back()   { RouteurScene.goTo("missions.fxml"); }

    /**
     * Construit la galerie d'icônes de mission à partir du catalogue.
     * Chaque bouton cliquable affiche l'emoji de l'icône et se surligne quand sélectionné.
     */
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
        selectIcon(selectedIcon); // on sélectionne l'icône par défaut
    }

    // Met en évidence l'icône sélectionnée et enlève la sélection des autres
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
