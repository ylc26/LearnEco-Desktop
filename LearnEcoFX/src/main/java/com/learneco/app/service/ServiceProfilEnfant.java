package com.learneco.app.service;

import com.learneco.app.dao.BadgeDao;
import com.learneco.app.dao.BadgeEnfantDao;
import com.learneco.app.dao.ProfilEnfantDao;
import com.learneco.app.model.Badge;
import com.learneco.app.model.ProfilEnfant;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.CatalogueRessources;
import com.learneco.app.util.ValidateurSaisie;
import com.learneco.app.util.UtilitaireMotDePasse;

import java.util.Comparator;
import java.util.List;

/**
 * Service métier des profils enfant.
 * Il gère la création, la limite Standard/Premium, le score, le niveau et les badges automatiques.
 */
public class ServiceProfilEnfant {
    /** Nombre maximum d'enfants pour un parent non premium. Les parents premium n'ont pas de limite. */
    public static final long STANDARD_PARENT_MAX_CHILDREN = 1;
    // Chaque palier de 100 points fait monter l'enfant d'un niveau.
    private static final int POINTS_PER_LEVEL = 100;
    // Niveaux qui déclenchent automatiquement l'attribution d'un badge.
    private static final List<Integer> LEVEL_BADGE_THRESHOLDS = List.of(1, 5, 10, 20);

    private final ProfilEnfantDao childProfileDao;
    private final BadgeDao badgeDao;
    private final BadgeEnfantDao childBadgeDao;
    private final ServiceControleAcces accessControlService;

    public ServiceProfilEnfant(ProfilEnfantDao childProfileDao,
                               BadgeDao badgeDao,
                               BadgeEnfantDao childBadgeDao,
                               ServiceControleAcces accessControlService) {
        this.childProfileDao = childProfileDao;
        this.badgeDao = badgeDao;
        this.childBadgeDao = childBadgeDao;
        this.accessControlService = accessControlService;
    }

    public List<ProfilEnfant> listerParAdulte(Utilisateur adult) {
        accessControlService.requireAdult(adult);
        return childProfileDao.findByAdultOwner(adult.getId());
    }

    public List<ProfilEnfant> listAllActive() {
        return childProfileDao.trouverTousActifs();
    }

    /**
     * Retourne les enfants actifs d'un adulte, triés par score décroissant.
     * Utilisé par le classement pour comparer les enfants d'un même adulte.
     */
    public List<ProfilEnfant> listByAdultOwnerIdSortedByScore(long idAdulteResponsable) {
        return childProfileDao.findByAdultOwner(idAdulteResponsable).stream()
            .sorted(Comparator.comparingInt(ProfilEnfant::getScore).reversed())
            .toList();
    }

    public ProfilEnfant create(Utilisateur adult, String nomAffiche, int age, String avatar, String identifiantConnexion, String motDePasse) {
        accessControlService.requireAdult(adult);
        validateChildInput(nomAffiche, age, avatar, identifiantConnexion, motDePasse);

        // Seuls les parents standard sont limités à un enfant.
        // Les parents premium et les enseignants peuvent créer plusieurs profils.
        if (adult.getRole() == RoleUtilisateur.PARENT && !adult.isPremium()) {
            long current = childProfileDao.countByAdultOwner(adult.getId());
            if (current >= STANDARD_PARENT_MAX_CHILDREN) {
                throw new ExceptionMetier(
                    "Un parent Standard ne peut pas avoir plus de " + STANDARD_PARENT_MAX_CHILDREN
                    + " profils enfant. Passez en Premium pour en ajouter davantage.");
            }
        }

        if (childProfileDao.findByLoginUsername(identifiantConnexion.trim()).isPresent()) {
            throw new ExceptionMetier("Ce nom de connexion enfant est deja utilise.");
        }

        ProfilEnfant profile = new ProfilEnfant(
            0L,
            adult.getId(),
            nomAffiche.trim(),
            age,
            CatalogueRessources.normalizeAvatarKey(avatar),
            "#4CAF50",
            identifiantConnexion.trim(),
            0,
            1,
            true
        );
        long id = childProfileDao.create(profile, UtilitaireMotDePasse.hash(motDePasse));
        unlockLevelBadges(id);
        return new ProfilEnfant(id, profile.getIdAdulteResponsable(), profile.getNomAffiche(), profile.getAge(),
            profile.getAvatar(), profile.getCouleurTheme(), profile.getIdentifiantConnexion(), profile.getScore(), profile.getNiveau(), profile.isActif());
    }

    public void update(Utilisateur adult, ProfilEnfant profile) {
        accessControlService.requireAdult(adult);
        if (profile.getIdAdulteResponsable() != adult.getId()) {
            throw new ExceptionMetier("Vous ne pouvez modifier que vos propres profils enfant.");
        }
        validateChildInput(profile.getNomAffiche(), profile.getAge(), profile.getAvatar(), profile.getIdentifiantConnexion(), "ok");
        boolean ok = childProfileDao.update(profile);
        if (!ok) {
            throw new ExceptionMetier("Profil enfant introuvable ou non modifiable.");
        }
    }

    public void delete(Utilisateur adult, long childId) {
        accessControlService.requireAdult(adult);
        boolean deleted = childProfileDao.deleteByIdAndOwner(childId, adult.getId());
        if (!deleted) {
            throw new ExceptionMetier("Profil enfant introuvable ou deja supprime.");
        }
    }

    public ProfilEnfant exigerEnfantPossede(Utilisateur adult, long childId) {
        accessControlService.requireAdult(adult);
        return childProfileDao.trouverParId(childId)
            .filter(c -> c.getIdAdulteResponsable() == adult.getId())
            .orElseThrow(() -> new ExceptionMetier("Profil enfant invalide pour ce compte."));
    }

    public ProfilEnfant exigerParId(long childId) {
        return childProfileDao.trouverParId(childId)
            .orElseThrow(() -> new ExceptionMetier("Profil enfant introuvable."));
    }

    public void ajouterScore(long childId, int points) {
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

    public void personalizeChild(Utilisateur adult, long childId, String avatar, String couleurTheme) {
        accessControlService.requireAdult(adult);
        accessControlService.exigerPremium(adult, "Personnalisation enfant");
        ValidateurSaisie.requireNonBlank(avatar, "L'avatar est requis.");
        ValidateurSaisie.requireNonBlank(couleurTheme, "La couleur de theme est requise.");
        ProfilEnfant existing = exigerEnfantPossede(adult, childId);
        ProfilEnfant updated = new ProfilEnfant(
            existing.getId(),
            existing.getIdAdulteResponsable(),
            existing.getNomAffiche(),
            existing.getAge(),
            CatalogueRessources.normalizeAvatarKey(avatar),
            CatalogueRessources.themeColorByHex(couleurTheme).hex(),
            existing.getIdentifiantConnexion(),
            existing.getScore(),
            existing.getNiveau(),
            existing.isActif()
        );
        update(adult, updated);
    }

    public void updateChildCredentials(Utilisateur adult, long childId, String identifiantConnexion, String motDePasse) {
        accessControlService.requireAdult(adult);
        ProfilEnfant existing = exigerEnfantPossede(adult, childId);
        ValidateurSaisie.requireNonBlank(identifiantConnexion, "L'identifiant enfant est requis.");
        ValidateurSaisie.requireNonBlank(motDePasse, "Le mot de passe enfant est requis.");

        String normalizedLogin = identifiantConnexion.trim();
        childProfileDao.findByLoginUsername(normalizedLogin)
            .filter(other -> other.getId() != existing.getId())
            .ifPresent(other -> {
                throw new ExceptionMetier("Ce nom de connexion enfant est deja utilise.");
            });

        boolean ok = childProfileDao.updateCredentials(
            existing.getId(),
            adult.getId(),
            normalizedLogin,
            UtilitaireMotDePasse.hash(motDePasse)
        );
        if (!ok) {
            throw new ExceptionMetier("Identifiants enfant non modifiables.");
        }
    }

    private void validateChildInput(String nomAffiche, int age, String avatar, String identifiantConnexion, String motDePasse) {
        ValidateurSaisie.requireNonBlank(nomAffiche, "Le prenom de l'enfant est requis.");
        ValidateurSaisie.requireNonBlank(avatar, "L'avatar est requis.");
        ValidateurSaisie.requireNonBlank(identifiantConnexion, "Le login enfant est requis.");
        ValidateurSaisie.requireNonBlank(motDePasse, "Le mot de passe enfant est requis.");
        if (age < 6 || age > 18) {
            throw new ExceptionMetier("L'age de l'enfant doit etre entre 6 et 18 ans.");
        }
    }

    private void unlockLevelBadges(long childId) {
        // Parcourt tous les seuils atteints et attribue les badges manquants.
        ProfilEnfant child = exigerParId(childId);
        for (int threshold : LEVEL_BADGE_THRESHOLDS) {
            if (child.getNiveau() >= threshold) {
                childBadgeDao.assign(childId, levelBadgeId(threshold));
            }
        }
    }

    private long levelBadgeId(int niveau) {
        // Réutilise le badge existant ou le crée si la base ne le contient pas encore.
        String nom = "Badge niveau " + niveau;
        return badgeDao.findActive().stream()
            .filter(badge -> nom.equalsIgnoreCase(badge.getName()))
            .map(Badge::getId)
            .findFirst()
            .orElseGet(() -> badgeDao.create(new Badge(
                0L,
                nom,
                "Debloque automatiquement au niveau " + niveau + ".",
                iconForLevel(niveau),
                null,
                null,
                false,
                true
            )));
    }

    private String iconForLevel(int niveau) {
        return switch (niveau) {
            case 1 -> "badge_seed";
            case 5 -> "badge_star";
            case 10 -> "badge_medal";
            case 20 -> "badge_trophy";
            default -> "badge_trophy";
        };
    }
}
