package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireDialogue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller de la page de paiement pour l'abonnement premium.
 * Le paiement est simule et active le statut premium apres validation.
 */
public class PaiementController {

    @FXML private TextField cardHolderField;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private PasswordField cvvField;
    @FXML private Label errorLabel;
    @FXML private Button skipButton;

    private Utilisateur utilisateurCourant;

    // Initialise le formulaire et masque le bouton "Plus tard" si le paiement est obligatoire.
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            errorLabel.setText("");
            configureMandatoryPayment();
            setupCardNumberFormatter();
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Simule le paiement, active le premium et remplace l'utilisateur en session.
     * La validation de carte reste volontairement centralisée dans ServiceAbonnement.
     */
    @FXML
    private void onPay() {
        errorLabel.setText("");
        try {
            Utilisateur upgraded = EtatApplication.context().getSubscriptionService().pay(
                utilisateurCourant,
                cardNumberField.getText(),
                expiryField.getText(),
                cvvField.getText(),
                cardHolderField.getText()
            );
            EtatApplication.clearPaymentRequirement();
            EtatApplication.context().getSessionManager().open(upgraded);
            UtilitaireDialogue.showInfo(
                "Paiement accepte",
                "Bienvenue dans le Premium !",
                "Votre abonnement mensuel est actif. Profitez de toutes les fonctionnalites."
            );
            EtatApplication.goToHomeForCurrentUser();
        } catch (Exception exception) {
            errorLabel.setText(exception.getMessage());
        }
    }

    // Autorise le passage plus tard uniquement quand l'accès premium n'est pas obligatoire.
    @FXML
    private void onSkip() {
        if (isMandatoryPayment()) {
            errorLabel.setText("Le paiement est obligatoire pour activer ce compte Premium.");
            return;
        }
        EtatApplication.goToHomeForCurrentUser();
    }

    // Adapte l'interface aux flux enseignant ou parent premium en attente de paiement.
    private void configureMandatoryPayment() {
        boolean teacherWaitingForPayment = isMandatoryPayment();
        if (skipButton != null) {
            skipButton.setVisible(!teacherWaitingForPayment);
            skipButton.setManaged(!teacherWaitingForPayment);
        }
    }

    // Centralise la condition de paiement obligatoire.
    private boolean isMandatoryPayment() {
        return EtatApplication.isPaymentMandatory()
            || (utilisateurCourant.getRole() == RoleUtilisateur.TEACHER && !utilisateurCourant.isPremium());
    }

    // Formate le numéro de carte pendant la saisie sans modifier la validation métier.
    private void setupCardNumberFormatter() {
        cardNumberField.textProperty().addListener((obs, oldVal, newVal) -> {
            String digits = newVal.replaceAll("[^\\d]", "");
            if (digits.length() > 16) {
                digits = digits.substring(0, 16);
            }

            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < digits.length(); i++) {
                if (i > 0 && i % 4 == 0) {
                    formatted.append(' ');
                }
                formatted.append(digits.charAt(i));
            }

            String result = formatted.toString();
            if (!result.equals(newVal)) {
                cardNumberField.setText(result);
                cardNumberField.positionCaret(result.length());
            }
        });
    }
}
