package dev.shineclient.network;

public class ShineNotification {
    public enum Type {
        FRIEND_REQUEST,
        PARTY_INVITE,
        NEWS
    }

    public final String id;
    public final Type type;
    public final String fromUser;
    public final String title;
    public final String detail;
    public final String targetAddress;
    public boolean handled;

    public ShineNotification(String id, Type type, String fromUser, String title, String detail, String targetAddress) {
        this.id = id;
        this.type = type;
        this.fromUser = fromUser;
        this.title = title;
        this.detail = detail;
        this.targetAddress = targetAddress;
        this.handled = false;
    }
}
