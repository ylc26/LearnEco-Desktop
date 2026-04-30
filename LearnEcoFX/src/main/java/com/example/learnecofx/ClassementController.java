package com.example.learnecofx;

import com.learneco.app.model.Badge;
import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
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
    private VBox childBadgesContainer;
    @FXML
    private VBox badgeCard;
    @FXML
    private VBox personalizationCard;
    @FXML
    private TextField badgeNameField;
    @FXML
    private TextField badgeDescriptionField;
    @FXML
    private FlowPane badgeIconCatalogPane;
    @FXML
    private FlowPane avatarCatalogPane;
    @FXML
    private ComboBox<AssetCatalog.ThemeColor> colorCombo;

    private User currentUser;
    private List<ChildProfile> rankedChildren = List.of();
    private String selectedBadgeIcon = "badge_seed";
    private String selectedAvatar = "avatar_child";
    private final List<Button> badgeIconButtons = new ArrayList<>();
    private final List<Button> avatarButtons = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_classement.fxml");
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
            childFilterCombo.valueProperty().addListener((obs, oldChild, newChild) -> selectChild(newChild));

            renderPremiumControls();
            refreshRanking();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void goAccueil() {
        RouteurScene.goTo("parent_dashboard.fxml");
    }

    @FXML
    private void goMissions() {
        RouteurScene.goTo("missions.fxml");
    }

    @FXML
    private void goJeux() {
        RouteurScene.goTo("jeux_quiz.fxml");
    }

    @FXML
    private void goStatistiques() {
        RouteurScene.goTo("statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        RouteurScene.goTo("classement.fxml");
    }

    @FXML
    private void goParametres() {
        RouteurScene.goTo("parametres.fxml");
    }

    @FXML
    private void selectionnerEnfant() {
        ChildProfile selectedChild = childFilterCombo.getValue();
        if (selectedChild == null) {
            AlertUtil.showWarning("Selection requise", "Selectionnez un enfant.", "Aucun enfant selectionne.");
            return;
        }
        selectChild(selectedChild);
        DialogUtil.showInfo("Enfant selectionne", selectedChild.getDisplayName(), "La personnalisation utilisera ce profil.");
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
            AssetCatalog.ThemeColor color = colorCombo.getValue();
            EtatApplication.context().getChildProfileService().personalizeChild(
                currentUser,
                selectedChild.getId(),
                selectedAvatar,
                color == null ? AssetCatalog.themeColors().get(0).hex() : color.hex()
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
            long badgeId = EtatApplication.context().getBadgeService().createCustomBadge(
                currentUser,
                badgeNameField.getText(),
                badgeDescriptionField.getText(),
                selectedBadgeIcon,
                null
            );
            ChildProfile selectedChild = childFilterCombo.getValue();
            if (selectedChild != null) {
                EtatApplication.context().getBadgeService().assignBadge(currentUser, selectedChild.getId(), badgeId);
            }
            badgeNameField.clear();
            badgeDescriptionField.clear();
            selectBadgeIcon("badge_seed");
            DialogUtil.showInfo("Badge cree", "Creation reussie", "Le badge a ete cree et attribue si un enfant etait selectionne.");
            refreshRanking();
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le badge ne peut pas etre cree.", exception.getMessage());
        }
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    private void renderPremiumControls() {
        boolean premium = currentUser.isPremium();
        badgeCard.setVisible(premium);
        badgeCard.setManaged(premium);
        personalizationCard.setVisible(premium);
        personalizationCard.setManaged(premium);
        if (!premium) {
            return;
        }

        colorCombo.getItems().setAll(AssetCatalog.themeColors());
        colorCombo.setValue(AssetCatalog.themeColors().get(0));
        renderBadgeIconCatalog();
        renderAvatarCatalog();
    }

    private void refreshRanking() {
        rankedChildren = EtatApplication.context().getRankingService().rankingForAdult(currentUser);
        childFilterCombo.getItems().setAll(rankedChildren);
        if (!rankedChildren.isEmpty()) {
            Long selectedId = EtatApplication.context().getSessionManager().getSelectedChildId().orElse(null);
            ChildProfile selected = rankedChildren.stream()
                .filter(c -> selectedId != null && c.getId() == selectedId)
                .findFirst()
                .orElse(rankedChildren.get(0));
            childFilterCombo.setValue(selected);
            selectChild(selected);
        }

        setTopLabels();
        buildRankingRows();
    }

    private void selectChild(ChildProfile child) {
        if (child == null) {
            return;
        }
        EtatApplication.context().getSessionManager().setSelectedChildId(child.getId());
        selectedAvatar = AssetCatalog.normalizeAvatarKey(child.getAvatar());
        selectAvatar(selectedAvatar);
        if (colorCombo != null) {
            colorCombo.setValue(AssetCatalog.themeColorByHex(child.getThemeColor()));
        }
        refreshChildBadges(child);
    }

    private void setTopLabels() {
        setTop(top1NameLabel, top1ScoreLabel, 0);
        setTop(top2NameLabel, top2ScoreLabel, 1);
        setTop(top3NameLabel, top3ScoreLabel, 2);
    }

    private void setTop(Label nameLabel, Label scoreLabel, int index) {
        if (index < rankedChildren.size()) {
            ChildProfile child = rankedChildren.get(index);
            nameLabel.setText((index + 1) + ". " + AssetCatalog.avatarGlyph(child.getAvatar()) + " " + child.getDisplayName());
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

        Label nameLabel = new Label(AssetCatalog.avatarGlyph(child.getAvatar()) + " " + child.getDisplayName());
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

    private void refreshChildBadges(ChildProfile child) {
        if (childBadgesContainer == null) {
            return;
        }
        childBadgesContainer.getChildren().clear();
        EtatApplication.context().getChildProfileService().synchronizeLevelBadges(child.getId());
        List<Badge> badges = EtatApplication.context().getBadgeService().listBadgesForChild(child.getId());
        if (badges.isEmpty()) {
            Label empty = new Label("Aucun badge debloque pour cet enfant.");
            empty.getStyleClass().add("small-muted");
            childBadgesContainer.getChildren().add(empty);
            return;
        }
        for (Badge badge : badges) {
            HBox row = new HBox(12);
            row.setPadding(new Insets(8, 6, 8, 6));
            row.getStyleClass().add("table-row");

            Label icon = new Label(AssetCatalog.badgeIconGlyph(badge.getIcon()));
            icon.getStyleClass().add("badge-icon");
            Label name = new Label(badge.getName());
            name.getStyleClass().add("card-title");
            Label description = new Label(badge.getDescription() == null ? "" : badge.getDescription());
            description.setWrapText(true);
            description.getStyleClass().add("small-muted");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            row.getChildren().addAll(icon, name, spacer, description);
            childBadgesContainer.getChildren().add(row);
        }
    }

    private void renderBadgeIconCatalog() {
        badgeIconButtons.clear();
        badgeIconCatalogPane.getChildren().clear();
        for (AssetCatalog.CatalogItem item : AssetCatalog.badgeIcons()) {
            Button button = new Button(item.glyph());
            button.setUserData(item.key());
            button.getStyleClass().add("avatar-btn");
            button.setOnAction(event -> selectBadgeIcon(item.key()));
            badgeIconButtons.add(button);
            badgeIconCatalogPane.getChildren().add(button);
        }
        selectBadgeIcon(selectedBadgeIcon);
    }

    private void renderAvatarCatalog() {
        avatarButtons.clear();
        avatarCatalogPane.getChildren().clear();
        for (AssetCatalog.CatalogItem item : AssetCatalog.avatars()) {
            Button button = new Button(item.glyph());
            button.setUserData(item.key());
            button.getStyleClass().add("avatar-btn");
            button.setOnAction(event -> selectAvatar(item.key()));
            avatarButtons.add(button);
            avatarCatalogPane.getChildren().add(button);
        }
        selectAvatar(selectedAvatar);
    }

    private void selectBadgeIcon(String iconKey) {
        selectedBadgeIcon = AssetCatalog.normalizeBadgeIconKey(iconKey);
        highlightSelection(badgeIconButtons, selectedBadgeIcon);
    }

    private void selectAvatar(String avatarKey) {
        selectedAvatar = AssetCatalog.normalizeAvatarKey(avatarKey);
        highlightSelection(avatarButtons, selectedAvatar);
    }

    private void highlightSelection(List<Button> buttons, String selectedKey) {
        for (Button button : buttons) {
            button.getStyleClass().remove("selected-avatar-btn");
            if (selectedKey.equals(button.getUserData())) {
                button.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
