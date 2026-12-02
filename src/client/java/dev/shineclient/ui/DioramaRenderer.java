package dev.shineclient.ui;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ShineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class DioramaRenderer {
    private static final Identifier GRASS_TOP = Identifier.ofVanilla("textures/block/grass_block_top.png");
    private static final Identifier GRASS_SIDE = Identifier.ofVanilla("textures/block/grass_block_side.png");
    private static final Identifier OAK_LOG = Identifier.ofVanilla("textures/block/oak_log.png");
    private static final Identifier OAK_LEAVES = Identifier.ofVanilla("textures/block/oak_leaves.png");
    private static final Identifier WATER_STILL = Identifier.ofVanilla("textures/block/water_still.png");

    public static void renderDiorama(
            DrawContext context,
            MinecraftClient client,
            int x0,
            int y0,
            int x1,
            int y1,
            int mouseX,
            int mouseY,
            float delta,
            int partyCount
    ) {
        ShineConfig cfg = ShineClient.getConfig();
        float time = (System.currentTimeMillis() % 1000000L) / 1000.0F;
        float animTime = cfg.dioramaAnimations ? time : 0.0F;

        // Sky gradient backdrop
        context.fillGradient(x0, y0, x1, y1, 0xFF60A5FA, 0xFFBAE6FD);

        // Blocky clouds overhead
        if (cfg.dioramaClouds) {
            float drift = cfg.dioramaAnimations ? (time * 10.0F) % Math.max(80, x1 - x0) : 0.0F;
            drawCloud(context, x0 + 36 + (int) drift, y0 + 22, 46, 12);
            drawCloud(context, x0 + 150 + (int) (drift * 0.7F), y0 + 34, 34, 10);
            drawCloud(context, x1 - 120 - (int) (drift * 0.5F), y0 + 24, 52, 12);
        }

        int horizonY = y0 + (int) ((y1 - y0) * 0.42F);

        // Grassy terrain floor & depth
        context.fill(x0, horizonY, x1, y1, 0xFF4ADE80);
        context.fill(x0, horizonY + 18, x1, y1, 0xFF22C55E);

        // Render voxel blocks for ground, trees, and water pool
        renderVoxelScene(context, x0, horizonY, x1, y1, animTime);

        // Small water pool on bottom-left edge
        int poolX = x0 + 10;
        int poolY = y1 - 66;
        int waveOffset = cfg.dioramaAnimations ? (int) (MathHelper.sin(time * 3.0F) * 2.0F) : 0;
        context.fill(poolX, poolY, poolX + 54, poolY + 46, 0xFF0284C7);
        context.fill(poolX + 4, poolY + 4 + waveOffset, poolX + 48, poolY + 38, 0xFF0EA5E9);

        // Live 3D Player Avatar in center clearing
        int centerX = (x0 + x1) / 2;
        int centerY = y1 - 24;
        float bob = cfg.dioramaAnimations ? MathHelper.sin(animTime * 2.6F) * 3.0F : 0.0F;

        if (client.player != null) {
            float prevBodyYaw = client.player.bodyYaw;
            float prevYaw = client.player.getYaw();
            float prevPitch = client.player.getPitch();
            float prevHeadYaw = client.player.headYaw;

            float wavePulse = cfg.dioramaAnimations ? MathHelper.sin(animTime * 2.0F) : 0.0F;
            client.player.bodyYaw = 15.0F + MathHelper.sin(animTime * 1.2F) * 8.0F;
            client.player.setYaw(15.0F);
            client.player.setPitch(wavePulse > 0.65F ? -12.0F : 2.0F);
            client.player.headYaw = client.player.bodyYaw + MathHelper.cos(animTime * 1.5F) * 10.0F;

            InventoryScreen.drawEntity(
                    context,
                    centerX - 34,
                    (int) (centerY - 96 + bob),
                    centerX + 34,
                    (int) (centerY + 6 + bob),
                    36,
                    0.0625F,
                    mouseX,
                    mouseY,
                    client.player
            );

            // Render party member avatars standing next to main player
            if (partyCount >= 1) {
                InventoryScreen.drawEntity(
                        context,
                        centerX - 96,
                        (int) (centerY - 86 + bob),
                        centerX - 44,
                        (int) (centerY + 4 + bob),
                        28,
                        0.0625F,
                        mouseX,
                        mouseY,
                        client.player
                );
            }
            if (partyCount >= 2) {
                InventoryScreen.drawEntity(
                        context,
                        centerX + 44,
                        (int) (centerY - 86 + bob),
                        centerX + 96,
                        (int) (centerY + 4 + bob),
                        28,
                        0.0625F,
                        mouseX,
                        mouseY,
                        client.player
                );
            }

            client.player.bodyYaw = prevBodyYaw;
            client.player.setYaw(prevYaw);
            client.player.setPitch(prevPitch);
            client.player.headYaw = prevHeadYaw;
        } else {
            // Fallback stylized block avatar if player entity is null
            context.fill(centerX - 14, (int) (centerY - 68 + bob), centerX + 14, (int) (centerY - 40 + bob), 0xFFF8FAFC);
            context.fill(centerX - 16, (int) (centerY - 40 + bob), centerX + 16, (int) (centerY - 12 + bob), 0xFF38BDF8);
            context.fill(centerX - 14, (int) (centerY - 12 + bob), centerX - 2, (int) (centerY + bob), 0xFF1E293B);
            context.fill(centerX + 2, (int) (centerY - 12 + bob), centerX + 14, (int) (centerY + bob), 0xFF1E293B);
        }
    }

    private static void drawCloud(DrawContext context, int x, int y, int w, int h) {
        context.fill(x, y, x + w, y + h, 0xE6FFFFFF);
        context.fill(x + 8, y - 5, x + w - 8, y, 0xE6FFFFFF);
    }

    private static void renderVoxelScene(DrawContext context, int x0, int horizonY, int x1, int y1, float animTime) {
        VertexConsumerProvider.Immediate consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        MatrixStack matrices = context.getMatrices();

        // Left Oak Tree
        drawTexturedCube(matrices, consumers, GRASS_SIDE, x0 + 62, horizonY + 6, 18, 0.35F);
        drawTexturedCube(matrices, consumers, OAK_LOG, x0 + 62, horizonY - 10, 18, 0.35F);
        drawTexturedCube(matrices, consumers, OAK_LOG, x0 + 62, horizonY - 26, 18, 0.35F);
        drawTexturedCube(matrices, consumers, OAK_LEAVES, x0 + 62, horizonY - 44, 24, 0.35F);
        drawTexturedCube(matrices, consumers, OAK_LEAVES, x0 + 48, horizonY - 36, 18, 0.35F);
        drawTexturedCube(matrices, consumers, OAK_LEAVES, x0 + 76, horizonY - 36, 18, 0.35F);

        // Right Oak Tree
        drawTexturedCube(matrices, consumers, GRASS_SIDE, x1 - 74, horizonY + 8, 20, -0.35F);
        drawTexturedCube(matrices, consumers, OAK_LOG, x1 - 74, horizonY - 12, 20, -0.35F);
        drawTexturedCube(matrices, consumers, OAK_LOG, x1 - 74, horizonY - 32, 20, -0.35F);
        drawTexturedCube(matrices, consumers, OAK_LEAVES, x1 - 74, horizonY - 52, 26, -0.35F);
        drawTexturedCube(matrices, consumers, OAK_LEAVES, x1 - 58, horizonY - 42, 18, -0.35F);
        drawTexturedCube(matrices, consumers, OAK_LEAVES, x1 - 90, horizonY - 42, 18, -0.35F);

        // Water edge block
        drawTexturedCube(matrices, consumers, WATER_STILL, x0 + 28, y1 - 44, 18, 0.4F + animTime * 0.2F);

        consumers.draw();
    }

    private static void drawTexturedCube(
            MatrixStack matrices,
            VertexConsumerProvider consumers,
            Identifier texture,
            int screenX,
            int screenY,
            int size,
            float yaw
    ) {
        matrices.push();
        matrices.translate(screenX, screenY, 120.0F);
        matrices.scale(size, size, size);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(26.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw * 57.29578F));

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture));
        var entry = matrices.peek();

        float h = 0.5F;
        int light = 0x00F000F0;
        int overlay = net.minecraft.client.render.OverlayTexture.DEFAULT_UV;

        // Top face
        vc.vertex(entry, -h, h, -h).color(-1).texture(0, 0).overlay(overlay).light(light).normal(entry, 0, 1, 0);
        vc.vertex(entry, -h, h, h).color(-1).texture(0, 1).overlay(overlay).light(light).normal(entry, 0, 1, 0);
        vc.vertex(entry, h, h, h).color(-1).texture(1, 1).overlay(overlay).light(light).normal(entry, 0, 1, 0);
        vc.vertex(entry, h, h, -h).color(-1).texture(1, 0).overlay(overlay).light(light).normal(entry, 0, 1, 0);

        // Front face
        vc.vertex(entry, -h, h, h).color(-1).texture(0, 0).overlay(overlay).light(light).normal(entry, 0, 0, 1);
        vc.vertex(entry, -h, -h, h).color(-1).texture(0, 1).overlay(overlay).light(light).normal(entry, 0, 0, 1);
        vc.vertex(entry, h, -h, h).color(-1).texture(1, 1).overlay(overlay).light(light).normal(entry, 0, 0, 1);
        vc.vertex(entry, h, h, h).color(-1).texture(1, 0).overlay(overlay).light(light).normal(entry, 0, 0, 1);

        matrices.pop();
    }
}
