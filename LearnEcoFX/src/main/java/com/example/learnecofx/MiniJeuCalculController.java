package com.example.learnecofx;

import com.learneco.app.model.MiniGame;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.service.MiniGameService;
import com.learneco.app.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controleur du mini-jeu "Calcul eco express".
 * Toute la partie visuelle reste ici, tandis que l'attribution des points
 * et l'enregistrement de la partie passent par MiniGameService.
 */
public class MiniJeuCalculController {

    // Une manche contient l'énoncé affiché à l'enfant et la réponse attendue.
    private record Round(String question, int expectedAnswer) {}

    // Nombre de bonnes réponses nécessaires pour considérer la partie comme gagnée.
    private static final int WIN_THRESHOLD = 3;

    // Questions fixes du mini-jeu : aucune donnée métier sensible n'est stockée ici.
    private static final List<Round> ROUNDS = List.of(
        new Round("Tu as economise 8 litres d'eau lundi et 6 mardi. Combien de litres au total ?", 14),
        new Round("Une classe trie 5 papiers le matin et 7 l'apres-midi. Combien de papiers tries ?", 12),
        new Round("3 enfants apportent chacun 4 gourdes. Combien de gourdes ?", 12),
        new Round("Un potager a 15 graines. On en plante 9. Combien restent ?", 6),
        new Round("Chaque bonne action vaut 5 points. Tu fais 4 actions. Combien de points ?", 20)
    );

    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label progressLabel;
    @FXML private Label questionLabel;
    @FXML private Label feedbackLabel;
    @FXML private Label resultLabel;
    @FXML private TextField answerField;
    @FXML private Button validateButton;
    @FXML private Button nextButton;
    @FXML private Button finishButton;
    @FXML private VBox playBox;
    @FXML private VBox resultBox;

    private User currentUser;
    private MiniGame currentGame;
    private int currentRoundIndex;
    private int correctAnswers;
    private boolean currentRoundAnswered;

    /**
     * Charge le jeu sélectionné depuis l'état global.
     * Un adulte est redirigé : seuls les enfants peuvent jouer réellement.
     */
    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("jeux_mini.fxml");
                return;
            }
            Long selectedGameId = EtatApplication.getSelectedMiniGameId();
            if (selectedGameId == null) {
                RouteurScene.goTo("enfant_jeux.fxml");
                return;
            }

            currentGame = EtatApplication.context().getMiniGameService().requirePlayableGame(currentUser, selectedGameId);
            titleLabel.setText(currentGame.getTitle());
            subtitleLabel.setText(currentGame.getDescription());
            startGame();
        } catch (Exception exception) {
            AlertUtil.showWarning("Mini-jeu indisponible", "Impossible de lancer le mini-jeu.", exception.getMessage());
            RouteurScene.goTo("enfant_jeux.fxml");
        }
    }

    /**
     * Valide la réponse de la manche courante sans attribuer encore les points.
     * Les points ne sont calculés qu'à la fin, côté service.
     */
    @FXML
    private void validateAnswer() {
        if (currentRoundAnswered) {
            return;
        }
        String rawAnswer = answerField.getText() == null ? "" : answerField.getText().trim();
        int value;
        try {
            value = Integer.parseInt(rawAnswer);
        } catch (NumberFormatException exception) {
            feedbackLabel.setText("Entre un nombre pour valider.");
            return;
        }

        Round round = ROUNDS.get(currentRoundIndex);
        currentRoundAnswered = true;
        answerField.setDisable(true);
        validateButton.setDisable(true);
        nextButton.setDisable(false);

        if (value == round.expectedAnswer()) {
            correctAnswers++;
            feedbackLabel.setText("Bonne reponse !");
        } else {
            feedbackLabel.setText("Pas tout a fait. La bonne reponse etait " + round.expectedAnswer() + ".");
        }

        if (currentRoundIndex == ROUNDS.size() - 1) {
            nextButton.setVisible(false);
            nextButton.setManaged(false);
            finishButton.setVisible(true);
            finishButton.setManaged(true);
        }
    }

    // Passe à la question suivante uniquement après validation de la réponse courante.
    @FXML
    private void nextRound() {
        if (!currentRoundAnswered) {
            feedbackLabel.setText("Valide ta reponse avant de continuer.");
            return;
        }
        currentRoundIndex++;
        showCurrentRound();
    }

    /**
     * Termine la partie et délègue l'enregistrement au backend.
     * Cela évite de modifier le score enfant directement depuis l'interface.
     */
    @FXML
    private void finishGame() {
        boolean won = correctAnswers >= WIN_THRESHOLD;
        try {
            MiniGameService.CompletionResult result = EtatApplication.context().getMiniGameService().completeGame(
                currentUser,
                currentGame.getId(),
                correctAnswers,
                ROUNDS.size(),
                won
            );
            playBox.setVisible(false);
            playBox.setManaged(false);
            resultBox.setVisible(true);
            resultBox.setManaged(true);
            resultLabel.setText(
                (result.won() ? "Gagne !" : "Perdu pour cette fois.")
                    + " Score : " + result.score() + "/" + result.maxScore()
                    + " | Points gagnes : " + result.pointsAwarded()
            );
            EtatApplication.setSelectedMiniGameId(null);
        } catch (Exception exception) {
            AlertUtil.showWarning("Enregistrement impossible", "La partie n'a pas pu etre sauvegardee.", exception.getMessage());
        }
    }

    // Retour propre vers la liste des jeux en oubliant le mini-jeu sélectionné.
    @FXML
    private void backToGames() {
        EtatApplication.setSelectedMiniGameId(null);
        RouteurScene.goTo("enfant_jeux.fxml");
    }

    // Réinitialise l'état interne pour une nouvelle partie.
    private void startGame() {
        currentRoundIndex = 0;
        correctAnswers = 0;
        resultBox.setVisible(false);
        resultBox.setManaged(false);
        playBox.setVisible(true);
        playBox.setManaged(true);
        finishButton.setVisible(false);
        finishButton.setManaged(false);
        showCurrentRound();
    }

    // Affiche la manche courante et remet les contrôles en état jouable.
    private void showCurrentRound() {
        Round round = ROUNDS.get(currentRoundIndex);
        currentRoundAnswered = false;
        progressLabel.setText("Question " + (currentRoundIndex + 1) + " / " + ROUNDS.size());
        questionLabel.setText(round.question());
        feedbackLabel.setText("");
        answerField.clear();
        answerField.setDisable(false);
        validateButton.setDisable(false);
        nextButton.setDisable(true);
        nextButton.setVisible(true);
        nextButton.setManaged(true);
        finishButton.setVisible(false);
        finishButton.setManaged(false);
    }
}
