package com.deathclip;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;

public class DeathClipConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static DeathClipConfig instance;

    public String host = "localhost";
    public int port = 4455;
    public String password = "";
    public int delaySeconds = 0;
    public Triggers triggers = new Triggers();

    public static class Triggers {
        public boolean death = true;
        public boolean kill = true;
        public boolean advancement = false;
        public boolean lowHealth = false;
        public float lowHealthThreshold = 3.0f;
        public boolean manualKey = true;
    }

    public static DeathClipConfig getInstance() {
        return instance;
    }

    public static void load() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("deathclip.json");
        File configFile = configPath.toFile();

        if (configFile.exists()) {
            try (Reader reader = new FileReader(configFile)) {
                instance = GSON.fromJson(reader, DeathClipConfig.class);
                if (instance == null) instance = new DeathClipConfig();
                if (instance.triggers == null) instance.triggers = new Triggers();
            } catch (IOException e) {
                DeathClipMod.LOGGER.error("Failed to load config: {}", e.getMessage());
                instance = new DeathClipConfig();
            }
        } else {
            instance = new DeathClipConfig();
            save();
        }
    }

    public static void save() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("deathclip.json");
        try (Writer writer = new FileWriter(configPath.toFile())) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            DeathClipMod.LOGGER.error("Failed to save config: {}", e.getMessage());
        }
    }
}
