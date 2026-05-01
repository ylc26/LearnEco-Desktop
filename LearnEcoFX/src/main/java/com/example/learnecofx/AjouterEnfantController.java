package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller du formulaire d'ajout d'un profil enfant.
 * Permet au parent/enseignant de créer un compte enfant avec :
 *   - Un prénom (obligatoire)
 *   - Un âge (par défaut 8 ans)
 *   - Un identifiant de connexion (généré automatiquement depuis le prénom si vide)
 *   - Un mot de passe
 *   - Un avatar choisi dans une galerie d'icônes cliquables
 */
public class AjouterEnfantController {

    // Champs du formulaire de création de profil enfant
    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;

    // Galerie d'avatars : un FlowPane contenant des boutons cliquables avec des emojis
    @FXML private FlowPane avatarCatalogPane;

    // Avatar sélectionné par défaut avant que l'utilisateur en choisisse un
    private String selectedAvatar = "avatar_boy";

    private User currentUser;

    // Liste de tous les boutons de la galerie (pour gérer la sélection active)
    private final List<Button> avatarButtons = new ArrayList<>();

    /**
     * Initialisation du formulaire.
     * Redirige les enfants vers leur tableau de bord (ils n'ont pas accès à cette vue),
     * pré-remplit l'âge à 8 ans, et construit la galerie d'avatars.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();

            // Un enfant ne doit pas pouvoir ajouter d'autres enfants
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_dashboard.fxml");
                return;
            }

            // Valeur par défaut pour l'âge (évite que le champ soit vide)
            if (ageField != null) {
                ageField.setText("8");
            }

            renderAvatarCatalog();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Soumission du formulaire : récupère les champs, génère un login automatique
     * si le champ login est laissé vide, puis crée le profil via le service.
     */
    @FXML
    private void onAdd() {
        try {
            String name = safe(nameField.getText());
            int age = Integer.parseInt(safe(ageField.getText()));
            String login = safe(loginField.getText());
            String password = safe(passwordField.getText());

            // Si aucun login n'est saisi, on en génère un depuis le prénom
            if (login.isEmpty()) {
                login = normalizeLogin(name);
            }

            EtatApplication.context().getChildProfileService().create(
                currentUser,
                name,
                age,
                selectedAvatar,
                login,
                password
            );
            DialogUtil.showInfo("Profil ajoute", "Creation reussie", "Le profil enfant a ete ajoute.");
            RouteurScene.goTo("parent_dashboard.fxml");
        } catch (NumberFormatException exception) {
            AlertUtil.showWarning("Age invalide", "Entrez un age valide.", "L'age doit etre un nombre entre 6 et 18.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Ajout impossible", "Le profil ne peut pas etre ajoute.", exception.getMessage());
        }
    }

    @FXML private void onCancel() { RouteurScene.goTo("parent_dashboard.fxml"); }
    @FXML private void onBack()   { RouteurScene.goTo("parent_dashboard.fxml"); }

    /**
     * Génère un identifiant de connexion à partir du prénom de l'enfant.
     * On met en minuscules et on supprime tout ce qui n'est pas une lettre ou un chiffre.
     * Si le résultat est vide (ex: prénom avec accents ou caractères spéciaux), on met "child".
     */
    private String normalizeLogin(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase();
        normalized = normalized.replaceAll("[^a-z0-9]", "");
        if (normalized.isEmpty()) {
            normalized = "child";
        }
        return normalized;
    }

    // Méthode utilitaire : retourne la valeur trimée, ou une chaîne vide si null
    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * Construit la galerie d'avatars dans le FlowPane.
     * Chaque bouton affiche l'emoji de l'avatar et appelle selectAvatar() au clic.
     */
    private void renderAvatarCatalog() {
        avatarButtons.clear();
        avatarCatalogPane.getChildren().clear();
        for (AssetCatalog.CatalogItem item : AssetCatalog.avatars()) {
            Button button = new Button(item.glyph());
            button.setUserData(item.key()); // on stocke la clé dans userData pour la retrouver
            button.getStyleClass().add("avatar-btn");
            button.setOnAction(event -> selectAvatar(item.key()));
            avatarButtons.add(button);
            avatarCatalogPane.getChildren().add(button);
        }
        selectAvatar(selectedAvatar); // on pré-sélectionne l'avatar par défaut
    }

    /**
     * Sélectionne un avatar : met à jour selectedAvatar et surligne le bouton correspondant.
     * On enlève la classe "selected-avatar-btn" de tous les boutons avant d'en ajouter une.
     */
    private void selectAvatar(String avatarKey) {
        selectedAvatar = AssetCatalog.normalizeAvatarKey(avatarKey);
        for (Button button : avatarButtons) {
            button.getStyleClass().remove("selected-avatar-btn");
            if (selectedAvatar.equals(button.getUserData())) {
                button.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
