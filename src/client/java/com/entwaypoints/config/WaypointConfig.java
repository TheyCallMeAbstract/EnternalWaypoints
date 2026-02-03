package com.entwaypoints.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class WaypointConfig {
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("entwaypoints.json").toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Settings
    public boolean autoSharePing = true;
    public boolean previewEnabled = true;
    public float previewOpacity = 0.5f;
    public boolean showDistanceInPreview = true;
    public double maxPingDistance = 50.0;

    // Singleton instance
    private static WaypointConfig instance;

    public static WaypointConfig getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                instance = GSON.fromJson(reader, WaypointConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        if (instance == null) {
            instance = new WaypointConfig();
            save();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
