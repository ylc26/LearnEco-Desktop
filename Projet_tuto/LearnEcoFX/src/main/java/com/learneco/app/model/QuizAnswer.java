package com.learneco.app.model;

public class QuizAnswer {
    private final long id;
    private final long questionId;
    private final String answerText;
    private final boolean correct;
    private final int answerOrder;

    public QuizAnswer(long id, long questionId, String answerText, boolean correct, int answerOrder) {
        this.id = id;
        this.questionId = questionId;
        this.answerText = answerText;
        this.correct = correct;
        this.answerOrder = answerOrder;
    }

    public long getId() {
        return id;
    }

    public long getQuestionId() {
        return questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getAnswerOrder() {
        return answerOrder;
    }
}
