package com.entwaypoints.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive configuration system for waypoint customization
 * Supports beacon appearance, behavior, UI, and presets
 */
public class EnhancedWaypointConfig {
    private static File getConfigFile() {
        try {
            return FabricLoader.getInstance().getConfigDir().resolve("entwaypoints-enhanced.json").toFile();
        } catch (Exception e) {
            return new File("entwaypoints-enhanced.json");
        }
    }
    
    private static File getPresetsDir() {
        try {
            return FabricLoader.getInstance().getConfigDir().resolve("entwaypoints-presets").toFile();
        } catch (Exception e) {
            return new File("entwaypoints-presets");
        }
    }
    
    private static final File CONFIG_FILE = getConfigFile();
    private static final File PRESETS_DIR = getPresetsDir();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Core functionality settings
    public boolean autoSharePing = true;
    public boolean previewEnabled = true;
    public float previewOpacity = 0.5f;
    public boolean showDistanceInPreview = true;
    public double maxPingDistance = 50.0;

    // Beacon Appearance Settings
    public BeaconAppearance beaconAppearance = new BeaconAppearance();
    
    // Rendering Settings
    public RenderingSettings rendering = new RenderingSettings();
    
    // UI Settings
    public UISettings ui = new UISettings();
    
    // Keybind Settings
    public KeybindSettings keybinds = new KeybindSettings();
    
    // Preset System
    public String currentPreset = "default";
    public Map<String, PresetData> presets = new HashMap<>();

    // Singleton instance
    private static EnhancedWaypointConfig instance;

    public static EnhancedWaypointConfig getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        // Ensure presets directory exists
        if (!PRESETS_DIR.exists()) {
            PRESETS_DIR.mkdirs();
            createDefaultPresets();
        }

        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                instance = GSON.fromJson(reader, EnhancedWaypointConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
                instance = new EnhancedWaypointConfig();
            }
        }
        
        if (instance == null) {
            instance = new EnhancedWaypointConfig();
            save();
        }
        
        // Ensure default presets exist
        ensureDefaultPresets();
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void createDefaultPresets() {
        // Create default preset files
        PresetData classic = new PresetData();
        classic.name = "Classic";
        classic.description = "Traditional Minecraft beacon appearance";
        classic.beaconAppearance = BeaconAppearance.createClassic();
        savePreset("default", classic);

        PresetData neon = new PresetData();
        neon.name = "Neon";
        neon.description = "Bright, modern beacon with enhanced glow";
        neon.beaconAppearance = BeaconAppearance.createNeon();
        savePreset("neon", neon);

        PresetData subtle = new PresetData();
        subtle.name = "Subtle";
        subtle.description = "Minimal, understated beacon design";
        subtle.beaconAppearance = BeaconAppearance.createSubtle();
        savePreset("subtle", subtle);
    }

    private static void ensureDefaultPresets() {
        if (instance.presets.isEmpty()) {
            createDefaultPresets();
            // Do not call load() or loadPresetsFromFiles() here to avoid recursion loop
            // Instead, manually add the default presets to the instance map
            
            // Re-create them in memory and add to map
            PresetData classic = new PresetData();
            classic.name = "Classic";
            classic.description = "Traditional Minecraft beacon appearance";
            classic.beaconAppearance = BeaconAppearance.createClassic();
            instance.presets.put("default", classic);

            PresetData neon = new PresetData();
            neon.name = "Neon";
            neon.description = "Bright, modern beacon with enhanced glow";
            neon.beaconAppearance = BeaconAppearance.createNeon();
            instance.presets.put("neon", neon);

            PresetData subtle = new PresetData();
            subtle.name = "Subtle";
            subtle.description = "Minimal, understated beacon design";
            subtle.beaconAppearance = BeaconAppearance.createSubtle();
            instance.presets.put("subtle", subtle);
        }
    }

    private static void loadPresetsFromFiles() {
        if (PRESETS_DIR.exists() && PRESETS_DIR.isDirectory()) {
            File[] presetFiles = PRESETS_DIR.listFiles((dir, name) -> name.endsWith(".json"));
            if (presetFiles != null) {
                for (File presetFile : presetFiles) {
                    String presetId = presetFile.getName().replace(".json", "");
                    PresetData preset = loadPreset(presetId);
                    if (preset != null) {
                        instance.presets.put(presetId, preset);
                    }
                }
            }
        }
    }

    public static void savePreset(String id, PresetData preset) {
        File presetFile = new File(PRESETS_DIR, id + ".json");
        try (FileWriter writer = new FileWriter(presetFile)) {
            GSON.toJson(preset, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static PresetData loadPreset(String id) {
        File presetFile = new File(PRESETS_DIR, id + ".json");
        if (presetFile.exists()) {
            try (FileReader reader = new FileReader(presetFile)) {
                return GSON.fromJson(reader, PresetData.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public void applyPreset(String id) {
        PresetData preset = loadPreset(id);
        if (preset != null) {
            this.beaconAppearance = preset.beaconAppearance;
            if (preset.rendering != null) {
                this.rendering = preset.rendering;
            }
            if (preset.ui != null) {
                this.ui = preset.ui;
            }
            this.currentPreset = id;
            save();
        }
    }

    public void saveAsPreset(String id, String name, String description) {
        PresetData preset = new PresetData();
        preset.name = name;
        preset.description = description;
        preset.beaconAppearance = this.beaconAppearance;
        preset.rendering = this.rendering;
        preset.ui = this.ui;
        
        this.presets.put(id, preset);
        savePreset(id, preset);
        save();
    }

    // Static nested classes for organized configuration
    public static class BeaconAppearance {
        // Frame Settings
        public float frameWidth = 1.0f;
        public float frameHeight = 1.0f;
        public float frameDepth = 1.0f;
        public float frameOpacity = 1.0f;
        public boolean frameEnabled = true;
        public String frameTexture = "minecraft:textures/block/glass.png";
        
        // Beam Settings
        public float beamHeight = 256f;
        public float beamInnerRadius = 0.2f;
        public float beamOuterRadius = 0.25f;
        public float beamOpacity = 1.0f;
        public boolean beamEnabled = true;
        public String beamTexture = "minecraft:textures/entity/beacon_beam.png";
        
        // Animation Settings
        public float rotationSpeed = 0.2f;
        public boolean rotationEnabled = true;
        public float pulseSpeed = 0.0f;
        public boolean pulseEnabled = false;
        
        // Color Settings
        public int defaultRed = 255;
        public int defaultGreen = 255;
        public int defaultBlue = 255;
        public boolean useWaypointColors = true;

        // Preset factories
        public static BeaconAppearance createClassic() {
            BeaconAppearance classic = new BeaconAppearance();
            classic.frameWidth = 1.0f;
            classic.frameHeight = 1.0f;
            classic.frameDepth = 1.0f;
            classic.frameOpacity = 0.8f;
            classic.beamInnerRadius = 0.2f;
            classic.beamOuterRadius = 0.25f;
            classic.beamOpacity = 0.7f;
            classic.rotationSpeed = 0.2f;
            return classic;
        }

        public static BeaconAppearance createNeon() {
            BeaconAppearance neon = new BeaconAppearance();
            neon.frameWidth = 0.8f;
            neon.frameHeight = 0.8f;
            neon.frameDepth = 0.8f;
            neon.frameOpacity = 1.0f;
            neon.beamInnerRadius = 0.15f;
            neon.beamOuterRadius = 0.35f;
            neon.beamOpacity = 1.0f;
            neon.rotationSpeed = 0.5f;
            neon.pulseEnabled = true;
            neon.pulseSpeed = 0.3f;
            return neon;
        }

        public static BeaconAppearance createSubtle() {
            BeaconAppearance subtle = new BeaconAppearance();
            subtle.frameWidth = 1.0f;
            subtle.frameHeight = 0.5f;
            subtle.frameDepth = 1.0f;
            subtle.frameOpacity = 0.4f;
            subtle.beamInnerRadius = 0.1f;
            subtle.beamOuterRadius = 0.15f;
            subtle.beamOpacity = 0.3f;
            subtle.rotationSpeed = 0.1f;
            return subtle;
        }
    }

    public static class RenderingSettings {
        // Distance Settings
        public float maxRenderDistance = 256f;
        public boolean fadeWithDistance = true;
        public float fadeStartDistance = 64f;
        
        // Performance Settings
        public boolean limitFrameRate = true;
        public int targetFrameRate = 60;
        public boolean reduceParticles = false;
        
        // Quality Settings
        public boolean enableGlow = true;
        public boolean enableShadows = false;
        public float glowIntensity = 0.5f;
        
        // Text Settings
        public boolean showLabels = true;
        public boolean showDistance = true;
        public float labelScale = 1.0f;
        public boolean backgroundForText = true;
    }

    public static class UISettings {
        // Panel Settings
        public boolean showConfigButton = true;
        public boolean enableTooltips = true;
        public String panelTheme = "default";
        
        // Preview Settings
        public boolean showPreviewInConfig = true;
        public float previewRotationSpeed = 1.0f;
        public boolean autoRotatePreview = true;
        public float cameraDistance = 15.0f;
        public float cameraYaw = 45.0f;
        public float cameraPitch = 30.0f;
        
        // Color Picker Settings
        public boolean useAdvancedColorPicker = true;
        public boolean showColorHistory = true;
        public int maxColorHistory = 10;
    }

    public static class KeybindSettings {
        // Core keybinds
        @SerializedName("ping_key")
        public String pingKey = "key.keyboard.p";
        
        @SerializedName("config_key")
        public String configKey = "key.keyboard.k";
        
        @SerializedName("cycle_waypoint_key")
        public String cycleWaypointKey = "key.keyboard.tab";
        
        @SerializedName("clear_waypoints_key")
        public String clearWaypointsKey = "key.keyboard.delete";
        
        // Modifier keys
        @SerializedName("precision_modifier")
        public String precisionModifier = "key.keyboard.left.shift";
        
        @SerializedName("speed_modifier")
        public String speedModifier = "key.keyboard.left.control";
    }

    public static class PresetData {
        public String name;
        public String description;
        public BeaconAppearance beaconAppearance;
        public RenderingSettings rendering;
        public UISettings ui;
        
        public PresetData() {
            // Initialize with defaults
            beaconAppearance = new BeaconAppearance();
            rendering = new RenderingSettings();
            ui = new UISettings();
        }
    }
}