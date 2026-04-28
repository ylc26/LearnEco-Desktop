package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CreateQuizController {

    @FXML
    private TextArea questionArea;
    @FXML
    private TextField answer1Field;
    @FXML
    private TextField answer2Field;
    @FXML
    private TextField answer3Field;
    @FXML
    private TextField answer4Field;

    private int correctAnswerIndex = 1;
    private User currentUser;

    @FXML
    public void initialize() {
        try {
            currentUser = AppState.requireUser();
        } catch (Exception exception) {
            AppState.logout();
            SceneRouter.goTo("login.fxml");
        }
    }

    @FXML
    private void selectAnswer1() {
        correctAnswerIndex = 1;
    }

    @FXML
    private void selectAnswer2() {
        correctAnswerIndex = 2;
    }

    @FXML
    private void selectAnswer3() {
        correctAnswerIndex = 3;
    }

    @FXML
    private void selectAnswer4() {
        correctAnswerIndex = 4;
    }

    @FXML
    private void createQuiz() {
        if (currentUser.getRole() == UserRole.CHILD) {
            AlertUtil.showWarning("Action reservee", "Creation non autorisee.", "Seul un adulte peut creer un quiz.");
            return;
        }
        if (!currentUser.isPremium()) {
            AlertUtil.showWarning("Premium requis", "Creation reservee au premium.", "Activez premium pour creer un quiz personnalise.");
            return;
        }
        try {
            String question = required(questionArea.getText());
            String answer1 = required(answer1Field.getText());
            String answer2 = required(answer2Field.getText());
            String answer3 = required(answer3Field.getText());
            String answer4 = required(answer4Field.getText());

            String[] answers = new String[]{answer1, answer2, answer3, answer4};
            StringBuilder raw = new StringBuilder();
            raw.append(question).append("|");
            for (int i = 0; i < answers.length; i++) {
                raw.append(answers[i]);
                if (i + 1 == correctAnswerIndex) {
                    raw.append("*");
                }
                if (i < answers.length - 1) {
                    raw.append("|");
                }
            }

            String title = "Quiz personnalisé - " + currentUser.getUsername();
            String description = "Quiz créé depuis l'interface front-javafx";

            AppState.context().getQuizService().createFullCustomQuiz(
                currentUser,
                title,
                description,
                true,
                raw.toString()
            );
            DialogUtil.showInfo("Quiz cree", "Creation reussie", "Le quiz personnalise est maintenant disponible.");
            SceneRouter.goTo("games_quiz.fxml");
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le quiz ne peut pas etre cree.", exception.getMessage());
        }
    }

    @FXML
    private void cancel() {
        SceneRouter.goTo("games_quiz.fxml");
    }

    private String required(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs.");
        }
        return value.trim();
    }
}
