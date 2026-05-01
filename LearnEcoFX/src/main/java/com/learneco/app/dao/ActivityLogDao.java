package com.learneco.app.dao;

import com.learneco.app.model.ActivityEvent;

import java.util.List;

public interface ActivityLogDao {
    /**
     * Retourne tous les événements d'activité d'un enfant
     * (missions validées, quiz terminés et mini-jeux joués), du plus récent au plus ancien.
     */
    List<ActivityEvent> findByChild(long childProfileId);
}
