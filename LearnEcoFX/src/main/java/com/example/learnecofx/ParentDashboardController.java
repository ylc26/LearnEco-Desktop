package com.example.learnecofx;

import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Controller du tableau de bord principal pour les parents et les enseignants.
 * Il affiche les profils enfants, les statistiques rapides et les boutons de navigation.
 * La même vue est partagée entre Parent et Enseignant (avec quelques textes différents).
 */
public class ParentDashboardController {

    // Labels d'en-tête dynamiques (changent selon le rôle parent/enseignant)
    @FXML private Label welcomeLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label tipLabel;
    @FXML private Button addChildButton;

    // Compteurs affichés dans les cartes statistiques en haut du dashboard
    @FXML private Label profilesCountLabel;
    @FXML private Label pendingCountLabel;
    @FXML private Label scoreTotalLabel;

    // Conteneur qui affiche les cartes de chaque enfant
    @FXML private FlowPane profilesContainer;

    private User currentUser;

    /**
     * Appelée au chargement de la page.
     * Si un enfant se retrouve sur cette page par erreur, on le redirige vers son dashboard.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_dashboard.fxml");
                return;
            }
            refreshDashboard();
        } catch (Exception exception) {
            // Session invalide : on déconnecte et on renvoie à la connexion
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML private void deconnexion() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    @FXML private void ajouterEnfant() { RouteurScene.goTo("add_child.fxml"); }

    // Ces deux méthodes expliquent à l'utilisateur qu'il faut utiliser les boutons sur les cartes
    @FXML private void modifierEnfant() {
        AlertUtil.showWarning("Action contextuelle", "Selectionnez un profil.", "Utilisez le bouton Modifier sur la carte du profil.");
    }
    @FXML private void supprimerEnfant() {
        AlertUtil.showWarning("Action contextuelle", "Selectionnez un profil.", "Utilisez le bouton Supprimer sur la carte du profil.");
    }

    // Navigation vers les autres sections
    @FXML private void accueil()      { RouteurScene.goTo("parent_dashboard.fxml"); }
    @FXML private void missions()     { RouteurScene.goTo("missions.fxml"); }
    @FXML private void jeux()         { RouteurScene.goTo("jeux_quiz.fxml"); }
    @FXML private void statistiques() { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void classement()   { RouteurScene.goTo("classement.fxml"); }
    @FXML private void parametres()   { RouteurScene.goTo("parametres.fxml"); }

    /**
     * Recharge toutes les données du dashboard : liste des enfants, missions en attente, score total.
     * Aussi appelée après une modification (ajout, suppression d'enfant) pour mettre à jour l'affichage.
     */
    private void refreshDashboard() {
        List<ChildProfile> children = EtatApplication.context().getChildProfileService().listByAdult(currentUser);
        int pending = EtatApplication.context().getMissionService().listPendingForAdult(currentUser, null).size();
        int scoreTotal = children.stream().mapToInt(ChildProfile::getScore).sum();

        profilesCountLabel.setText(String.valueOf(children.size()));
        pendingCountLabel.setText(String.valueOf(pending));
        scoreTotalLabel.setText(scoreTotal + " pts");

        // Textes différents selon le rôle (enseignant parle d'"élèves", parent d'"enfants")
        if (currentUser.getRole() == UserRole.TEACHER) {
            welcomeLabel.setText("Bienvenue, " + currentUser.getUsername() + " (Enseignant)");
            subtitleLabel.setText("Suivez vos eleves et leurs activites");
            addChildButton.setText("+ Ajouter un eleve");
            addChildButton.setDisable(false);
            tipLabel.setText("Conseil: une mission simple par jour cree une habitude durable.");
        } else {
            welcomeLabel.setText("Bienvenue, " + currentUser.getUsername() + " (Parent)");
            subtitleLabel.setText("Suivez vos enfants et leurs progres ecologiques");
            boolean standardLimitReached = !currentUser.isPremium()
                && children.size() >= com.learneco.app.service.ChildProfileService.STANDARD_PARENT_MAX_CHILDREN;
            addChildButton.setDisable(standardLimitReached);
            addChildButton.setText(standardLimitReached ? "Limite standard atteinte" : "+ Ajouter un enfant");
            tipLabel.setText(standardLimitReached
                ? "Conseil: le compte Standard accepte 1 enfant. Passez en Premium pour en ajouter davantage."
                : "Conseil: valorisez les petites actions eco au quotidien.");
        }

        // On reconstruit les cartes enfant à chaque refresh
        profilesContainer.getChildren().clear();
        for (ChildProfile child : children) {
            profilesContainer.getChildren().add(buildChildCard(child));
        }
    }

    /**
     * Construit une carte visuelle pour un profil enfant.
     * Chaque carte affiche nom, âge, score et des boutons Modifier/Supprimer.
     */
    private VBox buildChildCard(ChildProfile child) {
        VBox card = new VBox(10);
        card.getStyleClass().add("big-card");
        card.setPrefWidth(300);
        card.setPadding(new Insets(18, 18, 18, 18));

        // Nom avec l'emoji avatar de l'enfant devant
        Label name = new Label(AssetCatalog.avatarGlyph(child.getAvatar()) + " " + child.getDisplayName());
        name.getStyleClass().add("section-title");
        Label age = new Label("Age : " + child.getAge() + " ans");
        age.getStyleClass().add("small-muted");
        Label score = new Label("Score : " + child.getScore() + " pts | Niveau : " + child.getLevel());
        score.getStyleClass().add("small-muted");

        Button editButton = new Button("Modifier");
        editButton.getStyleClass().add("menu-green-btn");
        editButton.setOnAction(event -> editChild(child));

        Button deleteButton = new Button("Supprimer");
        deleteButton.getStyleClass().add("reject-btn");
        deleteButton.setOnAction(event -> deleteChild(child));

        HBox actions = new HBox(10, editButton, deleteButton);
        Region spacer = new Region();
        spacer.setMinHeight(4);

        card.getChildren().addAll(name, age, score, spacer, actions);
        return card;
    }

    /**
     * Ouvre des dialogues pour modifier le nom et l'âge d'un enfant.
     * Si l'utilisateur annule un des dialogues, on arrête tout.
     */
    private void editChild(ChildProfile child) {
        try {
            Optional<String> newName = textDialog("Modifier le nom", "Nouveau nom", child.getDisplayName());
            if (newName.isEmpty()) return;

            Optional<String> newAgeValue = textDialog("Modifier l'age", "Nouvel age (6-18)", String.valueOf(child.getAge()));
            if (newAgeValue.isEmpty()) return;

            int newAge = Integer.parseInt(newAgeValue.get().trim());

            // On crée un nouvel objet ChildProfile avec les nouvelles valeurs (les objets sont immutables)
            ChildProfile updated = new ChildProfile(
                child.getId(), child.getAdultOwnerId(), newName.get().trim(), newAge,
                child.getAvatar(), child.getThemeColor(), child.getLoginUsername(),
                child.getScore(), child.getLevel(), true
            );
            EtatApplication.context().getChildProfileService().update(currentUser, updated);
            refreshDashboard();
            DialogUtil.showInfo("Profil mis a jour", "Modification reussie", "Le profil enfant a ete modifie.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Modification impossible", "Le profil ne peut pas etre modifie.", exception.getMessage());
        }
    }

    /**
     * Supprime un profil enfant après confirmation de l'utilisateur.
     * On remet aussi à null l'enfant sélectionné dans la session si c'est lui qu'on supprime.
     */
    private void deleteChild(ChildProfile child) {
        // On demande confirmation avant de supprimer (action irréversible)
        if (!DialogUtil.confirm("Confirmer suppression", "Supprimer " + child.getDisplayName() + " ?", "Cette action est definitive.")) {
            return;
        }
        try {
            EtatApplication.context().getChildProfileService().delete(currentUser, child.getId());

            // Si l'enfant supprimé était sélectionné dans la session, on remet à null
            Long selectedChild = EtatApplication.context().getSessionManager().getSelectedChildId().orElse(null);
            if (selectedChild != null && selectedChild == child.getId()) {
                EtatApplication.context().getSessionManager().setSelectedChildId(null);
            }
            refreshDashboard();
            DialogUtil.showInfo("Profil supprime", "Suppression reussie", "Le profil enfant a ete supprime.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Suppression impossible", "Le profil ne peut pas etre supprime.", exception.getMessage());
        }
    }

    // Ouvre un dialogue de saisie de texte avec une valeur initiale pré-remplie
    private Optional<String> textDialog(String title, String header, String initialValue) {
        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        return dialog.showAndWait();
    }
}
