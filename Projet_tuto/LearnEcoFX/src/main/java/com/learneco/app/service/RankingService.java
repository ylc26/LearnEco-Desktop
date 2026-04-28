package com.learneco.app.service;

import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;

import java.util.Comparator;
import java.util.List;

public class RankingService {
    private final ChildProfileService childProfileService;
    private final AccessControlService accessControlService;

    public RankingService(ChildProfileService childProfileService, AccessControlService accessControlService) {
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    /**
     * Ranking for an adult user: ALL their own children sorted by score DESC.
     * The selected child (childSelector) has no effect on the ranking scope —
     * adults always see the full ranking of their children.
     */
    public List<ChildProfile> rankingForAdult(User adult) {
        accessControlService.requireAdult(adult);
        return childProfileService.listByAdult(adult).stream()
            .sorted(Comparator.comparingInt(ChildProfile::getScore).reversed())
            .toList();
    }

    /**
     * Ranking for a child user: ONLY siblings (children belonging to the same adult),
     * sorted by score DESC. Children never see children from other families.
     */
    public List<ChildProfile> rankingForChild(User childUser) {
        ChildProfile self = childProfileService.requireById(childUser.getId());
        return childProfileService.listByAdultOwnerIdSortedByScore(self.getAdultOwnerId());
    }

    // -------------------------------------------------------------------------
    // Deprecated — kept for any legacy call sites; delegates to the correct method
    // -------------------------------------------------------------------------
    /** @deprecated Use {@link #rankingForAdult(User)} instead. */
    @Deprecated
    public List<ChildProfile> globalRanking() {
        return childProfileService.listAllActive();
    }

    /** @deprecated Use {@link #rankingForAdult(User)} instead. */
    @Deprecated
    public List<ChildProfile> rankingForAdult(User adult, Long ignoredSelectedChildId) {
        return rankingForAdult(adult);
    }
}
