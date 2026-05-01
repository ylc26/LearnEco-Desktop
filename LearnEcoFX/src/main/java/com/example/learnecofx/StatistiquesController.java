package com.example.learnecofx;

import com.learneco.app.model.ActivityEvent;
import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.StatisticsOverview;
import com.learneco.app.model.StatisticsSnapshot;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller de la page statistiques pour les parents/enseignants.
 * Affiche le score, le niveau, le nombre de missions/quiz/jeux et les badges
 * de l'enfant sélectionné. Les comptes premium ont accès en plus au graphique
 * PieChart d'activité, à l'historique des événements, et à l'export CSV/PDF.
 */
public class StatistiquesController {

    // Sélecteur d'enfant en haut de la page
    @FXML private ComboBox<ChildProfile> childFilterCombo;

    // Labels affichant les chiffres clés de l'enfant
    @FXML private Label scoreLabel;
    @FXML private Label niveauLabel;
    @FXML private Label missionsCountLabel;
    @FXML private Label quizCountLabel;
    @FXML private Label jeuxCountLabel;
    @FXML private Label badgesCountLabel;

    // Graphique en camembert pour visualiser la répartition de l'activité (premium uniquement)
    @FXML private PieChart activityChart;

    // Conteneur du tableau d'historique des événements (premium uniquement)
    @FXML private VBox historyContainer;

    // Ces deux cartes (graphique + historique) sont cachées pour les non-premium
    @FXML private VBox activityChartCard;
    @FXML private VBox historyCard;

    private User currentUser;
    private List<ChildProfile> children = List.of();

    /**
     * Appelé automatiquement par JavaFX après le chargement du FXML.
     * Configure le ComboBox, gère les sections premium, puis charge les enfants.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();

            // Les enfants ont leur propre vue statistiques
            if (currentUser.getRole() == UserRole.CHILD) {
                RouteurScene.goTo("enfant_statistiques.fxml");
                return;
            }

            // Configuration du ComboBox pour afficher le nom au lieu de l'objet Java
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

            // Quand on change l'enfant, on rafraîchit toutes les données affichées
            childFilterCombo.valueProperty().addListener((obs, oldChild, newChild) -> refreshForChild(newChild));

            // On cache les sections graphique et historique si l'utilisateur n'est pas premium
            configurePremiumSections();

            loadChildren();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    // Navigation du menu parent
    @FXML private void goAccueil()      { RouteurScene.goTo("parent_dashboard.fxml"); }
    @FXML private void goMissions()     { RouteurScene.goTo("missions.fxml"); }
    @FXML private void goJeux()         { RouteurScene.goTo("jeux_quiz.fxml"); }
    @FXML private void goClassement()   { RouteurScene.goTo("classement.fxml"); }
    @FXML private void goParametres()   { RouteurScene.goTo("parametres.fxml"); }

    /**
     * Export CSV des statistiques de l'enfant sélectionné.
     * Réservé au premium — génère un fichier dans le dossier "exports/".
     */
    @FXML
    private void exportCSV() {
        if (!currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Export indisponible.", "L'export est reserve aux comptes premium.");
            return;
        }
        ChildProfile child = childFilterCombo.getValue();
        if (child == null) {
            AlertUtil.showWarning("Selection requise", "Selectionnez un enfant.", "Aucun enfant selectionne.");
            return;
        }
        try {
            List<StatisticsSnapshot> history = EtatApplication.context().getStatisticsService().historyForChild(child.getId());
            // Le nom de fichier contient l'id de l'enfant et un timestamp pour éviter les doublons
            Path output = Path.of("exports", "stats-" + child.getId() + "-" + timestampForFile() + ".csv");
            EtatApplication.context().getCsvExportService().exportStatistics(output, history);
            DialogUtil.showInfo("Export CSV termine", "Fichier genere", output.toAbsolutePath().toString());
        } catch (Exception exception) {
            AlertUtil.showWarning("Export impossible", "Le CSV n'a pas pu etre genere.", exception.getMessage());
        }
    }

    /**
     * Export PDF des statistiques, même logique que l'export CSV mais en PDF.
     * Réservé au premium.
     */
    @FXML
    private void exportPDF() {
        if (!currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Export indisponible.", "L'export est reserve aux comptes premium.");
            return;
        }
        ChildProfile child = childFilterCombo.getValue();
        if (child == null) {
            AlertUtil.showWarning("Selection requise", "Selectionnez un enfant.", "Aucun enfant selectionne.");
            return;
        }
        try {
            List<StatisticsSnapshot> history = EtatApplication.context().getStatisticsService().historyForChild(child.getId());
            Path output = Path.of("exports", "stats-" + child.getId() + "-" + timestampForFile() + ".pdf");
            EtatApplication.context().getPdfExportService().exportStatistics(output, "Rapport statistiques LearnEco+", history);
            DialogUtil.showInfo("Export PDF termine", "Fichier genere", output.toAbsolutePath().toString());
        } catch (Exception exception) {
            AlertUtil.showWarning("Export impossible", "Le PDF n'a pas pu etre genere.", exception.getMessage());
        }
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    /**
     * Charge la liste des enfants dans le ComboBox et pré-sélectionne
     * le dernier enfant consulté (mémorisé dans la session).
     */
    private void loadChildren() {
        children = EtatApplication.context().getChildProfileService().listByAdult(currentUser);
        childFilterCombo.getItems().setAll(children);

        if (children.isEmpty()) {
            childFilterCombo.setDisable(true);
            clear();
            // Affiche un message d'aide si aucun enfant n'est enregistré
            historyContainer.getChildren().setAll(historyRow("Aucune donnee", "Ajoutez un enfant pour afficher les statistiques.", "0"));
            return;
        }

        childFilterCombo.setDisable(false);
        Long selectedId = EtatApplication.context().getSessionManager().getSelectedChildId().orElse(null);
        ChildProfile selected = children.stream()
            .filter(c -> selectedId != null && c.getId() == selectedId)
            .findFirst()
            .orElse(children.get(0));
        childFilterCombo.setValue(selected);
        EtatApplication.context().getSessionManager().setSelectedChildId(selected.getId());
        refreshForChild(selected);
    }

    /**
     * Recharge toutes les statistiques pour l'enfant donné.
     * Remplit les labels de score/niveau/missions/quiz/jeux et le PieChart si premium.
     */
    private void refreshForChild(ChildProfile child) {
        if (child == null) {
            clear();
            return;
        }

        EtatApplication.context().getSessionManager().setSelectedChildId(child.getId());
        try {
            // Vue d'ensemble : score, niveau, missions validées, quizzes joués, badges
            StatisticsOverview overview = EtatApplication.context().getStatisticsService().buildOverviewForChild(child.getId());

            // Pour les mini-jeux joués, on prend la valeur du snapshot le plus récent
            List<StatisticsSnapshot> snapshots = EtatApplication.context().getStatisticsService().historyForChild(child.getId());
            int miniGames = snapshots.isEmpty() ? 0 : snapshots.get(0).getMiniGamesPlayed();

            scoreLabel.setText(String.valueOf(overview.getTotalScore()));
            niveauLabel.setText(String.valueOf(overview.getLevel()));
            missionsCountLabel.setText(String.valueOf(overview.getMissionsValidated()));
            quizCountLabel.setText(String.valueOf(overview.getQuizzesPlayed()));
            jeuxCountLabel.setText(String.valueOf(miniGames));
            badgesCountLabel.setText(overview.getBadgesCount() + " badges");

            // Le PieChart n'est visible que pour les comptes premium
            if (currentUser.isPremium()) {
                activityChart.setData(FXCollections.observableArrayList(
                    new PieChart.Data("Missions", overview.getMissionsValidated()),
                    new PieChart.Data("Quiz", overview.getQuizzesPlayed()),
                    new PieChart.Data("Mini-jeux", miniGames)
                ));
            }

            refreshHistory(child.getId());
        } catch (Exception exception) {
            clear();
            AlertUtil.showWarning("Chargement impossible", "Impossible de charger les statistiques.", exception.getMessage());
        }
    }

    /**
     * Charge et affiche l'historique des événements de l'enfant (premium uniquement).
     * Chaque ligne = une activité (mission, quiz, jeu) avec sa date et ses points gagnés.
     */
    private void refreshHistory(long childId) {
        historyContainer.getChildren().clear();
        try {
            if (!currentUser.isPremium()) {
                return; // les non-premium n'ont pas accès à l'historique
            }
            List<ActivityEvent> events = EtatApplication.context().getStatisticsService().activityHistoryForChild(childId);
            if (events.isEmpty()) {
                historyContainer.getChildren().add(historyRow("Aucune activite", "Pas d'evenement enregistre pour le moment.", "0"));
                return;
            }
            for (ActivityEvent event : events) {
                historyContainer.getChildren().add(historyRow(
                    event.getFormattedDate(),
                    event.getFormattedType() + " - " + event.getDescription(),
                    "+" + event.getPoints()
                ));
            }
        } catch (Exception exception) {
            historyContainer.getChildren().add(historyRow("Erreur", exception.getMessage(), "-"));
        }
    }

    // Construit une ligne du tableau historique : date | description | points
    private HBox historyRow(String date, String description, String points) {
        HBox row = new HBox(24);
        row.setPadding(new Insets(10, 8, 10, 8));
        row.getStyleClass().add("table-row");

        Label dateLabel = new Label(date);
        dateLabel.setPrefWidth(180);
        dateLabel.getStyleClass().add("small-muted");

        Label descLabel = new Label(description);
        descLabel.setWrapText(true);
        descLabel.getStyleClass().add("small-muted");
        HBox.setHgrow(descLabel, Priority.ALWAYS);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label pointsLabel = new Label(points);
        pointsLabel.getStyleClass().add("green-text");
        pointsLabel.setPrefWidth(90);

        row.getChildren().addAll(dateLabel, descLabel, spacer, pointsLabel);
        return row;
    }

    // Remet tous les labels et le graphique à zéro (quand aucun enfant n'est sélectionné)
    private void clear() {
        scoreLabel.setText("0");
        niveauLabel.setText("0");
        missionsCountLabel.setText("0");
        quizCountLabel.setText("0");
        jeuxCountLabel.setText("0");
        badgesCountLabel.setText("0 badges");
        activityChart.setData(FXCollections.observableArrayList());
        historyContainer.getChildren().clear();
    }

    // Génère un timestamp utilisable dans un nom de fichier (remplace les ":" par "-")
    private String timestampForFile() {
        return LocalDateTime.now().toString().replace(":", "-");
    }

    // Cache les sections graphique et historique si l'utilisateur n'est pas premium
    private void configurePremiumSections() {
        boolean premium = currentUser.isPremium();
        activityChartCard.setVisible(premium);
        activityChartCard.setManaged(premium);
        historyCard.setVisible(premium);
        historyCard.setManaged(premium);
    }
}
