package dev.shineclient.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShineConfig {
    public enum PrivacySetting {
        EVERYONE("Everyone"),
        FRIENDS_ONLY("Friends Only"),
        NOBODY("Nobody");

        public final String label;

        PrivacySetting(String label) {
            this.label = label;
        }

        public PrivacySetting next() {
            PrivacySetting[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    // Notifications
    public boolean notifyFriendRequests = true;
    public boolean notifyFriendOnline = true;
    public boolean notifyPartyInvites = true;
    public boolean notifyClientNews = true;

    // Privacy & Invites
    public PrivacySetting friendRequestPrivacy = PrivacySetting.EVERYONE;
    public PrivacySetting partyInvitePrivacy = PrivacySetting.FRIENDS_ONLY;
    public PrivacySetting directMessagePrivacy = PrivacySetting.FRIENDS_ONLY;

    // Cosmetics & Effects
    public boolean renderAccessories = true;
    public boolean renderKillEffects = true;
    public boolean renderEmotes = true;
    public boolean performanceCulling = true;
    public int cullingFpsThreshold = 45;
    public int cullingPlayerThreshold = 25;

    // Audio / Volume (0.0f to 1.0f)
    public float uiClickVolume = 0.8f;
    public float notificationVolume = 0.85f;
    public float killEffectVolume = 1.0f;
    public float emoteAudioVolume = 0.9f;

    // General / HUD
    public boolean toggleSprint = true;
    public boolean keystrokesHud = true;
    public boolean fpsCounter = true;
    public boolean dioramaAnimations = true;
    public boolean dioramaClouds = true;

    // Wardrobe & Outfits
    public int activeOutfitIndex = 0;
    public List<String> ownedCosmeticIds = new ArrayList<>(List.of(
            "wings_dragon",
            "wings_angel",
            "hat_halo",
            "back_katana",
            "kill_lightning",
            "kill_blood",
            "kill_soul",
            "emote_wave",
            "emote_flip",
            "emote_dance"
    ));
    public List<Map<String, String>> outfits = new ArrayList<>();

    public void ensureDefaultOutfits() {
        while (outfits.size() < 3) {
            Map<String, String> slot = new HashMap<>();
            slot.put("HAT", "hat_halo");
            slot.put("WINGS", "wings_dragon");
            slot.put("BACK", "back_katana");
            slot.put("KILL_EFFECT", "kill_lightning");
            slot.put("EMOTE", "emote_wave");
            outfits.add(slot);
        }
    }
}
