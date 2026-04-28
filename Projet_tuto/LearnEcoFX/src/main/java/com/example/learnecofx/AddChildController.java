package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AddChildController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField ageField;
    @FXML
    private TextField loginField;
    @FXML
    private PasswordField passwordField;

    private String selectedAvatar = "👦";
    private User currentUser;

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                SceneRouter.goTo("enfant_dashboard.fxml");
                return;
            }
            if (ageField != null) {
                ageField.setText("8");
            }
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void selectAvatarBoy1() {
        selectedAvatar = "👦";
    }

    @FXML
    private void selectAvatarGirl1() {
        selectedAvatar = "👧";
    }

    @FXML
    private void selectAvatarBoy2() {
        selectedAvatar = "🧒";
    }

    @FXML
    private void selectAvatarBoy3() {
        selectedAvatar = "👨";
    }

    @FXML
    private void selectAvatarOld1() {
        selectedAvatar = "👴";
    }

    @FXML
    private void selectAvatarWoman1() {
        selectedAvatar = "👩";
    }

    @FXML
    private void selectAvatarHero1() {
        selectedAvatar = "🦸";
    }

    @FXML
    private void selectAvatarMage1() {
        selectedAvatar = "🧙";
    }

    @FXML
    private void selectAvatarFairy1() {
        selectedAvatar = "🧚";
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
            AppState.context().getChildProfileService().create(
                currentUser,
                name,
                age,
                selectedAvatar,
                login,
                password
            );
            DialogUtil.showInfo("Profil ajoute", "Creation reussie", "Le profil enfant a ete ajoute.");
            SceneRouter.goTo("parent_dashboard.fxml");
        } catch (NumberFormatException exception) {
            AlertUtil.showWarning("Age invalide", "Entrez un age valide.", "L'age doit etre un nombre entre 6 et 18.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Ajout impossible", "Le profil ne peut pas etre ajoute.", exception.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        SceneRouter.goTo("parent_dashboard.fxml");
    }

    @FXML
    private void onBack() {
        SceneRouter.goTo("parent_dashboard.fxml");
    }

    private String normalizeLogin(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase();
        normalized = normalized.replaceAll("[^a-z0-9]", "");
        if (normalized.isEmpty()) {
            normalized = "child";
        }
        return normalized;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
