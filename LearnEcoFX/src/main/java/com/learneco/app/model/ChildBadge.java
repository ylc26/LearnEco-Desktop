package com.learneco.app.model;

import java.time.LocalDateTime;

public class ChildBadge {
    private final long childProfileId;
    private final long badgeId;
    private final LocalDateTime awardedAt;

    public ChildBadge(long childProfileId, long badgeId, LocalDateTime awardedAt) {
        this.childProfileId = childProfileId;
        this.badgeId = badgeId;
        this.awardedAt = awardedAt;
    }

    public long getChildProfileId() {
        return childProfileId;
    }

    public long getBadgeId() {
        return badgeId;
    }

    public LocalDateTime getAwardedAt() {
        return awardedAt;
    }
}
