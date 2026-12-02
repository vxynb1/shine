package dev.shineclient.cosmetics;

import dev.shineclient.ShineClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

public class EmoteManager {
    private static String activeEmoteId = null;
    private static int ticksLeft = 0;
    private static final int DURATION_TICKS = 50;

    public static void playEmote(String emoteId) {
        if (!ShineClient.getConfig().renderEmotes) {
            return;
        }
        activeEmoteId = emoteId;
        ticksLeft = DURATION_TICKS;
        CosmeticRegistry.claim(emoteId);

        MinecraftClient mc = MinecraftClient.getInstance();
        float vol = ShineClient.getConfig().emoteAudioVolume;
        if (mc != null && mc.player != null && mc.world != null && vol > 0.0F) {
            mc.world.playSound(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                    SoundCategory.PLAYERS,
                    vol,
                    "emote_flip".equals(emoteId) ? 1.35F : 1.15F,
                    false
            );
        }
    }

    public static void tick() {
        if (ticksLeft > 0) {
            ticksLeft--;
            if (ticksLeft == 0) {
                activeEmoteId = null;
            }
        }
    }

    public static boolean isPlaying() {
        return activeEmoteId != null && ticksLeft > 0;
    }

    public static String getActiveEmoteId() {
        return activeEmoteId;
    }

    public static float getProgress() {
        if (!isPlaying()) {
            return 0.0F;
        }
        return 1.0F - (ticksLeft / (float) DURATION_TICKS);
    }

    public static <T extends net.minecraft.entity.player.PlayerEntity> void applyAnimation(PlayerEntityModel<T> model) {
        if (!isPlaying() || !ShineClient.getConfig().renderEmotes) {
            return;
        }
        float p = getProgress();
        float phase = p * (float) Math.PI * 4.0F;

        switch (activeEmoteId) {
            case "emote_flip" -> {
                model.body.pitch = p * (float) Math.PI * 2.0F;
                model.head.pitch = -model.body.pitch * 0.5F;
                model.leftArm.pitch = -2.4F;
                model.rightArm.pitch = -2.4F;
            }
            case "emote_dance" -> {
                model.body.yaw = MathHelper.sin(phase) * 0.35F;
                model.leftArm.pitch = -2.2F + MathHelper.cos(phase) * 0.6F;
                model.rightArm.pitch = -2.2F - MathHelper.cos(phase) * 0.6F;
                model.leftLeg.pitch = MathHelper.sin(phase) * 0.55F;
                model.rightLeg.pitch = -MathHelper.sin(phase) * 0.55F;
            }
            default -> {
                // Friendly Wave with right arm
                model.rightArm.pitch = -2.65F;
                model.rightArm.roll = -0.35F + MathHelper.sin(phase * 1.5F) * 0.45F;
                model.head.roll = MathHelper.sin(phase) * 0.1F;
            }
        }
    }
}
