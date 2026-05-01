package com.example.learnecofx;

import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.CatalogueRessources;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controller du classement pour les enfants.
 * Affiche le top des enfants du même compte, triés par score décroissant.
 * Les 3 premiers ont une médaille (🥇🥈🥉), les autres ont juste leur rang (#4, #5...).
 */
public class EnfantClassementController {

    // Le conteneur vertical dans lequel on ajoute les lignes du classement
    @FXML private VBox rankingContainer;

    private Utilisateur utilisateurCourant;

    /**
     * Charge et affiche le classement dès l'ouverture de la page.
     */
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() != RoleUtilisateur.CHILD) {
                RouteurScene.goTo("classement.fxml");
                return;
            }
            List<ProfilEnfant> ranking = EtatApplication.context().getRankingService().rankingForChild(utilisateurCourant);
            renderRanking(ranking);
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Chargement impossible", "Le classement enfant ne peut pas etre charge.", exception.getMessage());
        }
    }

    // Navigation du menu enfant
    @FXML private void goAccueil()    { RouteurScene.goTo("tableau_bord_enfant.fxml"); }
    @FXML private void goMissions()   { RouteurScene.goTo("enfant_missions.fxml"); }
    @FXML private void goJeux()       { RouteurScene.goTo("enfant_jeux.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("enfant_statistiques.fxml"); }

    @FXML
    private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }

    /**
     * Crée et affiche toutes les lignes du classement dans le conteneur.
     * Si la liste est vide, on affiche un message "aucun joueur".
     */
    private void renderRanking(List<ProfilEnfant> ranking) {
        rankingContainer.getChildren().clear();
        if (ranking.isEmpty()) {
            Label empty = new Label("Aucun joueur classe pour le moment.");
            empty.getStyleClass().add("small-muted");
            rankingContainer.getChildren().add(empty);
            return;
        }
        // i+1 car le rang commence à 1, pas à 0
        for (int i = 0; i < ranking.size(); i++) {
            rankingContainer.getChildren().add(buildRow(i + 1, ranking.get(i)));
        }
    }

    /**
     * Construit une ligne de classement pour un enfant.
     * Le préfixe de rang utilise les emojis médaille pour le top 3.
     */
    private VBox buildRow(int rank, ProfilEnfant child) {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");
        card.setPadding(new Insets(18, 20, 18, 20));

        HBox row = new HBox(10);

        // Emoji médaille pour le podium, numéro simple sinon
        String rankPrefix = switch (rank) {
            case 1 -> "ðŸ¥‡";
            case 2 -> "ðŸ¥ˆ";
            case 3 -> "ðŸ¥‰";
            default -> "#" + rank;
        };

        Label nameLabel = new Label(rankPrefix + " " + CatalogueRessources.avatarGlyph(child.getAvatar()) + " " + child.getNomAffiche());
        nameLabel.getStyleClass().add("card-label");

        // Le spacer pousse le score tout à droite
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label scoreLabel = new Label(child.getScore() + " pts");
        scoreLabel.getStyleClass().add("row-score-green");

        row.getChildren().addAll(nameLabel, spacer, scoreLabel);
        card.getChildren().add(row);
        return card;
    }
}
