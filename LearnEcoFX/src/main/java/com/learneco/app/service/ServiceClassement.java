package com.learneco.app.service;

import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.Utilisateur;

import java.util.Comparator;
import java.util.List;

public class ServiceClassement {
    private final ServiceProfilEnfant childProfileService;
    private final ServiceControleAcces accessControlService;

    public ServiceClassement(ServiceProfilEnfant childProfileService, ServiceControleAcces accessControlService) {
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    /**
     * Classement d'un adulte : tous ses enfants, triés par score décroissant.
     * L'enfant sélectionné dans l'interface ne limite pas ce périmètre.
     */
    public List<ProfilEnfant> rankingForAdult(Utilisateur adult) {
        accessControlService.requireAdult(adult);
        return childProfileService.listerParAdulte(adult).stream()
            .sorted(Comparator.comparingInt(ProfilEnfant::getScore).reversed())
            .toList();
    }

    /**
     * Classement d'un enfant : uniquement les profils rattachés au même adulte,
     * afin qu'un enfant ne voie jamais les autres familles.
     */
    public List<ProfilEnfant> rankingForChild(Utilisateur childUser) {
        ProfilEnfant self = childProfileService.exigerParId(childUser.getId());
        return childProfileService.listByAdultOwnerIdSortedByScore(self.getIdAdulteResponsable());
    }

    // -------------------------------------------------------------------------
    // Anciennes signatures conservées pour compatibilité avec les appels existants.
    // -------------------------------------------------------------------------
    /** @deprecated Utiliser {@link #rankingForAdult(Utilisateur)} à la place. */
    @Deprecated
    public List<ProfilEnfant> globalRanking() {
        return childProfileService.listAllActive();
    }

    /** @deprecated Utiliser {@link #rankingForAdult(Utilisateur)} à la place. */
    @Deprecated
    public List<ProfilEnfant> rankingForAdult(Utilisateur adult, Long ignoredSelectedChildId) {
        return rankingForAdult(adult);
    }
}
