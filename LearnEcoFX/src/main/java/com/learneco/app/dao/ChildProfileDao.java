package com.learneco.app.dao;

import com.learneco.app.model.ChildProfile;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux profils enfant et à leurs informations de connexion.
 */
public interface ChildProfileDao {
    long create(ChildProfile profile, String password);

    Optional<ChildProfile> findById(long id);

    Optional<ChildProfile> findByLoginUsername(String loginUsername);

    List<ChildProfile> findByAdultOwner(long adultOwnerId);

    List<ChildProfile> findAllActive();

    long countByAdultOwner(long adultOwnerId);

    boolean update(ChildProfile profile);

    boolean updateCredentials(long childId, long adultOwnerId, String loginUsername, String passwordHash);

    void addScoreAndRefreshLevel(long childId, int deltaScore);

    boolean deleteByIdAndOwner(long id, long adultOwnerId);
}
