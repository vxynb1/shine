package dev.shineclient.ui;

import dev.shineclient.network.ShineNetworkManager;
import dev.shineclient.network.ShineNotification;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class NotificationsScreen extends Screen {
    private final Screen parent;

    public NotificationsScreen(Screen parent) {
        super(Text.literal("Shine Notifications"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        List<ShineNotification> items = ShineNetworkManager.getNotifications();
        int y = 40;
        for (ShineNotification n : items) {
            if (!n.handled && (n.type == ShineNotification.Type.FRIEND_REQUEST || n.type == ShineNotification.Type.PARTY_INVITE)) {
                addDrawableChild(ButtonWidget.builder(Text.literal("Accept"), b -> {
                    ShineNetworkManager.acceptNotification(client, n);
                    init();
                }).dimensions(this.width - 138, y + 2, 58, 18).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Decline"), b -> {
                    ShineNetworkManager.declineNotification(n);
                    init();
                }).dimensions(this.width - 74, y + 2, 58, 18).build());
            }
            y += 34;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> {
            if (client != null) {
                client.setScreen(parent);
            }
        }).dimensions(this.width / 2 - 50, this.height - 28, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF0E1117);
        context.drawCenteredTextWithShadow(this.textRenderer, "Notifications & News", this.width / 2, 16, 0xFFF8FAFC);

        List<ShineNotification> items = ShineNetworkManager.getNotifications();
        int y = 40;
        for (ShineNotification n : items) {
            int bg = n.handled ? 0xFF141821 : 0xFF1E2536;
            context.fill(20, y, this.width - 20, y + 28, bg);
            context.drawTextWithShadow(this.textRenderer, n.title(), 28, y + 4, 0xFFF1F5F9);
            context.drawTextWithShadow(this.textRenderer, n.detail(), 28, y + 15, 0xFF94A3B8);
            y += 34;
        }

        super.render(context, mouseX, mouseY, delta);
    }
}
