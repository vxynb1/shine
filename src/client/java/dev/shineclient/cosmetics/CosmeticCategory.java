package dev.shineclient.cosmetics;

public enum CosmeticCategory {
    FEATURED("Featured"),
    OWNED("Owned"),
    KILL_EFFECTS("Kill Effects"),
    EMOTES("Emotes"),
    HAT("Hat"),
    WINGS("Wings"),
    BACK("Back"),
    SHOULDERS("Shoulders"),
    FACE("Face");

    public final String displayName;

    CosmeticCategory(String displayName) {
        this.displayName = displayName;
    }

    public boolean isEquipSlot() {
        return this == HAT || this == WINGS || this == BACK || this == SHOULDERS || this == FACE
                || this == KILL_EFFECTS || this == EMOTES;
    }
}
