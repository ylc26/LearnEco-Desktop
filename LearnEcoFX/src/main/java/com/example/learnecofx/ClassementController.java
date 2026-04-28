package com.example.learnecofx;

import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class ClassementController {
    @FXML
    private ComboBox<ChildProfile> childFilterCombo;
    @FXML
    private Label top1NameLabel;
    @FXML
    private Label top1ScoreLabel;
    @FXML
    private Label top2NameLabel;
    @FXML
    private Label top2ScoreLabel;
    @FXML
    private Label top3NameLabel;
    @FXML
    private Label top3ScoreLabel;
    @FXML
    private VBox rankingContainer;
    @FXML
    private TextField badgeNameField;
    @FXML
    private TextField badgeIconField;
    @FXML
    private TextField badgeDescriptionField;
    @FXML
    private TextField avatarField;
    @FXML
    private TextField colorField;

    private User currentUser;
    private List<ChildProfile> rankedChildren = List.of();

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                SceneRouter.goTo("enfant_classement.fxml");
                return;
            }

            childFilterCombo.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(ChildProfile item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getDisplayName());
                }
            });
            childFilterCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(ChildProfile item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getDisplayName());
                }
            });
            childFilterCombo.valueProperty().addListener((obs, oldChild, newChild) -> {
                if (newChild != null) {
                    AppState.context().getSessionManager().setSelectedChildId(newChild.getId());
                }
            });

            refreshRanking();
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void goAccueil() {
        SceneRouter.goTo("parent_dashboard.fxml");
    }

    @FXML
    private void goMissions() {
        SceneRouter.goTo("missions.fxml");
    }

    @FXML
    private void goJeux() {
        SceneRouter.goTo("games_quiz.fxml");
    }

    @FXML
    private void goStatistiques() {
        SceneRouter.goTo("statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        SceneRouter.goTo("classement.fxml");
    }

    @FXML
    private void goParametres() {
        SceneRouter.goTo("parametres.fxml");
    }

    @FXML
    private void personnaliserEnfant() {
        if (!currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Fonction reservee au premium.", "Activez premium pour personnaliser un enfant.");
            return;
        }
        ChildProfile selectedChild = childFilterCombo.getValue();
        if (selectedChild == null) {
            AlertUtil.showWarning("Selection requise", "Selectionnez un enfant.", "Aucun enfant selectionne.");
            return;
        }
        try {
            AppState.context().getChildProfileService().personalizeChild(
                currentUser,
                selectedChild.getId(),
                avatarField.getText(),
                colorField.getText()
            );
            DialogUtil.showInfo("Personnalisation appliquee", "Mise a jour reussie", "Le profil enfant a ete personnalise.");
            refreshRanking();
        } catch (Exception exception) {
            AlertUtil.showWarning("Personnalisation impossible", "La personnalisation ne peut pas etre appliquee.", exception.getMessage());
        }
    }

    @FXML
    private void creerBadge() {
        if (!currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Fonction reservee au premium.", "Activez premium pour creer un badge.");
            return;
        }
        try {
            long badgeId = AppState.context().getBadgeService().createCustomBadge(
                currentUser,
                badgeNameField.getText(),
                badgeDescriptionField.getText(),
                badgeIconField.getText(),
                null
            );
            ChildProfile selectedChild = childFilterCombo.getValue();
            if (selectedChild != null) {
                AppState.context().getBadgeService().assignBadge(currentUser, selectedChild.getId(), badgeId);
            }
            badgeNameField.clear();
            badgeDescriptionField.clear();
            badgeIconField.clear();
            DialogUtil.showInfo("Badge cree", "Creation reussie", "Le badge a ete cree et attribue si un enfant etait selectionne.");
            refreshRanking();
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le badge ne peut pas etre cree.", exception.getMessage());
        }
    }

    @FXML
    private void logout() {
        AppState.logout();
        SceneRouter.goTo("login.fxml");
    }

    private void refreshRanking() {
        rankedChildren = AppState.context().getRankingService().rankingForAdult(currentUser);
        childFilterCombo.getItems().setAll(rankedChildren);
        if (!rankedChildren.isEmpty()) {
            Long selectedId = AppState.context().getSessionManager().getSelectedChildId().orElse(null);
            ChildProfile selected = rankedChildren.stream()
                .filter(c -> selectedId != null && c.getId() == selectedId)
                .findFirst()
                .orElse(rankedChildren.get(0));
            childFilterCombo.setValue(selected);
            AppState.context().getSessionManager().setSelectedChildId(selected.getId());
        }

        setTopLabels();
        buildRankingRows();
    }

    private void setTopLabels() {
        setTop(top1NameLabel, top1ScoreLabel, 0);
        setTop(top2NameLabel, top2ScoreLabel, 1);
        setTop(top3NameLabel, top3ScoreLabel, 2);
    }

    private void setTop(Label nameLabel, Label scoreLabel, int index) {
        if (index < rankedChildren.size()) {
            ChildProfile child = rankedChildren.get(index);
            nameLabel.setText((index + 1) + ". " + child.getAvatar() + " " + child.getDisplayName());
            scoreLabel.setText(child.getScore() + " pts");
        } else {
            nameLabel.setText("-");
            scoreLabel.setText("0 pts");
        }
    }

    private void buildRankingRows() {
        rankingContainer.getChildren().clear();
        if (rankedChildren.isEmpty()) {
            Label empty = new Label("Aucun profil classe.");
            empty.getStyleClass().add("small-muted");
            rankingContainer.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < rankedChildren.size(); i++) {
            ChildProfile child = rankedChildren.get(i);
            rankingContainer.getChildren().add(buildRankingRow(i + 1, child));
        }
    }

    private HBox buildRankingRow(int rank, ChildProfile child) {
        HBox row = new HBox(20);
        row.setPadding(new Insets(10, 8, 10, 8));
        row.getStyleClass().add("table-row");

        Label rankLabel = new Label("#" + rank);
        rankLabel.setPrefWidth(70);
        rankLabel.getStyleClass().add("card-title");

        Label nameLabel = new Label(child.getAvatar() + " " + child.getDisplayName());
        nameLabel.setPrefWidth(280);
        nameLabel.getStyleClass().add("small-muted");

        Label scoreLabel = new Label(child.getScore() + " pts");
        scoreLabel.setPrefWidth(140);
        scoreLabel.getStyleClass().add("green-text");

        Label levelLabel = new Label("Niveau " + child.getLevel());
        levelLabel.getStyleClass().add("small-muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(rankLabel, nameLabel, scoreLabel, levelLabel, spacer);
        return row;
    }
}
