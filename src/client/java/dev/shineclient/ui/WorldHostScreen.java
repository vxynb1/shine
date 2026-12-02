package dev.shineclient.ui;

import dev.shineclient.network.ModCompatibilityChecker;
import dev.shineclient.network.ShineNetworkManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorldHostScreen extends Screen {
    private static final String[] GAMEMODES = {"Survival", "Creative", "Adventure"};
    private static final String[] DIFFICULTIES = {"Peaceful", "Easy", "Normal", "Hard"};

    private final Screen parent;
    private int gamemodeIdx = 0;
    private int difficultyIdx = 2;
    private int maxPlayers = 8;
    private boolean pvpEnabled = true;
    private boolean cheatsEnabled = false;
    private final List<String> operators = new ArrayList<>(List.of("Nova"));
    private TextFieldWidget opInput;
    private String statusMessage = "";
    private List<ModCompatibilityChecker.ModRequirement> missingMods = List.of();

    public WorldHostScreen(Screen parent) {
        super(Text.literal("Multiplayer World Host"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        int left = this.width / 2 - 170;
        int y = 44;

        addDrawableChild(ButtonWidget.builder(Text.literal("Gamemode: " + GAMEMODES[gamemodeIdx]), b -> {
            gamemodeIdx = (gamemodeIdx + 1) % GAMEMODES.length;
            init();
        }).dimensions(left, y, 160, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Difficulty: " + DIFFICULTIES[difficultyIdx]), b -> {
            difficultyIdx = (difficultyIdx + 1) % DIFFICULTIES.length;
            init();
        }).dimensions(left + 175, y, 165, 20).build());

        y += 26;
        addDrawableChild(ButtonWidget.builder(Text.literal("Max Players: " + maxPlayers), b -> {
            maxPlayers = maxPlayers >= 20 ? 2 : maxPlayers + 2;
            init();
        }).dimensions(left, y, 160, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("PvP: " + (pvpEnabled ? "ON" : "OFF")), b -> {
            pvpEnabled = !pvpEnabled;
            init();
        }).dimensions(left + 175, y, 165, 20).build());

        y += 26;
        addDrawableChild(ButtonWidget.builder(Text.literal("Allow Cheats: " + (cheatsEnabled ? "YES" : "NO")), b -> {
            cheatsEnabled = !cheatsEnabled;
            init();
        }).dimensions(left, y, 160, 20).build());

        opInput = new TextFieldWidget(this.textRenderer, left + 175, y, 105, 20, Text.literal("OP Username"));
        addDrawableChild(opInput);

        addDrawableChild(ButtonWidget.builder(Text.literal("+ OP"), b -> {
            String name = opInput.getText().trim();
            if (!name.isEmpty() && !operators.contains(name)) {
                operators.add(name);
                opInput.setText("");
                init();
            }
        }).dimensions(left + 285, y, 55, 20).build());

        y += 32;
        addDrawableChild(ButtonWidget.builder(Text.literal("Check Friend Mod Compatibility"), b -> {
            // Simulate checking a friend session that requires an extra mod
            Map<String, String> remoteSessionMods = new LinkedHashMap<>(ModCompatibilityChecker.getLoadedMods());
            remoteSessionMods.put("shine_voice_pack", "1.2.0");
            missingMods = ModCompatibilityChecker.getMissingRequirements(remoteSessionMods);
            statusMessage = missingMods.isEmpty()
                    ? "All required Fabric mods match!"
                    : "Blocked entry: missing required mods listed below.";
            init();
        }).dimensions(left, y, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Host World"), b -> {
            ShineNetworkManager.playUiClick();
            if (client != null) {
                ShineNetworkManager.broadcastPartyJoin(client, "Hosted World", "127.0.0.1:25565");
                client.setScreen(new SelectWorldScreen(this));
            }
        }).dimensions(left + 230, y, 110, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> {
            if (client != null) {
                client.setScreen(parent);
            }
        }).dimensions(this.width / 2 - 50, this.height - 28, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF0E1117);
        context.drawCenteredTextWithShadow(this.textRenderer, "Essential-Style Multiplayer World Host", this.width / 2, 16, 0xFFF8FAFC);

        int left = this.width / 2 - 170;
        context.drawTextWithShadow(this.textRenderer, "Operators: " + String.join(", ", operators), left, 160, 0xFF34D399);

        if (!statusMessage.isEmpty()) {
            context.drawTextWithShadow(this.textRenderer, statusMessage, left, 178, missingMods.isEmpty() ? 0xFF34D399 : 0xFFF87171);
        }

        int my = 194;
        for (ModCompatibilityChecker.ModRequirement req : missingMods) {
            context.drawTextWithShadow(
                    this.textRenderer,
                    "• Missing mod: " + req.modId() + " (version " + req.requiredVersion() + ")",
                    left + 8,
                    my,
                    0xFFFCA5A5
            );
            my += 12;
        }

        super.render(context, mouseX, mouseY, delta);
    }
}
