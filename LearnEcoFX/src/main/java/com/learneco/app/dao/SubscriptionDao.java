package com.learneco.app.dao;

import com.learneco.app.model.Subscription;

import java.util.Optional;

public interface SubscriptionDao {
    void create(long userId, double amount);
    Optional<Subscription> findActiveByUser(long userId);
}
