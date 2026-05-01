package com.example.learnecofx;

import java.util.List;

import com.learneco.app.model.MiniJeu;
import com.learneco.app.model.Quiz;
import com.learneco.app.model.ReponseQuiz;
import com.learneco.app.model.QuestionQuiz;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.service.ServiceMiniJeu;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.UtilitaireDialogue;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

/**
 * Controller de la page jeux pour les enfants.
 * Contient deux sections :
 *   1. Mini-jeux (tri des déchets, économie d'eau, énergie) — certains nécessitent le premium
 *   2. Quiz interactif avec progression et score en temps réel
 */
public class EnfantJeuxController {

    // Cartes des 3 mini-jeux (chaque carte = une VBox avec titre, description, points, bouton)
    @FXML private VBox gameCard1, gameCard2, gameCard3, gameCard4, gameCard5;
    @FXML private Label game1Title, game2Title, game3Title, game4Title, game5Title;
    @FXML private Label game1Description, game2Description, game3Description, game4Description, game5Description;
    @FXML private Label game1Points, game2Points, game3Points, game4Points, game5Points;
    @FXML private Label game1PremiumLabel, game2PremiumLabel, game3PremiumLabel, game4PremiumLabel, game5PremiumLabel;
    @FXML private Button game1PlayButton, game2PlayButton, game3PlayButton, game4PlayButton, game5PlayButton;
    @FXML private Label game1UpgradeLabel, game2UpgradeLabel, game3UpgradeLabel, game4UpgradeLabel, game5UpgradeLabel;

    // Section quiz : sélecteur, barre de progression, question et boutons réponse
    @FXML private ComboBox<Quiz> quizSelector;
    @FXML private Label quizScoreLabel;
    @FXML private Label quizProgressLabel;
    @FXML private ProgressBar quizProgressBar;
    @FXML private Label quizQuestionLabel;
    @FXML private Button quizAnswer1Btn, quizAnswer2Btn, quizAnswer3Btn, quizAnswer4Btn;
    @FXML private Button startQuizBtn;
    @FXML private VBox quizAnswersBox;
    @FXML private VBox quizResultBox;

    private Utilisateur utilisateurCourant;
    private List<MiniJeu> games = List.of();

    // Données du quiz en cours
    private List<QuestionQuiz> currentQuestions = List.of();
    private List<List<ReponseQuiz>> currentAnswers = List.of();
    private int currentQuestionIndex = 0;
    private int currentScore = 0;
    private boolean quizStarted = false;
    private final java.util.List<Integer> selectedAnswersByQuestion = new java.util.ArrayList<>();
    private static final int POINTS_PER_QUIZ_QUESTION = 5;

    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            if (utilisateurCourant.getRole() != RoleUtilisateur.CHILD) {
                RouteurScene.goTo("mini_jeux.fxml");
                return;
            }

            // Chargement des mini-jeux depuis la BDD et binding sur les 3 cartes
            games = EtatApplication.context().getMiniGameService().listAvailableGames(utilisateurCourant);
            bindGame(0, gameCard1, game1Title, game1Description, game1Points);
            bindGame(1, gameCard2, game2Title, game2Description, game2Points);
            bindGame(2, gameCard3, game3Title, game3Description, game3Points);
            bindGame(3, gameCard4, game4Title, game4Description, game4Points);
            bindGame(4, gameCard5, game5Title, game5Description, game5Points);

            loadQuizzes();

            // Au démarrage, on cache la zone de réponses tant qu'un quiz n'est pas lancé
            quizAnswersBox.setVisible(false);
            quizAnswersBox.setManaged(false);
            quizQuestionLabel.setVisible(false);
            quizQuestionLabel.setManaged(false);
            if (quizResultBox != null) {
                quizResultBox.setVisible(false);
                quizResultBox.setManaged(false);
            }

        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    // Navigation du menu enfant
    @FXML private void goAccueil()    { RouteurScene.goTo("tableau_bord_enfant.fxml"); }
    @FXML private void goMissions()   { RouteurScene.goTo("enfant_missions.fxml"); }
    @FXML private void goStats()      { RouteurScene.goTo("enfant_statistiques.fxml"); }
    @FXML private void goClassement() { RouteurScene.goTo("enfant_classement.fxml"); }

    // Boutons pour lancer les 3 mini-jeux
    @FXML private void playTri()     { playGameAt(0); }
    @FXML private void playEau()     { playGameAt(1); }
    @FXML private void playEnergie() { playGameAt(2); }
    @FXML private void playMemo()    { playGameAt(3); }
    @FXML private void playChasse()  { playGameAt(4); }

    @FXML private void deconnecter() {
        EtatApplication.deconnecter();
        RouteurScene.goTo("connexion.fxml");
    }

    /**
     * Remplit une carte mini-jeu avec les données d'un jeu.
     * Gère aussi l'affichage du badge "Premium" et le blocage du Button si nécessaire.
     */
    private void bindGame(int index, VBox card, Label titre, Label description, Label points) {
        if (index >= games.size()) {
            card.setVisible(false);
            card.setManaged(false);
            return;
        }
        MiniJeu game = games.get(index);
        titre.setText(game.getTitre());
        description.setText(game.getDescription());
        points.setText("+" + game.getPoints() + " pts");

        // On récupère les bons composants selon l'index du jeu
        Label premiumLabel = switch (index) {
            case 0 -> game1PremiumLabel;
            case 1 -> game2PremiumLabel;
            case 2 -> game3PremiumLabel;
            case 3 -> game4PremiumLabel;
            case 4 -> game5PremiumLabel;
            default -> null;
        };
        Label upgradeLabel = switch (index) {
            case 0 -> game1UpgradeLabel;
            case 1 -> game2UpgradeLabel;
            case 2 -> game3UpgradeLabel;
            case 3 -> game4UpgradeLabel;
            case 4 -> game5UpgradeLabel;
            default -> null;
        };
        Button playButton = switch (index) {
            case 0 -> game1PlayButton;
            case 1 -> game2PlayButton;
            case 2 -> game3PlayButton;
            case 3 -> game4PlayButton;
            case 4 -> game5PlayButton;
            default -> null;
        };

        if (premiumLabel != null && upgradeLabel != null && playButton != null) {
            if (game.isPremium()) {
                premiumLabel.setText("Premium");
                premiumLabel.setVisible(true);
                // Si le jeu est premium et l'enfant ne l'est pas, on désactive le bouton
                if (!utilisateurCourant.isPremium()) {
                    playButton.setDisable(true);
                    upgradeLabel.setVisible(true);
                } else {
                    playButton.setDisable(false);
                    upgradeLabel.setVisible(false);
                }
            } else {
                premiumLabel.setVisible(false);
                playButton.setDisable(false);
                upgradeLabel.setVisible(false);
            }
        }
    }

    // Charge la liste des quiz disponibles dans le ComboBox
    private void loadQuizzes() {
        List<Quiz> quizzes = EtatApplication.context().getQuizService().listerQuizDisponibles(utilisateurCourant);
        quizSelector.getItems().setAll(quizzes);
        quizSelector.setConverter(new javafx.util.StringConverter<Quiz>() {
            @Override public String toString(Quiz q) { return q == null ? "" : q.getTitre(); }
            @Override public Quiz fromString(String s) { return null; }
        });
    }

    /**
     * Bouton "Commencer" / "Valider" du quiz.
     * Premier clic = démarre le quiz, clics suivants = valide la réponse de la question actuelle.
     */
    @FXML
    private void startQuiz() {
        Quiz selected = quizSelector.getValue();
        if (selected == null) {
            UtilitaireAlerte.showWarning("Aucun quiz", "Selectionne un quiz.", "Choisis un quiz dans la liste avant de commencer.");
            return;
        }
        if (!quizStarted) {
            // Premier clic : on charge les questions et on commence
            currentQuestions = EtatApplication.context().getQuizService().listerQuestions(selected.getId());
            currentAnswers = currentQuestions.stream()
                .map(q -> EtatApplication.context().getQuizService().listerReponses(q.getId()))
                .toList();
            currentQuestionIndex = 0;
            currentScore = 0;
            selectedAnswersByQuestion.clear();
            quizStarted = true;
            if (quizResultBox != null) {
                quizResultBox.setVisible(false);
                quizResultBox.setManaged(false);
                quizResultBox.getChildren().clear();
            }
            quizAnswersBox.setVisible(true);
            quizAnswersBox.setManaged(true);
            quizQuestionLabel.setVisible(true);
            quizQuestionLabel.setManaged(true);
            startQuizBtn.setText("Valider");
            showQuestion();
        } else {
            validateAnswer();
        }
    }

    // Affiche la question courante avec ses réponses possibles
    private void showQuestion() {
        if (currentQuestionIndex >= currentQuestions.size()) {
            finishQuiz();
            return;
        }
        QuestionQuiz question = currentQuestions.get(currentQuestionIndex);
        List<ReponseQuiz> answers = currentAnswers.get(currentQuestionIndex);

        quizQuestionLabel.setText((currentQuestionIndex + 1) + ". " + question.getTexteQuestion());
        quizProgressLabel.setText("Question " + (currentQuestionIndex + 1) + "/" + currentQuestions.size());
        quizProgressBar.setProgress((double) currentQuestionIndex / currentQuestions.size());

        // On affiche seulement les boutons pour lesquels il y a une réponse
        Button[] btns = {quizAnswer1Btn, quizAnswer2Btn, quizAnswer3Btn, quizAnswer4Btn};
        for (int i = 0; i < btns.length; i++) {
            if (i < answers.size()) {
                btns[i].setText(answers.get(i).getTexteReponse());
                btns[i].setVisible(true);
                btns[i].setManaged(true);
                btns[i].setStyle(""); // on reset la couleur de sélection
            } else {
                btns[i].setVisible(false);
                btns[i].setManaged(false);
            }
        }
    }

    // Index de la réponse sélectionnée par l'enfant (-1 si aucune)
    private int selectedAnswerIndex = -1;

    // Les 4 boutons de réponse appellent highlightAnswer() avec leur index
    @FXML private void selectAnswer1() { highlightAnswer(0); }
    @FXML private void selectAnswer2() { highlightAnswer(1); }
    @FXML private void selectAnswer3() { highlightAnswer(2); }
    @FXML private void selectAnswer4() { highlightAnswer(3); }

    // Met en évidence la réponse sélectionnée et remet les autres en normal
    private void highlightAnswer(int index) {
        selectedAnswerIndex = index;
        Button[] btns = {quizAnswer1Btn, quizAnswer2Btn, quizAnswer3Btn, quizAnswer4Btn};
        for (int i = 0; i < btns.length; i++) {
            btns[i].setStyle(i == index ? "-fx-background-color: #4CAF50; -fx-text-fill: white;" : "");
        }
    }

    // Vérifie si la réponse sélectionnée est correcte et passe à la question suivante
    private void validateAnswer() {
        if (selectedAnswerIndex < 0) {
            UtilitaireAlerte.showWarning("Aucune reponse", "Selectionne une reponse.", "Clique sur une reponse avant de valider.");
            return;
        }
        List<ReponseQuiz> answers = currentAnswers.get(currentQuestionIndex);
        if (answers.get(selectedAnswerIndex).isCorrecte()) {
            currentScore += POINTS_PER_QUIZ_QUESTION;
        }
        selectedAnswersByQuestion.add(selectedAnswerIndex);
        selectedAnswerIndex = -1;
        currentQuestionIndex++;
        showQuestion();
    }

    /**
     * Fin du quiz : on cache les réponses, affiche le score final et enregistre le résultat.
     */
    private void finishQuiz() {
        quizStarted = false;
        quizAnswersBox.setVisible(false);
        quizAnswersBox.setManaged(false);
        quizQuestionLabel.setVisible(false);
        quizQuestionLabel.setManaged(false);
        startQuizBtn.setText("Commencer");
        quizProgressBar.setProgress(1.0);
        quizProgressLabel.setText("Termine !");
        int max = currentQuestions.size() * POINTS_PER_QUIZ_QUESTION;
        quizScoreLabel.setText("Score : " + currentScore + "/" + max + " pts");
        showQuizResult(max);
        try {
            // On enregistre la tentative en BDD pour les stats
            EtatApplication.context().getQuizService().soumettreTentative(utilisateurCourant, quizSelector.getValue().getId(), currentScore, max);
        } catch (Exception ignored) {}
        UtilitaireDialogue.showInfo("Quiz termine", "Bravo !", "Tu as obtenu " + currentScore + "/" + max + " pts !");
    }

    private void showQuizResult(int scoreMax) {
        if (quizResultBox == null) {
            return;
        }
        quizResultBox.getChildren().clear();
        quizResultBox.setVisible(true);
        quizResultBox.setManaged(true);

        Label titre = new Label("Resultat final : " + currentScore + "/" + scoreMax + " pts");
        titre.getStyleClass().add("section-title");
        quizResultBox.getChildren().add(titre);

        int correctCount = 0;
        int errorCount = 0;
        for (int i = 0; i < currentQuestions.size(); i++) {
            List<ReponseQuiz> answers = currentAnswers.get(i);
            int selectedIndex = i < selectedAnswersByQuestion.size() ? selectedAnswersByQuestion.get(i) : -1;
            ReponseQuiz selected = selectedIndex >= 0 && selectedIndex < answers.size() ? answers.get(selectedIndex) : null;
            ReponseQuiz correcte = answers.stream().filter(ReponseQuiz::isCorrecte).findFirst().orElse(null);
            boolean ok = selected != null && selected.isCorrecte();
            if (ok) {
                correctCount++;
            } else {
                errorCount++;
            }

            Label question = new Label((i + 1) + ". " + currentQuestions.get(i).getTexteQuestion());
            question.getStyleClass().add("card-title");
            question.setWrapText(true);
            Label detail = new Label(
                (ok ? "Bonne reponse donnee : " : "Erreur : ")
                    + (selected == null ? "aucune reponse" : selected.getTexteReponse())
                    + " | Reponse correcte : "
                    + (correcte == null ? "non renseignee" : correcte.getTexteReponse())
            );
            detail.getStyleClass().add(ok ? "green-text" : "pending-text");
            detail.setWrapText(true);
            quizResultBox.getChildren().addAll(question, detail);
        }

        Label summary = new Label("Reponses correctes : " + correctCount + " | Erreurs : " + errorCount);
        summary.getStyleClass().add("page-subtitle");
        quizResultBox.getChildren().add(1, summary);
    }

    /**
     * Lance un mini-jeu à l'index donné.
     * Si le jeu est premium et l'enfant ne l'est pas, on bloque avec un message.
     * Sinon, on ajoute les points directement au score de l'enfant.
     */
    private void playGameAt(int index) {
        if (index >= games.size()) return;
        MiniJeu game = games.get(index);
        if (game.isPremium() && !utilisateurCourant.isPremium()) {
            UtilitaireAlerte.showWarning("Premium requis", "Jeu reserve au premium.", "Ce mini-jeu n'est pas accessible en standard.");
            return;
        }
        try {
            EtatApplication.context().getMiniGameService().requirePlayableGame(utilisateurCourant, game.getId());
            EtatApplication.setSelectedMiniGameId(game.getId());
            RouteurScene.goTo(ServiceMiniJeu.MEMOIRE_ECO_TITLE.equalsIgnoreCase(game.getTitre())
                ? "mini_jeu_memoire.fxml"
                : "mini_jeu_calcul.fxml");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Action impossible", "Le mini-jeu ne peut pas etre lance.", exception.getMessage());
        }
    }
}
