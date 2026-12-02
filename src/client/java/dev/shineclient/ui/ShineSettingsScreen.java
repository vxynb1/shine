package dev.shineclient.ui;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ConfigManager;
import dev.shineclient.config.ShineConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ShineSettingsScreen extends Screen {
    private enum Tab {
        NOTIFICATIONS("Notifications"),
        PRIVACY("Privacy & Invites"),
        COSMETICS("Cosmetics & Effects"),
        AUDIO("Audio / Volume"),
        HUD("General / HUD");

        public final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private final Screen parent;
    private Tab activeTab = Tab.NOTIFICATIONS;

    public ShineSettingsScreen(Screen parent) {
        super(Text.literal("Shine Client Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        ShineConfig cfg = ShineClient.getConfig();

        int tabW = Math.max(64, (this.width - 32) / Tab.values().length);
        int tx = 16;
        for (Tab tab : Tab.values()) {
            addDrawableChild(ButtonWidget.builder(Text.literal(tab.label), b -> {
                activeTab = tab;
                init();
            }).dimensions(tx, 14, tabW - 4, 18).build());
            tx += tabW;
        }

        int colX = this.width / 2 - 140;
        int y = 48;

        switch (activeTab) {
            case NOTIFICATIONS -> {
                addDrawableChild(toggleBtn(colX, y, "Friend Request Popups", cfg.notifyFriendRequests, v -> cfg.notifyFriendRequests = v));
                addDrawableChild(toggleBtn(colX, y + 26, "Friend Online Alerts", cfg.notifyFriendOnline, v -> cfg.notifyFriendOnline = v));
                addDrawableChild(toggleBtn(colX, y + 52, "Party Invite Popups", cfg.notifyPartyInvites, v -> cfg.notifyPartyInvites = v));
                addDrawableChild(toggleBtn(colX, y + 78, "Client News & Announcements", cfg.notifyClientNews, v -> cfg.notifyClientNews = v));
            }
            case PRIVACY -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Friend Requests: " + cfg.friendRequestPrivacy.label), b -> {
                    cfg.friendRequestPrivacy = cfg.friendRequestPrivacy.next();
                    saveAndRebuild();
                }).dimensions(colX, y, 280, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Party Invites: " + cfg.partyInvitePrivacy.label), b -> {
                    cfg.partyInvitePrivacy = cfg.partyInvitePrivacy.next();
                    saveAndRebuild();
                }).dimensions(colX, y + 26, 280, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Direct Messages: " + cfg.directMessagePrivacy.label), b -> {
                    cfg.directMessagePrivacy = cfg.directMessagePrivacy.next();
                    saveAndRebuild();
                }).dimensions(colX, y + 52, 280, 20).build());
            }
            case COSMETICS -> {
                addDrawableChild(toggleBtn(colX, y, "Render Wings & Accessories", cfg.renderAccessories, v -> cfg.renderAccessories = v));
                addDrawableChild(toggleBtn(colX, y + 26, "Render Kill Effects", cfg.renderKillEffects, v -> cfg.renderKillEffects = v));
                addDrawableChild(toggleBtn(colX, y + 52, "Render Emotes", cfg.renderEmotes, v -> cfg.renderEmotes = v));
                addDrawableChild(toggleBtn(colX, y + 78, "Performance Culling", cfg.performanceCulling, v -> cfg.performanceCulling = v));
            }
            case AUDIO -> {
                addDrawableChild(volBtn(colX, y, "UI Click Volume", cfg.uiClickVolume, v -> cfg.uiClickVolume = v));
                addDrawableChild(volBtn(colX, y + 26, "Notification Chimes", cfg.notificationVolume, v -> cfg.notificationVolume = v));
                addDrawableChild(volBtn(colX, y + 52, "Kill Effect Audio", cfg.killEffectVolume, v -> cfg.killEffectVolume = v));
                addDrawableChild(volBtn(colX, y + 78, "Emote Audio", cfg.emoteAudioVolume, v -> cfg.emoteAudioVolume = v));
            }
            case HUD -> {
                addDrawableChild(toggleBtn(colX, y, "Toggle Sprint", cfg.toggleSprint, v -> cfg.toggleSprint = v));
                addDrawableChild(toggleBtn(colX, y + 26, "Keystrokes HUD", cfg.keystrokesHud, v -> cfg.keystrokesHud = v));
                addDrawableChild(toggleBtn(colX, y + 52, "FPS Counter", cfg.fpsCounter, v -> cfg.fpsCounter = v));
                addDrawableChild(toggleBtn(colX, y + 78, "Diorama Animations", cfg.dioramaAnimations, v -> cfg.dioramaAnimations = v));
                addDrawableChild(toggleBtn(colX, y + 104, "Diorama Clouds", cfg.dioramaClouds, v -> cfg.dioramaClouds = v));
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Back"), b -> {
            ConfigManager.save();
            if (client != null) {
                client.setScreen(parent);
            }
        }).dimensions(this.width / 2 - 55, this.height - 28, 110, 20).build());
    }

    private interface BoolConsumer {
        void accept(boolean value);
    }

    private interface FloatConsumer {
        void accept(float value);
    }

    private ButtonWidget toggleBtn(int x, int y, String title, boolean current, BoolConsumer setter) {
        return ButtonWidget.builder(Text.literal(title + ": " + (current ? "ON" : "OFF")), b -> {
            setter.accept(!current);
            saveAndRebuild();
        }).dimensions(x, y, 280, 20).build();
    }

    private ButtonWidget volBtn(int x, int y, String title, float current, FloatConsumer setter) {
        int pct = Math.round(current * 100.0F);
        return ButtonWidget.builder(Text.literal(title + ": " + pct + "% (Click to cycle)"), b -> {
            float next = current + 0.25F;
            if (next > 1.01F) {
                next = 0.0F;
            }
            setter.accept(next);
            saveAndRebuild();
        }).dimensions(x, y, 280, 20).build();
    }

    private void saveAndRebuild() {
        ConfigManager.save();
        init();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF0E1117);
        context.drawTextWithShadow(
                this.textRenderer,
                "Saved to config/shineclient.json",
                this.width / 2 - 140,
                this.height - 46,
                0xFF94A3B8
        );
        super.render(context, mouseX, mouseY, delta);
    }
}
