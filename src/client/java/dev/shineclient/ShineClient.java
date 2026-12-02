package dev.shineclient;

import dev.shineclient.config.ConfigManager;
import dev.shineclient.config.ShineConfig;
import dev.shineclient.cosmetics.CosmeticModels;
import dev.shineclient.cosmetics.CosmeticRegistry;
import dev.shineclient.cosmetics.EmoteManager;
import dev.shineclient.cosmetics.KillEffectManager;
import dev.shineclient.cosmetics.ShineCosmeticFeatureRenderer;
import dev.shineclient.hud.ShineHudOverlay;
import dev.shineclient.network.ShineNetworkManager;
import dev.shineclient.ui.EmoteWheelScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShineClient implements ClientModInitializer {
    public static final String MOD_ID = "shineclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("ShineClient");

    private static KeyBinding emoteWheelKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Shine Client for Minecraft 1.21.1...");

        ConfigManager.load();
        CosmeticRegistry.init();
        ShineNetworkManager.init();
        KillEffectManager.init();

        EntityModelLayerRegistry.registerModelLayer(
                CosmeticModels.COSMETIC_LAYER,
                CosmeticModels::createCosmeticLayer
        );

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                        registrationHelper.register(
                                new ShineCosmeticFeatureRenderer<>(playerRenderer, context.getModelLoader())
                        );
                    }
                }
        );

        emoteWheelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shineclient.emote_wheel",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.shineclient.controls"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            EmoteManager.tick();
            KillEffectManager.tick(client);
            ShineNetworkManager.tick(client);

            if (getConfig().toggleSprint && client.player != null) {
                client.options.getSprintToggled().setValue(true);
            }

            while (emoteWheelKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new EmoteWheelScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register(ShineHudOverlay::render);
    }

    public static ShineConfig getConfig() {
        return ConfigManager.getConfig();
    }
}
