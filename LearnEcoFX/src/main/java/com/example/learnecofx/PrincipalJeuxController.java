package com.example.learnecofx;

import com.learneco.app.model.MiniJeu;
import com.learneco.app.model.Quiz;
import com.learneco.app.model.ReponseQuiz;
import com.learneco.app.model.QuestionQuiz;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.service.ServiceMiniJeu;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.CatalogueRessources;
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

/**
 * Controller principal de la page jeux, utilisé à la fois par les adultes et les enfants.
 * Gère deux grandes sections :
 *   1. Section Quiz : sélection d'un quiz, navigation question par question, score
 *   2. Section Mini-jeux : cartes des 3 mini-jeux avec gestion premium
 *
 * Comportement différent selon le rôle :
 *   - Enfant → joue le quiz en validant les réponses, gagne des points
 *   - Adulte → consulte le quiz en "lecture seule" (voit les questions et les bonnes réponses)
 */
public class PrincipalJeuxController {

    // Sélecteur de quiz disponible
    @FXML private ComboBox<Quiz> quizSelector;

    // Bouton "Créer un quiz" — visible et actif uniquement pour les adultes premium
    @FXML private Button createQuizButton;

    // Labels de progression et score du quiz en cours
    @FXML private Label quizProgressLabel;
    @FXML private Label quizScoreLabel;
    @FXML private Label quizQuestionLabel;
    @FXML private ProgressBar quizProgressBar;

    // Les 4 boutons réponse (A, B, C, D)
    @FXML private Button answer1Btn;
    @FXML private Button answer2Btn;
    @FXML private Button answer3Btn;
    @FXML private Button answer4Btn;

    // Zone contenant les boutons "Valider" et "Question suivante" (cachée pour les adultes)
    @FXML private HBox quizActionsBox;

    // Conteneur de la vue de révision (visible uniquement pour les adultes en lecture seule)
    @FXML private VBox quizReviewContainer;

    // Cartes des 3 mini-jeux
    @FXML private VBox gameCard1, gameCard2, gameCard3, gameCard4, gameCard5;

    // Icônes, badges premium, titres, descriptions, points et boutons pour chaque mini-jeu
    @FXML private Label game1Icon, game2Icon, game3Icon, game4Icon, game5Icon;
    @FXML private Label game1PremiumLabel, game2PremiumLabel, game3PremiumLabel, game4PremiumLabel, game5PremiumLabel;
    @FXML private Label game1Title, game2Title, game3Title, game4Title, game5Title;
    @FXML private Label game1Description, game2Description, game3Description, game4Description, game5Description;
    @FXML private Label game1Points, game2Points, game3Points, game4Points, game5Points;
    @FXML private Button game1Button, game2Button, game3Button, game4Button, game5Button;

    private Utilisateur utilisateurCourant;
    private static final int POINTS_PER_QUIZ_QUESTION = 5;

    // Données du quiz chargé : questions et leurs réponses possibles
    private List<QuestionQuiz> currentQuestions = List.of();
    private List<List<ReponseQuiz>> currentAnswers = List.of();

    // Mini-jeux disponibles pour l'utilisateur connecté
    private List<MiniJeu> currentMiniGames = List.of();

    // Index de la question actuelle (démarre à 0)
    private int currentQuestionIndex = 0;

    // Score accumulé pendant le quiz (10 points par bonne réponse)
    private int currentScore = 0;

    // Index de la réponse sélectionnée par l'utilisateur (-1 = aucune)
    private int selectedAnswerIndex = -1;

    // Vrai si l'utilisateur a déjà validé sa réponse pour la question actuelle
    // (évite de valider deux fois la même question)
    private boolean answerValidated = false;

    /**
     * Méthode d'initialisation appelée par JavaFX.
     * Configure la section quiz si elle est présente dans le FXML,
     * puis la section mini-jeux si les composants correspondants sont là.
     * (Le même controller peut être utilisé sur plusieurs vues FXML différentes)
     */
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();

            // On vérifie si la section quiz est présente dans ce FXML (null si absente)
            if (quizSelector != null) {
                configureQuizSelector();
                refreshQuizSection();
            }

            // On vérifie si la section mini-jeux est présente
            if (game1Title != null) {
                // Les adultes non-premium ne peuvent pas accéder aux mini-jeux
                refreshMiniGamesSection();
            }
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML private void deconnecter() { EtatApplication.deconnecter(); RouteurScene.goTo("connexion.fxml"); }

    // Redirige vers la création de quiz — réservé aux adultes
    @FXML
    private void openCreateQuiz() {
        if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
            UtilitaireAlerte.showWarning("Action reservee", "Creation non autorisee.", "Seul un adulte peut creer un quiz.");
            return;
        }
        RouteurScene.goTo("creer_quiz.fxml");
    }

    /**
     * Valide la réponse sélectionnée pour la question actuelle.
     * Ajoute 10 points si la réponse est correcte.
     * Ignoré si l'utilisateur est adulte (lecture seule) ou si pas de quiz chargé.
     */
    @FXML
    private void validateAnswer() {
        if (isAdultReadOnly() || currentQuestions.isEmpty()) {
            return;
        }
        if (selectedAnswerIndex < 0) {
            UtilitaireAlerte.showWarning("Reponse requise", "Selectionnez une reponse.", "Aucune reponse selectionnee.");
            return;
        }
        if (answerValidated) {
            return; // protection contre double-clic
        }
        ReponseQuiz selectedAnswer = currentAnswers.get(currentQuestionIndex).get(selectedAnswerIndex);
        if (selectedAnswer.isCorrecte()) {
            currentScore += POINTS_PER_QUIZ_QUESTION;
        }
        answerValidated = true;
        quizScoreLabel.setText("Score: " + currentScore + " pts");
    }

    /**
     * Passe à la question suivante après validation.
     * Si c'était la dernière question, termine le quiz.
     */
    @FXML
    private void nextQuestion() {
        if (isAdultReadOnly() || currentQuestions.isEmpty()) {
            return;
        }
        if (!answerValidated) {
            UtilitaireAlerte.showWarning("Validation requise", "Validez votre reponse.", "Cliquez d'abord sur Valider ma reponse.");
            return;
        }
        currentQuestionIndex++;
        if (currentQuestionIndex >= currentQuestions.size()) {
            endQuiz();
            return;
        }
        // On remet l'état de la question à zéro pour la prochaine
        answerValidated = false;
        selectedAnswerIndex = -1;
        showCurrentQuestion();
    }

    // Recommence le quiz depuis le début
    @FXML
    private void restartQuiz() {
        if (!isAdultReadOnly() && quizSelector != null && quizSelector.getValue() != null) {
            loadQuiz(quizSelector.getValue());
        }
    }

    // Les 4 boutons réponse appellent selectAnswer() avec leur index (0 à 3)
    @FXML private void selectAnswer1() { selectAnswer(0); }
    @FXML private void selectAnswer2() { selectAnswer(1); }
    @FXML private void selectAnswer3() { selectAnswer(2); }
    @FXML private void selectAnswer4() { selectAnswer(3); }

    // Les 3 boutons mini-jeu appellent playMiniGame() avec leur index (0 à 2)
    @FXML private void playMiniGame1() { playMiniGame(0); }
    @FXML private void playMiniGame2() { playMiniGame(1); }
    @FXML private void playMiniGame3() { playMiniGame(2); }
    @FXML private void playMiniGame4() { playMiniGame(3); }
    @FXML private void playMiniGame5() { playMiniGame(4); }

    // Navigation — adapte la destination selon le rôle (enfant ou adulte)
    @FXML private void goAccueil() { EtatApplication.goToHomeForCurrentUser(); }

    @FXML
    private void goMissions() {
        if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
            RouteurScene.goTo("enfant_missions.fxml");
        } else {
            RouteurScene.goTo("missions.fxml");
        }
    }

    @FXML private void goQuiz() { RouteurScene.goTo("jeux_quiz.fxml"); }

    @FXML
    private void goMiniGames() {
        RouteurScene.goTo("mini_jeux.fxml");
    }

    @FXML
    private void goStatistiques() {
        if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
            RouteurScene.goTo("enfant_statistiques.fxml");
        } else {
            RouteurScene.goTo("statistiques.fxml");
        }
    }

    @FXML
    private void goClassement() {
        if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
            RouteurScene.goTo("enfant_classement.fxml");
        } else {
            RouteurScene.goTo("classement.fxml");
        }
    }

    @FXML private void goParametres() { RouteurScene.goTo("parametres.fxml"); }

    // Configure le ComboBox pour afficher le titre du quiz, et charge un quiz quand on en change
    private void configureQuizSelector() {
        quizSelector.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Quiz element, boolean empty) {
                super.updateItem(element, empty);
                setText(empty || element == null ? null : element.getTitre());
            }
        });
        quizSelector.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Quiz element, boolean empty) {
                super.updateItem(element, empty);
                setText(empty || element == null ? null : element.getTitre());
            }
        });
        // Listener : dès qu'on change de quiz dans le ComboBox, on recharge les questions
        quizSelector.valueProperty().addListener((obs, oldQuiz, newQuiz) -> loadQuiz(newQuiz));
    }

    /**
     * Charge la liste des quiz disponibles pour l'utilisateur.
     * Configure aussi le bouton "Créer un quiz" (visible et actif pour adultes premium).
     * Si des quiz existent, le premier est sélectionné par défaut.
     */
    private void refreshQuizSection() {
        List<Quiz> quizzes = EtatApplication.context().getQuizService().listerQuizDisponibles(utilisateurCourant);
        quizSelector.getItems().setAll(quizzes);

        if (createQuizButton != null) {
            boolean adult = utilisateurCourant.getRole() != RoleUtilisateur.CHILD;
            createQuizButton.setDisable(!adult || !utilisateurCourant.isPremium());
            createQuizButton.setVisible(adult);
            createQuizButton.setManaged(adult);
        }

        if (quizzes.isEmpty()) {
            // Aucun quiz disponible : on affiche un message d'aide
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

    /**
     * Charge un quiz spécifique : récupère ses questions et les réponses de chaque question.
     * Selon le rôle de l'utilisateur, affiche soit le mode jeu (enfant) soit la révision (adulte).
     */
    private void loadQuiz(Quiz quiz) {
        if (quiz == null) {
            return;
        }
        currentQuestions = EtatApplication.context().getQuizService().listerQuestions(quiz.getId());

        // On charge les réponses de chaque question dans une liste de listes
        List<List<ReponseQuiz>> answers = new ArrayList<>();
        for (QuestionQuiz question : currentQuestions) {
            answers.add(EtatApplication.context().getQuizService().listerReponses(question.getId()));
        }
        currentAnswers = answers;

        // Remise à zéro de l'état du quiz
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

        // Les adultes voient un récapitulatif des questions/réponses, pas le quiz interactif
        if (isAdultReadOnly()) {
            showQuizReview();
            return;
        }

        showAdultReview(false);
        showCurrentQuestion();
    }

    // Affiche la question courante avec sa barre de progression et ses boutons réponse
    private void showCurrentQuestion() {
        QuestionQuiz question = currentQuestions.get(currentQuestionIndex);
        List<ReponseQuiz> answers = currentAnswers.get(currentQuestionIndex);
        quizProgressLabel.setText("Question " + (currentQuestionIndex + 1) + " / " + currentQuestions.size());
        quizQuestionLabel.setText(question.getTexteQuestion());
        quizProgressBar.setProgress((double) currentQuestionIndex / currentQuestions.size());
        setAnswerButtonsText(answers);
        refreshAnswerSelectionVisuals();
    }

    // Remplit les 4 boutons réponse avec le texte des réponses (ou les cache s'il y en a moins de 4)
    private void setAnswerButtonsText(List<ReponseQuiz> answers) {
        setAnswerButton(answer1Btn, answers, 0);
        setAnswerButton(answer2Btn, answers, 1);
        setAnswerButton(answer3Btn, answers, 2);
        setAnswerButton(answer4Btn, answers, 3);
    }

    // Configure un Button réponse selon qu'il a une réponse associée ou pas
    private void setAnswerButton(Button bouton, List<ReponseQuiz> answers, int index) {
        if (bouton == null) {
            return;
        }
        if (index < answers.size()) {
            bouton.setVisible(true);
            bouton.setManaged(true);
            bouton.setText(answers.get(index).getTexteReponse());
        } else {
            // Pas de réponse pour cet index : on cache le Button bouton.setVisible(false);
            bouton.setManaged(false);
            bouton.setText("");
        }
    }

    // Enregistre la réponse sélectionnée et met à jour la mise en évidence visuelle
    private void selectAnswer(int index) {
        // Les adultes ne peuvent pas répondre (lecture seule), et on ne peut pas re-sélectionner après validation
        if (answerValidated || isAdultReadOnly()) {
            return;
        }
        selectedAnswerIndex = index;
        refreshAnswerSelectionVisuals();
    }

    // Met une bordure verte sur le Button sélectionné, remet les autres à la normale
    private void refreshAnswerSelectionVisuals() {
        highlightAnswerButton(answer1Btn, selectedAnswerIndex == 0);
        highlightAnswerButton(answer2Btn, selectedAnswerIndex == 1);
        highlightAnswerButton(answer3Btn, selectedAnswerIndex == 2);
        highlightAnswerButton(answer4Btn, selectedAnswerIndex == 3);
    }

    private void highlightAnswerButton(Button bouton, boolean selected) {
        if (bouton == null || !bouton.isVisible()) {
            return;
        }
        bouton.setStyle(selected ? "-fx-border-color: #16c652; -fx-border-width: 2;" : "");
    }

    /**
     * Termine le quiz : affiche le score final et enregistre la tentative en BDD
     * (uniquement pour les enfants — les adultes ne jouent pas vraiment).
     */
    private void endQuiz() {
        int scoreMax = currentQuestions.size() * POINTS_PER_QUIZ_QUESTION;
        quizProgressLabel.setText("Quiz termine - " + currentScore + " / " + scoreMax + " pts");
        quizQuestionLabel.setText("Bravo ! Cliquez sur Recommencer pour rejouer.");
        quizScoreLabel.setText("Score final: " + currentScore + " pts");
        quizProgressBar.setProgress(1);

        // On sauvegarde la tentative pour les statistiques de l'enfant
        if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD && quizSelector.getValue() != null) {
            try {
                EtatApplication.context().getQuizService().soumettreTentative(utilisateurCourant, quizSelector.getValue().getId(), currentScore, scoreMax);
            } catch (Exception exception) {
                UtilitaireAlerte.showWarning("Enregistrement impossible", "Le score n'a pas pu etre sauvegarde.", exception.getMessage());
            }
        }
    }

    /**
     * Mode révision pour les adultes : construit une carte par question
     * avec toutes les réponses, en mettant en vert la bonne réponse.
     */
    private void showQuizReview() {
        showAdultReview(true);
        quizProgressLabel.setText(currentQuestions.size() + " question(s)");
        quizScoreLabel.setText("Lecture seule");
        quizQuestionLabel.setText("Consultez les questions et les reponses du quiz selectionne.");
        quizProgressBar.setProgress(1);
        setAnswerButtonsText(List.of()); // on cache les boutons réponse interactifs
        quizReviewContainer.getChildren().clear();

        for (int i = 0; i < currentQuestions.size(); i++) {
            QuestionQuiz question = currentQuestions.get(i);
            VBox card = new VBox(8);
            card.getStyleClass().add("big-card");
            card.setPadding(new Insets(14, 16, 14, 16));

            Label questionLabel = new Label((i + 1) + ". " + question.getTexteQuestion());
            questionLabel.getStyleClass().add("card-title");
            questionLabel.setWrapText(true);
            card.getChildren().add(questionLabel);

            // On affiche chaque réponse : ✔ en vert si correcte, - en gris sinon
            for (ReponseQuiz answer : currentAnswers.get(i)) {
                Label answerLabel = new Label((answer.isCorrecte() ? "✔ " : "- ") + answer.getTexteReponse());
                answerLabel.getStyleClass().add(answer.isCorrecte() ? "green-text" : "small-muted");
                answerLabel.setWrapText(true);
                card.getChildren().add(answerLabel);
            }
            quizReviewContainer.getChildren().add(card);
        }
    }

    /**
     * Gère la visibilité des zones adulte vs enfant dans le FXML.
     * En mode adulte : on montre le récapitulatif et on cache les boutons interactifs.
     * En mode enfant : l'inverse.
     */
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
        // Les boutons réponse sont masqués pour les adultes
        setAnswerVisible(answer1Btn, !adultReadOnly);
        setAnswerVisible(answer2Btn, !adultReadOnly);
        setAnswerVisible(answer3Btn, !adultReadOnly);
        setAnswerVisible(answer4Btn, !adultReadOnly);
    }

    private void setAnswerVisible(Button bouton, boolean visible) {
        if (bouton == null) {
            return;
        }
        bouton.setVisible(visible);
        bouton.setManaged(visible);
    }

    // Un adulte (parent, enseignant) est toujours en mode lecture seule
    private boolean isAdultReadOnly() {
        return utilisateurCourant != null && utilisateurCourant.getRole() != RoleUtilisateur.CHILD;
    }

    // Charge les mini-jeux disponibles et remplit les 3 cartes dans le FXML
    private void refreshMiniGamesSection() {
        currentMiniGames = EtatApplication.context().getMiniGameService().listAvailableGames(utilisateurCourant);
        bindMiniGameCard(0, gameCard1, game1Icon, game1PremiumLabel, game1Title, game1Description, game1Points, game1Button);
        bindMiniGameCard(1, gameCard2, game2Icon, game2PremiumLabel, game2Title, game2Description, game2Points, game2Button);
        bindMiniGameCard(2, gameCard3, game3Icon, game3PremiumLabel, game3Title, game3Description, game3Points, game3Button);
        bindMiniGameCard(3, gameCard4, game4Icon, game4PremiumLabel, game4Title, game4Description, game4Points, game4Button);
        bindMiniGameCard(4, gameCard5, game5Icon, game5PremiumLabel, game5Title, game5Description, game5Points, game5Button);
    }

    /**
     * Remplit une carte mini-jeu avec les données d'un jeu à l'index donné.
     * Si pas assez de jeux, on cache la carte.
     * Si le jeu est premium et l'utilisateur ne l'est pas, on désactive le bouton.
     */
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
        MiniJeu game = currentMiniGames.get(index);
        card.setVisible(true);
        card.setManaged(true);
        iconLabel.setText(CatalogueRessources.gameIconGlyph(game.getCleIcone()));
        premiumLabel.setText(game.isPremium() ? "Premium" : "Standard");
        titleLabel.setText(game.getTitre());
        descriptionLabel.setText(game.getDescription());
        pointsLabel.setText("+" + game.getPoints() + " pts");
        // Bouton désactivé si le jeu est premium et l'utilisateur ne l'est pas
        if (playButton != null) {
            playButton.setVisible(utilisateurCourant.getRole() == RoleUtilisateur.CHILD);
            playButton.setManaged(utilisateurCourant.getRole() == RoleUtilisateur.CHILD);
            playButton.setDisable(game.isPremium() && !utilisateurCourant.isPremium());
        }
    }

    /**
     * Lance un mini-jeu à l'index donné.
     * Pour un enfant, on ajoute directement les points à son score.
     * Pour un adulte, on enregistre juste une session informative.
     */
    private void playMiniGame(int index) {
        if (index >= currentMiniGames.size()) {
            return;
        }
        MiniJeu game = currentMiniGames.get(index);
        if (game.isPremium() && !utilisateurCourant.isPremium()) {
            UtilitaireAlerte.showWarning("Premium requis", "Mini-jeu reserve au premium.", "Ce jeu n'est pas accessible en mode standard.");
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
