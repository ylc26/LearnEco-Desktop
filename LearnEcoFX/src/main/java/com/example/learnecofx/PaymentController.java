package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PaymentController {

    @FXML private TextField cardHolderField;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private PasswordField cvvField;
    @FXML private Label errorLabel;

    private User currentUser;

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            errorLabel.setText("");
            setupCardNumberFormatter();
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void onPay() {
        errorLabel.setText("");
        try {
            User upgraded = AppState.context().getSubscriptionService().pay(
                currentUser,
                cardNumberField.getText(),
                expiryField.getText(),
                cvvField.getText(),
                cardHolderField.getText()
            );
            AppState.context().getSessionManager().open(upgraded);
            DialogUtil.showInfo(
                "Paiement accepte",
                "Bienvenue dans le Premium !",
                "Votre abonnement mensuel est actif. Profitez de toutes les fonctionnalites."
            );
            AppState.goToHomeForCurrentUser();
        } catch (Exception exception) {
            errorLabel.setText(exception.getMessage());
        }
    }

    @FXML
    private void onSkip() {
        AppState.goToHomeForCurrentUser();
    }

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
