package com.learneco.app.dao;

import com.learneco.app.model.ProfilEnfant;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux profils enfant et à leurs informations de connexion.
 */
public interface ProfilEnfantDao {
    long create(ProfilEnfant profile, String motDePasse);

    Optional<ProfilEnfant> trouverParId(long id);

    Optional<ProfilEnfant> findByLoginUsername(String identifiantConnexion);

    List<ProfilEnfant> findByAdultOwner(long idAdulteResponsable);

    List<ProfilEnfant> trouverTousActifs();

    long countByAdultOwner(long idAdulteResponsable);

    boolean update(ProfilEnfant profile);

    boolean updateCredentials(long childId, long idAdulteResponsable, String identifiantConnexion, String hashMotDePasse);

    void addScoreAndRefreshLevel(long childId, int deltaScore);

    boolean deleteByIdAndOwner(long id, long idAdulteResponsable);
}
