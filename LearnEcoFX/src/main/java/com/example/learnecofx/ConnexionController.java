package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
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

    @FXML private TextField champNomUtilisateur;
    @FXML private PasswordField champMotDePasse;
    @FXML private ToggleButton boutonParent;
    @FXML private ToggleButton boutonEnseignant;
    @FXML private ToggleButton boutonEnfant;

    private final ToggleGroup groupeRole = new ToggleGroup();

    // Prépare les boutons de rôle utilisés par le service d'authentification.
    @FXML
    public void initialize() {
        boutonParent.setToggleGroup(groupeRole);
        boutonEnseignant.setToggleGroup(groupeRole);
        boutonEnfant.setToggleGroup(groupeRole);

        boutonParent.setUserData(RoleUtilisateur.PARENT);
        boutonEnseignant.setUserData(RoleUtilisateur.TEACHER);
        boutonEnfant.setUserData(RoleUtilisateur.CHILD);
        boutonParent.setSelected(true);
    }

    /**
     * Connecte un parent, enseignant ou enfant.
     * Les enseignants non premium sont renvoyés vers le paiement obligatoire.
     */
    @FXML
    private void connecter() {
        try {
            RoleUtilisateur roleSelectionne = determinerRole();
            Optional<Utilisateur> utilisateurAuthentifie = EtatApplication.context().getAuthService().connecter(
                champNomUtilisateur.getText(),
                champMotDePasse.getText(),
                roleSelectionne
            );

            if (utilisateurAuthentifie.isEmpty()) {
                UtilitaireAlerte.showWarning("Connexion refusee", "Identifiants invalides.", "Verifiez le role et les identifiants.");
                return;
            }

            Utilisateur utilisateur = utilisateurAuthentifie.get();
            EtatApplication.context().getSessionManager().open(utilisateur);
            if (utilisateur.getRole() == RoleUtilisateur.TEACHER && !utilisateur.isPremium()) {
                EtatApplication.requirePaymentBeforeAccess();
                RouteurScene.goTo("paiement.fxml");
                return;
            }
            EtatApplication.goToHomeForCurrentUser();

        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Connexion impossible", "Le compte ne peut pas se connecter.", exception.getMessage());
        }
    }

    // Ouvre la page dédiée à la création parent, séparée de la connexion.
    @FXML
    private void creerParent() {
        RouteurScene.goTo("creer_compte_parent.fxml");
    }

    // Ouvre la page dédiée à la création enseignant.
    @FXML
    private void creerEnseignant() {
        RouteurScene.goTo("creer_compte_enseignant.fxml");
    }

    // Lit le rôle sélectionné dans le ToggleGroup avant l'appel backend.
    private RoleUtilisateur determinerRole() {
        if (groupeRole.getSelectedToggle() == null) {
            throw new IllegalArgumentException("Selectionnez un role.");
        }
        return (RoleUtilisateur) groupeRole.getSelectedToggle().getUserData();
    }
}
