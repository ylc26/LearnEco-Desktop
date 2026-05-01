package com.learneco.app.model;

/**
 * Question appartenant à un quiz, ordonnée pour l'affichage côté enfant.
 */
public class QuestionQuiz {
    private final long id;
    private final long idQuiz;
    private final String texteQuestion;
    private final int ordreQuestion;

    public QuestionQuiz(long id, long idQuiz, String texteQuestion, int ordreQuestion) {
        this.id = id;
        this.idQuiz = idQuiz;
        this.texteQuestion = texteQuestion;
        this.ordreQuestion = ordreQuestion;
    }

    public long getId() {
        return id;
    }

    public long getIdQuiz() {
        return idQuiz;
    }

    public String getTexteQuestion() {
        return texteQuestion;
    }

    public int getOrdreQuestion() {
        return ordreQuestion;
    }
}
