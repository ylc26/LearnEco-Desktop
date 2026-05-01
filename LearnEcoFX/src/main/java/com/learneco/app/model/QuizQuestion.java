package com.learneco.app.model;

/**
 * Question appartenant à un quiz, ordonnée pour l'affichage côté enfant.
 */
public class QuizQuestion {
    private final long id;
    private final long quizId;
    private final String questionText;
    private final int questionOrder;

    public QuizQuestion(long id, long quizId, String questionText, int questionOrder) {
        this.id = id;
        this.quizId = quizId;
        this.questionText = questionText;
        this.questionOrder = questionOrder;
    }

    public long getId() {
        return id;
    }

    public long getQuizId() {
        return quizId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getQuestionOrder() {
        return questionOrder;
    }
}
