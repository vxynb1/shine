package dev.shineclient.hud;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ShineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class ShineHudOverlay {
    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }

        ShineConfig cfg = ShineClient.getConfig();
        int x = 8;
        int y = 8;

        if (cfg.fpsCounter) {
            String fpsText = mc.getCurrentFps() + " FPS";
            context.fill(x, y, x + 64, y + 16, 0x9012151C);
            context.drawTextWithShadow(mc.textRenderer, fpsText, x + 6, y + 4, 0xFF7DD3FC);
            y += 20;
        }

        if (cfg.keystrokesHud) {
            renderKey(context, mc, x + 22, y, "W", mc.options.forwardKey.isPressed());
            renderKey(context, mc, x, y + 22, "A", mc.options.leftKey.isPressed());
            renderKey(context, mc, x + 22, y + 22, "S", mc.options.backKey.isPressed());
            renderKey(context, mc, x + 44, y + 22, "D", mc.options.rightKey.isPressed());
            int sprintColor = cfg.toggleSprint ? 0xFF34D399 : 0xFFE2E8F0;
            context.fill(x, y + 44, x + 64, y + 58, 0x9012151C);
            context.drawCenteredTextWithShadow(mc.textRenderer, cfg.toggleSprint ? "Sprint: ON" : "Sprint: OFF", x + 32, y + 47, sprintColor);
        }
    }

    private static void renderKey(DrawContext context, MinecraftClient mc, int x, int y, String label, boolean pressed) {
        int bg = pressed ? 0xCC38BDF8 : 0x9012151C;
        int fg = pressed ? 0xFF090D16 : 0xFFF1F5F9;
        context.fill(x, y, x + 20, y + 20, bg);
        context.drawCenteredTextWithShadow(mc.textRenderer, label, x + 10, y + 6, fg);
    }
}
