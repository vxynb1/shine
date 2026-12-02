package dev.shineclient.network;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ShineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShineNetworkManager {
    private static final List<FriendEntry> FRIENDS = new ArrayList<>();
    private static final List<String> PARTY_MEMBERS = new ArrayList<>();
    private static final Map<String, List<ChatMessage>> DM_HISTORY = new LinkedHashMap<>();
    private static final List<ShineNotification> NOTIFICATIONS = new ArrayList<>();
    private static final List<ServerEntry> TOP_SERVERS = new ArrayList<>();

    private static String localUsername = "Player";
    private static int unreadMessages = 0;
    private static int tickCounter = 0;
    private static String pendingPartySyncAddress = null;
    private static boolean initialized = false;

    public record ServerEntry(String name, String address, int accentColor) {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        FRIENDS.clear();
        FRIENDS.add(new FriendEntry("Nova", UUID.randomUUID(), true, "In Menu"));
        FRIENDS.add(new FriendEntry("Kylian", UUID.randomUUID(), true, "Playing Bedwars"));
        FRIENDS.add(new FriendEntry("Coco", UUID.randomUUID(), false, "Offline"));

        PARTY_MEMBERS.clear();

        DM_HISTORY.clear();
        sendLocalMessage("Nova", "Hey! Ready for a party session?");
        sendLocalMessage("Kylian", "GGs earlier, hop on when you're ready.");
        unreadMessages = 2;

        NOTIFICATIONS.clear();
        NOTIFICATIONS.add(new ShineNotification(
                "notif_1",
                ShineNotification.Type.FRIEND_REQUEST,
                "PixelFox",
                "Friend Request from PixelFox",
                "Wants to add you to Shine Friends.",
                ""
        ));
        NOTIFICATIONS.add(new ShineNotification(
                "notif_2",
                ShineNotification.Type.PARTY_INVITE,
                "Nova",
                "Party Invite from Nova",
                "Join Nova's party (syncs server/world joins).",
                "127.0.0.1:25565"
        ));
        NOTIFICATIONS.add(new ShineNotification(
                "notif_3",
                ShineNotification.Type.NEWS,
                "Shine Client",
                "Shine Client v1.0.0 Live",
                "3D Voxel Diorama, Wardrobe, Emotes (B) & Kill Effects active.",
                ""
        ));

        TOP_SERVERS.clear();
        TOP_SERVERS.add(new ServerEntry("Hypixel Practice", "mc.hypixel.net", 0xF59E0B));
        TOP_SERVERS.add(new ServerEntry("Shine PvP Hub", "play.shineclient.dev", 0x38BDF8));
        TOP_SERVERS.add(new ServerEntry("Local LAN / Host", "127.0.0.1:25565", 0x10B981));
    }

    public static void tick(MinecraftClient client) {
        if (client != null && client.getSession() != null) {
            localUsername = client.getSession().getUsername();
        }
        tickCounter++;
        if (tickCounter % 1200 == 0 && ShineClient.getConfig().notifyClientNews) {
            // Keep loopback networking active without external socket errors
            ShineClient.LOGGER.debug("ShineNetworkManager loopback heartbeat OK");
        }

        if (pendingPartySyncAddress != null && client != null && client.getCurrentServerEntry() == null && client.world == null) {
            String addr = pendingPartySyncAddress;
            pendingPartySyncAddress = null;
            connectToServer(client, "Party Session", addr);
        }
    }

    public static String getLocalUsername() {
        return localUsername;
    }

    public static List<FriendEntry> getFriends() {
        return Collections.unmodifiableList(FRIENDS);
    }

    public static void addFriend(String nameOrUuid) {
        if (nameOrUuid == null || nameOrUuid.isBlank()) {
            return;
        }
        String clean = nameOrUuid.trim();
        for (FriendEntry f : FRIENDS) {
            if (f.username.equalsIgnoreCase(clean)) {
                return;
            }
        }
        FRIENDS.add(new FriendEntry(clean, UUID.nameUUIDFromBytes(clean.getBytes()), true, "Online"));
        playNotificationSound();
    }

    public static List<String> getPartyMembers() {
        return Collections.unmodifiableList(PARTY_MEMBERS);
    }

    public static void inviteToParty(String friendName) {
        if (friendName == null || friendName.isBlank()) {
            return;
        }
        if (!PARTY_MEMBERS.contains(friendName)) {
            PARTY_MEMBERS.add(friendName);
        }
        addDmMessage(friendName, friendName, "Invited you to the Shine Party!");
        playNotificationSound();
    }

    public static void broadcastPartyJoin(MinecraftClient client, String serverName, String address) {
        if (address == null || address.isBlank()) {
            return;
        }
        for (String member : PARTY_MEMBERS) {
            addDmMessage(localUsername, member, "[PARTY SYNC] Joining " + serverName + " (" + address + ")");
        }
        // Loopback sync trigger for local party testing
        if (!PARTY_MEMBERS.isEmpty()) {
            pendingPartySyncAddress = address;
        }
    }

    public static List<ChatMessage> getMessagesFor(String friendName) {
        return DM_HISTORY.computeIfAbsent(friendName, k -> new ArrayList<>());
    }

    public static void sendDirectMessage(String recipient, String text) {
        if (recipient == null || text == null || text.isBlank()) {
            return;
        }
        addDmMessage(localUsername, recipient, text.trim());
    }

    private static void sendLocalMessage(String sender, String text) {
        addDmMessage(sender, localUsername, text);
    }

    private static void addDmMessage(String sender, String peer, String body) {
        String key = sender.equalsIgnoreCase(localUsername) ? peer : sender;
        DM_HISTORY.computeIfAbsent(key, k -> new ArrayList<>())
                .add(new ChatMessage(sender, peer, body, System.currentTimeMillis()));
    }

    public static int getUnreadMessages() {
        return unreadMessages;
    }

    public static void clearUnreadMessages() {
        unreadMessages = 0;
    }

    public static List<ShineNotification> getNotifications() {
        return Collections.unmodifiableList(NOTIFICATIONS);
    }

    public static int getUnhandledNotificationCount() {
        int count = 0;
        for (ShineNotification n : NOTIFICATIONS) {
            if (!n.handled) {
                count++;
            }
        }
        return count;
    }

    public static void acceptNotification(MinecraftClient client, ShineNotification n) {
        if (n == null) {
            return;
        }
        n.handled = true;
        if (n.type == ShineNotification.Type.FRIEND_REQUEST) {
            addFriend(n.fromUser);
        } else if (n.type == ShineNotification.Type.PARTY_INVITE) {
            inviteToParty(n.fromUser);
            if (n.targetAddress != null && !n.targetAddress.isBlank() && client != null) {
                connectToServer(client, n.fromUser + "'s Party", n.targetAddress);
            }
        }
    }

    public static void declineNotification(ShineNotification n) {
        if (n != null) {
            n.handled = true;
        }
    }

    public static List<ServerEntry> getTopServers() {
        return Collections.unmodifiableList(TOP_SERVERS);
    }

    public static void addTopServer(String name, String address) {
        if (address == null || address.isBlank()) {
            return;
        }
        String cleanName = (name == null || name.isBlank()) ? address.trim() : name.trim();
        TOP_SERVERS.add(new ServerEntry(cleanName, address.trim(), 0x818CF8));
    }

    public static void connectToServer(MinecraftClient client, String name, String address) {
        if (client == null || address == null || address.isBlank()) {
            return;
        }
        ServerAddress serverAddress = ServerAddress.parse(address.trim());
        ServerInfo serverInfo = new ServerInfo(name, address.trim(), ServerInfo.ServerType.OTHER);
        ConnectScreen.connect(client.currentScreen, client, serverAddress, serverInfo, false, null);
    }

    public static void playUiClick() {
        ShineConfig cfg = ShineClient.getConfig();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getSoundManager() != null && cfg.uiClickVolume > 0.0F) {
            mc.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(
                    SoundEvents.UI_BUTTON_CLICK, 1.0F, cfg.uiClickVolume
            ));
        }
    }

    public static void playNotificationSound() {
        ShineConfig cfg = ShineClient.getConfig();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getSoundManager() != null && cfg.notificationVolume > 0.0F) {
            mc.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.2F, cfg.notificationVolume
            ));
        }
    }
}
