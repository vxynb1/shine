package dev.shineclient.cosmetics;

import dev.shineclient.ShineClient;
import dev.shineclient.config.ShineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class ShineCosmeticFeatureRenderer<T extends AbstractClientPlayerEntity>
        extends FeatureRenderer<T, PlayerEntityModel<T>> {

    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    private final ModelPart root;
    private final ModelPart halo;
    private final ModelPart visor;
    private final ModelPart dragonLeft;
    private final ModelPart dragonRight;
    private final ModelPart angelLeft;
    private final ModelPart angelRight;
    private final ModelPart katanaA;
    private final ModelPart katanaB;
    private final ModelPart pauldronLeft;
    private final ModelPart pauldronRight;

    public ShineCosmeticFeatureRenderer(
            FeatureRendererContext<T, PlayerEntityModel<T>> context,
            EntityRendererFactory.Context renderContext
    ) {
        this(context, renderContext.getPart(CosmeticModels.COSMETIC_LAYER));
    }

    public ShineCosmeticFeatureRenderer(
            FeatureRendererContext<T, PlayerEntityModel<T>> context,
            ModelPart root
    ) {
        super(context);
        this.root = root;
        this.halo = CosmeticModels.getPart(root, "halo");
        this.visor = CosmeticModels.getPart(root, "visor");
        this.dragonLeft = CosmeticModels.getPart(root, "dragon_left");
        this.dragonRight = CosmeticModels.getPart(root, "dragon_right");
        this.angelLeft = CosmeticModels.getPart(root, "angel_left");
        this.angelRight = CosmeticModels.getPart(root, "angel_right");
        this.katanaA = CosmeticModels.getPart(root, "katana_blade_a");
        this.katanaB = CosmeticModels.getPart(root, "katana_blade_b");
        this.pauldronLeft = CosmeticModels.getPart(root, "pauldron_left");
        this.pauldronRight = CosmeticModels.getPart(root, "pauldron_right");
    }

    @Override
    public void render(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            T entity,
            float limbAngle,
            float limbDistance,
            float tickDelta,
            float animationProgress,
            float headYaw,
            float headPitch
    ) {
        ShineConfig cfg = ShineClient.getConfig();
        if (!cfg.renderAccessories || entity.isInvisible()) {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (cfg.performanceCulling && mc != null && mc.world != null) {
            int fps = mc.getCurrentFps();
            int players = mc.world.getPlayers().size();
            if (fps > 0 && fps < cfg.cullingFpsThreshold && players > cfg.cullingPlayerThreshold) {
                return;
            }
        }

        String hat = CosmeticRegistry.getEquippedId(CosmeticCategory.HAT);
        String face = CosmeticRegistry.getEquippedId(CosmeticCategory.FACE);
        String wings = CosmeticRegistry.getEquippedId(CosmeticCategory.WINGS);
        String back = CosmeticRegistry.getEquippedId(CosmeticCategory.BACK);
        String shoulders = CosmeticRegistry.getEquippedId(CosmeticCategory.SHOULDERS);

        float flap = MathHelper.sin(animationProgress * 0.14F) * 0.25F;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));

        // Head attachments
        if ("hat_halo".equals(hat) || "face_visor".equals(face)) {
            matrices.push();
            getContextModel().head.rotate(matrices);
            if ("hat_halo".equals(hat)) {
                renderColoredPart(halo, matrices, vc, light, 0xFFFFD700);
            }
            if ("face_visor".equals(face)) {
                renderColoredPart(visor, matrices, vc, light, 0xFF10B981);
            }
            matrices.pop();
        }

        // Body attachments (Wings & Back)
        if ("wings_dragon".equals(wings) || "wings_angel".equals(wings) || "back_katana".equals(back)) {
            matrices.push();
            getContextModel().body.rotate(matrices);
            if ("wings_dragon".equals(wings)) {
                dragonLeft.yaw = 0.35F + flap;
                dragonRight.yaw = -0.35F - flap;
                renderColoredPart(dragonLeft, matrices, vc, light, 0xFF9B30FF);
                renderColoredPart(dragonRight, matrices, vc, light, 0xFF9B30FF);
            } else if ("wings_angel".equals(wings)) {
                angelLeft.yaw = 0.28F + flap * 0.8F;
                angelRight.yaw = -0.28F - flap * 0.8F;
                renderColoredPart(angelLeft, matrices, vc, light, 0xFFFFF2B2);
                renderColoredPart(angelRight, matrices, vc, light, 0xFFFFF2B2);
            }
            if ("back_katana".equals(back)) {
                renderColoredPart(katanaA, matrices, vc, light, 0xFF38BDF8);
                renderColoredPart(katanaB, matrices, vc, light, 0xFF7DD3FC);
            }
            matrices.pop();
        }

        // Shoulder Pauldrons
        if ("shoulders_pauldrons".equals(shoulders)) {
            matrices.push();
            getContextModel().leftArm.rotate(matrices);
            renderColoredPart(pauldronLeft, matrices, vc, light, 0xFFE11D48);
            matrices.pop();

            matrices.push();
            getContextModel().rightArm.rotate(matrices);
            renderColoredPart(pauldronRight, matrices, vc, light, 0xFFE11D48);
            matrices.pop();
        }
    }

    private void renderColoredPart(ModelPart part, MatrixStack matrices, VertexConsumer vc, int light, int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float r = ((argb >>> 16) & 0xFF) / 255.0F;
        float g = ((argb >>> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        part.render(matrices, vc, light, OverlayTexture.DEFAULT_UV, packColor(r, g, b, a));
    }

    private static int packColor(float r, float g, float b, float a) {
        int ir = MathHelper.clamp((int) (r * 255.0F), 0, 255);
        int ig = MathHelper.clamp((int) (g * 255.0F), 0, 255);
        int ib = MathHelper.clamp((int) (b * 255.0F), 0, 255);
        int ia = MathHelper.clamp((int) (a * 255.0F), 0, 255);
        return (ia << 24) | (ir << 16) | (ig << 8) | ib;
    }
}
