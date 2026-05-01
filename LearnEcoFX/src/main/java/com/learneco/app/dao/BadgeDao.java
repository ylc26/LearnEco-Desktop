package com.learneco.app.dao;

import com.learneco.app.model.Badge;

import java.util.List;

/**
 * Accès aux badges disponibles et aux badges personnalisés.
 */
public interface BadgeDao {
    long create(Badge badge);

    List<Badge> findActive();
}
