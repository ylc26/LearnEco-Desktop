package com.learneco.app.dao;

import com.learneco.app.model.ActivityEvent;

import java.util.List;

public interface ActivityLogDao {
    /**
     * Returns all activity events for a child (mission validations + quiz completions),
     * ordered by date descending.
     */
    List<ActivityEvent> findByChild(long childProfileId);
}
