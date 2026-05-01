package com.learneco.app.model;

import com.learneco.app.model.enums.SubscriptionStatus;

import java.time.LocalDateTime;

/**
 * Abonnement premium simulé, lié à un utilisateur parent ou enseignant.
 */
public class Subscription {
    private final long id;
    private final long userId;
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;
    private final double amount;
    private final SubscriptionStatus status;

    public Subscription(long id, long userId, LocalDateTime startDate, LocalDateTime endDate,
                        double amount, SubscriptionStatus status) {
        this.id = id;
        this.userId = userId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.amount = amount;
        this.status = status;
    }

    public long getId() { return id; }
    public long getUserId() { return userId; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public double getAmount() { return amount; }
    public SubscriptionStatus getStatus() { return status; }
}
