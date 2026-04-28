package com.learneco.app.dao;

import com.learneco.app.model.ChildBadge;

import java.util.List;

public interface ChildBadgeDao {
    void assign(long childProfileId, long badgeId);

    List<ChildBadge> findByChild(long childProfileId);

    long countByChild(long childProfileId);
}
