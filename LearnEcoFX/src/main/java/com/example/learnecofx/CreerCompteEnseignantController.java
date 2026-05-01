package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Contrôleur de création d'un compte enseignant.
 * Tous les enseignants passent par le paiement avant d'accéder à l'application.
 */
public class CreerCompteEnseignantController {

    @FXML private TextField champNomUtilisateur;
    @FXML private PasswordField champMotDePasse;
    @FXML private PasswordField confirmPasswordField;

    // Crée un compte enseignant non premium, puis impose le paiement pour l'activer.
    @FXML
    private void createAccount() {
        try {
            validatePasswordConfirmation();
            Utilisateur utilisateur = EtatApplication.context().getAuthService().createAdultAccount(
                champNomUtilisateur.getText(),
                champMotDePasse.getText(),
                RoleUtilisateur.TEACHER,
                false
            );
            EtatApplication.context().getSessionManager().open(utilisateur);
            EtatApplication.requirePaymentBeforeAccess();
            RouteurScene.goTo("paiement.fxml");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Creation impossible", "Le compte enseignant ne peut pas etre cree.", exception.getMessage());
        }
    }

    // Annule la création du compte enseignant.
    @FXML
    private void backToLogin() {
        RouteurScene.goTo("connexion.fxml");
    }

    // Empêche la création si les deux mots de passe saisis diffèrent.
    private void validatePasswordConfirmation() {
        String motDePasse = champMotDePasse.getText() == null ? "" : champMotDePasse.getText();
        String confirmation = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();
        if (!motDePasse.equals(confirmation)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
    }
}
