package com.example.learnecofx;

import com.learneco.app.model.MiniGame;
import com.learneco.app.model.Quiz;
import com.learneco.app.model.QuizAnswer;
import com.learneco.app.model.QuizQuestion;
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
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class JeuxPrincipalController {
    @FXML
    private ComboBox<Quiz> quizSelector;
    @FXML
    private Button createQuizButton;
    @FXML
    private Label quizProgressLabel;
    @FXML
    private Label quizScoreLabel;
    @FXML
    private Label quizQuestionLabel;
    @FXML
    private ProgressBar quizProgressBar;
    @FXML
    private Button answer1Btn;
    @FXML
    private Button answer2Btn;
    @FXML
    private Button answer3Btn;
    @FXML
    private Button answer4Btn;
    @FXML
    private HBox quizActionsBox;
    @FXML
    private VBox quizReviewContainer;

    @FXML
    private VBox gameCard1;
    @FXML
    private VBox gameCard2;
    @FXML
    private VBox gameCard3;
    @FXML
    private Label game1Icon;
    @FXML
    private Label game2Icon;
    @FXML
    private Label game3Icon;
    @FXML
    private Label game1PremiumLabel;
    @FXML
    private Label game2PremiumLabel;
    @FXML
    private Label game3PremiumLabel;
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
    private Button game1Button;
    @FXML
    private Button game2Button;
    @FXML
    private Button game3Button;

    private User currentUser;
    private List<QuizQuestion> currentQuestions = List.of();
    private List<List<QuizAnswer>> currentAnswers = List.of();
    private List<MiniGame> currentMiniGames = List.of();
    private int currentQuestionIndex = 0;
    private int currentScore = 0;
    private int selectedAnswerIndex = -1;
    private boolean answerValidated = false;

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();

            if (quizSelector != null) {
                configureQuizSelector();
                refreshQuizSection();
            }

            if (game1Title != null) {
                if (currentUser.getRole() != UserRole.CHILD && !currentUser.isPremium()) {
                    AlertUtil.showWarning("Premium requis", "Mini-jeux reserves au premium.", "Les comptes standard n'ont pas acces aux mini-jeux.");
                    RouteurScene.goTo("jeux_quiz.fxml");
                    return;
                }
                refreshMiniGamesSection();
            }
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void logout() {
        EtatApplication.logout();
        RouteurScene.goTo("connexion.fxml");
    }

    @FXML
    private void openCreateQuiz() {
        if (currentUser.getRole() == UserRole.CHILD) {
            AlertUtil.showWarning("Action reservee", "Creation non autorisee.", "Seul un adulte peut creer un quiz.");
            return;
        }
        RouteurScene.goTo("create_quiz.fxml");
    }

    @FXML
    private void validateAnswer() {
        if (isAdultReadOnly() || currentQuestions.isEmpty()) {
            return;
        }
        if (selectedAnswerIndex < 0) {
            AlertUtil.showWarning("Reponse requise", "Selectionnez une reponse.", "Aucune reponse selectionnee.");
            return;
        }
        if (answerValidated) {
            return;
        }
        QuizAnswer selectedAnswer = currentAnswers.get(currentQuestionIndex).get(selectedAnswerIndex);
        if (selectedAnswer.isCorrect()) {
            currentScore += 10;
        }
        answerValidated = true;
        quizScoreLabel.setText("Score: " + currentScore + " pts");
    }

    @FXML
    private void nextQuestion() {
        if (isAdultReadOnly() || currentQuestions.isEmpty()) {
            return;
        }
        if (!answerValidated) {
            AlertUtil.showWarning("Validation requise", "Validez votre reponse.", "Cliquez d'abord sur Valider ma reponse.");
            return;
        }
        currentQuestionIndex++;
        if (currentQuestionIndex >= currentQuestions.size()) {
            endQuiz();
            return;
        }
        answerValidated = false;
        selectedAnswerIndex = -1;
        showCurrentQuestion();
    }

    @FXML
    private void restartQuiz() {
        if (!isAdultReadOnly() && quizSelector != null && quizSelector.getValue() != null) {
            loadQuiz(quizSelector.getValue());
        }
    }

    @FXML
    private void selectAnswer1() {
        selectAnswer(0);
    }

    @FXML
    private void selectAnswer2() {
        selectAnswer(1);
    }

    @FXML
    private void selectAnswer3() {
        selectAnswer(2);
    }

    @FXML
    private void selectAnswer4() {
        selectAnswer(3);
    }

    @FXML
    private void playMiniGame1() {
        playMiniGame(0);
    }

    @FXML
    private void playMiniGame2() {
        playMiniGame(1);
    }

    @FXML
    private void playMiniGame3() {
        playMiniGame(2);
    }

    @FXML
    private void goAccueil() {
        EtatApplication.goToHomeForCurrentUser();
    }

    @FXML
    private void goMissions() {
        if (currentUser.getRole() == UserRole.CHILD) {
            RouteurScene.goTo("enfant_missions.fxml");
        } else {
            RouteurScene.goTo("missions.fxml");
        }
    }

    @FXML
    private void goQuiz() {
        RouteurScene.goTo("jeux_quiz.fxml");
    }

    @FXML
    private void goMiniGames() {
        if (currentUser.getRole() != UserRole.CHILD && !currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Mini-jeux reserves au premium.", "Les comptes standard n'ont pas acces aux mini-jeux.");
            return;
        }
        RouteurScene.goTo("jeux_mini.fxml");
    }

    @FXML
    private void goStatistiques() {
        if (currentUser.getRole() == UserRole.CHILD) {
            RouteurScene.goTo("enfant_statistiques.fxml");
        } else {
            RouteurScene.goTo("statistiques.fxml");
        }
    }

    @FXML
    private void goClassement() {
        if (currentUser.getRole() == UserRole.CHILD) {
            RouteurScene.goTo("enfant_classement.fxml");
        } else {
            RouteurScene.goTo("classement.fxml");
        }
    }

    @FXML
    private void goParametres() {
        RouteurScene.goTo("parametres.fxml");
    }

    private void configureQuizSelector() {
        quizSelector.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Quiz item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle());
            }
        });
        quizSelector.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Quiz item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle());
            }
        });
        quizSelector.valueProperty().addListener((obs, oldQuiz, newQuiz) -> loadQuiz(newQuiz));
    }

    private void refreshQuizSection() {
        List<Quiz> quizzes = EtatApplication.context().getQuizService().listAvailableQuizzes(currentUser);
        quizSelector.getItems().setAll(quizzes);
        if (createQuizButton != null) {
            boolean adult = currentUser.getRole() != UserRole.CHILD;
            createQuizButton.setDisable(!adult || !currentUser.isPremium());
            createQuizButton.setVisible(adult);
            createQuizButton.setManaged(adult);
        }

        if (quizzes.isEmpty()) {
            currentQuestions = List.of();
            currentAnswers = List.of();
            quizProgressLabel.setText("Aucun quiz disponible");
            quizQuestionLabel.setText("Creez un quiz personnalise pour commencer.");
            quizScoreLabel.setText("Score: 0 pts");
            quizProgressBar.setProgress(0);
            setAnswerButtonsText(List.of());
            showAdultReview(false);
            return;
        }
        quizSelector.setValue(quizzes.get(0));
        loadQuiz(quizzes.get(0));
    }

    private void loadQuiz(Quiz quiz) {
        if (quiz == null) {
            return;
        }
        currentQuestions = EtatApplication.context().getQuizService().listQuestions(quiz.getId());
        List<List<QuizAnswer>> answers = new ArrayList<>();
        for (QuizQuestion question : currentQuestions) {
            answers.add(EtatApplication.context().getQuizService().listAnswers(question.getId()));
        }
        currentAnswers = answers;
        currentQuestionIndex = 0;
        currentScore = 0;
        selectedAnswerIndex = -1;
        answerValidated = false;
        quizScoreLabel.setText("Score: 0 pts");
        if (currentQuestions.isEmpty()) {
            quizProgressLabel.setText("Quiz sans question");
            quizQuestionLabel.setText("Ajoutez des questions dans ce quiz.");
            quizProgressBar.setProgress(0);
            setAnswerButtonsText(List.of());
            showAdultReview(false);
            return;
        }
        if (isAdultReadOnly()) {
            showQuizReview();
            return;
        }
        showAdultReview(false);
        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        QuizQuestion question = currentQuestions.get(currentQuestionIndex);
        List<QuizAnswer> answers = currentAnswers.get(currentQuestionIndex);
        quizProgressLabel.setText("Question " + (currentQuestionIndex + 1) + " / " + currentQuestions.size());
        quizQuestionLabel.setText(question.getQuestionText());
        quizProgressBar.setProgress((double) currentQuestionIndex / currentQuestions.size());
        setAnswerButtonsText(answers);
        refreshAnswerSelectionVisuals();
    }

    private void setAnswerButtonsText(List<QuizAnswer> answers) {
        setAnswerButton(answer1Btn, answers, 0);
        setAnswerButton(answer2Btn, answers, 1);
        setAnswerButton(answer3Btn, answers, 2);
        setAnswerButton(answer4Btn, answers, 3);
    }

    private void setAnswerButton(Button button, List<QuizAnswer> answers, int index) {
        if (button == null) {
            return;
        }
        if (index < answers.size()) {
            button.setVisible(true);
            button.setManaged(true);
            button.setText(answers.get(index).getAnswerText());
        } else {
            button.setVisible(false);
            button.setManaged(false);
            button.setText("");
        }
    }

    private void selectAnswer(int index) {
        if (answerValidated || isAdultReadOnly()) {
            return;
        }
        selectedAnswerIndex = index;
        refreshAnswerSelectionVisuals();
    }

    private void refreshAnswerSelectionVisuals() {
        highlightAnswerButton(answer1Btn, selectedAnswerIndex == 0);
        highlightAnswerButton(answer2Btn, selectedAnswerIndex == 1);
        highlightAnswerButton(answer3Btn, selectedAnswerIndex == 2);
        highlightAnswerButton(answer4Btn, selectedAnswerIndex == 3);
    }

    private void highlightAnswerButton(Button button, boolean selected) {
        if (button == null || !button.isVisible()) {
            return;
        }
        button.setStyle(selected ? "-fx-border-color: #16c652; -fx-border-width: 2;" : "");
    }

    private void endQuiz() {
        int maxScore = currentQuestions.size() * 10;
        quizProgressLabel.setText("Quiz termine - " + currentScore + " / " + maxScore + " pts");
        quizQuestionLabel.setText("Bravo ! Cliquez sur Recommencer pour rejouer.");
        quizScoreLabel.setText("Score final: " + currentScore + " pts");
        quizProgressBar.setProgress(1);
        if (currentUser.getRole() == UserRole.CHILD && quizSelector.getValue() != null) {
            try {
                EtatApplication.context().getQuizService().submitAttempt(currentUser, quizSelector.getValue().getId(), currentScore, maxScore);
            } catch (Exception exception) {
                AlertUtil.showWarning("Enregistrement impossible", "Le score n'a pas pu etre sauvegarde.", exception.getMessage());
            }
        }
    }

    private void showQuizReview() {
        showAdultReview(true);
        quizProgressLabel.setText(currentQuestions.size() + " question(s)");
        quizScoreLabel.setText("Lecture seule");
        quizQuestionLabel.setText("Consultez les questions et les reponses du quiz selectionne.");
        quizProgressBar.setProgress(1);
        setAnswerButtonsText(List.of());
        quizReviewContainer.getChildren().clear();

        for (int i = 0; i < currentQuestions.size(); i++) {
            QuizQuestion question = currentQuestions.get(i);
            VBox card = new VBox(8);
            card.getStyleClass().add("big-card");
            card.setPadding(new Insets(14, 16, 14, 16));

            Label questionLabel = new Label((i + 1) + ". " + question.getQuestionText());
            questionLabel.getStyleClass().add("card-title");
            questionLabel.setWrapText(true);
            card.getChildren().add(questionLabel);

            for (QuizAnswer answer : currentAnswers.get(i)) {
                Label answerLabel = new Label((answer.isCorrect() ? "\u2714 " : "- ") + answer.getAnswerText());
                answerLabel.getStyleClass().add(answer.isCorrect() ? "green-text" : "small-muted");
                answerLabel.setWrapText(true);
                card.getChildren().add(answerLabel);
            }
            quizReviewContainer.getChildren().add(card);
        }
    }

    private void showAdultReview(boolean reviewVisible) {
        boolean adultReadOnly = isAdultReadOnly();
        if (quizReviewContainer != null) {
            quizReviewContainer.setVisible(adultReadOnly && reviewVisible);
            quizReviewContainer.setManaged(adultReadOnly && reviewVisible);
        }
        if (quizActionsBox != null) {
            quizActionsBox.setVisible(!adultReadOnly);
            quizActionsBox.setManaged(!adultReadOnly);
        }
        setAnswerVisible(answer1Btn, !adultReadOnly);
        setAnswerVisible(answer2Btn, !adultReadOnly);
        setAnswerVisible(answer3Btn, !adultReadOnly);
        setAnswerVisible(answer4Btn, !adultReadOnly);
    }

    private void setAnswerVisible(Button button, boolean visible) {
        if (button == null) {
            return;
        }
        button.setVisible(visible);
        button.setManaged(visible);
    }

    private boolean isAdultReadOnly() {
        return currentUser != null && currentUser.getRole() != UserRole.CHILD;
    }

    private void refreshMiniGamesSection() {
        currentMiniGames = EtatApplication.context().getMiniGameService().listAvailableGames(currentUser);
        bindMiniGameCard(0, gameCard1, game1Icon, game1PremiumLabel, game1Title, game1Description, game1Points, game1Button);
        bindMiniGameCard(1, gameCard2, game2Icon, game2PremiumLabel, game2Title, game2Description, game2Points, game2Button);
        bindMiniGameCard(2, gameCard3, game3Icon, game3PremiumLabel, game3Title, game3Description, game3Points, game3Button);
    }

    private void bindMiniGameCard(int index,
                                  VBox card,
                                  Label iconLabel,
                                  Label premiumLabel,
                                  Label titleLabel,
                                  Label descriptionLabel,
                                  Label pointsLabel,
                                  Button playButton) {
        if (card == null) {
            return;
        }
        if (index >= currentMiniGames.size()) {
            card.setVisible(false);
            card.setManaged(false);
            return;
        }
        MiniGame game = currentMiniGames.get(index);
        card.setVisible(true);
        card.setManaged(true);
        iconLabel.setText(AssetCatalog.gameIconGlyph(game.getIconKey()));
        premiumLabel.setText(game.isPremium() ? "Premium" : "Standard");
        titleLabel.setText(game.getTitle());
        descriptionLabel.setText(game.getDescription());
        pointsLabel.setText("+" + game.getPoints() + " pts");
        playButton.setDisable(game.isPremium() && !currentUser.isPremium());
    }

    private void playMiniGame(int index) {
        if (index >= currentMiniGames.size()) {
            return;
        }
        MiniGame game = currentMiniGames.get(index);
        if (game.isPremium() && !currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Mini-jeu reserve au premium.", "Ce jeu n'est pas accessible en mode standard.");
            return;
        }
        try {
            if (currentUser.getRole() == UserRole.CHILD) {
                EtatApplication.context().getChildProfileService().addScore(currentUser.getId(), game.getPoints());
            }
            DialogUtil.showInfo("Mini-jeu lance", game.getTitle(), "Session enregistree (+ " + game.getPoints() + " pts).");
        } catch (Exception exception) {
            AlertUtil.showWarning("Action impossible", "Le mini-jeu ne peut pas etre lance.", exception.getMessage());
        }
    }
}
