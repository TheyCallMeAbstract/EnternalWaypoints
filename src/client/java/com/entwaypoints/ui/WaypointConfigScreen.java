package com.entwaypoints.ui;

import com.entwaypoints.config.EnhancedWaypointConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Main configuration screen with structured panels and real-time 3D preview
 */
public class WaypointConfigScreen extends Screen {
    private final Screen lastScreen;
    private EnhancedWaypointConfig config;
    
    // GUI Scale management
    private int originalGuiScale = -1;
    private static final int FORCED_GUI_SCALE = 2;
    
    // UI Components
    private WaypointPreviewWidget previewWidget;
    private TabButton currentTab = TabButton.APPEARANCE;
    
    // Appearance Tab Components
    private ConfigSlider frameWidthSlider;
    private ConfigSlider frameHeightSlider;
    private ConfigSlider frameOpacitySlider;
    private ConfigSlider beamHeightSlider;
    private ConfigSlider beamRadiusSlider;
    private ConfigSlider beamOpacitySlider;
    private ConfigSlider rotationSpeedSlider;
    private CycleButton<Boolean> frameEnabledButton;
    private CycleButton<Boolean> beamEnabledButton;
    private CycleButton<Boolean> rotationEnabledButton;
    
    // Rendering Tab Components
    private ConfigSlider renderDistanceSlider;
    private ConfigSlider fadeDistanceSlider;
    private ConfigSlider glowIntensitySlider;
    private ConfigSlider labelScaleSlider;
    private CycleButton<Boolean> fadeWithDistanceButton;
    private CycleButton<Boolean> enableGlowButton;
    private CycleButton<Boolean> showLabelsButton;
    
    // Preset Components
    private CycleButton<String> presetSelector;
    private Button savePresetButton;
    private Button deletePresetButton;
    private EditBox presetNameField;
    private EditBox presetDescField;
    
    // Keybind Tab Components
    private Button pingKeyButton;
    private Button configKeyButton;
    private Button cycleKeyButton;
    private Button clearKeyButton;

    public WaypointConfigScreen(Screen lastScreen) {
        super(Component.literal("Waypoint Configuration"));
        this.lastScreen = lastScreen;
        this.config = EnhancedWaypointConfig.getInstance();
    }
    
    @Override
    public void added() {
        super.added();
        // Save original GUI scale and force to scale 2
        if (this.minecraft != null && this.minecraft.options != null) {
            originalGuiScale = this.minecraft.options.guiScale().get();
            if (originalGuiScale != FORCED_GUI_SCALE) {
                this.minecraft.options.guiScale().set(FORCED_GUI_SCALE);
                this.minecraft.resizeDisplay();
            }
        }
        
        // Note: Slider mouse handling is done through the widget's built-in event handling
        // The forced GUI scale ensures coordinates match between mouse and widgets
    }
    
    private void restoreOriginalGuiScale() {
        if (this.minecraft != null && this.minecraft.options != null && originalGuiScale != -1) {
            int currentScale = this.minecraft.options.guiScale().get();
            if (currentScale != originalGuiScale) {
                this.minecraft.options.guiScale().set(originalGuiScale);
                this.minecraft.resizeDisplay();
            }
        }
    }

    @Override
    public void init() {
        super.init();
        
        int midX = this.width / 2;
        int contentWidth = 400; // Total width of content
        int startX = midX - contentWidth / 2;
        
        // Create preview widget
        // Positioned on the right side of the content area
        previewWidget = new WaypointPreviewWidget(midX + 10, 50, 180, 180);
        
        // Create tab buttons
        int tabWidth = 80;
        int tabSpacing = 4;
        int totalTabWidth = (tabWidth + tabSpacing) * TabButton.values().length - tabSpacing;
        int tabStartX = midX - totalTabWidth / 2;
        int tabY = 25;
        
        for (TabButton tab : TabButton.values()) {
            Button tabButton = Button.builder(Component.literal(tab.getDisplayName()), button -> {
                currentTab = tab;
                rebuildConfigWidgets();
            }).bounds(tabStartX, tabY, tabWidth, 20).build();
            
            addRenderableWidget(tabButton);
            tabStartX += tabWidth + tabSpacing;
        }
        
        // Create preset selector at the top right
        presetSelector = CycleButton.builder(Component::literal)
            .withValues("default", "neon", "subtle")
            .withInitialValue(config.currentPreset)
            .withTooltip(preset -> Tooltip.create(Component.literal(getPresetDescription(preset))))
            .create(this.width - 130, 5, 120, 20, Component.literal("Preset:"), (button, preset) -> {
                config.applyPreset(preset);
                refreshAllWidgets();
            });
        addRenderableWidget(presetSelector);
        
        savePresetButton = Button.builder(Component.literal("Save"), button -> {
            openSavePresetDialog();
        }).bounds(this.width - 220, 5, 80, 20).build();
        addRenderableWidget(savePresetButton);
        
        // Build initial widgets for current tab
        rebuildConfigWidgets();
    }

    private void rebuildConfigWidgets() {
        // Clear existing widgets except tabs and preset controls
        clearConfigWidgets();
        
        switch (currentTab) {
            case APPEARANCE:
                buildAppearanceTab();
                break;
            case RENDERING:
                buildRenderingTab();
                break;
            case KEYBINDS:
                buildKeybindsTab();
                break;
            case PRESETS:
                buildPresetsTab();
                break;
        }
        
        // Always add preview widget and close button
        addRenderableWidget(previewWidget);
        
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            config.save();
            onClose();
        }).bounds(this.width / 2 - 100, this.height - 25, 200, 20).build());
    }

    private void clearConfigWidgets() {
        // We need to clear renderables and children, but keep the persistent ones
        this.clearWidgets(); // This clears everything
        
        // Re-add tabs
        int midX = this.width / 2;
        int tabWidth = 80;
        int tabSpacing = 4;
        int totalTabWidth = (tabWidth + tabSpacing) * TabButton.values().length - tabSpacing;
        int tabStartX = midX - totalTabWidth / 2;
        int tabY = 25;
        
        for (TabButton tab : TabButton.values()) {
            Button tabButton = Button.builder(Component.literal(tab.getDisplayName()), button -> {
                currentTab = tab;
                rebuildConfigWidgets();
            }).bounds(tabStartX, tabY, tabWidth, 20).build();
            addRenderableWidget(tabButton);
            tabStartX += tabWidth + tabSpacing;
        }
        
        addRenderableWidget(presetSelector);
        addRenderableWidget(savePresetButton);
    }

    private void buildAppearanceTab() {
        int midX = this.width / 2;
        int x = midX - 190; // Left column
        int y = 60;
        int spacing = 24;
        int width = 180;
        
        // Frame Settings
        y += 15;
        
        frameEnabledButton = CycleButton.booleanBuilder(Component.literal("Enabled"), Component.literal("Disabled"))
            .withInitialValue(config.beaconAppearance.frameEnabled)
            .create(x, y, width, 20, Component.literal("Frame"), (button, enabled) -> {
                config.beaconAppearance.frameEnabled = enabled;
                previewWidget.updateConfig();
            });
        addRenderableWidget(frameEnabledButton);
        y += spacing;
        
        frameWidthSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Width: "), Component.literal(""), 
            0.1, 2.0, config.beaconAppearance.frameWidth, 0.1, val -> {
                config.beaconAppearance.frameWidth = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(frameWidthSlider);
        y += spacing;
        
        frameHeightSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Height: "), Component.literal(""), 
            0.1, 2.0, config.beaconAppearance.frameHeight, 0.1, val -> {
                config.beaconAppearance.frameHeight = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(frameHeightSlider);
        y += spacing;
        
        frameOpacitySlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Opacity: "), Component.literal(""), 
            0.0, 1.0, config.beaconAppearance.frameOpacity, 0.05, val -> {
                config.beaconAppearance.frameOpacity = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(frameOpacitySlider);
        y += spacing + 15;
        
        // Beam Settings
        y += 15;
        
        beamEnabledButton = CycleButton.booleanBuilder(Component.literal("Enabled"), Component.literal("Disabled"))
            .withInitialValue(config.beaconAppearance.beamEnabled)
            .create(x, y, width, 20, Component.literal("Beam"), (button, enabled) -> {
                config.beaconAppearance.beamEnabled = enabled;
                previewWidget.updateConfig();
            });
        addRenderableWidget(beamEnabledButton);
        y += spacing;
        
        beamHeightSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Height: "), Component.literal(""), 
            50, 512, config.beaconAppearance.beamHeight, 10, val -> {
                config.beaconAppearance.beamHeight = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(beamHeightSlider);
        y += spacing;
        
        beamRadiusSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Radius: "), Component.literal(""), 
            0.1, 1.0, config.beaconAppearance.beamInnerRadius, 0.05, val -> {
                config.beaconAppearance.beamInnerRadius = val.floatValue();
                config.beaconAppearance.beamOuterRadius = val.floatValue() + 0.05f;
                previewWidget.updateConfig();
            });
        addRenderableWidget(beamRadiusSlider);
        y += spacing;
        
        beamOpacitySlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Opacity: "), Component.literal(""), 
            0.0, 1.0, config.beaconAppearance.beamOpacity, 0.05, val -> {
                config.beaconAppearance.beamOpacity = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(beamOpacitySlider);
        y += spacing + 15;
        
        // Animation Settings
        y += 15;
        
        rotationEnabledButton = CycleButton.booleanBuilder(Component.literal("Enabled"), Component.literal("Disabled"))
            .withInitialValue(config.beaconAppearance.rotationEnabled)
            .create(x, y, width, 20, Component.literal("Rotation"), (button, enabled) -> {
                config.beaconAppearance.rotationEnabled = enabled;
                previewWidget.updateConfig();
            });
        addRenderableWidget(rotationEnabledButton);
        y += spacing;
        
        rotationSpeedSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Speed: "), Component.literal(""), 
            0.0, 2.0, config.beaconAppearance.rotationSpeed, 0.1, val -> {
                config.beaconAppearance.rotationSpeed = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(rotationSpeedSlider);
    }

    private void buildRenderingTab() {
        int midX = this.width / 2;
        int x = midX - 190;
        int y = 60;
        int spacing = 24;
        int width = 180;
        
        // Distance Settings
        y += 15;
        
        renderDistanceSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Render Distance: "), Component.literal(""), 
            50, 512, config.rendering.maxRenderDistance, 10, val -> {
                config.rendering.maxRenderDistance = val.floatValue();
            });
        addRenderableWidget(renderDistanceSlider);
        y += spacing;
        
        fadeWithDistanceButton = CycleButton.booleanBuilder(Component.literal("Enabled"), Component.literal("Disabled"))
            .withInitialValue(config.rendering.fadeWithDistance)
            .create(x, y, width, 20, Component.literal("Distance Fade"), (button, enabled) -> {
                config.rendering.fadeWithDistance = enabled;
            });
        addRenderableWidget(fadeWithDistanceButton);
        y += spacing;
        
        fadeDistanceSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Fade Start: "), Component.literal(""), 
            20, 200, config.rendering.fadeStartDistance, 5, val -> {
                config.rendering.fadeStartDistance = val.floatValue();
            });
        addRenderableWidget(fadeDistanceSlider);
        y += spacing + 15;
        
        // Visual Settings
        y += 15;
        
        enableGlowButton = CycleButton.booleanBuilder(Component.literal("Enabled"), Component.literal("Disabled"))
            .withInitialValue(config.rendering.enableGlow)
            .create(x, y, width, 20, Component.literal("Glow Effect"), (button, enabled) -> {
                config.rendering.enableGlow = enabled;
                previewWidget.updateConfig();
            });
        addRenderableWidget(enableGlowButton);
        y += spacing;
        
        glowIntensitySlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Intensity: "), Component.literal(""), 
            0.0, 2.0, config.rendering.glowIntensity, 0.1, val -> {
                config.rendering.glowIntensity = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(glowIntensitySlider);
        y += spacing + 15;
        
        // Text Settings
        y += 15;
        
        showLabelsButton = CycleButton.booleanBuilder(Component.literal("Enabled"), Component.literal("Disabled"))
            .withInitialValue(config.rendering.showLabels)
            .create(x, y, width, 20, Component.literal("Show Labels"), (button, enabled) -> {
                config.rendering.showLabels = enabled;
                previewWidget.updateConfig();
            });
        addRenderableWidget(showLabelsButton);
        y += spacing;
        
        labelScaleSlider = new ConfigSlider(x, y, width, 20, 
            Component.literal("Scale: "), Component.literal(""), 
            0.5, 3.0, config.rendering.labelScale, 0.1, val -> {
                config.rendering.labelScale = val.floatValue();
                previewWidget.updateConfig();
            });
        addRenderableWidget(labelScaleSlider);
    }

    private void buildKeybindsTab() {
        int midX = this.width / 2;
        int x = midX - 100; // Centered
        int y = 60;
        int spacing = 28;
        int width = 200;
        
        y += 20;
        
        pingKeyButton = Button.builder(Component.literal("Ping Key: " + config.keybinds.pingKey), button -> {
            // Open keybinding dialog
        }).bounds(x, y, width, 20).build();
        addRenderableWidget(pingKeyButton);
        y += spacing;
        
        configKeyButton = Button.builder(Component.literal("Config Key: " + config.keybinds.configKey), button -> {
            // Open keybinding dialog
        }).bounds(x, y, width, 20).build();
        addRenderableWidget(configKeyButton);
        y += spacing;
        
        cycleKeyButton = Button.builder(Component.literal("Cycle Key: " + config.keybinds.cycleWaypointKey), button -> {
            // Open keybinding dialog
        }).bounds(x, y, width, 20).build();
        addRenderableWidget(cycleKeyButton);
        y += spacing;
        
        clearKeyButton = Button.builder(Component.literal("Clear Key: " + config.keybinds.clearWaypointsKey), button -> {
            // Open keybinding dialog
        }).bounds(x, y, width, 20).build();
        addRenderableWidget(clearKeyButton);
        y += spacing + 20;
    }

    private void buildPresetsTab() {
        int midX = this.width / 2;
        int x = midX - 100; // Centered
        int y = 60;
        int spacing = 24;
        int width = 200;
        
        y += 20;
        
        // Preset name field
        y += 15;
        presetNameField = new EditBox(this.font, x, y, width, 20, Component.literal("Preset Name"));
        presetNameField.setMaxLength(32);
        addRenderableWidget(presetNameField);
        y += spacing + 5;
        
        // Preset description field
        y += 15;
        presetDescField = new EditBox(this.font, x, y, width, 60, Component.literal("Description"));
        presetDescField.setMaxLength(128);
        addRenderableWidget(presetDescField);
        y += 65 + 20;
        
        // Save current settings as preset
        Button saveNewPresetButton = Button.builder(Component.literal("Save Current as Preset"), button -> {
            String name = presetNameField.getValue().trim();
            String desc = presetDescField.getValue().trim();
            if (!name.isEmpty()) {
                String id = name.toLowerCase().replaceAll("[^a-z0-9]", "_");
                config.saveAsPreset(id, name, desc);
                presetNameField.setValue("");
                presetDescField.setValue("");
            }
        }).bounds(x, y, width, 20).build();
        addRenderableWidget(saveNewPresetButton);
        y += spacing + 10;
        
        // Delete preset button
        deletePresetButton = Button.builder(Component.literal("Delete Current Preset"), button -> {
            if (!"default".equals(config.currentPreset)) {
                // Implement preset deletion
                config.currentPreset = "default";
                config.applyPreset("default");
            }
        }).bounds(x, y, width, 20).build();
        addRenderableWidget(deletePresetButton);
    }

    private void refreshAllWidgets() {
        // Refresh all widget values from current config
        previewWidget.updateConfig();
        
        if (frameWidthSlider != null) {
            frameWidthSlider.setValue(config.beaconAppearance.frameWidth);
            frameHeightSlider.setValue(config.beaconAppearance.frameHeight);
            frameOpacitySlider.setValue(config.beaconAppearance.frameOpacity);
            frameEnabledButton.setValue(config.beaconAppearance.frameEnabled);
            
            beamHeightSlider.setValue(config.beaconAppearance.beamHeight);
            beamRadiusSlider.setValue(config.beaconAppearance.beamInnerRadius);
            beamOpacitySlider.setValue(config.beaconAppearance.beamOpacity);
            beamEnabledButton.setValue(config.beaconAppearance.beamEnabled);
            
            rotationSpeedSlider.setValue(config.beaconAppearance.rotationSpeed);
            rotationEnabledButton.setValue(config.beaconAppearance.rotationEnabled);
        }
    }

    private String getPresetDescription(String preset) {
        switch (preset) {
            case "default": return "Traditional Minecraft beacon appearance";
            case "neon": return "Bright, modern beacon with enhanced glow";
            case "subtle": return "Minimal, understated beacon design";
            default: return "Custom preset";
        }
    }

    private void openSavePresetDialog() {
        currentTab = TabButton.PRESETS;
        rebuildConfigWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Do not call renderBackground manually as super.render() handles it
        // this.renderBackground(graphics, mouseX, mouseY, delta);
        
        super.render(graphics, mouseX, mouseY, delta);
        
        // Draw title
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        
        // Draw current tab name
        graphics.drawString(this.font, "Current Tab: " + currentTab.getDisplayName(), 20, 60, 0xAAAAAA);
        
        // Draw labels for current tab
        renderTabLabels(graphics, mouseX, mouseY, delta);
    }

    private void renderTabLabels(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int midX = this.width / 2;
        int x = midX - 190;
        int y = 60;
        
        switch (currentTab) {
            case APPEARANCE:
                renderAppearanceLabels(graphics, x, y);
                break;
            case RENDERING:
                renderRenderingLabels(graphics, x, y);
                break;
            case KEYBINDS:
                renderKeybindsLabels(graphics, midX - 100, y);
                break;
            case PRESETS:
                renderPresetsLabels(graphics, midX - 100, y);
                break;
        }
    }

    private void renderAppearanceLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(this.font, "Frame Settings:", x, y, 0xFFFFFF);
        graphics.drawString(this.font, "Adjust frame appearance", x + 10, y + 15, 0xAAAAAA);
        
        y += 20 + 25 + 25 + 25 + 20;
        graphics.drawString(this.font, "Beam Settings:", x, y, 0xFFFFFF);
        
        y += 20 + 25 + 25 + 25 + 20;
        graphics.drawString(this.font, "Animation:", x, y, 0xFFFFFF);
    }

    private void renderRenderingLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(this.font, "Distance Settings:", x, y, 0xFFFFFF);
        graphics.drawString(this.font, "Control visibility and performance", x + 10, y + 15, 0xAAAAAA);
        
        y += 20 + 25 + 25 + 20;
        graphics.drawString(this.font, "Visual Effects:", x, y, 0xFFFFFF);
        
        y += 20 + 25 + 25 + 20;
        graphics.drawString(this.font, "Text Settings:", x, y, 0xFFFFFF);
    }

    private void renderKeybindsLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(this.font, "Key Bindings:", x, y, 0xFFFFFF);
        graphics.drawString(this.font, "Customize your controls", x + 10, y + 15, 0xAAAAAA);
        
        y += 30 + 30 + 30 + 30 + 30 + 20;
        graphics.drawString(this.font, "Click any button to change the keybinding.", x, y, 0xAAAAAA);
        graphics.drawString(this.font, "Press ESC to cancel, or a new key to set.", x, y + 15, 0xAAAAAA);
    }

    private void renderPresetsLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(this.font, "Preset Management:", x, y, 0xFFFFFF);
        graphics.drawString(this.font, "Save and load configurations", x + 10, y + 15, 0xAAAAAA);
        
        y += 30;
        graphics.drawString(this.font, "Preset Name:", x, y, 0xAAAAAA);
        
        y += 15 + 20 + 5;
        graphics.drawString(this.font, "Description:", x, y, 0xAAAAAA);
    }
    


    @Override
    public void onClose() {
        restoreOriginalGuiScale();
        this.minecraft.setScreen(this.lastScreen);
    }
    
    @Override
    public void removed() {
        super.removed();
        // Ensure GUI scale is restored when screen is removed
        restoreOriginalGuiScale();
    }

    private enum TabButton {
        APPEARANCE("Appearance"),
        RENDERING("Rendering"), 
        KEYBINDS("Keybinds"),
        PRESETS("Presets");
        
        private final String displayName;
        
        TabButton(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}
