package dev.shineclient.network;

import java.util.UUID;

public class FriendEntry {
    public final String username;
    public final UUID uuid;
    public boolean online;
    public String status;

    public FriendEntry(String username, UUID uuid, boolean online, String status) {
        this.username = username;
        this.uuid = uuid;
        this.online = online;
        this.status = status;
    }
}
