package com.learneco.app.dao;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;

import java.util.Optional;

/**
 * Accès aux comptes parent, enseignant et enfant.
 */
public interface UtilisateurDao {
    Optional<Utilisateur> trouverAdulteParIdentifiants(String nomUtilisateur, String motDePasse, RoleUtilisateur role);

    Optional<Utilisateur> trouverEnfantParIdentifiants(String nomUtilisateur, String motDePasse);

    boolean existeNomUtilisateurAdulte(String nomUtilisateur);

    long creerUtilisateurAdulte(String nomUtilisateur, String motDePasse, RoleUtilisateur role, boolean premium);

    boolean mettreAJourPremium(long userId, boolean premium);

    Optional<Utilisateur> trouverParId(long userId);
}
