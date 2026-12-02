package dev.shineclient.cosmetics;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ShineConfig;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class KillEffectManager {
    private static final Map<Integer, TrackedTarget> TRACKED = new LinkedHashMap<>();
    private static final Random RNG = new Random();

    private record TrackedTarget(Vec3d lastPos, int ticksRemaining) {}

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && player instanceof PlayerEntity clientPlayer) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null && clientPlayer.getUuid().equals(mc.player.getUuid())) {
                    if (entity instanceof LivingEntity living) {
                        TRACKED.put(living.getId(), new TrackedTarget(living.getPos(), 40));
                    }
                }
            }
            return ActionResult.PASS;
        });
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            TRACKED.clear();
            return;
        }

        ShineConfig cfg = ShineClient.getConfig();
        Iterator<Map.Entry<Integer, TrackedTarget>> it = TRACKED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, TrackedTarget> entry = it.next();
            int id = entry.getKey();
            TrackedTarget prev = entry.getValue();
            Entity current = client.world.getEntityById(id);

            boolean defeated = false;
            Vec3d effectPos = prev.lastPos();

            if (current == null) {
                defeated = true;
            } else if (current instanceof LivingEntity living) {
                effectPos = living.getPos();
                if (living.isDead() || living.getHealth() <= 0.0F) {
                    defeated = true;
                }
            }

            if (defeated) {
                if (cfg.renderKillEffects) {
                    triggerEffect(client, effectPos);
                }
                it.remove();
            } else {
                int nextTicks = prev.ticksRemaining() - 1;
                if (nextTicks <= 0) {
                    it.remove();
                } else {
                    entry.setValue(new TrackedTarget(effectPos, nextTicks));
                }
            }
        }
    }

    public static void triggerEffect(MinecraftClient client, Vec3d pos) {
        if (client.world == null) {
            return;
        }
        ShineConfig cfg = ShineClient.getConfig();
        String equipped = CosmeticRegistry.getEquippedId(CosmeticCategory.KILL_EFFECTS);
        if (equipped == null) {
            equipped = "kill_lightning";
        }

        switch (equipped) {
            case "kill_blood" -> {
                DustParticleEffect blood = new DustParticleEffect(new Vector3f(0.86F, 0.10F, 0.14F), 1.4F);
                for (int i = 0; i < 36; i++) {
                    double vx = (RNG.nextDouble() - 0.5) * 0.45;
                    double vy = RNG.nextDouble() * 0.45 + 0.08;
                    double vz = (RNG.nextDouble() - 0.5) * 0.45;
                    client.world.addParticle(blood, pos.x, pos.y + 0.8, pos.z, vx, vy, vz);
                }
                client.world.playSound(
                        pos.x, pos.y, pos.z,
                        SoundEvents.ENTITY_PLAYER_HURT,
                        SoundCategory.PLAYERS,
                        cfg.killEffectVolume,
                        0.85F,
                        false
                );
            }
            case "kill_soul" -> {
                for (int i = 0; i < 32; i++) {
                    double angle = (i / 32.0) * Math.PI * 2.0;
                    double radius = 0.6 + (i % 4) * 0.25;
                    double px = pos.x + Math.cos(angle) * radius;
                    double pz = pos.z + Math.sin(angle) * radius;
                    client.world.addParticle(
                            ParticleTypes.SOUL_FIRE_FLAME,
                            px, pos.y + 0.2 + (i % 6) * 0.25, pz,
                            -Math.sin(angle) * 0.06, 0.08, Math.cos(angle) * 0.06
                    );
                }
                client.world.playSound(
                        pos.x, pos.y, pos.z,
                        SoundEvents.BLOCK_SOUL_SAND_BREAK,
                        SoundCategory.PLAYERS,
                        cfg.killEffectVolume,
                        1.1F,
                        false
                );
            }
            default -> {
                // Lightning Strike burst + flash particles + thunder chime
                client.world.addParticle(ParticleTypes.FLASH, pos.x, pos.y + 1.0, pos.z, 0, 0, 0);
                for (int i = 0; i < 28; i++) {
                    double vx = (RNG.nextDouble() - 0.5) * 0.35;
                    double vy = RNG.nextDouble() * 0.5 + 0.1;
                    double vz = (RNG.nextDouble() - 0.5) * 0.35;
                    client.world.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 0.9, pos.z, vx, vy, vz);
                }
                client.world.playSound(
                        pos.x, pos.y, pos.z,
                        SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                        SoundCategory.WEATHER,
                        cfg.killEffectVolume,
                        1.0F,
                        false
                );
            }
        }
    }
}
