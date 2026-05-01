package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.service.ServiceProfilEnfant;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.CatalogueRessources;
import com.learneco.app.util.UtilitaireDialogue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.List;

public class AjouterEnfantController {

    @FXML private TextField champNom;
    @FXML private TextField champAge;
    @FXML private TextField champIdentifiant;
    @FXML private PasswordField champMotDePasse;
    @FXML private FlowPane panneauCatalogueAvatars;

    private String avatarSelectionne = "avatar_boy";
    private Utilisateur utilisateurCourant;
    private final List<Button> boutonsAvatar = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
                RouteurScene.goTo("tableau_bord_enfant.fxml");
                return;
            }

            if (utilisateurCourant.getRole() == RoleUtilisateur.PARENT && !utilisateurCourant.isPremium()
                && EtatApplication.context().getChildProfileService().listerParAdulte(utilisateurCourant).size()
                    >= ServiceProfilEnfant.STANDARD_PARENT_MAX_CHILDREN) {
                UtilitaireAlerte.showWarning(
                    "Limite standard atteinte",
                    "Le compte Standard accepte 1 enfant.",
                    "Passez en Premium pour ajouter des profils enfant illimites."
                );
                RouteurScene.goTo("tableau_bord_parent.fxml");
                return;
            }

            if (champAge != null) {
                champAge.setText("8");
            }
            afficherCatalogueAvatars();
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void ajouter() {
        try {
            String nom = nettoyer(champNom.getText());
            int age = Integer.parseInt(nettoyer(champAge.getText()));
            String connecter = nettoyer(champIdentifiant.getText());
            String motDePasse = nettoyer(champMotDePasse.getText());

            if (connecter.isEmpty()) {
                connecter = normaliserIdentifiant(nom);
            }

            EtatApplication.context().getChildProfileService().create(
                utilisateurCourant,
                nom,
                age,
                avatarSelectionne,
                connecter,
                motDePasse
            );
            UtilitaireDialogue.showInfo("Profil ajoute", "Creation reussie", "Le profil enfant a ete ajoute.");
            RouteurScene.goTo("tableau_bord_parent.fxml");
        } catch (NumberFormatException exception) {
            UtilitaireAlerte.showWarning("Age invalide", "Entrez un age valide.", "L'age doit etre un nombre entre 6 et 18.");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Ajout impossible", "Le profil ne peut pas etre ajoute.", exception.getMessage());
        }
    }

    @FXML private void annuler() { RouteurScene.goTo("tableau_bord_parent.fxml"); }
    @FXML private void retour()   { RouteurScene.goTo("tableau_bord_parent.fxml"); }

    private String normaliserIdentifiant(String valeur) {
        String normalise = valeur == null ? "" : valeur.trim().toLowerCase();
        normalise = normalise.replaceAll("[^a-z0-9]", "");
        return normalise.isEmpty() ? "child" : normalise;
    }

    private String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }

    private void afficherCatalogueAvatars() {
        boutonsAvatar.clear();
        panneauCatalogueAvatars.getChildren().clear();
        for (CatalogueRessources.CatalogItem element : CatalogueRessources.avatars()) {
            Button bouton = new Button(element.glyph());
            bouton.setUserData(element.key());
            bouton.getStyleClass().add("avatar-btn");
            bouton.setOnAction(event -> selectionnerAvatar(element.key()));
            boutonsAvatar.add(bouton);
            panneauCatalogueAvatars.getChildren().add(bouton);
        }
        selectionnerAvatar(avatarSelectionne);
    }

    private void selectionnerAvatar(String avatarKey) {
        avatarSelectionne = CatalogueRessources.normalizeAvatarKey(avatarKey);
        for (Button bouton : boutonsAvatar) {
            bouton.getStyleClass().remove("selected-avatar-btn");
            if (avatarSelectionne.equals(bouton.getUserData())) {
                bouton.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
