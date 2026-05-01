package com.learneco.app.dao;

import com.learneco.app.model.BadgeEnfant;

import java.util.List;

/**
 * Accès aux badges attribués aux profils enfant.
 */
public interface BadgeEnfantDao {
    void assign(long idProfilEnfant, long badgeId);

    List<BadgeEnfant> trouverParEnfant(long idProfilEnfant);

    long compterParEnfant(long idProfilEnfant);
}
