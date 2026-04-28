package com.learneco.app.service;

import com.learneco.app.dao.ChildProfileDao;
import com.learneco.app.model.ChildProfile;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.InputValidator;
import com.learneco.app.util.PasswordUtil;

import java.util.Comparator;
import java.util.List;

public class ChildProfileService {
    /** Maximum number of children for a non-premium parent. Premium parents have no limit. */
    private static final long STANDARD_PARENT_MAX_CHILDREN = 5;

    private final ChildProfileDao childProfileDao;
    private final AccessControlService accessControlService;

    public ChildProfileService(ChildProfileDao childProfileDao, AccessControlService accessControlService) {
        this.childProfileDao = childProfileDao;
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
     * Returns all active children for a given adult owner ID, sorted by score DESC.
     * Used internally by RankingService for child-scoped ranking (finding siblings).
     */
    public List<ChildProfile> listByAdultOwnerIdSortedByScore(long adultOwnerId) {
        return childProfileDao.findByAdultOwner(adultOwnerId).stream()
            .sorted(Comparator.comparingInt(ChildProfile::getScore).reversed())
            .toList();
    }

    public ChildProfile create(User adult, String displayName, int age, String avatar, String loginUsername, String password) {
        accessControlService.requireAdult(adult);
        validateChildInput(displayName, age, avatar, loginUsername, password);

        // Only non-premium parents are subject to the 5-child limit.
        // Premium parents (and teachers) may have unlimited children.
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
            avatar.trim(),
            "#4CAF50",
            loginUsername.trim(),
            0,
            1,
            true
        );
        long id = childProfileDao.create(profile, PasswordUtil.hash(password));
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
        if (points <= 0) {
            return;
        }
        childProfileDao.addScoreAndRefreshLevel(childId, points);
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
            avatar.trim(),
            themeColor.trim(),
            existing.getLoginUsername(),
            existing.getScore(),
            existing.getLevel(),
            existing.isActive()
        );
        update(adult, updated);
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
}
