package dev.shineclient.ui;

import dev.shineclient.network.FriendEntry;
import dev.shineclient.network.ShineNetworkManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class ShineTitleScreen extends Screen {
    private boolean partyPopupOpen = false;
    private boolean addFriendPopupOpen = false;
    private boolean addServerPopupOpen = false;

    private TextFieldWidget friendInput;
    private TextFieldWidget serverNameInput;
    private TextFieldWidget serverAddrInput;

    public ShineTitleScreen() {
        super(Text.literal("Shine Client"));
    }

    @Override
    protected void init() {
        clearChildren();

        int sidebarW = 46;
        int rightPanelW = Math.max(150, (int) (this.width * 0.22F));
        int rightX = this.width - rightPanelW;

        // Left Sidebar Navigation (6 buttons matching Image 1)
        int btnSize = 28;
        int bx = (sidebarW - btnSize) / 2;

        // 1. + Icon (Singleplayer World Selection / Create World)
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                client.setScreen(new SelectWorldScreen(this));
            }
        }).dimensions(bx, 12, btnSize, btnSize).build());

        // 2. Island / World Host Icon
        addDrawableChild(ButtonWidget.builder(Text.literal("W"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                client.setScreen(new WorldHostScreen(this));
            }
        }).dimensions(bx, 48, btnSize, btnSize).build());

        // 3. Chat Bubble Icon
        addDrawableChild(ButtonWidget.builder(Text.literal("C"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                client.setScreen(new ChatOverlayScreen(this));
            }
        }).dimensions(bx, 84, btnSize, btnSize).build());

        // 4. Shopping Bag Icon (Wardrobe & Cosmetics Store)
        addDrawableChild(ButtonWidget.builder(Text.literal("S"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                client.setScreen(new WardrobeScreen(this));
            }
        }).dimensions(bx, 146, btnSize, btnSize).build());

        // 5. Bell Icon (Notifications Drawer)
        addDrawableChild(ButtonWidget.builder(Text.literal("B"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                client.setScreen(new NotificationsScreen(this));
            }
        }).dimensions(bx, this.height - 74, btnSize, btnSize).build());

        // 6. Cogwheel Icon (Shine Client Settings)
        addDrawableChild(ButtonWidget.builder(Text.literal("*"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                client.setScreen(new ShineSettingsScreen(this));
            }
        }).dimensions(bx, this.height - 38, btnSize, btnSize).build());

        // Center 3D Viewport floating + buttons left and right of avatar
        int centerX = (sidebarW + rightX) / 2;
        int plusY = this.height - 62;
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            ShineNetworkManager.playUiClick();
            partyPopupOpen = !partyPopupOpen;
            addFriendPopupOpen = false;
            addServerPopupOpen = false;
        }).dimensions(centerX - 66, plusY, 20, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            ShineNetworkManager.playUiClick();
            partyPopupOpen = !partyPopupOpen;
            addFriendPopupOpen = false;
            addServerPopupOpen = false;
        }).dimensions(centerX + 46, plusY, 20, 20).build());

        // Top-Right Friends list quick invite + buttons & add friends +
        int friendsTop = 26;
        List<FriendEntry> friends = ShineNetworkManager.getFriends();
        for (int i = 0; i < Math.min(friends.size(), 4); i++) {
            FriendEntry f = friends.get(i);
            int rowY = friendsTop + i * 18;
            if (f.online) {
                addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
                    ShineNetworkManager.playUiClick();
                    ShineNetworkManager.inviteToParty(f.username);
                }).dimensions(this.width - 24, rowY, 16, 14).build());
            }
        }

        int addFriendBtnY = friendsTop + Math.min(friends.size(), 4) * 18 + 6;
        addDrawableChild(ButtonWidget.builder(Text.literal("add friends +"), b -> {
            ShineNetworkManager.playUiClick();
            addFriendPopupOpen = !addFriendPopupOpen;
            partyPopupOpen = false;
            addServerPopupOpen = false;
        }).dimensions(rightX + 8, addFriendBtnY, rightPanelW - 16, 18).build());

        // Bottom-Right Top Servers + button and join buttons
        int serversTop = this.height / 2 + 12;
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            ShineNetworkManager.playUiClick();
            addServerPopupOpen = !addServerPopupOpen;
            partyPopupOpen = false;
            addFriendPopupOpen = false;
        }).dimensions(this.width - 24, serversTop - 4, 16, 16).build());

        List<ShineNetworkManager.ServerEntry> servers = ShineNetworkManager.getTopServers();
        for (int i = 0; i < Math.min(servers.size(), 3); i++) {
            ShineNetworkManager.ServerEntry srv = servers.get(i);
            int srvRowY = serversTop + 18 + i * 28;
            addDrawableChild(ButtonWidget.builder(Text.literal("join"), b -> {
                ShineNetworkManager.playUiClick();
                if (client != null) {
                    ShineNetworkManager.broadcastPartyJoin(client, srv.name(), srv.address());
                    ShineNetworkManager.connectToServer(client, srv.name(), srv.address());
                }
            }).dimensions(this.width - 46, srvRowY + 2, 38, 16).build());
        }

        // Popup fields
        friendInput = new TextFieldWidget(this.textRenderer, centerX - 70, this.height / 2 - 10, 140, 18, Text.literal("Username or UUID"));
        friendInput.setVisible(addFriendPopupOpen);
        addDrawableChild(friendInput);

        if (addFriendPopupOpen) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Send Request"), b -> {
                ShineNetworkManager.addFriend(friendInput.getText());
                addFriendPopupOpen = false;
                init();
            }).dimensions(centerX - 45, this.height / 2 + 14, 90, 18).build());
        }

        serverNameInput = new TextFieldWidget(this.textRenderer, centerX - 75, this.height / 2 - 26, 150, 16, Text.literal("Server Name"));
        serverAddrInput = new TextFieldWidget(this.textRenderer, centerX - 75, this.height / 2 - 4, 150, 16, Text.literal("IP / Address"));
        serverNameInput.setVisible(addServerPopupOpen);
        serverAddrInput.setVisible(addServerPopupOpen);
        addDrawableChild(serverNameInput);
        addDrawableChild(serverAddrInput);

        if (addServerPopupOpen) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Save Server"), b -> {
                ShineNetworkManager.addTopServer(serverNameInput.getText(), serverAddrInput.getText());
                addServerPopupOpen = false;
                init();
            }).dimensions(centerX - 45, this.height / 2 + 18, 90, 18).build());
        }

        if (partyPopupOpen) {
            int py = this.height / 2 - 20;
            for (FriendEntry f : friends) {
                if (f.online) {
                    addDrawableChild(ButtonWidget.builder(Text.literal("Invite " + f.username), b -> {
                        ShineNetworkManager.playUiClick();
                        ShineNetworkManager.inviteToParty(f.username);
                        partyPopupOpen = false;
                        init();
                    }).dimensions(centerX - 65, py, 130, 16).build());
                    py += 20;
                }
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int sidebarW = 46;
        int rightPanelW = Math.max(150, (int) (this.width * 0.22F));
        int rightX = this.width - rightPanelW;

        // Center 3D Voxel Diorama
        if (client != null) {
            DioramaRenderer.renderDiorama(
                    context,
                    client,
                    sidebarW,
                    0,
                    rightX,
                    this.height,
                    mouseX,
                    mouseY,
                    delta,
                    ShineNetworkManager.getPartyMembers().size()
            );
        }

        // Left Sidebar background
        context.fill(0, 0, sidebarW, this.height, 0xFF0E1117);
        context.fill(sidebarW - 1, 0, sidebarW, this.height, 0xFF283044);

        // Unread badges on Chat & Bell icons
        int unreadChat = ShineNetworkManager.getUnreadMessages();
        if (unreadChat > 0) {
            context.drawTextWithShadow(this.textRenderer, String.valueOf(unreadChat), 33, 82, 0xFF38BDF8);
        }
        int unreadNotifs = ShineNetworkManager.getUnhandledNotificationCount();
        if (unreadNotifs > 0) {
            context.drawTextWithShadow(this.textRenderer, String.valueOf(unreadNotifs), 33, this.height - 76, 0xFFF87171);
        }

        // Right Panel background (Top: Friends, Bottom: Top Servers)
        context.fill(rightX, 0, this.width, this.height, 0xFF121620);
        context.fill(rightX, 0, rightX + 1, this.height, 0xFF283044);

        context.drawTextWithShadow(this.textRenderer, "friends", rightX + 8, 10, 0xFFF8FAFC);
        List<FriendEntry> friends = ShineNetworkManager.getFriends();
        for (int i = 0; i < Math.min(friends.size(), 4); i++) {
            FriendEntry f = friends.get(i);
            int rowY = 29 + i * 18;
            int dotColor = f.online ? 0xFF22C55E : 0xFF64748B;
            context.fill(rightX + 8, rowY + 3, rightX + 15, rowY + 10, dotColor);
            context.drawTextWithShadow(this.textRenderer, f.username, rightX + 19, rowY + 2, 0xFFE2E8F0);
        }

        int serversTop = this.height / 2 + 12;
        context.fill(rightX, serversTop - 10, this.width, serversTop - 9, 0xFF283044);
        context.drawTextWithShadow(this.textRenderer, "top servers", rightX + 8, serversTop, 0xFFF8FAFC);

        List<ShineNetworkManager.ServerEntry> servers = ShineNetworkManager.getTopServers();
        for (int i = 0; i < Math.min(servers.size(), 3); i++) {
            ShineNetworkManager.ServerEntry srv = servers.get(i);
            int srvRowY = serversTop + 18 + i * 28;
            context.fill(rightX + 8, srvRowY, rightX + 28, srvRowY + 20, srv.accentColor());
            context.drawTextWithShadow(this.textRenderer, srv.name(), rightX + 32, srvRowY + 6, 0xFFF1F5F9);
        }

        // Party counter pill in top-center
        int pCount = ShineNetworkManager.getPartyMembers().size();
        if (pCount > 0) {
            int cx = (sidebarW + rightX) / 2;
            context.fill(cx - 48, 8, cx + 48, 22, 0xCC0F172A);
            context.drawCenteredTextWithShadow(this.textRenderer, "Party: " + (pCount + 1) + " players", cx, 11, 0xFF34D399);
        }

        // Popups
        int centerX = (sidebarW + rightX) / 2;
        if (partyPopupOpen) {
            context.fill(centerX - 75, this.height / 2 - 34, centerX + 75, this.height / 2 + 44, 0xF0111827);
            context.drawCenteredTextWithShadow(this.textRenderer, "Invite to Party", centerX, this.height / 2 - 28, 0xFFFFFFFF);
        }
        if (addFriendPopupOpen) {
            context.fill(centerX - 82, this.height / 2 - 26, centerX + 82, this.height / 2 + 40, 0xF0111827);
            context.drawCenteredTextWithShadow(this.textRenderer, "Add Friend", centerX, this.height / 2 - 20, 0xFFFFFFFF);
        }
        if (addServerPopupOpen) {
            context.fill(centerX - 85, this.height / 2 - 42, centerX + 85, this.height / 2 + 44, 0xF0111827);
            context.drawCenteredTextWithShadow(this.textRenderer, "Add Server", centerX, this.height / 2 - 36, 0xFFFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
