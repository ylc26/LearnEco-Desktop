package com.learneco.app.service;

import com.learneco.app.dao.MiniGameDao;
import com.learneco.app.model.MiniGame;
import com.learneco.app.model.User;

import java.util.List;

public class MiniGameService {
    private final MiniGameDao miniGameDao;

    public MiniGameService(MiniGameDao miniGameDao) {
        this.miniGameDao = miniGameDao;
    }

    public List<MiniGame> listAvailableGames(User user) {
        return miniGameDao.findActiveForPremium(user.isPremium());
    }
}
