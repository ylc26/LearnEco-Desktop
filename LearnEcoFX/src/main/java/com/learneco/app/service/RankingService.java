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
     * Classement d'un adulte : tous ses enfants, triés par score décroissant.
     * L'enfant sélectionné dans l'interface ne limite pas ce périmètre.
     */
    public List<ChildProfile> rankingForAdult(User adult) {
        accessControlService.requireAdult(adult);
        return childProfileService.listByAdult(adult).stream()
            .sorted(Comparator.comparingInt(ChildProfile::getScore).reversed())
            .toList();
    }

    /**
     * Classement d'un enfant : uniquement les profils rattachés au même adulte,
     * afin qu'un enfant ne voie jamais les autres familles.
     */
    public List<ChildProfile> rankingForChild(User childUser) {
        ChildProfile self = childProfileService.requireById(childUser.getId());
        return childProfileService.listByAdultOwnerIdSortedByScore(self.getAdultOwnerId());
    }

    // -------------------------------------------------------------------------
    // Anciennes signatures conservées pour compatibilité avec les appels existants.
    // -------------------------------------------------------------------------
    /** @deprecated Utiliser {@link #rankingForAdult(User)} à la place. */
    @Deprecated
    public List<ChildProfile> globalRanking() {
        return childProfileService.listAllActive();
    }

    /** @deprecated Utiliser {@link #rankingForAdult(User)} à la place. */
    @Deprecated
    public List<ChildProfile> rankingForAdult(User adult, Long ignoredSelectedChildId) {
        return rankingForAdult(adult);
    }
}
