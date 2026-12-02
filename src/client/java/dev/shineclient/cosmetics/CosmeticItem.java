package dev.shineclient.cosmetics;

public record CosmeticItem(
        String id,
        String name,
        CosmeticCategory category,
        int releaseOrder,
        boolean featured,
        int accentColor
) {
    public String priceLabel() {
        return "$0.00 / FREE";
    }
}
