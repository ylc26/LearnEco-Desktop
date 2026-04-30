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

public class ConnexionController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ToggleButton parentBtn;
    @FXML
    private ToggleButton enseignantBtn;
    @FXML
    private ToggleButton enfantBtn;

    private final ToggleGroup roleGroup = new ToggleGroup();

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
            EtatApplication.context().getSessionManager().open(authenticated.get());
            EtatApplication.goToHomeForCurrentUser();
        } catch (Exception exception) {
            AlertUtil.showWarning("Connexion impossible", "Le compte ne peut pas se connecter.", exception.getMessage());
        }
    }

    @FXML
    private void onCreateParent() {
        createAdult(UserRole.PARENT, false);
    }

    @FXML
    private void onCreateTeacher() {
        // Teacher creation defaults to premium to keep access to advanced teacher features.
        createAdult(UserRole.TEACHER, true);
    }

    private void createAdult(UserRole role, boolean premium) {
        try {
            User user = EtatApplication.context().getAuthService().createAdultAccount(
                usernameField.getText(),
                passwordField.getText(),
                role,
                premium
            );
            EtatApplication.context().getSessionManager().open(user);
            if (role == UserRole.PARENT) {
                RouteurScene.goTo("paiement.fxml");
            } else {
                EtatApplication.goToHomeForCurrentUser();
            }
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le compte ne peut pas etre cree.", exception.getMessage());
        }
    }

    private UserRole resolveRole() {
        if (roleGroup.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Selectionnez un role.");
        }
        return (UserRole) roleGroup.getSelectedToggle().getUserData();
    }
}
