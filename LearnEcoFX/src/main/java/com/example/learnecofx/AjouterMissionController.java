package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.CatalogueRessources;
import com.learneco.app.util.UtilitaireDialogue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller du formulaire de création de mission personnalisée.
 * Réservé aux adultes premium : permet de créer une nouvelle mission avec
 * un titre, une description, un nombre de points et une icône.
 */
public class AjouterMissionController {

    @FXML private TextField champTitre;
    @FXML private TextArea zoneDescription;
    @FXML private TextField champPoints;

    // Galerie d'icônes cliquables pour choisir l'icône de la mission
    @FXML private FlowPane panneauCatalogueIcones;

    // Icône sélectionnée par défaut (feuille verte)
    private String iconeSelectionnee = "leaf";
    private Utilisateur utilisateurCourant;
    private final List<Button> boutonsIcones = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
                RouteurScene.goTo("enfant_missions.fxml");
                return;
            }
            // Valeur par défaut : 10 points
            if (champPoints != null) {
                champPoints.setText("10");
            }
            afficherCatalogueIcones();
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Appelé quand l'utilisateur clique sur "Créer la mission".
     * Vérifie d'abord que l'utilisateur est premium, puis crée la mission.
     */
    @FXML
    private void creerMission() {
        try {
            // Double vérification premium côté interface (le service vérifie aussi)
            if (!utilisateurCourant.isPremium()) {
                UtilitaireAlerte.showWarning("Premium requis", "Creation reservee au premium.", "Activez premium pour creer une mission personnalisee.");
                return;
            }
            int points = Integer.parseInt(champPoints.getText().trim());
            EtatApplication.context().getMissionService().creerMissionPersonnalisee(
                utilisateurCourant,
                champTitre.getText(),
                zoneDescription.getText(),
                iconeSelectionnee,
                points
            );
            UtilitaireDialogue.showInfo("Mission creee", "Creation reussie", "La mission personnalisee est disponible.");
            RouteurScene.goTo("missions.fxml");
        } catch (NumberFormatException exception) {
            UtilitaireAlerte.showWarning("Points invalides", "Valeur numerique requise.", "Le nombre de points doit etre un entier positif.");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Creation impossible", "La mission ne peut pas etre creee.", exception.getMessage());
        }
    }

    @FXML private void annuler() { RouteurScene.goTo("missions.fxml"); }
    @FXML private void retour()   { RouteurScene.goTo("missions.fxml"); }

    /**
     * Construit la galerie d'icônes de mission à partir du catalogue.
     * Chaque Button cliquable affiche l'emoji de l'icône et se surligne quand sélectionné.
     */
    private void afficherCatalogueIcones() {
        boutonsIcones.clear();
        panneauCatalogueIcones.getChildren().clear();
        for (CatalogueRessources.CatalogItem element : CatalogueRessources.missionIcons()) {
            Button bouton = new Button(element.glyph());
            bouton.setUserData(element.key());
            bouton.getStyleClass().add("avatar-btn");
            bouton.setOnAction(event -> selectionnerIcone(element.key()));
            boutonsIcones.add(bouton);
            panneauCatalogueIcones.getChildren().add(bouton);
        }
        selectionnerIcone(iconeSelectionnee); // on sélectionne l'icône par défaut
    }

    // Met en évidence l'icône sélectionnée et enlève la sélection des autres
    private void selectionnerIcone(String cleIcone) {
        iconeSelectionnee = CatalogueRessources.normalizeMissionIconKey(cleIcone);
        for (Button bouton : boutonsIcones) {
            bouton.getStyleClass().remove("selected-avatar-btn");
            if (iconeSelectionnee.equals(bouton.getUserData())) {
                bouton.getStyleClass().add("selected-avatar-btn");
            }
        }
    }
}
