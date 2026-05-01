package com.example.learnecofx;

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
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller de la page missions pour les enfants.
 * Affiche les missions du jour de l'enfant avec leur statut (à faire, en attente, validée).
 * L'enfant peut marquer une mission comme terminée → elle passe en "attente de validation".
 */
public class EnfantMissionsController {

    // Conteneur vertical dans lequel on affiche les cartes mission
    @FXML private VBox missionsContainer;

    private Utilisateur utilisateurCourant;

    // Map pour retrouver rapidement le statut d'une mission à partir de son ID
    private Map<Long, StatutMission> statusByMission = new HashMap<>();

    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() != RoleUtilisateur.CHILD) {
                RouteurScene.goTo("missions.fxml");
                return;
            }
            refreshMissions();
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    // Navigation du menu enfant
    @FXML private void goAccueil()    { RouteurScene.goTo("tableau_bord_enfant.fxml"); }
    @FXML private void goJeux()       { RouteurScene.goTo("enfant_jeux.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("enfant_statistiques.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("enfant_classement.fxml"); }

    @FXML
    private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }

    /**
     * Recharge et affiche toutes les missions du jour de l'enfant.
     * On charge d'abord les statuts connus, puis on construit les cartes.
     */
    private void refreshMissions() {
        statusByMission.clear();

        // On récupère les statuts de validation de l'enfant (missions en attente, validées...)
        List<ValidationMission> states = EtatApplication.context().getMissionService().listChildMissionStates(utilisateurCourant.getId());
        for (ValidationMission state : states) {
            statusByMission.put(state.getMissionId(), state.getStatut());
        }

        // On charge les missions du jour (sélection pseudo-aléatoire basée sur la date)
        List<Mission> missions = EtatApplication.context().getMissionService().listDailyMissions(utilisateurCourant, utilisateurCourant.getId());
        missionsContainer.getChildren().clear();

        if (missions.isEmpty()) {
            Label empty = new Label("Aucune mission disponible.");
            empty.getStyleClass().add("small-muted");
            missionsContainer.getChildren().add(empty);
            return;
        }

        for (Mission mission : missions) {
            // Si pas de statut connu pour cette mission, elle est "non complétée" par défaut
            StatutMission statut = statusByMission.getOrDefault(mission.getId(), StatutMission.NOT_COMPLETED);
            missionsContainer.getChildren().add(buildMissionCard(mission, statut));
        }
    }

    /**
     * Construit une carte visuelle pour une mission.
     * Si la mission est "à faire", on affiche le bouton "Marquer terminée".
     * Sinon, on affiche juste le statut actuel.
     */
    private VBox buildMissionCard(Mission mission, StatutMission statut) {
        VBox card = new VBox(10);
        card.getStyleClass().add("dashboard-card");
        card.setPadding(new Insets(20, 20, 20, 20));

        Label titre = new Label(CatalogueRessources.missionIconGlyph(mission.getCleIcone()) + " " + mission.getTitre());
        titre.getStyleClass().add("card-label");
        titre.setWrapText(true);

        Label description = new Label(mission.getDescription());
        description.setWrapText(true);
        description.getStyleClass().add("page-subtitle");

        HBox meta = new HBox(10);
        Label points = new Label("â­ " + mission.getPoints() + " points");
        points.getStyleClass().add("row-score-green");
        Label state = new Label(toFrenchStatus(statut));
        state.getStyleClass().add(statut == StatutMission.PENDING_VALIDATION ? "pending-text" : "small-muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        meta.getChildren().addAll(points, spacer, state);

        card.getChildren().addAll(titre, description, meta);

        // On affiche le bouton "terminée" seulement si la mission n'a pas encore été soumise
        if (statut == StatutMission.NOT_COMPLETED) {
            Button completeButton = new Button("Marquer terminee");
            completeButton.getStyleClass().add("validate-btn");
            completeButton.setOnAction(event -> markCompleted(mission));
            card.getChildren().add(completeButton);
        }
        return card;
    }

    /**
     * L'enfant déclare avoir terminé une mission.
     * Elle passe en PENDING_VALIDATION → un parent devra valider.
     */
    private void markCompleted(Mission mission) {
        try {
            EtatApplication.context().getMissionService().marquerTermineeParEnfant(utilisateurCourant, mission.getId());
            UtilitaireDialogue.showInfo("Mission envoyee", "Validation demandee", "Ta mission est en attente de validation.");
            refreshMissions(); // On rafraîchit pour voir le nouveau statut
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Action impossible", "La mission ne peut pas etre envoyee.", exception.getMessage());
        }
    }

    // Traduit le statut enum en texte français lisible pour l'interface
    private String toFrenchStatus(StatutMission statut) {
        return switch (statut) {
            case NOT_COMPLETED -> "A faire";
            case PENDING_VALIDATION -> "En attente validation";
            case VALIDATED -> "Validee";
        };
    }

    // Méthode legacy laissée pour compatibilité, CatalogueRessources.missionIconGlyph() fait la même chose
    private String iconForMission(String cleIcone) {
        if (cleIcone == null || cleIcone.isBlank()) {
            return "ðŸŽ¯";
        }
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
