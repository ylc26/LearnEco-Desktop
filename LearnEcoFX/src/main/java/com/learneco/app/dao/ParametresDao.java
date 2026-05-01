package com.learneco.app.dao;

import com.learneco.app.model.Parametres;
import com.learneco.app.model.enums.TypeProprietaireParametres;

import java.util.Optional;

/**
 * Accès aux préférences utilisateur et enfant.
 */
public interface ParametresDao {
    Optional<Parametres> findByOwner(TypeProprietaireParametres typeProprietaire, long idProprietaire);

    void upsert(Parametres settings);
}
