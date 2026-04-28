package com.learneco.app.dao;

import com.learneco.app.model.QuizAttempt;

import java.util.List;

public interface QuizAttemptDao {
    long create(QuizAttempt attempt);

    List<QuizAttempt> findByChild(long childProfileId);

    List<QuizAttempt> findForAdultBySelectedChild(long adultUserId, Long selectedChildId);

    long countByChild(long childProfileId);
}
