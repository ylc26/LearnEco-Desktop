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

/**
 * Controller de la page paramètres pour les parents/enseignants.
 * Permet de :
 *   - Voir les informations du compte (nom, rôle, statut premium)
 *   - Activer/désactiver les notifications (missions, validations, classement)
 *   - Modifier les identifiants de connexion d'un enfant
 *   - Passer en compte premium (redirige vers le paiement)
 *   - Changer le thème ou la langue (fonctionnalités partiellement implémentées)
 *
 * Les paramètres sont stockés dans un objet Settings immuable :
 * chaque modification crée un nouvel objet Settings avec la valeur changée,
 * puis on appelle persistSettings() pour le sauvegarder en BDD.
 */
public class ParametresController {

    // Champs d'affichage du compte (lecture seule)
    @FXML private TextField usernameField;
    @FXML private TextField roleField;
    @FXML private TextField statusField;

    // Bouton "Passer Premium" (désactivé si déjà premium)
    @FXML private Button premiumActionButton;

    // Boutons toggle ON/OFF pour les 3 types de notifications
    @FXML private Button missionsNotifBtn;
    @FXML private Button validationNotifBtn;
    @FXML private Button classementNotifBtn;

    // Formulaire de modification des identifiants enfant
    @FXML private ComboBox<ChildProfile> childSelectorCombo;
    @FXML private TextField childLoginField;
    @FXML private PasswordField childPasswordField;
    @FXML private PasswordField childPasswordConfirmField;

    private User currentUser;

    // Les paramètres actuels de l'utilisateur (immuable — on recrée à chaque modif)
    private Settings currentSettings;

    private List<ChildProfile> children = List.of();

    /**
     * Initialisation : charge le profil, configure le ComboBox enfant,
     * remplit les champs du compte, charge les enfants et les paramètres.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();

            // Les enfants n'ont pas de page paramètres — on les redirige
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_dashboard.fxml");
                return;
            }

            configureChildSelector();
            refreshAccountFields();
            loadChildren();

            // Charge les paramètres de notification de l'utilisateur depuis la BDD
            currentSettings = EtatApplication.context().getSettingsService().getForUser(currentUser);
            refreshToggleButtons();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Ces trois méthodes toggle inversent la valeur d'une notification.
     * Comme Settings est immuable, on crée un nouvel objet avec la valeur inversée
     * et on persiste immédiatement.
     */
    @FXML
    private void toggleMissionsNotif() {
        currentSettings = new Settings(
            currentSettings.getId(),
            SettingsOwnerType.USER,
            currentSettings.getOwnerId(),
            !currentSettings.isNotificationsMissions(), // on inverse cette valeur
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
            !currentSettings.isNotificationsValidation(), // on inverse cette valeur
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
            !currentSettings.isNotificationsRanking(), // on inverse cette valeur
            currentSettings.isPrivacyMode(),
            currentSettings.isParentalControlEnabled()
        );
        persistSettings();
    }

    /**
     * Si l'utilisateur est déjà premium, on lui affiche un message.
     * Sinon, on le redirige vers la page de paiement.
     */
    @FXML
    private void upgradeToPremium() {
        if (currentUser.isPremium()) {
            DialogUtil.showInfo("Premium actif", "Votre compte est deja premium.", "Toutes les fonctionnalites premium sont disponibles.");
            return;
        }
        RouteurScene.goTo("paiement.fxml");
    }

    @FXML private void goDemandesPremium() { RouteurScene.goTo("paiement.fxml"); }

    /**
     * Sauvegarde le nouveau mot de passe pour l'enfant sélectionné.
     * Vérifie d'abord que les deux champs mot de passe sont identiques.
     */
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
            EtatApplication.context().getChildProfileService().updateChildCredentials(
                currentUser,
                selectedChild.getId(),
                childLoginField.getText(),
                password
            );
            // On efface les champs mot de passe après sauvegarde (sécurité)
            childPasswordField.clear();
            childPasswordConfirmField.clear();
            loadChildren(); // recharge pour voir les changements dans le ComboBox
            DialogUtil.showInfo("Identifiants modifies", "Mise a jour reussie", "Le compte enfant a ete mis a jour.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Modification impossible", "Les identifiants ne peuvent pas etre modifies.", exception.getMessage());
        }
    }

    // Annule les modifications : remet le login de l'enfant sélectionné et vide les mots de passe
    @FXML
    private void cancelPassword() {
        ChildProfile selectedChild = childSelectorCombo.getValue();
        if (selectedChild != null) {
            childLoginField.setText(selectedChild.getLoginUsername());
        }
        childPasswordField.clear();
        childPasswordConfirmField.clear();
    }

    // Ces fonctions de thème/langue sont partiellement implémentées
    @FXML private void setLightMode() {
        DialogUtil.showInfo("Theme", "Mode clair", "Le mode clair est deja applique.");
    }

    @FXML private void setDarkMode() {
        AlertUtil.showWarning("Theme indisponible", "Mode sombre non implemente.", "Le design actuel reste en mode clair.");
    }

    @FXML private void changeLanguage() {
        DialogUtil.showInfo("Langue", "Francais actif", "Le changement de langue sera ajoute dans une prochaine iteration.");
    }

    @FXML private void saveSettings()  { persistSettings(); }

    /**
     * Remet les paramètres aux valeurs par défaut et les sauvegarde.
     * Valeurs par défaut : notifications missions=ON, validation=ON, classement=OFF, privacyMode=ON.
     */
    @FXML
    private void resetSettings() {
        currentSettings = new Settings(
            currentSettings.getId(),
            SettingsOwnerType.USER,
            currentSettings.getOwnerId(),
            true,  // notifications missions activées
            true,  // notifications validation activées
            false, // notifications classement désactivées
            true,  // mode privé activé
            true   // contrôle parental activé
        );
        persistSettings();
    }

    // Navigation du menu parent
    @FXML private void goAccueil()      { RouteurScene.goTo("parent_dashboard.fxml"); }
    @FXML private void goMissions()     { RouteurScene.goTo("missions.fxml"); }
    @FXML private void goJeux()         { RouteurScene.goTo("jeux_quiz.fxml"); }
    @FXML private void goStatistiques() { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void goClassement()   { RouteurScene.goTo("classement.fxml"); }
    @FXML private void logout()         { EtatApplication.logout(); RouteurScene.goTo("connexion.fxml"); }

    // Remplit les champs d'affichage du compte (nom, rôle, statut premium)
    private void refreshAccountFields() {
        usernameField.setText(currentUser.getUsername());
        roleField.setText(currentUser.getRole() == UserRole.PARENT ? "Parent" : "Enseignant");
        statusField.setText(currentUser.isPremium() ? "Premium" : "Standard");
        premiumActionButton.setText(currentUser.isPremium() ? "Premium actif" : "Passer Premium");
        premiumActionButton.setDisable(currentUser.isPremium()); // désactivé si déjà premium
    }

    /**
     * Configure le ComboBox de sélection d'enfant.
     * Quand un enfant est sélectionné, on pré-remplit son login dans le champ texte.
     */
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
                EtatApplication.context().getSessionManager().setSelectedChildId(newChild.getId());
            }
        });
    }

    /**
     * Charge les enfants dans le ComboBox.
     * Si aucun enfant, on désactive tous les champs du formulaire identifiants.
     */
    private void loadChildren() {
        children = EtatApplication.context().getChildProfileService().listByAdult(currentUser);
        childSelectorCombo.getItems().setAll(children);

        if (children.isEmpty()) {
            // Aucun enfant : on désactive tout le formulaire de modification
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

        // On retrouve l'enfant sélectionné lors de la dernière navigation
        Long selectedId = EtatApplication.context().getSessionManager().getSelectedChildId().orElse(null);
        ChildProfile selected = children.stream()
            .filter(child -> selectedId != null && child.getId() == selectedId)
            .findFirst()
            .orElse(children.get(0));
        childSelectorCombo.setValue(selected);
        childLoginField.setText(selected.getLoginUsername());
    }

    // Sauvegarde les paramètres en BDD et rafraîchit les boutons toggle
    private void persistSettings() {
        try {
            EtatApplication.context().getSettingsService().save(currentSettings);
            refreshToggleButtons();
        } catch (Exception exception) {
            AlertUtil.showWarning("Sauvegarde impossible", "Les parametres n'ont pas pu etre enregistres.", exception.getMessage());
        }
    }

    // Met à jour le style et le texte de chaque bouton toggle selon l'état actuel des paramètres
    private void refreshToggleButtons() {
        setToggleStyle(missionsNotifBtn, currentSettings.isNotificationsMissions());
        setToggleStyle(validationNotifBtn, currentSettings.isNotificationsValidation());
        setToggleStyle(classementNotifBtn, currentSettings.isNotificationsRanking());
    }

    /**
     * Change le style CSS d'un bouton toggle pour le montrer comme ON (vert) ou OFF (gris).
     * On gère manuellement les classes CSS pour éviter qu'elles s'accumulent.
     */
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
