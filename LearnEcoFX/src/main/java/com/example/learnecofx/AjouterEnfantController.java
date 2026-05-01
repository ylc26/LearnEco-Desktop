package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.service.ChildProfileService;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.List;

public class AjouterEnfantController {

    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private FlowPane avatarCatalogPane;

    private String selectedAvatar = "avatar_boy";
    private User currentUser;
    private final List<Button> avatarButtons = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_dashboard.fxml");
                return;
            }

            if (currentUser.getRole() == UserRole.PARENT && !currentUser.isPremium()
                && EtatApplication.context().getChildProfileService().listByAdult(currentUser).size()
                    >= ChildProfileService.STANDARD_PARENT_MAX_CHILDREN) {
                AlertUtil.showWarning(
                    "Limite standard atteinte",
                    "Le compte Standard accepte 1 enfant.",
                    "Passez en Premium pour ajouter des profils enfant illimites."
                );
                RouteurScene.goTo("parent_dashboard.fxml");
                return;
            }

            if (ageField != null) {
                ageField.setText("8");
            }
            renderAvatarCatalog();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void onAdd() {
        try {
            String name = safe(nameField.getText());
            int age = Integer.parseInt(safe(ageField.getText()));
            String login = safe(loginField.getText());
            String password = safe(passwordField.getText());

            if (login.isEmpty()) {
                login = normalizeLogin(name);
            }

            EtatApplication.context().getChildProfileService().create(
                currentUser,
                name,
                age,
                selectedAvatar,
                login,
                password
            );
            DialogUtil.showInfo("Profil ajoute", "Creation reussie", "Le profil enfant a ete ajoute.");
            RouteurScene.goTo("parent_dashboard.fxml");
        } catch (NumberFormatException exception) {
            AlertUtil.showWarning("Age invalide", "Entrez un age valide.", "L'age doit etre un nombre entre 6 et 18.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Ajout impossible", "Le profil ne peut pas etre ajoute.", exception.getMessage());
        }
    }

    @FXML private void onCancel() { RouteurScene.goTo("parent_dashboard.fxml"); }
    @FXML private void onBack()   { RouteurScene.goTo("parent_dashboard.fxml"); }

    private String normalizeLogin(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase();
        normalized = normalized.replaceAll("[^a-z0-9]", "");
        return normalized.isEmpty() ? "child" : normalized;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private void renderAvatarCatalog() {
        avatarButtons.clear();
        avatarCatalogPane.getChildren().clear();
        for (AssetCatalog.CatalogItem item : AssetCatalog.avatars()) {
            Button button = new Button(item.glyph());
            button.setUserData(item.key());
            button.getStyleClass().add("avatar-btn");
            button.setOnAction(event -> selectAvatar(item.key()));
            avatarButtons.add(button);
            avatarCatalogPane.getChildren().add(button);
        }
        selectAvatar(selectedAvatar);
    }

    private void selectAvatar(String avatarKey) {
        selectedAvatar = AssetCatalog.normalizeAvatarKey(avatarKey);
        for (Button button : avatarButtons) {
            button.getStyleClass().remove("selected-avatar-btn");
            if (selectedAvatar.equals(button.getUserData())) {
                button.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
