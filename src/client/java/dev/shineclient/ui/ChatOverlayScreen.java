package dev.shineclient.ui;

import dev.shineclient.network.ChatMessage;
import dev.shineclient.network.FriendEntry;
import dev.shineclient.network.ShineNetworkManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class ChatOverlayScreen extends Screen {
    private final Screen parent;
    private String selectedFriend = "Nova";
    private TextFieldWidget messageField;

    public ChatOverlayScreen(Screen parent) {
        super(Text.literal("Shine Direct Messages"));
        this.parent = parent;
        ShineNetworkManager.clearUnreadMessages();
    }

    @Override
    protected void init() {
        clearChildren();
        List<FriendEntry> friends = ShineNetworkManager.getFriends();
        if (!friends.isEmpty() && friends.stream().noneMatch(f -> f.username.equals(selectedFriend))) {
            selectedFriend = friends.get(0).username;
        }

        int fy = 36;
        for (FriendEntry f : friends) {
            String label = (f.username.equals(selectedFriend) ? "> " : "") + f.username;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                selectedFriend = f.username;
                init();
            }).dimensions(16, fy, 110, 18).build());
            fy += 22;
        }

        int chatX = 138;
        int chatW = this.width - chatX - 16;
        messageField = new TextFieldWidget(this.textRenderer, chatX, this.height - 54, chatW - 68, 20, Text.literal("Type a message..."));
        addDrawableChild(messageField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Send"), b -> {
            String txt = messageField.getText();
            if (!txt.isBlank()) {
                ShineNetworkManager.sendDirectMessage(selectedFriend, txt);
                messageField.setText("");
                init();
            }
        }).dimensions(chatX + chatW - 62, this.height - 54, 62, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> {
            if (client != null) {
                client.setScreen(parent);
            }
        }).dimensions(this.width / 2 - 50, this.height - 26, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF0E1117);
        context.drawCenteredTextWithShadow(this.textRenderer, "Direct Messages — " + selectedFriend, this.width / 2, 14, 0xFFF8FAFC);

        int chatX = 138;
        int chatY = 36;
        int chatW = this.width - chatX - 16;
        int chatH = this.height - 98;
        context.fill(chatX, chatY, chatX + chatW, chatY + chatH, 0xFF161B26);

        List<ChatMessage> msgs = ShineNetworkManager.getMessagesFor(selectedFriend);
        int my = chatY + 8;
        for (ChatMessage msg : msgs) {
            if (my > chatY + chatH - 14) {
                break;
            }
            context.drawTextWithShadow(this.textRenderer, msg.sender() + ": " + msg.body(), chatX + 8, my, 0xFFE2E8F0);
            my += 14;
        }

        super.render(context, mouseX, mouseY, delta);
    }
}
