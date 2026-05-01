package com.learneco.app.dao;

import com.learneco.app.model.EvenementActivite;

import java.util.List;

public interface JournalActiviteDao {
    /**
     * Retourne tous les événements d'activité d'un enfant
     * (missions validées, quiz terminés et mini-jeux joués), du plus récent au plus ancien.
     */
    List<EvenementActivite> trouverParEnfant(long idProfilEnfant);
}
