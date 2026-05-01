package com.example.learnecofx;

import com.learneco.app.model.MiniJeu;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.service.ServiceMiniJeu;
import com.learneco.app.util.UtilitaireAlerte;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controleur du mini-jeu "Memoire eco".
 * L'enfant retourne des cartes, cherche les paires, puis le score est enregistré
 * par le service de mini-jeux pour garder la logique métier centralisée.
 */
public class MiniJeuMemoireController {

    // Chaque carte possède un libellé visible et une valeur de paire utilisée pour la comparaison.
    private record Card(String label, String valeur) {}

    // Limite d'essais pour créer une vraie condition de victoire ou d'échec.
    private static final int MAX_ATTEMPTS = 8;
    private static final int TOTAL_PAIRS = 3;

    // Paquet de base : il est mélangé à chaque nouvelle partie.
    private static final List<Card> CARDS = List.of(
        new Card("Eau", "water"),
        new Card("Gourde", "water"),
        new Card("Tri", "recycle"),
        new Card("Recyclage", "recycle"),
        new Card("Graine", "plant"),
        new Card("Plante", "plant")
    );

    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label progressLabel;
    @FXML private Label feedbackLabel;
    @FXML private Label resultLabel;
    @FXML private Button card1Button;
    @FXML private Button card2Button;
    @FXML private Button card3Button;
    @FXML private Button card4Button;
    @FXML private Button card5Button;
    @FXML private Button card6Button;
    @FXML private VBox playBox;
    @FXML private VBox resultBox;

    private Utilisateur utilisateurCourant;
    private MiniJeu currentGame;
    private List<Card> currentCards = List.of();
    private Button firstSelectedButton;
    private int firstSelectedIndex = -1;
    private int attempts;
    private int pairsFound;
    private boolean finished;
    private boolean resolvingMismatch;

    /**
     * Initialise le jeu sélectionné et bloque l'accès aux adultes.
     * La route attend un identifiant de mini-jeu placé dans EtatApplication.
     */
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() != RoleUtilisateur.CHILD) {
                RouteurScene.goTo("mini_jeux.fxml");
                return;
            }
            Long selectedGameId = EtatApplication.getSelectedMiniGameId();
            if (selectedGameId == null) {
                RouteurScene.goTo("enfant_jeux.fxml");
                return;
            }

            currentGame = EtatApplication.context().getMiniGameService().requirePlayableGame(utilisateurCourant, selectedGameId);
            if (!ServiceMiniJeu.MEMOIRE_ECO_TITLE.equalsIgnoreCase(currentGame.getTitre())) {
                RouteurScene.goTo("mini_jeu_calcul.fxml");
                return;
            }
            titleLabel.setText(currentGame.getTitre());
            subtitleLabel.setText(currentGame.getDescription());
            startGame();
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Mini-jeu indisponible", "Impossible de lancer le mini-jeu.", exception.getMessage());
            RouteurScene.goTo("enfant_jeux.fxml");
        }
    }

    @FXML private void revealCard1() { revealCard(0, card1Button); }
    @FXML private void revealCard2() { revealCard(1, card2Button); }
    @FXML private void revealCard3() { revealCard(2, card3Button); }
    @FXML private void revealCard4() { revealCard(3, card4Button); }
    @FXML private void revealCard5() { revealCard(4, card5Button); }
    @FXML private void revealCard6() { revealCard(5, card6Button); }

    // Retour vers la liste enfant sans conserver une partie inachevée.
    @FXML
    private void backToGames() {
        EtatApplication.setSelectedMiniGameId(null);
        RouteurScene.goTo("enfant_jeux.fxml");
    }

    // Prépare une partie neuve et mélange les cartes pour éviter un plateau toujours identique.
    private void startGame() {
        attempts = 0;
        pairsFound = 0;
        finished = false;
        resolvingMismatch = false;
        firstSelectedButton = null;
        firstSelectedIndex = -1;
        currentCards = new ArrayList<>(CARDS);
        Collections.shuffle(currentCards);
        playBox.setVisible(true);
        playBox.setManaged(true);
        resultBox.setVisible(false);
        resultBox.setManaged(false);
        feedbackLabel.setText("Retourne deux cartes pour trouver une paire.");
        resetButtons();
        refreshProgress();
    }

    /**
     * Gère le retournement d'une carte et la comparaison avec la carte précédente.
     * Une pause courte laisse le temps à l'enfant de voir les cartes non associées.
     */
    private void revealCard(int index, Button bouton) {
        if (finished || resolvingMismatch || bouton.isDisable()) {
            return;
        }
        Card card = currentCards.get(index);
        bouton.setText(card.label());
        bouton.setStyle("-fx-border-color: #16c652; -fx-border-width: 2;");

        if (firstSelectedButton == null) {
            firstSelectedButton = bouton;
            firstSelectedIndex = index;
            feedbackLabel.setText("Choisis une deuxieme carte.");
            return;
        }

        if (firstSelectedButton == bouton) {
            feedbackLabel.setText("Choisis une autre carte.");
            return;
        }

        attempts++;
        Card firstCard = currentCards.get(firstSelectedIndex);
        boolean matched = firstCard.valeur().equals(card.valeur());
        Button previousButton = firstSelectedButton;
        firstSelectedButton = null;
        firstSelectedIndex = -1;

        if (matched) {
            pairsFound++;
            previousButton.setDisable(true);
            bouton.setDisable(true);
            previousButton.setStyle("-fx-background-color: #dcfce7; -fx-border-color: #16c652; -fx-border-width: 2;");
            bouton.setStyle("-fx-background-color: #dcfce7; -fx-border-color: #16c652; -fx-border-width: 2;");
            feedbackLabel.setText("Paire trouvee !");
            refreshProgress();
            if (pairsFound == TOTAL_PAIRS || attempts >= MAX_ATTEMPTS) {
                finishGame();
            }
        } else {
            resolvingMismatch = true;
            PauseTransition pause = new PauseTransition(Duration.millis(650));
            pause.setOnFinished(event -> {
                previousButton.setText("?");
                bouton.setText("?");
                previousButton.setStyle("");
                bouton.setStyle("");
                resolvingMismatch = false;
                if (pairsFound == TOTAL_PAIRS || attempts >= MAX_ATTEMPTS) {
                    finishGame();
                }
            });
            pause.play();
            feedbackLabel.setText("Ce n'est pas une paire. Essaie encore.");
            refreshProgress();
        }
    }

    /**
     * Enregistre le résultat de la partie.
     * Les points partiels sont autorisés ici : chaque paire trouvée rapporte une part du total.
     */
    private void finishGame() {
        finished = true;
        boolean gagne = pairsFound == TOTAL_PAIRS;
        try {
            ServiceMiniJeu.CompletionResult result = EtatApplication.context().getMiniGameService().completeGameWithPartialPoints(
                utilisateurCourant,
                currentGame.getId(),
                pairsFound,
                TOTAL_PAIRS,
                gagne
            );
            playBox.setVisible(false);
            playBox.setManaged(false);
            resultBox.setVisible(true);
            resultBox.setManaged(true);
            resultLabel.setText(
                (result.gagne() ? "Reussite !" : "Echec pour cette partie.")
                    + " Score : " + result.score() + "/" + result.scoreMax()
                    + " | Paires trouvees : " + pairsFound
                    + " | Points gagnes : " + result.pointsAttribues()
            );
            EtatApplication.setSelectedMiniGameId(null);
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Enregistrement impossible", "La partie n'a pas pu etre sauvegardee.", exception.getMessage());
        }
    }

    // Remet les boutons dans leur état "face cachée".
    private void resetButtons() {
        for (Button bouton : cardButtons()) {
            bouton.setText("?");
            bouton.setDisable(false);
            bouton.setStyle("");
        }
    }

    // Regroupe les boutons pour éviter de dupliquer les opérations de remise à zéro.
    private List<Button> cardButtons() {
        return List.of(card1Button, card2Button, card3Button, card4Button, card5Button, card6Button);
    }

    // Met à jour l'indicateur de progression affiché à l'enfant.
    private void refreshProgress() {
        progressLabel.setText("Paires " + pairsFound + "/" + TOTAL_PAIRS + " | Essais " + attempts + "/" + MAX_ATTEMPTS);
    }
}
