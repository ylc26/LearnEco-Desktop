package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

import java.util.Optional;

/**
 * Controller JavaFX pour la page de connexion (connexion.fxml).
 * Il gère la connexion des utilisateurs existants et la création de nouveaux comptes adultes.
 *
 * Les annotations @FXML font le lien automatique entre les variables ici et les composants du .fxml.
 */
public class ConnexionController {

    // Champs du formulaire, liés aux éléments FXML par leur fx:id
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    // Les 3 boutons de sélection de rôle
    @FXML
    private ToggleButton parentBtn;
    @FXML
    private ToggleButton enseignantBtn;
    @FXML
    private ToggleButton enfantBtn;

    // ToggleGroup pour s'assurer qu'un seul bouton de rôle est sélectionné à la fois
    private final ToggleGroup roleGroup = new ToggleGroup();

    /**
     * Méthode appelée automatiquement par JavaFX quand le FXML est chargé.
     * On configure ici les boutons de rôle et on sélectionne "Parent" par défaut.
     */
    @FXML
    public void initialize() {
        // On associe les 3 boutons au même groupe (un seul actif à la fois)
        parentBtn.setToggleGroup(roleGroup);
        enseignantBtn.setToggleGroup(roleGroup);
        enfantBtn.setToggleGroup(roleGroup);

        // On stocke le rôle dans le userData du bouton pour le récupérer facilement après
        parentBtn.setUserData(UserRole.PARENT);
        enseignantBtn.setUserData(UserRole.TEACHER);
        enfantBtn.setUserData(UserRole.CHILD);

        // Par défaut on sélectionne "Parent"
        parentBtn.setSelected(true);
    }

    /**
     * Appelé quand l'utilisateur clique sur "Se connecter".
     * On récupère les identifiants et on tente la connexion via AuthService.
     */
    @FXML
    private void onLogin() {
        try {
            UserRole selectedRole = resolveRole();
            Optional<User> authenticated = EtatApplication.context().getAuthService().login(
                usernameField.getText(),
                passwordField.getText(),
                selectedRole
            );

            // Si login échoue, on affiche un message d'erreur
            if (authenticated.isEmpty()) {
                AlertUtil.showWarning("Connexion refusee", "Identifiants invalides.", "Verifiez le role et les identifiants.");
                return;
            }

            // Connexion réussie : on ouvre la session et on redirige
            EtatApplication.context().getSessionManager().open(authenticated.get());
            EtatApplication.goToHomeForCurrentUser();

        } catch (Exception exception) {
            AlertUtil.showWarning("Connexion impossible", "Le compte ne peut pas se connecter.", exception.getMessage());
        }
    }

    // Bouton "Créer compte Parent" dans le FXML
    @FXML
    private void onCreateParent() {
        createAdult(UserRole.PARENT, false); // les parents ne sont pas premium par défaut
    }

    // Bouton "Créer compte Enseignant" dans le FXML
    @FXML
    private void onCreateTeacher() {
        // Les enseignants ont accès premium par défaut pour les fonctionnalités avancées
        createAdult(UserRole.TEACHER, true);
    }

    /**
     * Logique commune pour créer un compte adulte (parent ou enseignant).
     * Après création, on redirige le parent vers la page de paiement.
     */
    private void createAdult(UserRole role, boolean premium) {
        try {
            User user = EtatApplication.context().getAuthService().createAdultAccount(
                usernameField.getText(),
                passwordField.getText(),
                role,
                premium
            );
            // On connecte directement l'utilisateur après la création du compte
            EtatApplication.context().getSessionManager().open(user);

            if (role == UserRole.PARENT) {
                // Le parent passe par la page de paiement pour configurer son abonnement
                RouteurScene.goTo("paiement.fxml");
            } else {
                EtatApplication.goToHomeForCurrentUser();
            }
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le compte ne peut pas etre cree.", exception.getMessage());
        }
    }

    /**
     * Lit le rôle sélectionné depuis le ToggleGroup.
     * Lance une exception si aucun bouton n'est sélectionné (ne devrait pas arriver).
     */
    private UserRole resolveRole() {
        if (roleGroup.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Selectionnez un role.");
        }
        // On cast le userData en UserRole (on l'a mis nous-mêmes dans initialize())
        return (UserRole) roleGroup.getSelectedToggle().getUserData();
    }
}
