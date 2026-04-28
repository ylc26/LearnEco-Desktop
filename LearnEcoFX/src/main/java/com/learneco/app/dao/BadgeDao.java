package com.learneco.app.dao;

import com.learneco.app.model.Badge;

import java.util.List;

public interface BadgeDao {
    long create(Badge badge);

    List<Badge> findActive();
}
