package com.learneco.app.dao;

import com.learneco.app.model.Mission;

import java.util.List;
import java.util.Optional;

public interface MissionDao {
    Optional<Mission> findById(long id);

    List<Mission> findActiveForPremium(boolean premium);

    long createCustomMission(Mission mission);
}
