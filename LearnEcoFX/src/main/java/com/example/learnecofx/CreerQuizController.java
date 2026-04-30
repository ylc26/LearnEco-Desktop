package com.example.learnecofx;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AlertUtil;
import com.learneco.app.util.DialogUtil;
import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class CreerQuizController {

    @FXML
    private VBox questionFormsContainer;

    private User currentUser;
    private final List<QuestionForm> questionForms = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            currentUser = EtatApplication.requireUser();
            addQuestion();
        } catch (Exception exception) {
            EtatApplication.logout();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    @FXML
    private void addQuestion() {
        QuestionForm form = new QuestionForm(questionForms.size() + 1);
        questionForms.add(form);
        questionFormsContainer.getChildren().add(form.root);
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
            StringBuilder raw = new StringBuilder();
            for (QuestionForm form : questionForms) {
                if (!form.isFilled()) {
                    continue;
                }
                if (!raw.isEmpty()) {
                    raw.append(System.lineSeparator());
                }
                raw.append(form.toRawLine());
            }
            if (raw.isEmpty()) {
                throw new IllegalArgumentException("Ajoutez au moins une question complete.");
            }

            String title = "Quiz personnalise - " + currentUser.getUsername();
            String description = "Quiz cree depuis l'interface front-javafx";

            EtatApplication.context().getQuizService().createFullCustomQuiz(
                currentUser,
                title,
                description,
                true,
                raw.toString()
            );
            DialogUtil.showInfo("Quiz cree", "Creation reussie", "Le quiz personnalise est maintenant disponible.");
            RouteurScene.goTo("jeux_quiz.fxml");
        } catch (Exception exception) {
            AlertUtil.showWarning("Creation impossible", "Le quiz ne peut pas etre cree.", exception.getMessage());
        }
    }

    @FXML
    private void cancel() {
        RouteurScene.goTo("jeux_quiz.fxml");
    }

    private String required(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs d'une question complete.");
        }
        return value.trim();
    }

    private final class QuestionForm {
        private final VBox root;
        private final TextArea questionArea;
        private final List<TextField> answerFields = new ArrayList<>();
        private final List<RadioButton> correctButtons = new ArrayList<>();

        private QuestionForm(int number) {
            root = new VBox(10);
            root.getStyleClass().add("big-card");

            javafx.scene.control.Label title = new javafx.scene.control.Label("Question " + number);
            title.getStyleClass().add("section-title");

            questionArea = new TextArea();
            questionArea.setPromptText("Ecrivez votre question ici...");
            questionArea.setPrefRowCount(3);
            questionArea.setWrapText(true);

            ToggleGroup correctGroup = new ToggleGroup();
            root.getChildren().addAll(title, questionArea);
            for (int i = 1; i <= 4; i++) {
                TextField answerField = new TextField();
                answerField.setPromptText("Reponse " + i);
                RadioButton correctButton = new RadioButton("Bonne reponse");
                correctButton.setToggleGroup(correctGroup);
                if (i == 1) {
                    correctButton.setSelected(true);
                }
                answerFields.add(answerField);
                correctButtons.add(correctButton);

                HBox row = new HBox(10, answerField, correctButton);
                HBox.setHgrow(answerField, javafx.scene.layout.Priority.ALWAYS);
                root.getChildren().add(row);
            }
        }

        private boolean isFilled() {
            boolean hasQuestion = questionArea.getText() != null && !questionArea.getText().trim().isEmpty();
            boolean hasAnswer = answerFields.stream().anyMatch(field -> field.getText() != null && !field.getText().trim().isEmpty());
            return hasQuestion || hasAnswer;
        }

        private String toRawLine() {
            StringBuilder raw = new StringBuilder(required(questionArea.getText()));
            for (int i = 0; i < answerFields.size(); i++) {
                raw.append("|").append(required(answerFields.get(i).getText()));
                if (correctButtons.get(i).isSelected()) {
                    raw.append("*");
                }
            }
            return raw.toString();
        }
    }
}
