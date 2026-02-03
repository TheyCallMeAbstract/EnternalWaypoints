package com.entwaypoints.config;

import com.entwaypoints.data.Waypoint;
import com.entwaypoints.features.ChatWaypointManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("entwaypoints.json").toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            // We might want to save persistent waypoints here.
            // For now, let's just save a placeholder or settings.
            // Since the design focuses on chat/ping waypoints which are temporary,
            // maybe we don't need to save them?
            // But the design mentioned "Persistent waypoints".
            // Let's assume we want to save them.
            
            // However, ChatWaypointManager currently only has temporaryWaypoints.
            // We should add persistent support if needed.
            // For this iteration, I'll implement the structure but maybe not save temporary ones.
            
            // If we have persistent waypoints, we save them.
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) return;
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            // Load logic
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
