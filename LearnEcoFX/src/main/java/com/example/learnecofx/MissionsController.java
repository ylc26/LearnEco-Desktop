package com.example.learnecofx;

import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.Mission;
import com.learneco.app.model.ValidationMission;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.StatutMission;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.CatalogueRessources;
import com.learneco.app.util.UtilitaireDialogue;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller de la page missions pour les parents/enseignants.
 * Permet de voir les missions du jour d'un enfant sélectionné,
 * de valider ou rejeter les missions en attente, et d'accéder à la création de mission.
 */
public class MissionsController {

    // Filtre par enfant en haut de la page
    @FXML private ComboBox<ProfilEnfant> childFilterCombo;
    @FXML private Label pageTitleLabel;

    // Conteneur des cartes mission (FlowPane pour que ça s'adapte à la largeur)
    @FXML private FlowPane missionsContainer;

    // Bouton "Ajouter une mission" (désactivé si non-premium)
    @FXML private Button addMissionButton;

    private Utilisateur utilisateurCourant;
    private List<ProfilEnfant> children = List.of();

    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
                RouteurScene.goTo("enfant_missions.fxml");
                return;
            }

            // Configuration du ComboBox pour afficher le nom de l'enfant
            childFilterCombo.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(ProfilEnfant element, boolean empty) {
                    super.updateItem(element, empty);
                    setText(empty || element == null ? null : element.getNomAffiche());
                }
            });
            childFilterCombo.setButtonCell(new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(ProfilEnfant element, boolean empty) {
                    super.updateItem(element, empty);
                    setText(empty || element == null ? null : element.getNomAffiche());
                }
            });

            // Quand on change l'enfant sélectionné, on rafraîchit les missions
            childFilterCombo.valueProperty().addListener((obs, oldValue, newValue) -> refreshData());

            refreshChildren();
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    // Ces méthodes sont liées au FXML mais la logique réelle est dans les cartes (boutons inline)
    @FXML private void validerMission() {
        UtilitaireAlerte.showWarning("Action contextuelle", "Selectionnez une mission.", "Utilisez les boutons dans la carte mission.");
    }
    @FXML private void rejeterMission() {
        UtilitaireAlerte.showWarning("Action contextuelle", "Selectionnez une mission.", "Utilisez les boutons dans la carte mission.");
    }

    @FXML private void openAddMission() { RouteurScene.goTo("ajouter_mission.fxml"); }

    // Navigation du menu parent
    @FXML private void goAccueil()     { RouteurScene.goTo("tableau_bord_parent.fxml"); }
    @FXML private void goJeux()        { RouteurScene.goTo("jeux_quiz.fxml"); }
    @FXML private void goStats()       { RouteurScene.goTo("statistiques.fxml"); }
    @FXML private void goClassement()  { RouteurScene.goTo("classement.fxml"); }
    @FXML private void goParametres()  { RouteurScene.goTo("parametres.fxml"); }

    @FXML private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }

    /**
     * Charge la liste des enfants dans le ComboBox.
     * Si aucun enfant, on désactive l'interface et on affiche un message d'aide.
     * On essaie de pré-sélectionner l'enfant mémorisé dans la session.
     */
    private void refreshChildren() {
        children = EtatApplication.context().getChildProfileService().listerParAdulte(utilisateurCourant);
        childFilterCombo.getItems().setAll(children);

        if (children.isEmpty()) {
            childFilterCombo.setDisable(true);
            addMissionButton.setDisable(true);
            missionsContainer.getChildren().setAll(emptyMessage("Ajoutez d'abord un enfant pour gerer les missions."));
            pageTitleLabel.setText("Missions");
            return;
        }

        childFilterCombo.setDisable(false);
        // Bouton "ajouter mission" réservé aux comptes premium
        addMissionButton.setDisable(!utilisateurCourant.isPremium());

        // On retrouve l'enfant sélectionné lors de la dernière navigation
        Long selectedId = EtatApplication.context().getSessionManager().getSelectedChildId().orElse(null);
        ProfilEnfant selected = children.stream()
            .filter(child -> selectedId != null && child.getId() == selectedId)
            .findFirst()
            .orElse(children.get(0)); // par défaut le premier
        childFilterCombo.setValue(selected);
        EtatApplication.context().getSessionManager().setSelectedChildId(selected.getId());
        refreshData();
    }

    /**
     * Recharge les missions de l'enfant sélectionné dans le ComboBox.
     * Charge aussi les statuts de validation pour pouvoir afficher les boutons valider/rejeter.
     */
    private void refreshData() {
        ProfilEnfant selectedChild = childFilterCombo.getValue();
        if (selectedChild == null) {
            missionsContainer.getChildren().setAll(emptyMessage("Aucun enfant selectionne."));
            pageTitleLabel.setText("Missions");
            return;
        }

        EtatApplication.context().getSessionManager().setSelectedChildId(selectedChild.getId());
        pageTitleLabel.setText("Missions - " + selectedChild.getNomAffiche());

        List<Mission> missions = EtatApplication.context().getMissionService().listDailyMissions(utilisateurCourant, selectedChild.getId());

        // On construit une map missionId → statut pour accès rapide dans buildMissionCard()
        Map<Long, StatutMission> statusByMission = new HashMap<>();
        for (ValidationMission validation : EtatApplication.context().getMissionService().listChildMissionStates(selectedChild.getId())) {
            statusByMission.put(validation.getMissionId(), validation.getStatut());
        }

        missionsContainer.getChildren().clear();
        for (Mission mission : missions) {
            StatutMission statut = statusByMission.getOrDefault(mission.getId(), StatutMission.NOT_COMPLETED);
            missionsContainer.getChildren().add(buildMissionCard(selectedChild, mission, statut));
        }
    }

    /**
     * Construit la carte mission pour un parent.
     * Si la mission est en attente, on affiche les boutons "Valider" et "Rejeter".
     */
    private VBox buildMissionCard(ProfilEnfant selectedChild, Mission mission, StatutMission statut) {
        VBox card = new VBox(12);
        // Carte avec fond différent si la mission est en attente (met en évidence les actions à faire)
        card.getStyleClass().add(statut == StatutMission.PENDING_VALIDATION ? "mission-card-pending" : "mission-card");
        card.setPrefWidth(430);
        card.setPadding(new Insets(22, 24, 22, 24));

        HBox row = new HBox(16);
        Label icone = new Label(CatalogueRessources.missionIconGlyph(mission.getCleIcone()));
        icone.getStyleClass().add("mission-icon");

        VBox contenu = new VBox(10);
        contenu.setPrefWidth(320);
        HBox.setHgrow(contenu, javafx.scene.layout.Priority.ALWAYS);

        HBox titleRow = new HBox(10);
        Label titre = new Label(mission.getTitre() + (mission.isPremium() ? " (Premium)" : ""));
        titre.getStyleClass().add("mission-title");
        titre.setWrapText(true);
        Label points = new Label("+" + mission.getPoints() + " pts");
        points.getStyleClass().add("points-badge");
        points.setMinWidth(Region.USE_PREF_SIZE);
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        titleRow.getChildren().addAll(titre, spacer, points);

        Label description = new Label(mission.getDescription());
        description.getStyleClass().add("mission-desc");
        description.setWrapText(true);

        Label statusLabel = new Label("Etat: " + toFrenchStatus(statut));
        statusLabel.getStyleClass().add(statut == StatutMission.PENDING_VALIDATION ? "pending-text" : "status-text");

        contenu.getChildren().addAll(titleRow, description, statusLabel);

        // Boutons de validation/rejet uniquement si la mission attend une décision
        if (statut == StatutMission.PENDING_VALIDATION) {
            HBox actions = new HBox(10);
            Button validate = new Button("Valider");
            validate.getStyleClass().add("validate-btn");
            validate.setOnAction(event -> validerMission(selectedChild, mission));
            Button reject = new Button("Rejeter");
            reject.getStyleClass().add("reject-btn");
            reject.setOnAction(event -> rejeterMission(selectedChild, mission));
            actions.getChildren().addAll(validate, reject);
            contenu.getChildren().add(actions);
        }

        row.getChildren().addAll(icone, contenu);
        card.getChildren().add(row);
        return card;
    }

    // Crée une petite carte avec un message informatif (quand il n'y a rien à afficher)
    private VBox emptyMessage(String text) {
        VBox box = new VBox(8);
        box.getStyleClass().add("big-card");
        box.setPadding(new Insets(20));
        Label label = new Label(text);
        label.getStyleClass().add("page-subtitle");
        box.getChildren().add(label);
        return box;
    }

    // Valide une mission après confirmation du parent
    private void validerMission(ProfilEnfant child, Mission mission) {
        if (!UtilitaireDialogue.confirm("Confirmer validation", "Valider cette mission ?", "Les points seront ajoutes au score de l'enfant.")) {
            return;
        }
        try {
            EtatApplication.context().getMissionService().validateByAdult(utilisateurCourant, mission.getId(), child.getId());
            refreshData();
            UtilitaireDialogue.showInfo("Mission validee", "Validation reussie", "Les points ont ete attribues.");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Validation impossible", "La mission ne peut pas etre validee.", exception.getMessage());
        }
    }

    // Rejette une mission après confirmation
    private void rejeterMission(ProfilEnfant child, Mission mission) {
        if (!UtilitaireDialogue.confirm("Confirmer rejet", "Rejeter cette mission ?", "La mission reviendra en etat non complete.")) {
            return;
        }
        try {
            EtatApplication.context().getMissionService().rejectByAdult(utilisateurCourant, mission.getId(), child.getId());
            refreshData();
            UtilitaireDialogue.showInfo("Mission rejetee", "Rejet enregistre", "La mission a ete rejetee.");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Rejet impossible", "La mission ne peut pas etre rejetee.", exception.getMessage());
        }
    }

    private String toFrenchStatus(StatutMission statut) {
        return switch (statut) {
            case NOT_COMPLETED -> "Non completee";
            case PENDING_VALIDATION -> "En attente";
            case VALIDATED -> "Validee";
        };
    }

    // Méthode legacy conservée pour compatibilité
    private String iconForMission(String cleIcone) {
        if (cleIcone == null || cleIcone.isBlank()) return "ðŸŽ¯";
        return switch (cleIcone.toLowerCase()) {
            case "leaf", "ðŸƒ" -> "ðŸƒ";
            case "droplet", "drop", "ðŸ'§" -> "ðŸ'§";
            case "recycle", "â™»", "â™»ï¸" -> "â™»ï¸";
            case "sun", "â˜€" -> "â˜€ï¸";
            case "wind", "ðŸ'¨" -> "ðŸ'¨";
            default -> cleIcone;
        };
    }
}
