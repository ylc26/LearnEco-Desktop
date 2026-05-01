package com.learneco.app.service;

import com.learneco.app.dao.ReponseQuizDao;
import com.learneco.app.dao.TentativeQuizDao;
import com.learneco.app.dao.QuizDao;
import com.learneco.app.dao.QuestionQuizDao;
import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.Quiz;
import com.learneco.app.model.ReponseQuiz;
import com.learneco.app.model.TentativeQuiz;
import com.learneco.app.model.QuestionQuiz;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.ValidateurSaisie;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier des quiz.
 * Il gère la visibilité Standard/Premium, la création de quiz personnalisés,
 * les questions/réponses et l'enregistrement des tentatives enfant.
 */
public class ServiceQuiz {
    private final QuizDao quizDao;
    private final QuestionQuizDao quizQuestionDao;
    private final ReponseQuizDao quizAnswerDao;
    private final TentativeQuizDao quizAttemptDao;
    private final ServiceProfilEnfant childProfileService;
    private final ServiceControleAcces accessControlService;

    public ServiceQuiz(QuizDao quizDao,
                       QuestionQuizDao quizQuestionDao,
                       ReponseQuizDao quizAnswerDao,
                       TentativeQuizDao quizAttemptDao,
                       ServiceProfilEnfant childProfileService,
                       ServiceControleAcces accessControlService) {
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
    public List<Quiz> listerQuizDisponibles(Utilisateur utilisateur) {
        Long creatorUserId;
        if (utilisateur.getRole() == RoleUtilisateur.CHILD) {
            ProfilEnfant childProfile = childProfileService.exigerParId(utilisateur.getId());
            creatorUserId = childProfile.getIdAdulteResponsable();
        } else {
            creatorUserId = utilisateur.getId();
        }
        return quizDao.trouverDisponiblesPourUtilisateur(utilisateur.isPremium(), creatorUserId);
    }

    public List<QuestionQuiz> listerQuestions(long idQuiz) {
        return quizQuestionDao.findByQuiz(idQuiz);
    }

    public List<ReponseQuiz> listerReponses(long idQuestion) {
        return quizAnswerDao.findByQuestion(idQuestion);
    }

    public long creerQuizPersonnalise(Utilisateur adultUser, String titre, String description, boolean premiumQuiz) {
        // La création de quiz personnalisés est une fonctionnalité premium adulte.
        accessControlService.requireAdult(adultUser);
        accessControlService.exigerPremium(adultUser, "Creation de quiz personnalise");
        ValidateurSaisie.requireNonBlank(titre, "Le titre du quiz est requis.");
        Quiz quiz = new Quiz(0L, titre.trim(), description == null ? null : description.trim(), premiumQuiz, adultUser.getId(), true, true);
        return quizDao.creerQuizPersonnalise(quiz);
    }

    /**
     * Crée un quiz complet avec ses questions et réponses.
     * Si une erreur survient, le quiz créé au début est supprimé pour éviter un quiz incomplet.
     *
     * @throws SQLExceptionMetier si la validation ou la persistance échoue.
     */
    public void creerQuizPersonnaliseComplet(Utilisateur adultUser, String titre, String description,
                                     boolean premiumQuiz, String rawQuestions) {
        long idQuiz = creerQuizPersonnalise(adultUser, titre, description, premiumQuiz);
        try {
            analyserEtEnregistrerQuestions(idQuiz, rawQuestions);
        } catch (Exception e) {
            // Annulation : la suppression du quiz supprime aussi ses questions/réponses par cascade.
            try {
                quizDao.supprimerParId(idQuiz);
            } catch (Exception ignored) {
                // On conserve l'erreur d'origine, plus utile pour l'utilisateur.
            }
            if (e instanceof ExceptionMetier be) {
                throw be;
            }
            throw new ExceptionMetier("Erreur lors de l'enregistrement des questions : " + e.getMessage());
        }
    }

    public long ajouterQuestion(long idQuiz, String texteQuestion, int ordreQuestion) {
        ValidateurSaisie.requireNonBlank(texteQuestion, "Le texte de la question est requis.");
        if (ordreQuestion < 1) {
            throw new ExceptionMetier("L'ordre de la question est invalide.");
        }
        return quizQuestionDao.create(new QuestionQuiz(0L, idQuiz, texteQuestion.trim(), ordreQuestion));
    }

    public long ajouterReponse(long idQuestion, String texteReponse, boolean correcte, int ordreReponse) {
        ValidateurSaisie.requireNonBlank(texteReponse, "Le texte de la reponse est requis.");
        if (ordreReponse < 1) {
            throw new ExceptionMetier("L'ordre de la reponse est invalide.");
        }
        return quizAnswerDao.create(new ReponseQuiz(0L, idQuestion, texteReponse.trim(), correcte, ordreReponse));
    }

    /**
     * Enregistre la tentative d'un enfant et ajoute immédiatement les points gagnés.
     * Le classement et les statistiques restent ainsi à jour.
     */
    public long soumettreTentative(Utilisateur childUser, long idQuiz, int score, int scoreMax) {
        if (childUser.getRole() != RoleUtilisateur.CHILD) {
            throw new ExceptionMetier("Seul un enfant peut soumettre une tentative de quiz.");
        }
        if (score < 0 || scoreMax <= 0 || score > scoreMax) {
            throw new ExceptionMetier("Score de quiz invalide.");
        }
        Quiz quiz = quizDao.trouverParId(idQuiz).orElseThrow(() -> new ExceptionMetier("Quiz introuvable."));
        if (quiz.isPremium() && !childUser.isPremium()) {
            throw new ExceptionMetier("Quiz reserve aux comptes Premium.");
        }
        long attemptId = quizAttemptDao.create(
            new TentativeQuiz(0L, idQuiz, childUser.getId(), score, scoreMax, LocalDateTime.now())
        );
        // Met à jour le score enfant immédiatement pour garder classement/statistiques cohérents.
        if (score > 0) {
            childProfileService.ajouterScore(childUser.getId(), score);
        }
        return attemptId;
    }

    public List<TentativeQuiz> listerTentativesParEnfant(long idProfilEnfant) {
        return quizAttemptDao.trouverParEnfant(idProfilEnfant);
    }

    public List<TentativeQuiz> listerTentativesParAdulte(Utilisateur adultUser, Long selectedChildId) {
        accessControlService.requireAdult(adultUser);
        if (selectedChildId != null) {
            childProfileService.exigerEnfantPossede(adultUser, selectedChildId);
        }
        return quizAttemptDao.trouverPourAdulteParEnfantSelectionne(adultUser.getId(), selectedChildId);
    }

    // -------------------------------------------------------------------------
    // Méthodes privées de préparation des questions et réponses.
    // -------------------------------------------------------------------------

    /**
     * Analyse le texte multi-ligne et enregistre les questions/réponses.
     * Format par ligne : "Question|BonneReponse*|Reponse|Reponse|Reponse".
     * La bonne réponse est marquée par une étoile finale.
     */
    private void analyserEtEnregistrerQuestions(long idQuiz, String rawQuestions) {
        if (rawQuestions == null || rawQuestions.trim().isEmpty()) {
            throw new ExceptionMetier(
                "Ajoutez au moins une question. Format : Question|BonneReponse*|Rep2|Rep3|Rep4");
        }
        String[] lines = rawQuestions.split("\\R");
        int ordreQuestion = 1;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] tokens = trimmed.split("\\|");
            if (tokens.length < 3) {
                throw new ExceptionMetier(
                    "Format invalide (minimum 3 segments) : " + trimmed);
            }
            long idQuestion = ajouterQuestion(idQuiz, tokens[0].trim(), ordreQuestion++);
            boolean hasCorrect = false;
            int ordreReponse = 1;
            for (int i = 1; i < tokens.length; i++) {
                String rawAnswer = tokens[i].trim();
                boolean correcte = rawAnswer.endsWith("*");
                String texteReponse = correcte
                    ? rawAnswer.substring(0, rawAnswer.length() - 1).trim()
                    : rawAnswer;
                if (correcte) {
                    hasCorrect = true;
                }
                ajouterReponse(idQuestion, texteReponse, correcte, ordreReponse++);
            }
            if (!hasCorrect) {
                throw new ExceptionMetier(
                    "Chaque question doit avoir une bonne reponse marquee par *.");
            }
        }
        if (ordreQuestion == 1) {
            throw new ExceptionMetier("Ajoutez au moins une question valide.");
        }
    }
}
