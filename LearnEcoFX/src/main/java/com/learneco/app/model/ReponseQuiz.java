package com.learneco.app.model;

/**
 * Réponse possible d'une question de quiz, avec l'indication de bonne réponse.
 */
public class ReponseQuiz {
    private final long id;
    private final long idQuestion;
    private final String texteReponse;
    private final boolean correcte;
    private final int ordreReponse;

    public ReponseQuiz(long id, long idQuestion, String texteReponse, boolean correcte, int ordreReponse) {
        this.id = id;
        this.idQuestion = idQuestion;
        this.texteReponse = texteReponse;
        this.correcte = correcte;
        this.ordreReponse = ordreReponse;
    }

    public long getId() {
        return id;
    }

    public long getIdQuestion() {
        return idQuestion;
    }

    public String getTexteReponse() {
        return texteReponse;
    }

    public boolean isCorrecte() {
        return correcte;
    }

    public int getOrdreReponse() {
        return ordreReponse;
    }
}
