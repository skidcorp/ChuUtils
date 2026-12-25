package dev.chustatsu;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.function.Predicate;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;

/**
 * Copies the TAB and HUD settings out of chustatsu.json, which held them before they had their own menus.
 * Runs before any of the three configs is read, because reading chustatsu.json may rewrite it without them.
 */
final class ConfigSplit {
    private ConfigSplit() {}

    static void migrateActiveProfile() {
        try {
            migrate(ConfigManager.active().getFolder());
        } catch (IOException | RuntimeException e) {
            ChuStatsu.LOGGER.error("Could not carry over the TAB and HUD settings", e);
        }
    }

    static void migrate(Path folder) throws IOException {
        Path shared = folder.resolve("chustatsu.json");
        Path tab = folder.resolve("chustatsu-tab.json");
        Path hud = folder.resolve("chustatsu-hud.json");
        if (!Files.exists(shared) || Files.exists(tab) && Files.exists(hud)) return;
        JsonObject old = new JsonParser()
            .parse(new String(Files.readAllBytes(shared), StandardCharsets.UTF_8)).getAsJsonObject();
        copy(old, tab, key -> key.startsWith("tab") || key.equals("sortTab"));
        copy(old, hud, key -> key.startsWith("hud") || key.equals("sortHud") || key.equals("hideHudWhileTab"));
    }

    private static void copy(JsonObject old, Path target, Predicate<String> belongs) throws IOException {
        if (Files.exists(target)) return;
        JsonObject moved = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : old.entrySet())
            if (belongs.test(entry.getKey())) moved.add(entry.getKey(), entry.getValue());
        if (moved.entrySet().isEmpty()) return;
        Path temporary = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(temporary, new GsonBuilder().setPrettyPrinting().create().toJson(moved)
            .getBytes(StandardCharsets.UTF_8));
        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
    }
}
