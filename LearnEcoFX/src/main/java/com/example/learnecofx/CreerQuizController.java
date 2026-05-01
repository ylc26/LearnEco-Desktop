package com.example.learnecofx;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.UtilitaireAlerte;
import com.learneco.app.util.UtilitaireDialogue;
import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller du formulaire de création de quiz personnalisé.
 * Réservé aux adultes premium. L'utilisateur peut ajouter autant de questions
 * qu'il veut, chacune avec 4 réponses possibles et une case radio pour indiquer
 * quelle réponse est correcte.
 *
 * Chaque question est représentée par un objet interne QuestionForm,
 * qui construit sa propre interface graphique (VBox) et sait se sérialiser
 * en ligne de texte formatée pour le service de création de quiz.
 */
public class CreerQuizController {

    // Conteneur vertical où on ajoute les formulaires de questions dynamiquement
    @FXML private VBox questionFormsContainer;

    private Utilisateur utilisateurCourant;

    // Liste des formulaires de questions ajoutés par l'utilisateur
    private final List<QuestionForm> questionForms = new ArrayList<>();

    /**
     * Initialisation : on charge l'utilisateur et on ajoute une première question
     * vide automatiquement pour que l'utilisateur ne parte pas d'un formulaire vide.
     */
    @FXML
    public void initialize() {
        try {
            utilisateurCourant = EtatApplication.requireUser();
            ajouterQuestion(); // on commence avec une question vide
        } catch (Exception exception) {
            EtatApplication.deconnecter();
            RouteurScene.goTo("connexion.fxml");
        }
    }

    /**
     * Bouton "+ Ajouter une question" : ajoute un nouveau formulaire de question
     * en bas de la liste. Le numéro de question est calculé à partir de la taille actuelle.
     */
    @FXML
    private void ajouterQuestion() {
        QuestionForm form = new QuestionForm(questionForms.size() + 1);
        questionForms.add(form);
        questionFormsContainer.getChildren().add(form.racine);
    }

    /**
     * Bouton "Créer le quiz" : collecte les données de tous les formulaires remplis,
     * les convertit en texte formaté, et appelle le service pour créer le quiz en BDD.
     * Les formulaires partiellement remplis sont ignorés (isFilled() = false).
     */
    @FXML
    private void createQuiz() {
        // Vérifications de sécurité : seul un adulte premium peut créer un quiz
        if (utilisateurCourant.getRole() == RoleUtilisateur.CHILD) {
            UtilitaireAlerte.showWarning("Action reservee", "Creation non autorisee.", "Seul un adulte peut creer un quiz.");
            return;
        }
        if (!utilisateurCourant.isPremium()) {
            UtilitaireAlerte.showWarning("Premium requis", "Creation reservee au premium.", "Activez premium pour creer un quiz personnalise.");
            return;
        }
        try {
            // On construit la chaîne de texte brute : une ligne par question
            // Format : "question|réponse1|réponse2|réponse3*|réponse4" (l'étoile = bonne réponse)
            StringBuilder raw = new StringBuilder();
            for (QuestionForm form : questionForms) {
                if (!form.isFilled()) {
                    continue; // on ignore les questions laissées vides
                }
                if (!raw.isEmpty()) {
                    raw.append(System.lineSeparator());
                }
                raw.append(form.toRawLine());
            }
            if (raw.isEmpty()) {
                throw new IllegalArgumentException("Ajoutez au moins une question complete.");
            }

            String titre = "Quiz personnalise - " + utilisateurCourant.getNomUtilisateur();
            String description = "Quiz cree depuis l'interface front-javafx";

            EtatApplication.context().getQuizService().creerQuizPersonnaliseComplet(
                utilisateurCourant,
                titre,
                description,
                true, // le quiz est premium
                raw.toString()
            );
            UtilitaireDialogue.showInfo("Quiz cree", "Creation reussie", "Le quiz personnalise est maintenant disponible.");
            RouteurScene.goTo("jeux_quiz.fxml");
        } catch (Exception exception) {
            UtilitaireAlerte.showWarning("Creation impossible", "Le quiz ne peut pas etre cree.", exception.getMessage());
        }
    }

    @FXML private void annuler() { RouteurScene.goTo("jeux_quiz.fxml"); }

    // Vérifie qu'une valeur n'est pas vide, sinon lance une exception explicite
    private String required(String valeur) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs d'une question complete.");
        }
        return valeur.trim();
    }

    /**
     * Classe interne représentant un formulaire de question.
     * Elle construit sa propre interface graphique dans un VBox,
     * et fournit des méthodes pour savoir si elle est remplie
     * et pour se sérialiser en ligne de texte formatée.
     *
     * On utilise une inner class (non statique) car elle a besoin d'accéder
     * à la méthode required() du controller parent.
     */
    private final class QuestionForm {

        // Le conteneur graphique de ce formulaire (ajouté dans questionFormsContainer)
        private final VBox racine;

        // Zone de texte pour saisir la question
        private final TextArea questionArea;

        // Les 4 champs de saisie pour les réponses possibles
        private final List<TextField> answerFields = new ArrayList<>();

        // Les 4 boutons radio pour indiquer quelle réponse est correcte
        // Un seul peut être sélectionné à la fois (ToggleGroup)
        private final List<RadioButton> correctButtons = new ArrayList<>();

        /**
         * Constructeur : crée toute l'interface graphique du formulaire de question.
         * @param number le numéro de la question (affiché dans le titre)
         */
        private QuestionForm(int number) {
            racine = new VBox(10);
            racine.getStyleClass().add("big-card");

            javafx.scene.control.Label titre = new javafx.scene.control.Label("Question " + number);
            titre.getStyleClass().add("section-title");

            questionArea = new TextArea();
            questionArea.setPromptText("Ecrivez votre question ici...");
            questionArea.setPrefRowCount(3);
            questionArea.setWrapText(true);

            // Un seul RadioButton peut être sélectionné à la fois dans le groupe
            ToggleGroup correctGroup = new ToggleGroup();
            racine.getChildren().addAll(titre, questionArea);

            // On crée 4 lignes : champ texte réponse + radio "Bonne réponse"
            for (int i = 1; i <= 4; i++) {
                TextField answerField = new TextField();
                answerField.setPromptText("Reponse " + i);
                RadioButton correctButton = new RadioButton("Bonne reponse");
                correctButton.setToggleGroup(correctGroup);
                if (i == 1) {
                    correctButton.setSelected(true); // la première réponse est correcte par défaut
                }
                answerFields.add(answerField);
                correctButtons.add(correctButton);

                HBox row = new HBox(10, answerField, correctButton);
                HBox.setHgrow(answerField, javafx.scene.layout.Priority.ALWAYS);
                racine.getChildren().add(row);
            }
        }

        /**
         * Vérifie si le formulaire est assez rempli pour être inclus dans le quiz.
         * On accepte si au moins la question OU une réponse est remplie
         * (la validation complète sera faite par toRawLine()).
         */
        private boolean isFilled() {
            boolean hasQuestion = questionArea.getText() != null && !questionArea.getText().trim().isEmpty();
            boolean hasAnswer = answerFields.stream().anyMatch(field -> field.getText() != null && !field.getText().trim().isEmpty());
            return hasQuestion || hasAnswer;
        }

        /**
         * Sérialise la question en une ligne de texte formatée pour le service.
         * Format : "texte_question|réponse1|réponse2|réponse3*|réponse4"
         * L'astérisque (*) est ajouté après la réponse correcte.
         */
        private String toRawLine() {
            StringBuilder raw = new StringBuilder(required(questionArea.getText()));
            for (int i = 0; i < answerFields.size(); i++) {
                raw.append("|").append(required(answerFields.get(i).getText()));
                if (correctButtons.get(i).isSelected()) {
                    raw.append("*"); // marque la bonne réponse
                }
            }
            return raw.toString();
        }
    }
}
