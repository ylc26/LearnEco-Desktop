package com.example.learnecofx;

import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.Parametres;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.TypeProprietaireParametres;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.UtilitaireDialogue;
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
 * Les paramètres sont stockés dans un objet Parametres immuable :
 * chaque modification crée un nouvel objet Parametres avec la valeur changée,
 * puis on appelle persistSettings() pour le sauvegarder en BDD.
 */
public class ParametresController {

    // Champs d'affichage du compte (lecture seule)
    @FXML private TextField champNomUtilisateur;
    @FXML private TextField roleField;
    @FXML private TextField statusField;

    // Bouton "Passer Premium" (désactivé si déjà premium)
    @FXML private Button premiumActionButton;

    // Boutons toggle ON/OFF pour les 3 types de notifications
    @FXML private Button missionsNotifBtn;
    @FXML private Button validationNotifBtn;
    @FXML private Button classementNotifBtn;

    // Formulaire de modification des identifiants enfant
    @FXML private ComboBox<ProfilEnfant> childSelectorCombo;
    @FXML private TextField childLoginField;
    @FXML private PasswordField childPasswordField;
    @FXML private PasswordField childPasswordConfirmField;

    private Utilisateur utilisateurCourant;

    // Les paramètres actuels de l'utilisateur (immuable — on recrée à chaque modif)
    private Parametres currentSettings;

    private List<ProfilEnfant> children = List.of();

    /**
     * Initialisation : charge le profil, configure le ComboBox enfant,
     * remplit les champs du compte, charge les enfants et les paramètres.
     */
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();

            // Les enfants n'ont pas de page paramètres — on les redirige
            if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
                RouteurScene.goTo("tableau_bord_enfant.fxml");
                return;
            }

            configureChildSelector();
            refreshAccountFields();
            loadChildren();

            // Charge les paramètres de notification de l'utilisateur depuis la BDD
            currentSettings = EtatApplication.context().getSettingsService().getForUser(utilisateurCourant);
            refreshToggleButtons();
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Ces trois méthodes toggle inversent la valeur d'une notification.
     * Comme Parametres est immuable, on crée un nouvel objet avec la valeur inversée
     * et on persiste immédiatement.
     */
    @FXML
    private void toggleMissionsNotif() {
        currentSettings = new Parametres(
            currentSettings.getId(),
            TypeProprietaireParametres.utilisateur,
            currentSettings.getIdProprietaire(),
            !currentSettings.isNotificationsMissions(), // on inverse cette valeur
            currentSettings.isNotificationsValidation(),
            currentSettings.isNotificationsClassement(),
            currentSettings.isModeConfidentialite(),
            currentSettings.isControleParentalActif()
        );
        persistSettings();
    }

    @FXML
    private void toggleValidationNotif() {
        currentSettings = new Parametres(
            currentSettings.getId(),
            TypeProprietaireParametres.utilisateur,
            currentSettings.getIdProprietaire(),
            currentSettings.isNotificationsMissions(),
            !currentSettings.isNotificationsValidation(), // on inverse cette valeur
            currentSettings.isNotificationsClassement(),
            currentSettings.isModeConfidentialite(),
            currentSettings.isControleParentalActif()
        );
        persistSettings();
    }

    @FXML
    private void toggleClassementNotif() {
        currentSettings = new Parametres(
            currentSettings.getId(),
            TypeProprietaireParametres.utilisateur,
            currentSettings.getIdProprietaire(),
            currentSettings.isNotificationsMissions(),
            currentSettings.isNotificationsValidation(),
            !currentSettings.isNotificationsClassement(), // on inverse cette valeur
            currentSettings.isModeConfidentialite(),
            currentSettings.isControleParentalActif()
        );
        persistSettings();
    }

    /**
     * Si l'utilisateur est déjà premium, on lui affiche un message.
     * Sinon, on le redirige vers la page de paiement.
     */
    @FXML
    private void upgradeToPremium() {
        if (utilisateurCourant.isPremium()) {
            UtilitaireDialogue.showInfo("Premium actif", "Votre compte est deja premium.", "Toutes les fonctionnalites premium sont disponibles.");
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
        ProfilEnfant selectedChild = childSelectorCombo.getValue();
        if (selectedChild == null) {
            UtilitaireAlerte.showWarning("Selection requise", "Selectionnez un enfant.", "Choisissez le profil a modifier.");
            return;
        }
        String motDePasse = childPasswordField.getText();
        String confirm = childPasswordConfirmField.getText();
        if (!motDePasse.equals(confirm)) {
            UtilitaireAlerte.showWarning("Mot de passe different", "Confirmation invalide.", "Les deux mots de passe doivent etre identiques.");
            return;
        }
        try {
            EtatApplication.context().getChildProfileService().updateChildCredentials(
                utilisateurCourant,
                selectedChild.getId(),
                childLoginField.getText(),
                motDePasse
            );
            // On efface les champs mot de passe après sauvegarde (sécurité)
            childPasswordField.clear();
            childPasswordConfirmField.clear();
            loadChildren(); // recharge pour voir les changements dans le ComboBox
            UtilitaireDialogue.showInfo("Identifiants modifies", "Mise a jour reussie", "Le compte enfant a ete mis a jour.");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Modification impossible", "Les identifiants ne peuvent pas etre modifies.", exception.getMessage());
        }
    }

    // Annule les modifications : remet le login de l'enfant sélectionné et vide les mots de passe
    @FXML
    private void cancelPassword() {
        ProfilEnfant selectedChild = childSelectorCombo.getValue();
        if (selectedChild != null) {
            childLoginField.setText(selectedChild.getIdentifiantConnexion());
        }
        childPasswordField.clear();
        childPasswordConfirmField.clear();
    }

    // Ces fonctions de thème/langue sont partiellement implémentées
    @FXML private void setLightMode() {
        UtilitaireDialogue.showInfo("Theme", "Mode clair", "Le mode clair est deja applique.");
    }

    @FXML private void setDarkMode() {
        UtilitaireAlerte.showWarning("Theme indisponible", "Mode sombre non implemente.", "Le design actuel reste en mode clair.");
    }

    @FXML private void changeLanguage() {
        UtilitaireDialogue.showInfo("Langue", "Francais actif", "Le changement de langue sera ajoute dans une prochaine iteration.");
    }

    @FXML private void saveSettings()  { persistSettings(); }

    /**
     * Remet les paramètres aux valeurs par défaut et les sauvegarde.
     * Valeurs par défaut : notifications missions=ON, validation=ON, classement=OFF, privacyMode=ON.
     */
    @FXML
    private void resetSettings() {
        currentSettings = new Parametres(
            currentSettings.getId(),
            TypeProprietaireParametres.utilisateur,
            currentSettings.getIdProprietaire(),
            true,  // notifications missions activées
            true,  // notifications validation activées
            false, // notifications classement désactivées
            true,  // mode privé activé
            true   // contrôle parental activé
        );
        persistSettings();
    }

    // Navigation du menu parent
    @FXML private void goAccueil()      { RouteurScene.goTo("tableau_bord_parent.fxml"); }
    @FXML private void goMissions()     { RouteurScene.goTo("missions.fxml"); }
    @FXML private void goJeux()         { RouteurScene.goTo("jeux_quiz.fxml"); }
    @FXML private void goStatistiques() { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void goClassement()   { RouteurScene.goTo("classement.fxml"); }
    @FXML private void deconnecter()         { EtatApplication.deconnecter(); RouteurScene.goTo("connexion.fxml"); }

    // Remplit les champs d'affichage du compte (nom, rôle, statut premium)
    private void refreshAccountFields() {
        champNomUtilisateur.setText(utilisateurCourant.getNomUtilisateur());
        roleField.setText(utilisateurCourant.getRole() == RoleUtilisateur.PARENT ? "Parent" : "Enseignant");
        statusField.setText(utilisateurCourant.isPremium() ? "Premium" : "Standard");
        premiumActionButton.setText(utilisateurCourant.isPremium() ? "Premium actif" : "Passer Premium");
        premiumActionButton.setDisable(utilisateurCourant.isPremium()); // désactivé si déjà premium
    }

    /**
     * Configure le ComboBox de sélection d'enfant.
     * Quand un enfant est sélectionné, on pré-remplit son login dans le champ texte.
     */
    private void configureChildSelector() {
        childSelectorCombo.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ProfilEnfant element, boolean empty) {
                super.updateItem(element, empty);
                setText(empty || element == null ? null : element.getNomAffiche());
            }
        });
        childSelectorCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ProfilEnfant element, boolean empty) {
                super.updateItem(element, empty);
                setText(empty || element == null ? null : element.getNomAffiche());
            }
        });
        childSelectorCombo.valueProperty().addListener((obs, oldChild, newChild) -> {
            if (newChild != null) {
                childLoginField.setText(newChild.getIdentifiantConnexion());
                EtatApplication.context().getSessionManager().setSelectedChildId(newChild.getId());
            }
        });
    }

    /**
     * Charge les enfants dans le ComboBox.
     * Si aucun enfant, on désactive tous les champs du formulaire identifiants.
     */
    private void loadChildren() {
        children = EtatApplication.context().getChildProfileService().listerParAdulte(utilisateurCourant);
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
        ProfilEnfant selected = children.stream()
            .filter(child -> selectedId != null && child.getId() == selectedId)
            .findFirst()
            .orElse(children.get(0));
        childSelectorCombo.setValue(selected);
        childLoginField.setText(selected.getIdentifiantConnexion());
    }

    // Sauvegarde les paramètres en BDD et rafraîchit les boutons toggle
    private void persistSettings() {
        try {
            EtatApplication.context().getSettingsService().save(currentSettings);
            refreshToggleButtons();
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Sauvegarde impossible", "Les parametres n'ont pas pu etre enregistres.", exception.getMessage());
        }
    }

    // Met à jour le style et le texte de chaque Button toggle selon l'état actuel des paramètres
    private void refreshToggleButtons() {
        setToggleStyle(missionsNotifBtn, currentSettings.isNotificationsMissions());
        setToggleStyle(validationNotifBtn, currentSettings.isNotificationsValidation());
        setToggleStyle(classementNotifBtn, currentSettings.isNotificationsClassement());
    }

    /**
     * Change le style CSS d'un Button toggle pour le montrer comme ON (vert) ou OFF (gris).
     * On gère manuellement les classes CSS pour éviter qu'elles s'accumulent.
     */
    private void setToggleStyle(Button bouton, boolean enabled) {
        if (enabled) {
            bouton.setText("ON");
            bouton.getStyleClass().removeAll("toggle-switch-off");
            if (!bouton.getStyleClass().contains("toggle-switch-on")) {
                bouton.getStyleClass().add("toggle-switch-on");
            }
        } else {
            bouton.setText("OFF");
            bouton.getStyleClass().removeAll("toggle-switch-on");
            if (!bouton.getStyleClass().contains("toggle-switch-off")) {
                bouton.getStyleClass().add("toggle-switch-off");
            }
        }
    }
}
