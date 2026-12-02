package dev.shineclient.ui;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ConfigManager;
import dev.shineclient.config.ShineConfig;
import dev.shineclient.cosmetics.CosmeticCategory;
import dev.shineclient.cosmetics.CosmeticItem;
import dev.shineclient.cosmetics.CosmeticRegistry;
import dev.shineclient.cosmetics.EmoteManager;
import dev.shineclient.cosmetics.KillEffectManager;
import dev.shineclient.network.ShineNetworkManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class WardrobeScreen extends Screen {
    private static final String[] SORT_MODES = {"Release", "Name (A-Z)", "Category"};

    private final Screen parent;
    private CosmeticCategory selectedCategory = CosmeticCategory.FEATURED;
    private int sortIndex = 0;
    private CosmeticItem selectedItem;
    private float previewYaw = 20.0F;
    private int scrollRow = 0;

    public WardrobeScreen(Screen parent) {
        super(Text.literal("Wardrobe"));
        this.parent = parent;
        List<CosmeticItem> list = CosmeticRegistry.query(selectedCategory, SORT_MODES[sortIndex]);
        if (!list.isEmpty()) {
            selectedItem = list.get(0);
        }
    }

    @Override
    protected void init() {
        clearChildren();
        ShineConfig cfg = ShineClient.getConfig();
        cfg.ensureDefaultOutfits();

        int leftW = 104;
        int rightW = Math.max(130, (int) (this.width * 0.28F));
        int rightX = this.width - rightW;
        int gridX = leftW + 10;
        int gridW = rightX - gridX - 10;

        // Left Column: Categories
        int catY = 34;
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            String prefix = (cat == selectedCategory) ? "> " : "";
            addDrawableChild(ButtonWidget.builder(Text.literal(prefix + cat.displayName), b -> {
                ShineNetworkManager.playUiClick();
                selectedCategory = cat;
                scrollRow = 0;
                init();
            }).dimensions(8, catY, leftW - 16, 16).build());
            catY += 18;
        }

        // Sort dropdown button at top of center column
        addDrawableChild(ButtonWidget.builder(Text.literal("Sort by: " + SORT_MODES[sortIndex]), b -> {
            ShineNetworkManager.playUiClick();
            sortIndex = (sortIndex + 1) % SORT_MODES.length;
            init();
        }).dimensions(gridX + Math.max(0, gridW - 116), 12, 116, 18).build());

        // Center Column: 3-column grid of cosmetic cards with Claim / Equip button
        List<CosmeticItem> items = CosmeticRegistry.query(selectedCategory, SORT_MODES[sortIndex]);
        int cols = 3;
        int cardW = Math.max(54, (gridW - 16) / cols);
        int cardH = 68;
        int startY = 36;
        int maxVisibleRows = Math.max(1, (this.height - startY - 34) / cardH);

        int startIdx = scrollRow * cols;
        for (int i = 0; i < maxVisibleRows * cols && (startIdx + i) < items.size(); i++) {
            CosmeticItem item = items.get(startIdx + i);
            int c = i % cols;
            int r = i / cols;
            int cx = gridX + c * (cardW + 6);
            int cy = startY + r * cardH;

            boolean owned = CosmeticRegistry.isOwned(item.id());
            String actionLabel = owned ? "Equip" : "Claim";

            addDrawableChild(ButtonWidget.builder(Text.literal(actionLabel), b -> {
                ShineNetworkManager.playUiClick();
                selectedItem = item;
                CosmeticRegistry.equip(item);
                if (item.category() == CosmeticCategory.EMOTES) {
                    EmoteManager.playEmote(item.id());
                } else if (item.category() == CosmeticCategory.KILL_EFFECTS && client != null && client.player != null) {
                    KillEffectManager.triggerEffect(client, client.player.getPos());
                }
                init();
            }).dimensions(cx + 4, cy + cardH - 22, cardW - 14, 16).build());
        }

        // Right Column: Outfit preset switcher (< Outfit #1 >) + rotation controls
        int outfitNum = cfg.activeOutfitIndex + 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            ShineNetworkManager.playUiClick();
            cfg.activeOutfitIndex = (cfg.activeOutfitIndex + cfg.outfits.size() - 1) % cfg.outfits.size();
            ConfigManager.save();
            init();
        }).dimensions(rightX + 10, 12, 18, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            ShineNetworkManager.playUiClick();
            cfg.activeOutfitIndex = (cfg.activeOutfitIndex + 1) % cfg.outfits.size();
            ConfigManager.save();
            init();
        }).dimensions(this.width - 28, 12, 18, 18).build());

        int rotY = this.height - 54;
        int rotCenter = rightX + rightW / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> previewYaw -= 25.0F)
                .dimensions(rotCenter - 36, rotY, 20, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("R"), b -> previewYaw = 20.0F)
                .dimensions(rotCenter - 10, rotY, 20, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> previewYaw += 25.0F)
                .dimensions(rotCenter + 16, rotY, 20, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> {
            if (client != null) {
                client.setScreen(parent);
            }
        }).dimensions(this.width / 2 - 50, this.height - 26, 100, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) {
            scrollRow++;
            init();
            return true;
        } else if (verticalAmount > 0 && scrollRow > 0) {
            scrollRow--;
            init();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        ShineConfig cfg = ShineClient.getConfig();
        cfg.ensureDefaultOutfits();

        int leftW = 104;
        int rightW = Math.max(130, (int) (this.width * 0.28F));
        int rightX = this.width - rightW;
        int gridX = leftW + 10;
        int gridW = rightX - gridX - 10;

        context.fill(0, 0, this.width, this.height, 0xFF141416);
        context.fill(0, 0, leftW, this.height, 0xFF1B1C20);
        context.fill(rightX, 0, this.width, this.height, 0xFF1B1C20);

        context.drawTextWithShadow(this.textRenderer, "Wardrobe", 12, 14, 0xFFF8FAFC);
        context.drawTextWithShadow(this.textRenderer, selectedCategory.displayName, gridX, 16, 0xFFF8FAFC);

        int outfitNum = cfg.activeOutfitIndex + 1;
        context.drawCenteredTextWithShadow(this.textRenderer, "Outfit #" + outfitNum, rightX + rightW / 2, 17, 0xFFF8FAFC);

        // Render 3-column item cards
        List<CosmeticItem> items = CosmeticRegistry.query(selectedCategory, SORT_MODES[sortIndex]);
        int cols = 3;
        int cardW = Math.max(54, (gridW - 16) / cols);
        int cardH = 68;
        int startY = 36;
        int maxVisibleRows = Math.max(1, (this.height - startY - 34) / cardH);
        int startIdx = scrollRow * cols;

        for (int i = 0; i < maxVisibleRows * cols && (startIdx + i) < items.size(); i++) {
            CosmeticItem item = items.get(startIdx + i);
            int c = i % cols;
            int r = i / cols;
            int cx = gridX + c * (cardW + 6);
            int cy = startY + r * cardH;

            boolean isSelected = selectedItem != null && selectedItem.id().equals(item.id());
            context.fill(cx, cy, cx + cardW - 6, cy + cardH - 4, isSelected ? 0xFF2B2F3A : 0xFF202228);
            context.fill(cx + 4, cy + 4, cx + 16, cy + 16, item.accentColor());

            String shortName = this.textRenderer.trimToWidth(item.name(), cardW - 26);
            context.drawTextWithShadow(this.textRenderer, shortName, cx + 20, cy + 5, 0xFFF8FAFC);
            context.drawTextWithShadow(this.textRenderer, item.priceLabel(), cx + 6, cy + 20, 0xFF34D399);
        }

        // Right column live 3D player preview
        int px0 = rightX + 8;
        int py0 = 36;
        int px1 = this.width - 8;
        int py1 = this.height - 62;
        context.fill(px0, py0, px1, py1, 0xFF121316);

        if (client != null && client.player != null) {
            float prevBodyYaw = client.player.bodyYaw;
            float prevYaw = client.player.getYaw();
            float prevHeadYaw = client.player.headYaw;

            client.player.bodyYaw = previewYaw;
            client.player.setYaw(previewYaw);
            client.player.headYaw = previewYaw;

            InventoryScreen.drawEntity(
                    context,
                    px0,
                    py0,
                    px1,
                    py1,
                    Math.max(24, (py1 - py0) / 3),
                    0.0625F,
                    mouseX,
                    mouseY,
                    client.player
            );

            client.player.bodyYaw = prevBodyYaw;
            client.player.setYaw(prevYaw);
            client.player.headYaw = prevHeadYaw;
        }

        super.render(context, mouseX, mouseY, delta);
    }
}
