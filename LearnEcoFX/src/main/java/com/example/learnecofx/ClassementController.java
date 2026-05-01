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

/**
 * Controller de la page classement pour les parents/enseignants.
 * Affiche le classement des enfants triés par score, permet de voir les badges
 * de chaque enfant, et offre des options premium : créer un badge personnalisé
 * et modifier l'avatar/couleur d'un enfant.
 */
public class ClassementController {

    // ComboBox pour choisir quel enfant voir dans les sections badge et personnalisation
    @FXML private ComboBox<ChildProfile> childFilterCombo;

    // Labels du podium (top 3 affiché en haut de la page)
    @FXML private Label top1NameLabel;
    @FXML private Label top1ScoreLabel;
    @FXML private Label top2NameLabel;
    @FXML private Label top2ScoreLabel;
    @FXML private Label top3NameLabel;
    @FXML private Label top3ScoreLabel;

    // Conteneur du tableau classement (toutes les lignes)
    @FXML private VBox rankingContainer;

    // Conteneur qui liste les badges de l'enfant sélectionné
    @FXML private VBox childBadgesContainer;

    // Cartes premium : création de badge et personnalisation d'avatar/couleur
    // Ces deux cartes sont cachées si l'utilisateur n'est pas premium
    @FXML private VBox badgeCard;
    @FXML private VBox personalizationCard;

    // Champs du formulaire de création de badge
    @FXML private TextField badgeNameField;
    @FXML private TextField badgeDescriptionField;

    // Galeries d'icônes cliquables pour badge et avatar
    @FXML private FlowPane badgeIconCatalogPane;
    @FXML private FlowPane avatarCatalogPane;

    // Sélecteur de couleur de thème pour l'enfant
    @FXML private ComboBox<AssetCatalog.ThemeColor> colorCombo;

    private User currentUser;

    // Liste des enfants classés par score (chargée depuis le service)
    private List<ChildProfile> rankedChildren = List.of();

    // Icône sélectionnée dans la galerie de badges (clé normalisée)
    private String selectedBadgeIcon = "badge_seed";

    // Avatar sélectionné pour la personnalisation (clé normalisée)
    private String selectedAvatar = "avatar_child";

    // Listes des boutons des galeries, pour pouvoir mettre en évidence le sélectionné
    private final List<Button> badgeIconButtons = new ArrayList<>();
    private final List<Button> avatarButtons = new ArrayList<>();

    /**
     * Méthode appelée automatiquement par JavaFX après le chargement du FXML.
     * Redirige l'enfant vers sa propre vue de classement, puis charge les données.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();

            // Un enfant ne doit pas voir la vue parent — on le redirige
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_classement.fxml");
                return;
            }

            // Configuration du ComboBox pour afficher le nom de l'enfant et non l'objet Java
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

            // Quand on change l'enfant sélectionné dans le ComboBox, on rafraîchit les badges
            childFilterCombo.valueProperty().addListener((obs, oldChild, newChild) -> selectChild(newChild));

            // On affiche ou on cache les sections badge/personnalisation selon le statut premium
            renderPremiumControls();
            refreshRanking();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    // Navigation du menu parent
    @FXML private void goAccueil()      { RouteurScene.goTo("parent_dashboard.fxml"); }
    @FXML private void goMissions()     { RouteurScene.goTo("missions.fxml"); }
    @FXML private void goJeux()         { RouteurScene.goTo("jeux_quiz.fxml"); }
    @FXML private void goStatistiques() { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void goClassement()   { RouteurScene.goTo("classement.fxml"); }
    @FXML private void goParametres()   { RouteurScene.goTo("parametres.fxml"); }

    /**
     * Quand le parent clique sur "Sélectionner" dans le formulaire de personnalisation,
     * on applique la sélection manuellement (en plus du listener automatique du ComboBox).
     */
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

    /**
     * Applique l'avatar et la couleur choisis à l'enfant sélectionné.
     * Réservé aux comptes premium — bloqué sinon avec un message d'explication.
     */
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
            refreshRanking(); // On rafraîchit pour voir les changements dans le classement
        } catch (Exception exception) {
            AlertUtil.showWarning("Personnalisation impossible", "La personnalisation ne peut pas etre appliquee.", exception.getMessage());
        }
    }

    /**
     * Crée un badge personnalisé et l'attribue à l'enfant sélectionné.
     * Aussi réservé aux premium — le service vérifie aussi côté métier.
     */
    @FXML
    private void creerBadge() {
        if (!currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Fonction reservee au premium.", "Activez premium pour creer un badge.");
            return;
        }
        try {
            // On crée le badge dans la base
            long badgeId = EtatApplication.context().getBadgeService().createCustomBadge(
                currentUser,
                badgeNameField.getText(),
                badgeDescriptionField.getText(),
                selectedBadgeIcon,
                null // couleur non utilisée pour l'instant
            );
            // Si un enfant est sélectionné, on lui assigne directement le badge
            ChildProfile selectedChild = childFilterCombo.getValue();
            if (selectedChild != null) {
                EtatApplication.context().getBadgeService().assignBadge(currentUser, selectedChild.getId(), badgeId);
            }
            // On remet le formulaire à zéro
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

    /**
     * Affiche ou cache les sections premium (badge et personnalisation).
     * Si l'utilisateur est premium, on charge aussi les galeries d'icônes et de couleurs.
     */
    private void renderPremiumControls() {
        boolean premium = currentUser.isPremium();
        badgeCard.setVisible(premium);
        badgeCard.setManaged(premium);
        personalizationCard.setVisible(premium);
        personalizationCard.setManaged(premium);
        if (!premium) {
            return;
        }
        // On remplit le ComboBox de couleurs et on construit les galeries d'icônes
        colorCombo.getItems().setAll(AssetCatalog.themeColors());
        colorCombo.setValue(AssetCatalog.themeColors().get(0));
        renderBadgeIconCatalog();
        renderAvatarCatalog();
    }

    /**
     * Charge le classement depuis le service et met à jour toute l'interface :
     * podium du top 3, ComboBox de sélection, et tableau des lignes.
     */
    private void refreshRanking() {
        rankedChildren = EtatApplication.context().getRankingService().rankingForAdult(currentUser);
        childFilterCombo.getItems().setAll(rankedChildren);

        if (!rankedChildren.isEmpty()) {
            // On retrouve l'enfant sélectionné lors de la dernière navigation pour le re-sélectionner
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

    /**
     * Sélectionne un enfant : met à jour la session, la galerie d'avatars
     * et la couleur de thème sélectionnée dans le ComboBox.
     */
    private void selectChild(ChildProfile child) {
        if (child == null) {
            return;
        }
        EtatApplication.context().getSessionManager().setSelectedChildId(child.getId());
        selectedAvatar = AssetCatalog.normalizeAvatarKey(child.getAvatar());
        selectAvatar(selectedAvatar); // on met en évidence l'avatar actuel de l'enfant
        if (colorCombo != null) {
            colorCombo.setValue(AssetCatalog.themeColorByHex(child.getThemeColor()));
        }
        refreshChildBadges(child); // on charge les badges de cet enfant
    }

    // Remplit les 3 labels du podium avec les données des 3 premiers enfants
    private void setTopLabels() {
        setTop(top1NameLabel, top1ScoreLabel, 0);
        setTop(top2NameLabel, top2ScoreLabel, 1);
        setTop(top3NameLabel, top3ScoreLabel, 2);
    }

    // Remplit un label de podium pour l'enfant à la position `index` dans la liste classée
    private void setTop(Label nameLabel, Label scoreLabel, int index) {
        if (index < rankedChildren.size()) {
            ChildProfile child = rankedChildren.get(index);
            nameLabel.setText((index + 1) + ". " + AssetCatalog.avatarGlyph(child.getAvatar()) + " " + child.getDisplayName());
            scoreLabel.setText(child.getScore() + " pts");
        } else {
            // Pas assez d'enfants pour remplir ce rang du podium
            nameLabel.setText("-");
            scoreLabel.setText("0 pts");
        }
    }

    // Construit toutes les lignes du tableau classement (une par enfant)
    private void buildRankingRows() {
        rankingContainer.getChildren().clear();
        if (rankedChildren.isEmpty()) {
            Label empty = new Label("Aucun profil classe.");
            empty.getStyleClass().add("small-muted");
            rankingContainer.getChildren().add(empty);
            return;
        }
        // i+1 car le rang commence à 1, pas à 0
        for (int i = 0; i < rankedChildren.size(); i++) {
            ChildProfile child = rankedChildren.get(i);
            rankingContainer.getChildren().add(buildRankingRow(i + 1, child));
        }
    }

    // Construit une ligne du tableau : rang, avatar + nom, score, niveau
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

    /**
     * Charge et affiche les badges de l'enfant sélectionné.
     * Avant de charger, on synchronise les badges de niveau automatiques
     * (ex: badge "Niveau 5" décerné automatiquement si l'enfant a atteint ce niveau).
     */
    private void refreshChildBadges(ChildProfile child) {
        if (childBadgesContainer == null) {
            return;
        }
        childBadgesContainer.getChildren().clear();

        // Synchronisation automatique des badges de niveau avant affichage
        EtatApplication.context().getChildProfileService().synchronizeLevelBadges(child.getId());
        List<Badge> badges = EtatApplication.context().getBadgeService().listBadgesForChild(child.getId());

        if (badges.isEmpty()) {
            Label empty = new Label("Aucun badge debloque pour cet enfant.");
            empty.getStyleClass().add("small-muted");
            childBadgesContainer.getChildren().add(empty);
            return;
        }

        // On affiche chaque badge sur une ligne : icône, nom, description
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

    // Construit la galerie d'icônes de badge dans le FlowPane (boutons cliquables)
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
        selectBadgeIcon(selectedBadgeIcon); // on pré-sélectionne l'icône par défaut
    }

    // Construit la galerie d'avatars pour la personnalisation de l'enfant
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

    // Met à jour l'icône de badge sélectionnée et surligne le bon bouton
    private void selectBadgeIcon(String iconKey) {
        selectedBadgeIcon = AssetCatalog.normalizeBadgeIconKey(iconKey);
        highlightSelection(badgeIconButtons, selectedBadgeIcon);
    }

    // Met à jour l'avatar sélectionné et surligne le bon bouton dans la galerie
    private void selectAvatar(String avatarKey) {
        selectedAvatar = AssetCatalog.normalizeAvatarKey(avatarKey);
        highlightSelection(avatarButtons, selectedAvatar);
    }

    // Méthode réutilisable pour mettre en évidence un bouton dans une galerie cliquable
    private void highlightSelection(List<Button> buttons, String selectedKey) {
        for (Button button : buttons) {
            button.getStyleClass().remove("selected-avatar-btn");
            if (selectedKey.equals(button.getUserData())) {
                button.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
