package com.learneco.app.dao;

import com.learneco.app.model.MiniGame;

import java.util.List;

public interface MiniGameDao {
    List<MiniGame> findActiveForPremium(boolean premium);
}
