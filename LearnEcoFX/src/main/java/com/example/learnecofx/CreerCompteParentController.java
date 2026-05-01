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

/**
 * Contrôleur de la page de création d'un compte parent.
 * Le choix Standard/Premium est séparé de la page de connexion.
 */
public class CreerCompteParentController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ToggleButton standardBtn;
    @FXML private ToggleButton premiumBtn;

    private final ToggleGroup offerGroup = new ToggleGroup();

    // Configure le choix exclusif entre compte Standard et compte Premium.
    @FXML
    public void initialize() {
        standardBtn.setToggleGroup(offerGroup);
        premiumBtn.setToggleGroup(offerGroup);
        standardBtn.setUserData(Boolean.FALSE);
        premiumBtn.setUserData(Boolean.TRUE);
        standardBtn.setSelected(true);
    }

    /**
     * Crée le parent en standard, puis redirige vers le paiement si l'offre Premium est choisie.
     * Le premium n'est activé qu'après validation du paiement.
     */
    @FXML
    private void createAccount() {
        try {
            validatePasswordConfirmation();
            boolean wantsPremium = Boolean.TRUE.equals(offerGroup.getSelectedToggle().getUserData());
            User user = EtatApplication.context().getAuthService().createAdultAccount(
                usernameField.getText(),
                passwordField.getText(),
                UserRole.PARENT,
                false
            );
            EtatApplication.context().getSessionManager().open(user);

            if (wantsPremium) {
                EtatApplication.requirePaymentBeforeAccess();
                RouteurScene.goTo("paiement.fxml");
                return;
            }

            DialogUtil.showInfo("Compte cree", "Bienvenue sur LearnEco+", "Votre compte parent standard est actif.");
            EtatApplication.goToHomeForCurrentUser();
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le compte parent ne peut pas etre cree.", exception.getMessage());
        }
    }

    // Retourne à la page de connexion sans créer de compte.
    @FXML
    private void backToLogin() {
        RouteurScene.goTo("connexion.fxml");
    }

    // Vérifie la confirmation avant d'appeler le service d'authentification.
    private void validatePasswordConfirmation() {
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String confirmation = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
    }
}
