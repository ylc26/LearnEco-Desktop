package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.UtilitaireDialogue;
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

    @FXML private TextField champNomUtilisateur;
    @FXML private PasswordField champMotDePasse;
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
            Utilisateur utilisateur = EtatApplication.context().getAuthService().createAdultAccount(
                champNomUtilisateur.getText(),
                champMotDePasse.getText(),
                RoleUtilisateur.PARENT,
                false
            );
            EtatApplication.context().getSessionManager().open(utilisateur);

            if (wantsPremium) {
                EtatApplication.requirePaymentBeforeAccess();
                RouteurScene.goTo("paiement.fxml");
                return;
            }

            UtilitaireDialogue.showInfo("Compte cree", "Bienvenue sur LearnEco+", "Votre compte parent standard est actif.");
            EtatApplication.goToHomeForCurrentUser();
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Creation impossible", "Le compte parent ne peut pas etre cree.", exception.getMessage());
        }
    }

    // Retourne à la page de connexion sans créer de compte.
    @FXML
    private void backToLogin() {
        RouteurScene.goTo("connexion.fxml");
    }

    // Vérifie la confirmation avant d'appeler le service d'authentification.
    private void validatePasswordConfirmation() {
        String motDePasse = champMotDePasse.getText() == null ? "" : champMotDePasse.getText();
        String confirmation = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();
        if (!motDePasse.equals(confirmation)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
    }
}
