package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

import java.util.Optional;

/**
 * Controller JavaFX pour la page de connexion.
 * La creation de compte est volontairement separee dans des pages dediees.
 */
public class ConnexionController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ToggleButton parentBtn;
    @FXML private ToggleButton enseignantBtn;
    @FXML private ToggleButton enfantBtn;

    private final ToggleGroup roleGroup = new ToggleGroup();

    // Prépare les boutons de rôle utilisés par le service d'authentification.
    @FXML
    public void initialize() {
        parentBtn.setToggleGroup(roleGroup);
        enseignantBtn.setToggleGroup(roleGroup);
        enfantBtn.setToggleGroup(roleGroup);

        parentBtn.setUserData(UserRole.PARENT);
        enseignantBtn.setUserData(UserRole.TEACHER);
        enfantBtn.setUserData(UserRole.CHILD);
        parentBtn.setSelected(true);
    }

    /**
     * Connecte un parent, enseignant ou enfant.
     * Les enseignants non premium sont renvoyés vers le paiement obligatoire.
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

            if (authenticated.isEmpty()) {
                AlertUtil.showWarning("Connexion refusee", "Identifiants invalides.", "Verifiez le role et les identifiants.");
                return;
            }

            User user = authenticated.get();
            EtatApplication.context().getSessionManager().open(user);
            if (user.getRole() == UserRole.TEACHER && !user.isPremium()) {
                EtatApplication.requirePaymentBeforeAccess();
                RouteurScene.goTo("paiement.fxml");
                return;
            }
            EtatApplication.goToHomeForCurrentUser();

        } catch (Exception exception) {
            AlertUtil.showWarning("Connexion impossible", "Le compte ne peut pas se connecter.", exception.getMessage());
        }
    }

    // Ouvre la page dédiée à la création parent, séparée de la connexion.
    @FXML
    private void onCreateParent() {
        RouteurScene.goTo("create_parent_account.fxml");
    }

    // Ouvre la page dédiée à la création enseignant.
    @FXML
    private void onCreateTeacher() {
        RouteurScene.goTo("create_teacher_account.fxml");
    }

    // Lit le rôle sélectionné dans le ToggleGroup avant l'appel backend.
    private UserRole resolveRole() {
        if (roleGroup.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Selectionnez un role.");
        }
        return (UserRole) roleGroup.getSelectedToggle().getUserData();
    }
}
