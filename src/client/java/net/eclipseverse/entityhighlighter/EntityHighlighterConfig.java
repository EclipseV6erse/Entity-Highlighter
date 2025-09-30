package net.eclipseverse.entityhighlighter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class EntityHighlighterConfig {
    public static float red = 1.0f;
    public static float green = 0.0f;
    public static float blue = 0.0f;
    public static float alpha = 0.3f;

    public static boolean allowMobs = true;
    public static boolean allowArmorStands = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(
            FabricLoader.getInstance().getConfigDir().toFile(),
            "entityhighlighter.json"
    );

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ConfigData data = GSON.fromJson(reader, ConfigData.class);
                if (data != null) {
                    red = data.red;
                    green = data.green;
                    blue = data.blue;
                    alpha = data.alpha;
                    allowMobs = data.allowMobs;
                    allowArmorStands = data.allowArmorStands;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            ConfigData data = new ConfigData();
            data.red = red;
            data.green = green;
            data.blue = blue;
            data.alpha = alpha;
            data.allowMobs = allowMobs;
            data.allowArmorStands = allowArmorStands;
            GSON.toJson(data, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class ConfigData {
        public float red = 1.0f;
        public float green = 0.0f;
        public float blue = 0.0f;
        public float alpha = 0.3f;
        public boolean allowMobs = true;
        public boolean allowArmorStands = true;
    }
}