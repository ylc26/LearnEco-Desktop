package com.learneco.app.service;

import com.learneco.app.dao.QuizAnswerDao;
import com.learneco.app.dao.QuizAttemptDao;
import com.learneco.app.dao.QuizDao;
import com.learneco.app.dao.QuizQuestionDao;
import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.Quiz;
import com.learneco.app.model.QuizAnswer;
import com.learneco.app.model.QuizAttempt;
import com.learneco.app.model.QuizQuestion;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.InputValidator;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier des quiz.
 * Il gère la visibilité Standard/Premium, la création de quiz personnalisés,
 * les questions/réponses et l'enregistrement des tentatives enfant.
 */
public class QuizService {
    private final QuizDao quizDao;
    private final QuizQuestionDao quizQuestionDao;
    private final QuizAnswerDao quizAnswerDao;
    private final QuizAttemptDao quizAttemptDao;
    private final ChildProfileService childProfileService;
    private final AccessControlService accessControlService;

    public QuizService(QuizDao quizDao,
                       QuizQuestionDao quizQuestionDao,
                       QuizAnswerDao quizAnswerDao,
                       QuizAttemptDao quizAttemptDao,
                       ChildProfileService childProfileService,
                       AccessControlService accessControlService) {
        this.quizDao = quizDao;
        this.quizQuestionDao = quizQuestionDao;
        this.quizAnswerDao = quizAnswerDao;
        this.quizAttemptDao = quizAttemptDao;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    /**
     * Retourne les quiz visibles pour un utilisateur.
     * Un adulte voit ses quiz personnalisés ; un enfant voit ceux créés par son adulte référent.
     */
    public List<Quiz> listAvailableQuizzes(User user) {
        Long creatorUserId;
        if (user.getRole() == UserRole.CHILD) {
            ChildProfile childProfile = childProfileService.requireById(user.getId());
            creatorUserId = childProfile.getAdultOwnerId();
        } else {
            creatorUserId = user.getId();
        }
        return quizDao.findAvailableForUser(user.isPremium(), creatorUserId);
    }

    public List<QuizQuestion> listQuestions(long quizId) {
        return quizQuestionDao.findByQuiz(quizId);
    }

    public List<QuizAnswer> listAnswers(long questionId) {
        return quizAnswerDao.findByQuestion(questionId);
    }

    public long createCustomQuiz(User adultUser, String title, String description, boolean premiumQuiz) {
        // La création de quiz personnalisés est une fonctionnalité premium adulte.
        accessControlService.requireAdult(adultUser);
        accessControlService.requirePremium(adultUser, "Creation de quiz personnalise");
        InputValidator.requireNonBlank(title, "Le titre du quiz est requis.");
        Quiz quiz = new Quiz(0L, title.trim(), description == null ? null : description.trim(), premiumQuiz, adultUser.getId(), true, true);
        return quizDao.createCustomQuiz(quiz);
    }

    /**
     * Crée un quiz complet avec ses questions et réponses.
     * Si une erreur survient, le quiz créé au début est supprimé pour éviter un quiz incomplet.
     *
     * @throws BusinessException si la validation ou la persistance échoue.
     */
    public void createFullCustomQuiz(User adultUser, String title, String description,
                                     boolean premiumQuiz, String rawQuestions) {
        long quizId = createCustomQuiz(adultUser, title, description, premiumQuiz);
        try {
            parseAndPersistQuestions(quizId, rawQuestions);
        } catch (Exception e) {
            // Annulation : la suppression du quiz supprime aussi ses questions/réponses par cascade.
            try {
                quizDao.deleteById(quizId);
            } catch (Exception ignored) {
                // On conserve l'erreur d'origine, plus utile pour l'utilisateur.
            }
            if (e instanceof BusinessException be) {
                throw be;
            }
            throw new BusinessException("Erreur lors de l'enregistrement des questions : " + e.getMessage());
        }
    }

    public long addQuestion(long quizId, String questionText, int questionOrder) {
        InputValidator.requireNonBlank(questionText, "Le texte de la question est requis.");
        if (questionOrder < 1) {
            throw new BusinessException("L'ordre de la question est invalide.");
        }
        return quizQuestionDao.create(new QuizQuestion(0L, quizId, questionText.trim(), questionOrder));
    }

    public long addAnswer(long questionId, String answerText, boolean correct, int answerOrder) {
        InputValidator.requireNonBlank(answerText, "Le texte de la reponse est requis.");
        if (answerOrder < 1) {
            throw new BusinessException("L'ordre de la reponse est invalide.");
        }
        return quizAnswerDao.create(new QuizAnswer(0L, questionId, answerText.trim(), correct, answerOrder));
    }

    /**
     * Enregistre la tentative d'un enfant et ajoute immédiatement les points gagnés.
     * Le classement et les statistiques restent ainsi à jour.
     */
    public long submitAttempt(User childUser, long quizId, int score, int maxScore) {
        if (childUser.getRole() != UserRole.CHILD) {
            throw new BusinessException("Seul un enfant peut soumettre une tentative de quiz.");
        }
        if (score < 0 || maxScore <= 0 || score > maxScore) {
            throw new BusinessException("Score de quiz invalide.");
        }
        Quiz quiz = quizDao.findById(quizId).orElseThrow(() -> new BusinessException("Quiz introuvable."));
        if (quiz.isPremium() && !childUser.isPremium()) {
            throw new BusinessException("Quiz reserve aux comptes Premium.");
        }
        long attemptId = quizAttemptDao.create(
            new QuizAttempt(0L, quizId, childUser.getId(), score, maxScore, LocalDateTime.now())
        );
        // Met à jour le score enfant immédiatement pour garder classement/statistiques cohérents.
        if (score > 0) {
            childProfileService.addScore(childUser.getId(), score);
        }
        return attemptId;
    }

    public List<QuizAttempt> listAttemptsForChild(long childProfileId) {
        return quizAttemptDao.findByChild(childProfileId);
    }

    public List<QuizAttempt> listAttemptsForAdult(User adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.requireOwnedChild(adultUser, selectedChildId);
        }
        return quizAttemptDao.findForAdultBySelectedChild(adultUser.getId(), selectedChildId);
    }

    // -------------------------------------------------------------------------
    // Méthodes privées de préparation des questions et réponses.
    // -------------------------------------------------------------------------

    /**
     * Analyse le texte multi-ligne et enregistre les questions/réponses.
     * Format par ligne : "Question|BonneReponse*|Reponse|Reponse|Reponse".
     * La bonne réponse est marquée par une étoile finale.
     */
    private void parseAndPersistQuestions(long quizId, String rawQuestions) {
        if (rawQuestions == null || rawQuestions.trim().isEmpty()) {
            throw new BusinessException(
                "Ajoutez au moins une question. Format : Question|BonneReponse*|Rep2|Rep3|Rep4");
        }
        String[] lines = rawQuestions.split("\\R");
        int questionOrder = 1;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] tokens = trimmed.split("\\|");
            if (tokens.length < 3) {
                throw new BusinessException(
                    "Format invalide (minimum 3 segments) : " + trimmed);
            }
            long questionId = addQuestion(quizId, tokens[0].trim(), questionOrder++);
            boolean hasCorrect = false;
            int answerOrder = 1;
            for (int i = 1; i < tokens.length; i++) {
                String rawAnswer = tokens[i].trim();
                boolean correct = rawAnswer.endsWith("*");
                String answerText = correct
                    ? rawAnswer.substring(0, rawAnswer.length() - 1).trim()
                    : rawAnswer;
                if (correct) {
                    hasCorrect = true;
                }
                addAnswer(questionId, answerText, correct, answerOrder++);
            }
            if (!hasCorrect) {
                throw new BusinessException(
                    "Chaque question doit avoir une bonne reponse marquee par *.");
            }
        }
        if (questionOrder == 1) {
            throw new BusinessException("Ajoutez au moins une question valide.");
        }
    }
}
