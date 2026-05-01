package com.learneco.app.dao;

import com.learneco.app.model.StatisticsSnapshot;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux instantanés statistiques historisés.
 */
public interface StatisticsSnapshotDao {
    long create(StatisticsSnapshot snapshot);

    Optional<StatisticsSnapshot> findLatestByChild(long childProfileId);

    List<StatisticsSnapshot> findByChild(long childProfileId);

    List<StatisticsSnapshot> findForAdultBySelectedChild(long adultUserId, Long selectedChildId);
}
