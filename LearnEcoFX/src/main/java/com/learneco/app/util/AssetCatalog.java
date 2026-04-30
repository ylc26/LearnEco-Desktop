package com.learneco.app.util;

import java.util.List;
import java.util.Locale;

public final class AssetCatalog {
    public record CatalogItem(String key, String label, String glyph) {
        @Override
        public String toString() {
            return glyph + " " + label;
        }
    }

    public record ThemeColor(String key, String label, String hex) {
        @Override
        public String toString() {
            return label + " (" + hex + ")";
        }
    }

    private static final String DEFAULT_MISSION_ICON = "\uD83C\uDFAF";
    private static final String DEFAULT_AVATAR = "\uD83E\uDDD2";
    private static final String DEFAULT_BADGE_ICON = "\uD83C\uDFC6";

    private static final List<CatalogItem> MISSION_ICONS = List.of(
        new CatalogItem("leaf", "Feuille", "\uD83C\uDF43"),
        new CatalogItem("droplet", "Eau", "\uD83D\uDCA7"),
        new CatalogItem("recycle", "Recyclage", "\u267B"),
        new CatalogItem("sun", "Soleil", "\u2600"),
        new CatalogItem("wind", "Vent", "\uD83D\uDCA8"),
        new CatalogItem("seedling", "Pousse", "\uD83C\uDF31")
    );

    private static final List<CatalogItem> AVATARS = List.of(
        new CatalogItem("avatar_boy", "Garcon", "\uD83D\uDC66"),
        new CatalogItem("avatar_girl", "Fille", "\uD83D\uDC67"),
        new CatalogItem("avatar_child", "Enfant", "\uD83E\uDDD2"),
        new CatalogItem("avatar_man", "Aventurier", "\uD83D\uDC68"),
        new CatalogItem("avatar_woman", "Exploratrice", "\uD83D\uDC69"),
        new CatalogItem("avatar_elder", "Sage", "\uD83D\uDC74"),
        new CatalogItem("avatar_hero", "Hero", "\uD83E\uDDB8"),
        new CatalogItem("avatar_mage", "Mage", "\uD83E\uDDD9"),
        new CatalogItem("avatar_fairy", "Fee", "\uD83E\uDDDA")
    );

    private static final List<CatalogItem> BADGE_ICONS = List.of(
        new CatalogItem("badge_seed", "Eco debutant", "\uD83C\uDF31"),
        new CatalogItem("badge_trophy", "Trophee", "\uD83C\uDFC6"),
        new CatalogItem("badge_medal", "Medaille", "\uD83E\uDD47"),
        new CatalogItem("badge_star", "Etoile", "\u2B50"),
        new CatalogItem("badge_recycle", "Recycleur", "\u267B"),
        new CatalogItem("badge_shield", "Protecteur", "\uD83D\uDEE1")
    );

    private static final List<ThemeColor> THEME_COLORS = List.of(
        new ThemeColor("green", "Vert eco", "#16c652"),
        new ThemeColor("teal", "Turquoise", "#14b8a6"),
        new ThemeColor("blue", "Bleu doux", "#0ea5e9"),
        new ThemeColor("amber", "Ambre", "#f59e0b"),
        new ThemeColor("rose", "Rose", "#f43f5e")
    );

    private AssetCatalog() {
    }

    public static List<CatalogItem> missionIcons() {
        return MISSION_ICONS;
    }

    public static List<CatalogItem> avatars() {
        return AVATARS;
    }

    public static List<CatalogItem> badgeIcons() {
        return BADGE_ICONS;
    }

    public static List<ThemeColor> themeColors() {
        return THEME_COLORS;
    }

    public static String missionIconGlyph(String key) {
        return findGlyph(MISSION_ICONS, normalizeMissionIconKey(key), DEFAULT_MISSION_ICON);
    }

    public static String avatarGlyph(String key) {
        return findGlyph(AVATARS, normalizeAvatarKey(key), DEFAULT_AVATAR);
    }

    public static String badgeIconGlyph(String key) {
        return findGlyph(BADGE_ICONS, normalizeBadgeIconKey(key), DEFAULT_BADGE_ICON);
    }

    public static String gameIconGlyph(String key) {
        return switch (normalizeKey(key)) {
            case "recycle" -> "\u267B";
            case "droplet", "drop" -> "\uD83D\uDCA7";
            case "puzzle" -> "\uD83E\uDDE9";
            case "leaf" -> "\uD83C\uDF43";
            default -> "\uD83C\uDFAE";
        };
    }

    public static String normalizeMissionIconKey(String key) {
        String normalized = normalizeKey(key);
        return switch (normalized) {
            case "drop" -> "droplet";
            case "tree" -> "seedling";
            default -> containsKey(MISSION_ICONS, normalized) ? normalized : "leaf";
        };
    }

    public static String normalizeAvatarKey(String key) {
        String normalized = normalizeKey(key);
        return switch (normalized) {
            case "avatar_fille", "girl", "fille" -> "avatar_girl";
            case "avatar_garcon", "boy", "garcon" -> "avatar_boy";
            case "child", "enfant" -> "avatar_child";
            case "man", "homme" -> "avatar_man";
            case "woman", "femme" -> "avatar_woman";
            case "old", "sage" -> "avatar_elder";
            case "hero" -> "avatar_hero";
            case "mage" -> "avatar_mage";
            case "fairy", "fee" -> "avatar_fairy";
            default -> containsKey(AVATARS, normalized) ? normalized : "avatar_child";
        };
    }

    public static String normalizeBadgeIconKey(String key) {
        String normalized = normalizeKey(key);
        return switch (normalized) {
            case "badge_seed_1", "seed", "seedling", "leaf" -> "badge_seed";
            case "trophy" -> "badge_trophy";
            case "medal" -> "badge_medal";
            case "star" -> "badge_star";
            case "recycle" -> "badge_recycle";
            case "shield" -> "badge_shield";
            default -> containsKey(BADGE_ICONS, normalized) ? normalized : "badge_seed";
        };
    }

    public static ThemeColor themeColorByHex(String hex) {
        String normalized = hex == null ? "" : hex.trim().toLowerCase(Locale.ROOT);
        return THEME_COLORS.stream()
            .filter(color -> color.hex().equalsIgnoreCase(normalized))
            .findFirst()
            .orElse(THEME_COLORS.get(0));
    }

    private static String findGlyph(List<CatalogItem> items, String key, String fallback) {
        return items.stream()
            .filter(item -> item.key().equals(key))
            .map(CatalogItem::glyph)
            .findFirst()
            .orElse(fallback);
    }

    private static boolean containsKey(List<CatalogItem> items, String key) {
        return items.stream().anyMatch(item -> item.key().equals(key));
    }

    private static String normalizeKey(String key) {
        return key == null ? "" : key.trim().toLowerCase(Locale.ROOT);
    }
}
