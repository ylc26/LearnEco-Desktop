package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Contrôleur de création d'un compte enseignant.
 * Tous les enseignants passent par le paiement avant d'accéder à l'application.
 */
public class CreerCompteEnseignantController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    // Crée un compte enseignant non premium, puis impose le paiement pour l'activer.
    @FXML
    private void createAccount() {
        try {
            validatePasswordConfirmation();
            User user = EtatApplication.context().getAuthService().createAdultAccount(
                usernameField.getText(),
                passwordField.getText(),
                UserRole.TEACHER,
                false
            );
            EtatApplication.context().getSessionManager().open(user);
            EtatApplication.requirePaymentBeforeAccess();
            RouteurScene.goTo("paiement.fxml");
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le compte enseignant ne peut pas etre cree.", exception.getMessage());
        }
    }

    // Annule la création du compte enseignant.
    @FXML
    private void backToLogin() {
        RouteurScene.goTo("connexion.fxml");
    }

    // Empêche la création si les deux mots de passe saisis diffèrent.
    private void validatePasswordConfirmation() {
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String confirmation = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
    }
}
