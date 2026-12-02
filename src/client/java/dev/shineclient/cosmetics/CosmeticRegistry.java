package dev.shineclient.cosmetics;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ConfigManager;
import dev.shineclient.config.ShineConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CosmeticRegistry {
    private static final Map<String, CosmeticItem> ITEMS = new LinkedHashMap<>();

    public static void init() {
        ITEMS.clear();
        register(new CosmeticItem("wings_dragon", "Obsidian Dragon Wings", CosmeticCategory.WINGS, 1, true, 0x9B30FF));
        register(new CosmeticItem("wings_angel", "Seraph Angel Wings", CosmeticCategory.WINGS, 2, true, 0xFFF2B2));
        register(new CosmeticItem("hat_halo", "Solar Halo Crown", CosmeticCategory.HAT, 3, true, 0xFFD700));
        register(new CosmeticItem("back_katana", "Twin Astral Katanas", CosmeticCategory.BACK, 4, true, 0x38BDF8));
        register(new CosmeticItem("shoulders_pauldrons", "Vanguard Pauldrons", CosmeticCategory.SHOULDERS, 5, false, 0xE11D48));
        register(new CosmeticItem("face_visor", "Neon Cyber Visor", CosmeticCategory.FACE, 6, false, 0x10B981));
        register(new CosmeticItem("kill_lightning", "Lightning Strike", CosmeticCategory.KILL_EFFECTS, 7, true, 0x60A5FA));
        register(new CosmeticItem("kill_blood", "Blood / Redstone Burst", CosmeticCategory.KILL_EFFECTS, 8, false, 0xDC2626));
        register(new CosmeticItem("kill_soul", "Soul Vortex", CosmeticCategory.KILL_EFFECTS, 9, true, 0x2DD4BF));
        register(new CosmeticItem("emote_wave", "Friendly Wave", CosmeticCategory.EMOTES, 10, true, 0xFBBF24));
        register(new CosmeticItem("emote_flip", "Backflip / Spin", CosmeticCategory.EMOTES, 11, false, 0xA855F7));
        register(new CosmeticItem("emote_dance", "Victory Dance", CosmeticCategory.EMOTES, 12, false, 0x34D399));
    }

    private static void register(CosmeticItem item) {
        ITEMS.put(item.id(), item);
    }

    public static List<CosmeticItem> all() {
        return Collections.unmodifiableList(new ArrayList<>(ITEMS.values()));
    }

    public static CosmeticItem get(String id) {
        return id == null ? null : ITEMS.get(id);
    }

    public static List<CosmeticItem> query(CosmeticCategory category, String sortMode) {
        ShineConfig cfg = ShineClient.getConfig();
        List<CosmeticItem> filtered = new ArrayList<>();

        for (CosmeticItem item : ITEMS.values()) {
            boolean matches = switch (category) {
                case FEATURED -> item.featured();
                case OWNED -> cfg.ownedCosmeticIds.contains(item.id());
                default -> item.category() == category;
            };
            if (matches) {
                filtered.add(item);
            }
        }

        Comparator<CosmeticItem> comp = switch (sortMode) {
            case "Name (A-Z)" -> Comparator.comparing(CosmeticItem::name, String.CASE_INSENSITIVE_ORDER);
            case "Category" -> Comparator.comparing((CosmeticItem c) -> c.category().displayName)
                    .thenComparingInt(CosmeticItem::releaseOrder);
            default -> Comparator.comparingInt(CosmeticItem::releaseOrder);
        };
        filtered.sort(comp);
        return filtered;
    }

    public static boolean isOwned(String id) {
        return id != null && ShineClient.getConfig().ownedCosmeticIds.contains(id);
    }

    public static void claim(String id) {
        if (id == null || !ITEMS.containsKey(id)) {
            return;
        }
        ShineConfig cfg = ShineClient.getConfig();
        if (!cfg.ownedCosmeticIds.contains(id)) {
            cfg.ownedCosmeticIds.add(id);
            ConfigManager.save();
        }
    }

    public static void equip(CosmeticItem item) {
        if (item == null) {
            return;
        }
        claim(item.id());
        ShineConfig cfg = ShineClient.getConfig();
        cfg.ensureDefaultOutfits();
        int idx = Math.max(0, Math.min(cfg.activeOutfitIndex, cfg.outfits.size() - 1));
        cfg.outfits.get(idx).put(item.category().name(), item.id());
        ConfigManager.save();
    }

    public static String getEquippedId(CosmeticCategory slotCategory) {
        ShineConfig cfg = ShineClient.getConfig();
        cfg.ensureDefaultOutfits();
        int idx = Math.max(0, Math.min(cfg.activeOutfitIndex, cfg.outfits.size() - 1));
        return cfg.outfits.get(idx).get(slotCategory.name());
    }
}
