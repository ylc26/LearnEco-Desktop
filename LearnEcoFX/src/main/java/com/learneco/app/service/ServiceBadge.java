package com.learneco.app.service;

import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.BadgeEnfantDao;
import com.learneco.app.model.Badge;
import com.learneco.app.model.BadgeEnfant;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.util.CatalogueRessources;
import com.learneco.app.util.ValidateurSaisie;

import java.util.List;

/**
 * Service métier des badges.
 * Il gère les badges personnalisés, l'attribution aux enfants et la consultation des badges gagnés.
 */
public class ServiceBadge {
    private final BadgeDao badgeDao;
    private final BadgeEnfantDao childBadgeDao;
    private final ServiceProfilEnfant childProfileService;
    private final ServiceControleAcces accessControlService;

    public ServiceBadge(BadgeDao badgeDao,
                        BadgeEnfantDao childBadgeDao,
                        ServiceProfilEnfant childProfileService,
                        ServiceControleAcces accessControlService) {
        this.badgeDao = badgeDao;
        this.childBadgeDao = childBadgeDao;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    public long createCustomBadge(Utilisateur adultUser, String nom, String description, String icone, Long missionId) {
        // Les badges personnalisés sont réservés aux adultes premium.
        accessControlService.requireAdult(adultUser);
        accessControlService.exigerPremium(adultUser, "Creation de badge personnalise");
        ValidateurSaisie.requireNonBlank(nom, "Le nom du badge est requis.");
        ValidateurSaisie.requireNonBlank(icone, "L'icone du badge est requise.");
        Badge badge = new Badge(0L, nom.trim(), description == null ? null : description.trim(), CatalogueRessources.normalizeBadgeIconKey(icone),
            adultUser.getId(), missionId, true, true);
        return badgeDao.create(badge);
    }

    public void assignBadge(Utilisateur adultUser, long idProfilEnfant, long badgeId) {
        // Un adulte ne peut attribuer un badge qu'à un enfant qu'il possède.
        accessControlService.requireAdult(adultUser);
        childProfileService.exigerEnfantPossede(adultUser, idProfilEnfant);
        childBadgeDao.assign(idProfilEnfant, badgeId);
    }

    public List<Badge> listBadges() {
        return badgeDao.findActive();
    }

    public List<Badge> listBadgesForChild(long idProfilEnfant) {
        // On récupère d'abord les identifiants gagnés, puis les détails des badges actifs.
        List<Long> childBadgeIds = childBadgeDao.trouverParEnfant(idProfilEnfant).stream()
            .map(BadgeEnfant::getBadgeId)
            .toList();
        return badgeDao.findActive().stream()
            .filter(badge -> childBadgeIds.contains(badge.getId()))
            .toList();
    }

    public List<BadgeEnfant> listChildBadges(long idProfilEnfant) {
        return childBadgeDao.trouverParEnfant(idProfilEnfant);
    }
}
