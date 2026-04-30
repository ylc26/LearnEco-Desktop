package com.example.learnecofx;

import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.Settings;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.SettingsOwnerType;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.List;

public class ParametresController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField roleField;
    @FXML
    private TextField statusField;
    @FXML
    private Button premiumActionButton;
    @FXML
    private Button missionsNotifBtn;
    @FXML
    private Button validationNotifBtn;
    @FXML
    private Button classementNotifBtn;
    @FXML
    private ComboBox<ChildProfile> childSelectorCombo;
    @FXML
    private TextField childLoginField;
    @FXML
    private PasswordField childPasswordField;
    @FXML
    private PasswordField childPasswordConfirmField;

    private User currentUser;
    private Settings currentSettings;
    private List<ChildProfile> children = List.of();

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                SceneRouter.goTo("enfant_dashboard.fxml");
                return;
            }

            configureChildSelector();
            refreshAccountFields();
            loadChildren();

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
    private void upgradeToPremium() {
        if (currentUser.isPremium()) {
            DialogUtil.showInfo("Premium actif", "Votre compte est deja premium.", "Toutes les fonctionnalites premium sont disponibles.");
            return;
        }
        try {
            currentUser = AppState.context().getAuthService().upgradeToPremium(currentUser);
            AppState.context().getSessionManager().open(currentUser);
            refreshAccountFields();
            DialogUtil.showInfo("Premium active", "Mise a niveau reussie", "Votre compte a maintenant acces aux fonctionnalites premium.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Upgrade impossible", "Le compte ne peut pas passer premium.", exception.getMessage());
        }
    }

    @FXML
    private void savePassword() {
        ChildProfile selectedChild = childSelectorCombo.getValue();
        if (selectedChild == null) {
            AlertUtil.showWarning("Selection requise", "Selectionnez un enfant.", "Choisissez le profil a modifier.");
            return;
        }
        String password = childPasswordField.getText();
        String confirm = childPasswordConfirmField.getText();
        if (!password.equals(confirm)) {
            AlertUtil.showWarning("Mot de passe different", "Confirmation invalide.", "Les deux mots de passe doivent etre identiques.");
            return;
        }
        try {
            AppState.context().getChildProfileService().updateChildCredentials(
                currentUser,
                selectedChild.getId(),
                childLoginField.getText(),
                password
            );
            childPasswordField.clear();
            childPasswordConfirmField.clear();
            loadChildren();
            DialogUtil.showInfo("Identifiants modifies", "Mise a jour reussie", "Le compte enfant a ete mis a jour.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Modification impossible", "Les identifiants ne peuvent pas etre modifies.", exception.getMessage());
        }
    }

    @FXML
    private void cancelPassword() {
        ChildProfile selectedChild = childSelectorCombo.getValue();
        if (selectedChild != null) {
            childLoginField.setText(selectedChild.getLoginUsername());
        }
        childPasswordField.clear();
        childPasswordConfirmField.clear();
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

    private void refreshAccountFields() {
        usernameField.setText(currentUser.getUsername());
        roleField.setText(currentUser.getRole() == UserRole.PARENT ? "Parent" : "Enseignant");
        statusField.setText(currentUser.isPremium() ? "Premium" : "Standard");
        premiumActionButton.setText(currentUser.isPremium() ? "Premium actif" : "Passer Premium");
        premiumActionButton.setDisable(currentUser.isPremium());
    }

    private void configureChildSelector() {
        childSelectorCombo.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ChildProfile item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDisplayName());
            }
        });
        childSelectorCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ChildProfile item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDisplayName());
            }
        });
        childSelectorCombo.valueProperty().addListener((obs, oldChild, newChild) -> {
            if (newChild != null) {
                childLoginField.setText(newChild.getLoginUsername());
                AppState.context().getSessionManager().setSelectedChildId(newChild.getId());
            }
        });
    }

    private void loadChildren() {
        children = AppState.context().getChildProfileService().listByAdult(currentUser);
        childSelectorCombo.getItems().setAll(children);
        if (children.isEmpty()) {
            childSelectorCombo.setDisable(true);
            childLoginField.clear();
            childLoginField.setDisable(true);
            childPasswordField.setDisable(true);
            childPasswordConfirmField.setDisable(true);
            return;
        }
        childSelectorCombo.setDisable(false);
        childLoginField.setDisable(false);
        childPasswordField.setDisable(false);
        childPasswordConfirmField.setDisable(false);

        Long selectedId = AppState.context().getSessionManager().getSelectedChildId().orElse(null);
        ChildProfile selected = children.stream()
            .filter(child -> selectedId != null && child.getId() == selectedId)
            .findFirst()
            .orElse(children.get(0));
        childSelectorCombo.setValue(selected);
        childLoginField.setText(selected.getLoginUsername());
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
