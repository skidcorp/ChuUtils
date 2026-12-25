package dev.chustatsu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigSplitTest {
    @TempDir
    Path folder;

    @Test
    public void carriesEverySettingToItsOwnFile() throws IOException {
        JsonObject old = new JsonObject();
        old.addProperty("apiKey", "secret");
        old.addProperty("columnSpacing", 4);
        for (Class<?> type : new Class<?>[] {TabConfig.class, HudConfig.class})
            for (Field field : type.getDeclaredFields())
                if (Modifier.isPublic(field.getModifiers())) old.addProperty(field.getName(), "custom");
        String original = old.toString();
        write("chustatsu.json", original);

        ConfigSplit.migrate(folder);

        assertEquals(original, Files.readString(folder.resolve("chustatsu.json")));
        assertMatches(TabConfig.class, read("chustatsu-tab.json"));
        assertMatches(HudConfig.class, read("chustatsu-hud.json"));
    }

    @Test
    public void neverOverwritesNewerSettings() throws IOException {
        write("chustatsu.json", "{\"tabMaxPlayers\": 5, \"hudMaxPlayers\": 6}");
        write("chustatsu-tab.json", "{\"tabMaxPlayers\": 30}");
        ConfigSplit.migrate(folder);
        assertEquals(30, read("chustatsu-tab.json").get("tabMaxPlayers").getAsInt());
        assertEquals(6, read("chustatsu-hud.json").get("hudMaxPlayers").getAsInt());
    }

    @Test
    public void leavesNewInstallationsAlone() throws IOException {
        ConfigSplit.migrate(folder);
        write("chustatsu.json", "{\"enabled\": true}");
        ConfigSplit.migrate(folder);
        assertFalse(Files.exists(folder.resolve("chustatsu-tab.json")));
        assertFalse(Files.exists(folder.resolve("chustatsu-hud.json")));
    }

    private static void assertMatches(Class<?> type, JsonObject moved) {
        int fields = 0;
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isPublic(field.getModifiers())) continue;
            fields++;
            assertTrue(moved.has(field.getName()), field.getName());
        }
        assertEquals(fields, moved.entrySet().size());
    }

    private void write(String name, String content) throws IOException {
        Files.write(folder.resolve(name), content.getBytes(StandardCharsets.UTF_8));
    }

    private JsonObject read(String name) throws IOException {
        return new JsonParser().parse(Files.readString(folder.resolve(name))).getAsJsonObject();
    }
}
