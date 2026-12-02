package dev.shineclient.cosmetics;

import dev.shineclient.ShineClient;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class CosmeticModels {
    public static final EntityModelLayer COSMETIC_LAYER = new EntityModelLayer(
            Identifier.of(ShineClient.MOD_ID, "cosmetics"),
            "main"
    );

    public static TexturedModelData createCosmeticLayer() {
        ModelData modelData = new ModelData();
        var root = modelData.getRoot();

        // Halo Crown floating above head
        root.addChild(
                "halo",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-3.5F, -11.5F, -3.5F, 7.0F, 1.2F, 1.2F, Dilation.NONE)
                        .cuboid(-3.5F, -11.5F, 2.3F, 7.0F, 1.2F, 1.2F, Dilation.NONE)
                        .cuboid(-3.5F, -11.5F, -2.3F, 1.2F, 1.2F, 4.6F, Dilation.NONE)
                        .cuboid(2.3F, -11.5F, -2.3F, 1.2F, 1.2F, 4.6F, Dilation.NONE),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F)
        );

        // Neon Cyber Visor across eyes
        root.addChild(
                "visor",
                ModelPartBuilder.create()
                        .uv(0, 4)
                        .cuboid(-4.2F, -5.8F, -4.5F, 8.4F, 2.0F, 1.0F, Dilation.NONE),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F)
        );

        // Dragon Wings (left & right panels)
        root.addChild(
                "dragon_left",
                ModelPartBuilder.create()
                        .uv(0, 8)
                        .cuboid(0.0F, -2.0F, 0.0F, 11.0F, 2.0F, 1.5F, Dilation.NONE)
                        .cuboid(1.0F, 0.0F, 0.4F, 9.0F, 9.0F, 0.6F, Dilation.NONE),
                ModelTransform.pivot(1.5F, 2.0F, 2.2F)
        );
        root.addChild(
                "dragon_right",
                ModelPartBuilder.create()
                        .uv(0, 8)
                        .cuboid(-11.0F, -2.0F, 0.0F, 11.0F, 2.0F, 1.5F, Dilation.NONE)
                        .cuboid(-10.0F, 0.0F, 0.4F, 9.0F, 9.0F, 0.6F, Dilation.NONE),
                ModelTransform.pivot(-1.5F, 2.0F, 2.2F)
        );

        // Angel Wings (feathered panels)
        root.addChild(
                "angel_left",
                ModelPartBuilder.create()
                        .uv(24, 0)
                        .cuboid(0.0F, -3.0F, 0.0F, 10.0F, 10.0F, 1.0F, Dilation.NONE),
                ModelTransform.pivot(1.5F, 1.5F, 2.4F)
        );
        root.addChild(
                "angel_right",
                ModelPartBuilder.create()
                        .uv(24, 0)
                        .cuboid(-10.0F, -3.0F, 0.0F, 10.0F, 10.0F, 1.0F, Dilation.NONE),
                ModelTransform.pivot(-1.5F, 1.5F, 2.4F)
        );

        // Twin Astral Katanas crossed on back
        root.addChild(
                "katana_blade_a",
                ModelPartBuilder.create()
                        .uv(0, 20)
                        .cuboid(-0.6F, -9.0F, 2.1F, 1.2F, 18.0F, 0.6F, Dilation.NONE),
                ModelTransform.of(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.48F)
        );
        root.addChild(
                "katana_blade_b",
                ModelPartBuilder.create()
                        .uv(0, 20)
                        .cuboid(-0.6F, -9.0F, 2.5F, 1.2F, 18.0F, 0.6F, Dilation.NONE),
                ModelTransform.of(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, -0.48F)
        );

        // Vanguard Pauldrons
        root.addChild(
                "pauldron_left",
                ModelPartBuilder.create()
                        .uv(16, 20)
                        .cuboid(-1.0F, -3.5F, -2.6F, 5.2F, 4.5F, 5.2F, Dilation.NONE),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F)
        );
        root.addChild(
                "pauldron_right",
                ModelPartBuilder.create()
                        .uv(16, 20)
                        .cuboid(-4.2F, -3.5F, -2.6F, 5.2F, 4.5F, 5.2F, Dilation.NONE),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F)
        );

        return TexturedModelData.of(modelData, 64, 64);
    }

    public static ModelPart getPart(ModelPart root, String name) {
        return root.getChild(name);
    }
}
