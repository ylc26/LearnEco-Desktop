package com.example.learnecofx;

import java.util.List;

import com.learneco.app.model.MiniGame;
import com.learneco.app.model.Quiz;
import com.learneco.app.model.QuizAnswer;
import com.learneco.app.model.QuizQuestion;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

public class EnfantJeuxController {
    @FXML
    private VBox gameCard1;
    @FXML
    private VBox gameCard2;
    @FXML
    private VBox gameCard3;
    @FXML
    private Label game1Title;
    @FXML
    private Label game2Title;
    @FXML
    private Label game3Title;
    @FXML
    private Label game1Description;
    @FXML
    private Label game2Description;
    @FXML
    private Label game3Description;
    @FXML
    private Label game1Points;
    @FXML
    private Label game2Points;
    @FXML
    private Label game3Points;
    @FXML
    private Label game1PremiumLabel;
    @FXML
    private Label game2PremiumLabel;
    @FXML
    private Label game3PremiumLabel;
    @FXML
    private Button game1PlayButton;
    @FXML
    private Button game2PlayButton;
    @FXML
    private Button game3PlayButton;
    @FXML
    private Label game1UpgradeLabel;
    @FXML
    private Label game2UpgradeLabel;
    @FXML
    private Label game3UpgradeLabel;

    @FXML
    private ComboBox<Quiz> quizSelector;
    @FXML
    private Label quizScoreLabel;
    @FXML
    private Label quizProgressLabel;
    @FXML
    private ProgressBar quizProgressBar;
    @FXML
    private Label quizQuestionLabel;
    @FXML
    private Button quizAnswer1Btn;
    @FXML
    private Button quizAnswer2Btn;
    @FXML
    private Button quizAnswer3Btn;
    @FXML
    private Button quizAnswer4Btn;
    @FXML
    private Button startQuizBtn;
    @FXML
    private VBox quizAnswersBox;

    private User currentUser;
    private List<MiniGame> games = List.of();
    private List<QuizQuestion> currentQuestions = List.of();
    private List<List<QuizAnswer>> currentAnswers = List.of();
    private int currentQuestionIndex = 0;
    private int currentScore = 0;
    private boolean quizStarted = false;

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            if (currentUser.getRole() != UserRole.CHILD) {
                RouteurScene.goTo("jeux_mini.fxml");
                return;
            }
            games = EtatApplication.context().getMiniGameService().listAvailableGames(currentUser);
            bindGame(0, gameCard1, game1Title, game1Description, game1Points);
            bindGame(1, gameCard2, game2Title, game2Description, game2Points);
            bindGame(2, gameCard3, game3Title, game3Description, game3Points);
            loadQuizzes();
            quizAnswersBox.setVisible(false);
            quizAnswersBox.setManaged(false);
            quizQuestionLabel.setVisible(false);
            quizQuestionLabel.setManaged(false);
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void goAccueil() {
        RouteurScene.goTo("enfant_dashboard.fxml");
    }

    @FXML
    private void goMissions() {
        RouteurScene.goTo("enfant_missions.fxml");
    }

    @FXML
    private void goStats() {
        RouteurScene.goTo("enfant_statistiques.fxml");
    }

    @FXML
    private void goClassement() {
        RouteurScene.goTo("enfant_classement.fxml");
    }

    @FXML
    private void playTri() {
        playGameAt(0);
    }

    @FXML
    private void playEau() {
        playGameAt(1);
    }

    @FXML
    private void playEnergie() {
        playGameAt(2);
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    private void bindGame(int index, VBox card, Label title, Label description, Label points) {
        if (index >= games.size()) {
            card.setVisible(false);
            card.setManaged(false);
            return;
        }
        MiniGame game = games.get(index);
        title.setText(game.getTitle());
        description.setText(game.getDescription());
        points.setText("+" + game.getPoints() + " pts");
        
        // GÃ©rer l'affichage premium
        Label premiumLabel = switch (index) {
            case 0 -> game1PremiumLabel;
            case 1 -> game2PremiumLabel;
            case 2 -> game3PremiumLabel;
            default -> null;
        };
        Label upgradeLabel = switch (index) {
            case 0 -> game1UpgradeLabel;
            case 1 -> game2UpgradeLabel;
            case 2 -> game3UpgradeLabel;
            default -> null;
        };
        Button playButton = switch (index) {
            case 0 -> game1PlayButton;
            case 1 -> game2PlayButton;
            case 2 -> game3PlayButton;
            default -> null;
        };
        
        if (premiumLabel != null && upgradeLabel != null && playButton != null) {
            if (game.isPremium()) {
                premiumLabel.setText("Premium");
                premiumLabel.setVisible(true);
                if (!currentUser.isPremium()) {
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

    private void loadQuizzes() {
        List<Quiz> quizzes = EtatApplication.context().getQuizService().listAvailableQuizzes(currentUser);
        quizSelector.getItems().setAll(quizzes);
        quizSelector.setConverter(new javafx.util.StringConverter<Quiz>() {
            @Override public String toString(Quiz q) { return q == null ? "" : q.getTitle(); }
            @Override public Quiz fromString(String s) { return null; }
        });
    }

    @FXML
    private void startQuiz() {
        Quiz selected = quizSelector.getValue();
        if (selected == null) {
            AlertUtil.showWarning("Aucun quiz", "Selectionne un quiz.", "Choisis un quiz dans la liste avant de commencer.");
            return;
        }
        if (!quizStarted) {
            currentQuestions = EtatApplication.context().getQuizService().listQuestions(selected.getId());
            currentAnswers = currentQuestions.stream()
                .map(q -> EtatApplication.context().getQuizService().listAnswers(q.getId()))
                .toList();
            currentQuestionIndex = 0;
            currentScore = 0;
            quizStarted = true;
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

    private void showQuestion() {
        if (currentQuestionIndex >= currentQuestions.size()) {
            finishQuiz();
            return;
        }
        QuizQuestion question = currentQuestions.get(currentQuestionIndex);
        List<QuizAnswer> answers = currentAnswers.get(currentQuestionIndex);
        quizQuestionLabel.setText((currentQuestionIndex + 1) + ". " + question.getQuestionText());
        quizProgressLabel.setText("Question " + (currentQuestionIndex + 1) + "/" + currentQuestions.size());
        quizProgressBar.setProgress((double) currentQuestionIndex / currentQuestions.size());
        Button[] btns = {quizAnswer1Btn, quizAnswer2Btn, quizAnswer3Btn, quizAnswer4Btn};
        for (int i = 0; i < btns.length; i++) {
            if (i < answers.size()) {
                btns[i].setText(answers.get(i).getAnswerText());
                btns[i].setVisible(true);
                btns[i].setManaged(true);
                btns[i].setStyle("");
            } else {
                btns[i].setVisible(false);
                btns[i].setManaged(false);
            }
        }
    }

    private int selectedAnswerIndex = -1;

    @FXML private void selectAnswer1() { highlightAnswer(0); }
    @FXML private void selectAnswer2() { highlightAnswer(1); }
    @FXML private void selectAnswer3() { highlightAnswer(2); }
    @FXML private void selectAnswer4() { highlightAnswer(3); }

    private void highlightAnswer(int index) {
        selectedAnswerIndex = index;
        Button[] btns = {quizAnswer1Btn, quizAnswer2Btn, quizAnswer3Btn, quizAnswer4Btn};
        for (int i = 0; i < btns.length; i++) {
            btns[i].setStyle(i == index ? "-fx-background-color: #4CAF50; -fx-text-fill: white;" : "");
        }
    }

    private void validateAnswer() {
        if (selectedAnswerIndex < 0) {
            AlertUtil.showWarning("Aucune reponse", "Selectionne une reponse.", "Clique sur une reponse avant de valider.");
            return;
        }
        List<QuizAnswer> answers = currentAnswers.get(currentQuestionIndex);
        if (answers.get(selectedAnswerIndex).isCorrect()) {
            currentScore++;
        }
        selectedAnswerIndex = -1;
        currentQuestionIndex++;
        showQuestion();
    }

    private void finishQuiz() {
        quizStarted = false;
        quizAnswersBox.setVisible(false);
        quizAnswersBox.setManaged(false);
        quizQuestionLabel.setVisible(false);
        quizQuestionLabel.setManaged(false);
        startQuizBtn.setText("Commencer");
        quizProgressBar.setProgress(1.0);
        quizProgressLabel.setText("Termine !");
        int max = currentQuestions.size();
        quizScoreLabel.setText("Score : " + currentScore + "/" + max);
        try {
            EtatApplication.context().getQuizService().submitAttempt(currentUser, quizSelector.getValue().getId(), currentScore, max);
        } catch (Exception ignored) {}
        DialogUtil.showInfo("Quiz termine", "Bravo !", "Tu as obtenu " + currentScore + "/" + max + " !");
    }

    private void playGameAt(int index) {
        if (index >= games.size()) {
            return;
        }
        MiniGame game = games.get(index);
        if (game.isPremium() && !currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Jeu reserve au premium.", "Ce mini-jeu n'est pas accessible en standard.");
            return;
        }
        try {
            EtatApplication.context().getChildProfileService().addScore(currentUser.getId(), game.getPoints());
            DialogUtil.showInfo("Mini-jeu lance", game.getTitle(), "Session enregistree (+ " + game.getPoints() + " pts).");
        } catch (Exception exception) {
            AlertUtil.showWarning("Action impossible", "Le mini-jeu ne peut pas etre lance.", exception.getMessage());
        }
    }
}
