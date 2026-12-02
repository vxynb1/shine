package dev.shineclient.ui;

import dev.shineclient.cosmetics.EmoteManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EmoteWheelScreen extends Screen {
    public EmoteWheelScreen() {
        super(Text.literal("Emote Wheel"));
    }

    @Override
    protected void init() {
        clearChildren();
        int cx = this.width / 2;
        int cy = this.height / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("Wave"), b -> {
            EmoteManager.playEmote("emote_wave");
            close();
        }).dimensions(cx - 50, cy - 54, 100, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Backflip / Spin"), b -> {
            EmoteManager.playEmote("emote_flip");
            close();
        }).dimensions(cx - 50, cy - 22, 100, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Victory Dance"), b -> {
            EmoteManager.playEmote("emote_dance");
            close();
        }).dimensions(cx - 50, cy + 10, 100, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(cx - 35, cy + 44, 70, 18).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88090D16);
        context.drawCenteredTextWithShadow(this.textRenderer, "Shine Emote Wheel", this.width / 2, this.height / 2 - 74, 0xFFF8FAFC);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
