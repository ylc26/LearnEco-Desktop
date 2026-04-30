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

public class ParentDashboardController {
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label tipLabel;
    @FXML
    private Button addChildButton;
    @FXML
    private Label profilesCountLabel;
    @FXML
    private Label pendingCountLabel;
    @FXML
    private Label scoreTotalLabel;
    @FXML
    private FlowPane profilesContainer;

    private User currentUser;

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
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void deconnexion() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    @FXML
    private void ajouterEnfant() {
        RouteurScene.goTo("add_child.fxml");
    }

    @FXML
    private void modifierEnfant() {
        AlertUtil.showWarning("Action contextuelle", "Selectionnez un profil.", "Utilisez le bouton Modifier sur la carte du profil.");
    }

    @FXML
    private void supprimerEnfant() {
        AlertUtil.showWarning("Action contextuelle", "Selectionnez un profil.", "Utilisez le bouton Supprimer sur la carte du profil.");
    }

    @FXML
    private void accueil() {
        RouteurScene.goTo("parent_dashboard.fxml");
    }

    @FXML
    private void missions() {
        RouteurScene.goTo("missions.fxml");
    }

    @FXML
    private void jeux() {
        RouteurScene.goTo("jeux_quiz.fxml");
    }

    @FXML
    private void statistiques() {
        RouteurScene.goTo("statistiques.fxml");
    }

    @FXML
    private void classement() {
        RouteurScene.goTo("classement.fxml");
    }

    @FXML
    private void parametres() {
        RouteurScene.goTo("parametres.fxml");
    }

    private void refreshDashboard() {
        List<ChildProfile> children = EtatApplication.context().getChildProfileService().listByAdult(currentUser);
        int pending = EtatApplication.context().getMissionService().listPendingForAdult(currentUser, null).size();
        int scoreTotal = children.stream().mapToInt(ChildProfile::getScore).sum();

        profilesCountLabel.setText(String.valueOf(children.size()));
        pendingCountLabel.setText(String.valueOf(pending));
        scoreTotalLabel.setText(scoreTotal + " pts");

        if (currentUser.getRole() == UserRole.TEACHER) {
            welcomeLabel.setText("Bienvenue, " + currentUser.getUsername() + " (Enseignant)");
            subtitleLabel.setText("Suivez vos eleves et leurs activites");
            addChildButton.setText("+ Ajouter un eleve");
            tipLabel.setText("Conseil: une mission simple par jour cree une habitude durable.");
        } else {
            welcomeLabel.setText("Bienvenue, " + currentUser.getUsername() + " (Parent)");
            subtitleLabel.setText("Suivez vos enfants et leurs progres ecologiques");
            addChildButton.setText("+ Ajouter un enfant");
            tipLabel.setText("Conseil: valorisez les petites actions eco au quotidien.");
        }

        profilesContainer.getChildren().clear();
        for (ChildProfile child : children) {
            profilesContainer.getChildren().add(buildChildCard(child));
        }
    }

    private VBox buildChildCard(ChildProfile child) {
        VBox card = new VBox(10);
        card.getStyleClass().add("big-card");
        card.setPrefWidth(300);
        card.setPadding(new Insets(18, 18, 18, 18));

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

    private void editChild(ChildProfile child) {
        try {
            Optional<String> newName = textDialog("Modifier le nom", "Nouveau nom", child.getDisplayName());
            if (newName.isEmpty()) {
                return;
            }
            Optional<String> newAgeValue = textDialog("Modifier l'age", "Nouvel age (6-18)", String.valueOf(child.getAge()));
            if (newAgeValue.isEmpty()) {
                return;
            }
            int newAge = Integer.parseInt(newAgeValue.get().trim());

            ChildProfile updated = new ChildProfile(
                child.getId(),
                child.getAdultOwnerId(),
                newName.get().trim(),
                newAge,
                child.getAvatar(),
                child.getThemeColor(),
                child.getLoginUsername(),
                child.getScore(),
                child.getLevel(),
                true
            );
            EtatApplication.context().getChildProfileService().update(currentUser, updated);
            refreshDashboard();
            DialogUtil.showInfo("Profil mis a jour", "Modification reussie", "Le profil enfant a ete modifie.");
        } catch (Exception exception) {
            AlertUtil.showWarning("Modification impossible", "Le profil ne peut pas etre modifie.", exception.getMessage());
        }
    }

    private void deleteChild(ChildProfile child) {
        if (!DialogUtil.confirm("Confirmer suppression", "Supprimer " + child.getDisplayName() + " ?", "Cette action est definitive.")) {
            return;
        }
        try {
            EtatApplication.context().getChildProfileService().delete(currentUser, child.getId());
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

    private Optional<String> textDialog(String title, String header, String initialValue) {
        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        return dialog.showAndWait();
    }
}
