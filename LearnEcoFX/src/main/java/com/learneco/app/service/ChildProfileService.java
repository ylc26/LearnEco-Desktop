package com.learneco.app.service;

import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.ChildBadgeDao;
import com.learneco.app.dao.ChildProfileDao;
import com.learneco.app.model.Badge;
import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.AssetCatalog;
import com.learneco.app.util.InputValidator;
import com.learneco.app.util.PasswordUtil;

import java.util.Comparator;
import java.util.List;

/**
 * Service métier des profils enfant.
 * Il gère la création, la limite Standard/Premium, le score, le niveau et les badges automatiques.
 */
public class ChildProfileService {
    /** Nombre maximum d'enfants pour un parent non premium. Les parents premium n'ont pas de limite. */
    public static final long STANDARD_PARENT_MAX_CHILDREN = 1;
    // Chaque palier de 100 points fait monter l'enfant d'un niveau.
    private static final int POINTS_PER_LEVEL = 100;
    // Niveaux qui déclenchent automatiquement l'attribution d'un badge.
    private static final List<Integer> LEVEL_BADGE_THRESHOLDS = List.of(1, 5, 10, 20);

    private final ChildProfileDao childProfileDao;
    private final BadgeDao badgeDao;
    private final ChildBadgeDao childBadgeDao;
    private final AccessControlService accessControlService;

    public ChildProfileService(ChildProfileDao childProfileDao,
                               BadgeDao badgeDao,
                               ChildBadgeDao childBadgeDao,
                               AccessControlService accessControlService) {
        this.childProfileDao = childProfileDao;
        this.badgeDao = badgeDao;
        this.childBadgeDao = childBadgeDao;
        this.accessControlService = accessControlService;
    }

    public List<ChildProfile> listByAdult(User adult) {
        accessControlService.requireAdult(adult);
        return childProfileDao.findByAdultOwner(adult.getId());
    }

    public List<ChildProfile> listAllActive() {
        return childProfileDao.findAllActive();
    }

    /**
     * Retourne les enfants actifs d'un adulte, triés par score décroissant.
     * Utilisé par le classement pour comparer les enfants d'un même adulte.
     */
    public List<ChildProfile> listByAdultOwnerIdSortedByScore(long adultOwnerId) {
        return childProfileDao.findByAdultOwner(adultOwnerId).stream()
            .sorted(Comparator.comparingInt(ChildProfile::getScore).reversed())
            .toList();
    }

    public ChildProfile create(User adult, String displayName, int age, String avatar, String loginUsername, String password) {
        accessControlService.requireAdult(adult);
        validateChildInput(displayName, age, avatar, loginUsername, password);

        // Seuls les parents standard sont limités à un enfant.
        // Les parents premium et les enseignants peuvent créer plusieurs profils.
        if (adult.getRole() == UserRole.PARENT && !adult.isPremium()) {
            long current = childProfileDao.countByAdultOwner(adult.getId());
            if (current >= STANDARD_PARENT_MAX_CHILDREN) {
                throw new BusinessException(
                    "Un parent Standard ne peut pas avoir plus de " + STANDARD_PARENT_MAX_CHILDREN
                    + " profils enfant. Passez en Premium pour en ajouter davantage.");
            }
        }

        if (childProfileDao.findByLoginUsername(loginUsername.trim()).isPresent()) {
            throw new BusinessException("Ce nom de connexion enfant est deja utilise.");
        }

        ChildProfile profile = new ChildProfile(
            0L,
            adult.getId(),
            displayName.trim(),
            age,
            AssetCatalog.normalizeAvatarKey(avatar),
            "#4CAF50",
            loginUsername.trim(),
            0,
            1,
            true
        );
        long id = childProfileDao.create(profile, PasswordUtil.hash(password));
        unlockLevelBadges(id);
        return new ChildProfile(id, profile.getAdultOwnerId(), profile.getDisplayName(), profile.getAge(),
            profile.getAvatar(), profile.getThemeColor(), profile.getLoginUsername(), profile.getScore(), profile.getLevel(), profile.isActive());
    }

    public void update(User adult, ChildProfile profile) {
        accessControlService.requireAdult(adult);
        if (profile.getAdultOwnerId() != adult.getId()) {
            throw new BusinessException("Vous ne pouvez modifier que vos propres profils enfant.");
        }
        validateChildInput(profile.getDisplayName(), profile.getAge(), profile.getAvatar(), profile.getLoginUsername(), "ok");
        boolean ok = childProfileDao.update(profile);
        if (!ok) {
            throw new BusinessException("Profil enfant introuvable ou non modifiable.");
        }
    }

    public void delete(User adult, long childId) {
        accessControlService.requireAdult(adult);
        boolean deleted = childProfileDao.deleteByIdAndOwner(childId, adult.getId());
        if (!deleted) {
            throw new BusinessException("Profil enfant introuvable ou deja supprime.");
        }
    }

    public ChildProfile requireOwnedChild(User adult, long childId) {
        accessControlService.requireAdult(adult);
        return childProfileDao.findById(childId)
            .filter(c -> c.getAdultOwnerId() == adult.getId())
            .orElseThrow(() -> new BusinessException("Profil enfant invalide pour ce compte."));
    }

    public ChildProfile requireById(long childId) {
        return childProfileDao.findById(childId)
            .orElseThrow(() -> new BusinessException("Profil enfant introuvable."));
    }

    public void addScore(long childId, int points) {
        // Les scores nuls ou négatifs ne doivent pas modifier la progression.
        if (points <= 0) {
            return;
        }
        // Le DAO met à jour le score et recalcule le niveau dans la même opération.
        childProfileDao.addScoreAndRefreshLevel(childId, points);
        unlockLevelBadges(childId);
    }

    // Réapplique les badges de niveau, utile quand les statistiques sont consultées.
    public void synchronizeLevelBadges(long childId) {
        unlockLevelBadges(childId);
    }

    // Formule unique de conversion score -> niveau.
    public static int levelForScore(int score) {
        return (Math.max(score, 0) / POINTS_PER_LEVEL) + 1;
    }

    public void personalizeChild(User adult, long childId, String avatar, String themeColor) {
        accessControlService.requireAdult(adult);
        accessControlService.requirePremium(adult, "Personnalisation enfant");
        InputValidator.requireNonBlank(avatar, "L'avatar est requis.");
        InputValidator.requireNonBlank(themeColor, "La couleur de theme est requise.");
        ChildProfile existing = requireOwnedChild(adult, childId);
        ChildProfile updated = new ChildProfile(
            existing.getId(),
            existing.getAdultOwnerId(),
            existing.getDisplayName(),
            existing.getAge(),
            AssetCatalog.normalizeAvatarKey(avatar),
            AssetCatalog.themeColorByHex(themeColor).hex(),
            existing.getLoginUsername(),
            existing.getScore(),
            existing.getLevel(),
            existing.isActive()
        );
        update(adult, updated);
    }

    public void updateChildCredentials(User adult, long childId, String loginUsername, String password) {
        accessControlService.requireAdult(adult);
        ChildProfile existing = requireOwnedChild(adult, childId);
        InputValidator.requireNonBlank(loginUsername, "L'identifiant enfant est requis.");
        InputValidator.requireNonBlank(password, "Le mot de passe enfant est requis.");

        String normalizedLogin = loginUsername.trim();
        childProfileDao.findByLoginUsername(normalizedLogin)
            .filter(other -> other.getId() != existing.getId())
            .ifPresent(other -> {
                throw new BusinessException("Ce nom de connexion enfant est deja utilise.");
            });

        boolean ok = childProfileDao.updateCredentials(
            existing.getId(),
            adult.getId(),
            normalizedLogin,
            PasswordUtil.hash(password)
        );
        if (!ok) {
            throw new BusinessException("Identifiants enfant non modifiables.");
        }
    }

    private void validateChildInput(String displayName, int age, String avatar, String loginUsername, String password) {
        InputValidator.requireNonBlank(displayName, "Le prenom de l'enfant est requis.");
        InputValidator.requireNonBlank(avatar, "L'avatar est requis.");
        InputValidator.requireNonBlank(loginUsername, "Le login enfant est requis.");
        InputValidator.requireNonBlank(password, "Le mot de passe enfant est requis.");
        if (age < 6 || age > 18) {
            throw new BusinessException("L'age de l'enfant doit etre entre 6 et 18 ans.");
        }
    }

    private void unlockLevelBadges(long childId) {
        // Parcourt tous les seuils atteints et attribue les badges manquants.
        ChildProfile child = requireById(childId);
        for (int threshold : LEVEL_BADGE_THRESHOLDS) {
            if (child.getLevel() >= threshold) {
                childBadgeDao.assign(childId, levelBadgeId(threshold));
            }
        }
    }

    private long levelBadgeId(int level) {
        // Réutilise le badge existant ou le crée si la base ne le contient pas encore.
        String name = "Badge niveau " + level;
        return badgeDao.findActive().stream()
            .filter(badge -> name.equalsIgnoreCase(badge.getName()))
            .map(Badge::getId)
            .findFirst()
            .orElseGet(() -> badgeDao.create(new Badge(
                0L,
                name,
                "Debloque automatiquement au niveau " + level + ".",
                iconForLevel(level),
                null,
                null,
                false,
                true
            )));
    }

    private String iconForLevel(int level) {
        return switch (level) {
            case 1 -> "badge_seed";
            case 5 -> "badge_star";
            case 10 -> "badge_medal";
            case 20 -> "badge_trophy";
            default -> "badge_trophy";
        };
    }
}
