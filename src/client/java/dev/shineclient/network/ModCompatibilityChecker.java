package dev.shineclient.network;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModCompatibilityChecker {
    public record ModRequirement(String modId, String requiredVersion) {}

    public static Map<String, String> getLoadedMods() {
        Map<String, String> map = new LinkedHashMap<>();
        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            map.put(container.getMetadata().getId(), container.getMetadata().getVersion().getFriendlyString());
        }
        return map;
    }

    public static List<ModRequirement> getMissingRequirements(Map<String, String> hostMods) {
        Map<String, String> clientMods = getLoadedMods();
        List<ModRequirement> missing = new ArrayList<>();
        for (Map.Entry<String, String> entry : hostMods.entrySet()) {
            String modId = entry.getKey();
            String ver = entry.getValue();
            if (!clientMods.containsKey(modId)) {
                missing.add(new ModRequirement(modId, ver));
            }
        }
        return missing;
    }
}
