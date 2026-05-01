package com.learneco.app.service;

import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.ChildBadgeDao;
import com.learneco.app.model.Badge;
import com.learneco.app.model.ChildBadge;
import com.learneco.app.model.User;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.InputValidator;

import java.util.List;

/**
 * Service métier des badges.
 * Il gère les badges personnalisés, l'attribution aux enfants et la consultation des badges gagnés.
 */
public class BadgeService {
    private final BadgeDao badgeDao;
    private final ChildBadgeDao childBadgeDao;
    private final ChildProfileService childProfileService;
    private final AccessControlService accessControlService;

    public BadgeService(BadgeDao badgeDao,
                        ChildBadgeDao childBadgeDao,
                        ChildProfileService childProfileService,
                        AccessControlService accessControlService) {
        this.badgeDao = badgeDao;
        this.childBadgeDao = childBadgeDao;
        this.childProfileService = childProfileService;
        this.accessControlService = accessControlService;
    }

    public long createCustomBadge(User adultUser, String name, String description, String icon, Long missionId) {
        // Les badges personnalisés sont réservés aux adultes premium.
        accessControlService.requireAdult(adultUser);
        accessControlService.requirePremium(adultUser, "Creation de badge personnalise");
        InputValidator.requireNonBlank(name, "Le nom du badge est requis.");
        InputValidator.requireNonBlank(icon, "L'icone du badge est requise.");
        Badge badge = new Badge(0L, name.trim(), description == null ? null : description.trim(), AssetCatalog.normalizeBadgeIconKey(icon),
            adultUser.getId(), missionId, true, true);
        return badgeDao.create(badge);
    }

    public void assignBadge(User adultUser, long childProfileId, long badgeId) {
        // Un adulte ne peut attribuer un badge qu'à un enfant qu'il possède.
        accessControlService.requireAdult(adultUser);
        childProfileService.requireOwnedChild(adultUser, childProfileId);
        childBadgeDao.assign(childProfileId, badgeId);
    }

    public List<Badge> listBadges() {
        return badgeDao.findActive();
    }

    public List<Badge> listBadgesForChild(long childProfileId) {
        // On récupère d'abord les identifiants gagnés, puis les détails des badges actifs.
        List<Long> childBadgeIds = childBadgeDao.findByChild(childProfileId).stream()
            .map(ChildBadge::getBadgeId)
            .toList();
        return badgeDao.findActive().stream()
            .filter(badge -> childBadgeIds.contains(badge.getId()))
            .toList();
    }

    public List<ChildBadge> listChildBadges(long childProfileId) {
        return childBadgeDao.findByChild(childProfileId);
    }
}
