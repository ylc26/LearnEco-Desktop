package com.example.learnecofx;

import com.learneco.app.model.Settings;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.SettingsOwnerType;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class ParametresController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField roleField;
    @FXML
    private TextField statusField;
    @FXML
    private Button missionsNotifBtn;
    @FXML
    private Button validationNotifBtn;
    @FXML
    private Button classementNotifBtn;

    private User currentUser;
    private Settings currentSettings;

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                SceneRouter.goTo("enfant_dashboard.fxml");
                return;
            }

            usernameField.setText(currentUser.getUsername());
            roleField.setText(currentUser.getRole() == UserRole.PARENT ? "Parent" : "Enseignant");
            statusField.setText(currentUser.isPremium() ? "Premium" : "Standard");

            currentSettings = AppState.context().getSettingsService().getForUser(currentUser);
            refreshToggleButtons();
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void toggleMissionsNotif() {
        currentSettings = new Settings(
            currentSettings.getId(),
            SettingsOwnerType.USER,
            currentSettings.getOwnerId(),
            !currentSettings.isNotificationsMissions(),
            currentSettings.isNotificationsValidation(),
            currentSettings.isNotificationsRanking(),
            currentSettings.isPrivacyMode(),
            currentSettings.isParentalControlEnabled()
        );
        persistSettings();
    }

    @FXML
    private void toggleValidationNotif() {
        currentSettings = new Settings(
            currentSettings.getId(),
            SettingsOwnerType.USER,
            currentSettings.getOwnerId(),
            currentSettings.isNotificationsMissions(),
            !currentSettings.isNotificationsValidation(),
            currentSettings.isNotificationsRanking(),
            currentSettings.isPrivacyMode(),
            currentSettings.isParentalControlEnabled()
        );
        persistSettings();
    }

    @FXML
    private void toggleClassementNotif() {
        currentSettings = new Settings(
            currentSettings.getId(),
            SettingsOwnerType.USER,
            currentSettings.getOwnerId(),
            currentSettings.isNotificationsMissions(),
            currentSettings.isNotificationsValidation(),
            !currentSettings.isNotificationsRanking(),
            currentSettings.isPrivacyMode(),
            currentSettings.isParentalControlEnabled()
        );
        persistSettings();
    }

    @FXML
    private void savePassword() {
        DialogUtil.showInfo("Information", "Changement mot de passe", "Utilisez l'ecran de connexion pour recreer un compte si besoin.");
    }

    @FXML
    private void cancelPassword() {
        DialogUtil.showInfo("Annule", "Aucune modification", "Le mot de passe n'a pas ete modifie.");
    }

    @FXML
    private void setLightMode() {
        DialogUtil.showInfo("Theme", "Mode clair", "Le mode clair est deja applique.");
    }

    @FXML
    private void setDarkMode() {
        AlertUtil.showWarning("Theme indisponible", "Mode sombre non implemente.", "Le design actuel reste en mode clair.");
    }

    @FXML
    private void changeLanguage() {
        DialogUtil.showInfo("Langue", "Francais actif", "Le changement de langue sera ajoute dans une prochaine iteration.");
    }

    @FXML
    private void saveSettings() {
        persistSettings();
    }

    @FXML
    private void resetSettings() {
        currentSettings = new Settings(
            currentSettings.getId(),
            SettingsOwnerType.USER,
            currentSettings.getOwnerId(),
            true,
            true,
            false,
            true,
            true
        );
        persistSettings();
    }

    @FXML
    private void goAccueil() {
        SceneRouter.goTo("parent_dashboard.fxml");
    }

    @FXML
    private void goMissions() {
        SceneRouter.goTo("missions.fxml");
    }

    @FXML
    private void goJeux() {
        SceneRouter.goTo("games_quiz.fxml");
    }

    @FXML
    private void goStatistiques() {
        SceneRouter.goTo("statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        SceneRouter.goTo("classement.fxml");
    }

    @FXML
    private void logout() {
        AppState.logout();
        SceneRouter.goTo("login.fxml");
    }

    private void persistSettings() {
        try {
            AppState.context().getSettingsService().save(currentSettings);
            refreshToggleButtons();
        } catch (Exception exception) {
            AlertUtil.showWarning("Sauvegarde impossible", "Les parametres n'ont pas pu etre enregistres.", exception.getMessage());
        }
    }

    private void refreshToggleButtons() {
        setToggleStyle(missionsNotifBtn, currentSettings.isNotificationsMissions());
        setToggleStyle(validationNotifBtn, currentSettings.isNotificationsValidation());
        setToggleStyle(classementNotifBtn, currentSettings.isNotificationsRanking());
    }

    private void setToggleStyle(Button button, boolean enabled) {
        if (enabled) {
            button.setText("ON");
            button.getStyleClass().removeAll("toggle-switch-off");
            if (!button.getStyleClass().contains("toggle-switch-on")) {
                button.getStyleClass().add("toggle-switch-on");
            }
        } else {
            button.setText("OFF");
            button.getStyleClass().removeAll("toggle-switch-on");
            if (!button.getStyleClass().contains("toggle-switch-off")) {
                button.getStyleClass().add("toggle-switch-off");
            }
        }
    }
}
