package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller de la page de paiement pour l'abonnement premium.
 * L'utilisateur saisit ses informations de carte bancaire pour activer le premium.
 *
 * Fonctionnalité notable : le numéro de carte est automatiquement formaté
 * au format "XXXX XXXX XXXX XXXX" pendant la saisie (listener sur la propriété texte).
 *
 * Note : dans ce projet, le paiement est simulé côté service — aucune vraie
 * transaction bancaire n'est effectuée.
 */
public class PaiementController {

    // Champ pour le nom du porteur de la carte
    @FXML private TextField cardHolderField;

    // Champ pour le numéro de carte (formaté automatiquement en groupes de 4)
    @FXML private TextField cardNumberField;

    // Champ pour la date d'expiration (format MM/AA)
    @FXML private TextField expiryField;

    // Champ pour le code CVV (masqué car c'est un PasswordField)
    @FXML private PasswordField cvvField;

    // Label affiché en rouge en cas d'erreur de paiement
    @FXML private Label errorLabel;

    private User currentUser;

    /**
     * Initialisation : charge l'utilisateur, efface le label d'erreur,
     * et installe le listener de formatage automatique du numéro de carte.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            errorLabel.setText(""); // aucune erreur au départ
            setupCardNumberFormatter();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Bouton "Payer" : soumet les informations de carte au service d'abonnement.
     * Si le paiement réussit, l'utilisateur est mis à jour en premium dans la session
     * et redirigé vers son tableau de bord.
     * Si le paiement échoue (ex: numéro invalide), l'erreur est affichée sous le formulaire.
     */
    @FXML
    private void onPay() {
        errorLabel.setText(""); // on efface l'erreur précédente avant de réessayer
        try {
            User upgraded = EtatApplication.context().getSubscriptionService().pay(
                currentUser,
                cardNumberField.getText(),
                expiryField.getText(),
                cvvField.getText(),
                cardHolderField.getText()
            );
            // On met à jour la session avec le nouveau statut premium
            EtatApplication.context().getSessionManager().open(upgraded);
            DialogUtil.showInfo(
                "Paiement accepte",
                "Bienvenue dans le Premium !",
                "Votre abonnement mensuel est actif. Profitez de toutes les fonctionnalites."
            );
            EtatApplication.goToHomeForCurrentUser(); // retour au tableau de bord
        } catch (Exception exception) {
            // On affiche le message d'erreur directement dans la page (pas de popup)
            errorLabel.setText(exception.getMessage());
        }
    }

    // Bouton "Passer" : ignore le paiement et retourne à l'accueil
    @FXML
    private void onSkip() {
        EtatApplication.goToHomeForCurrentUser();
    }

    /**
     * Installe un listener sur le champ numéro de carte pour le formater automatiquement.
     * À chaque frappe de clavier :
     *   1. On extrait uniquement les chiffres (supprime tout le reste)
     *   2. On limite à 16 chiffres maximum
     *   3. On insère des espaces tous les 4 chiffres → format "1234 5678 9012 3456"
     *   4. Si le texte a changé, on le remet dans le champ et on repositionne le curseur à la fin
     */
    private void setupCardNumberFormatter() {
        cardNumberField.textProperty().addListener((obs, oldVal, newVal) -> {
            // On ne garde que les chiffres
            String digits = newVal.replaceAll("[^\\d]", "");

            // Maximum 16 chiffres pour un numéro de carte standard
            if (digits.length() > 16) {
                digits = digits.substring(0, 16);
            }

            // On insère un espace avant chaque groupe de 4 chiffres (sauf le premier)
            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < digits.length(); i++) {
                if (i > 0 && i % 4 == 0) {
                    formatted.append(' ');
                }
                formatted.append(digits.charAt(i));
            }

            String result = formatted.toString();
            // On met à jour seulement si le texte a vraiment changé (évite une boucle infinie)
            if (!result.equals(newVal)) {
                cardNumberField.setText(result);
                cardNumberField.positionCaret(result.length()); // curseur en fin de champ
            }
        });
    }
}
