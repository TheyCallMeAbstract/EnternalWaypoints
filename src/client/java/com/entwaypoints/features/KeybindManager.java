package com.entwaypoints.features;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import com.entwaypoints.config.WaypointConfig;
import com.entwaypoints.data.Waypoint;
import com.entwaypoints.ui.WaypointConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;

import java.awt.Color;

public class KeybindManager {
    
    private static KeyMapping configKey;
    private static boolean isConfigPressed = false;

    public static void init() {
        // Register config keybinding
        configKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.entwaypoints.config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyMapping.Category.MISC
        ));

        // Register keybinding handler
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean currentlyPressed = configKey.isDown();
            
            if (currentlyPressed && !isConfigPressed) {
                // Key just pressed - open config screen
                isConfigPressed = true;
                openConfigScreen(client);
            } else if (!currentlyPressed && isConfigPressed) {
                // Key just released
                isConfigPressed = false;
            }
        });
    }

    private static void openConfigScreen(Minecraft client) {
        if (client.player != null) {
            client.setScreen(new WaypointConfigScreen(client.screen));
        }
    }

    /**
     * Gets a friendly display name for a keybinding string
     * Converts "key.keyboard.p" to "P" for display purposes
     */
    public static String getFriendlyKeyName(String keyString) {
        if (keyString == null || keyString.isEmpty()) {
            return "Unbound";
        }
        
        // Remove the "key.keyboard." prefix
        String name = keyString.replace("key.keyboard.", "");
        
        // Convert to uppercase for display
        name = name.toUpperCase();
        
        // Handle special keys with better names
        switch (name) {
            case "LEFT.SHIFT":
            case "LEFT_SHIFT":
                return "LShift";
            case "RIGHT.SHIFT":
            case "RIGHT_SHIFT":
                return "RShift";
            case "LEFT.CONTROL":
            case "LEFT_CONTROL":
                return "LCtrl";
            case "RIGHT.CONTROL":
            case "RIGHT_CONTROL":
                return "RCtrl";
            case "LEFT.ALT":
            case "LEFT_ALT":
                return "LAlt";
            case "RIGHT.ALT":
            case "RIGHT_ALT":
                return "RAlt";
            case "LEFT.WIN":
            case "LEFT_WIN":
                return "LWin";
            case "RIGHT.WIN":
            case "RIGHT_WIN":
                return "RWin";
            case "ESCAPE":
                return "Esc";
            case "DELETE":
                return "Del";
            case "BACKSPACE":
                return "Bksp";
            case "RETURN":
            case "ENTER":
                return "Enter";
            case "SPACE":
                return "Space";
            case "TAB":
                return "Tab";
            case "CAPS.LOCK":
            case "CAPS_LOCK":
                return "Caps";
            case "NUM.LOCK":
            case "NUM_LOCK":
                return "NumLk";
            case "SCROLL.LOCK":
            case "SCROLL_LOCK":
                return "ScrLk";
            case "PRINT.SCREEN":
            case "PRINT_SCREEN":
                return "PrtSc";
            case "PAGE.UP":
            case "PAGE_UP":
                return "PgUp";
            case "PAGE.DOWN":
            case "PAGE_DOWN":
                return "PgDn";
            case "UP":
                return "↑";
            case "DOWN":
                return "↓";
            case "LEFT":
                return "←";
            case "RIGHT":
                return "→";
            case "GRAVE":
                return "`";
            case "MINUS":
                return "-";
            case "EQUALS":
                return "=";
            case "LEFT.BRACKET":
            case "LEFT_BRACKET":
                return "[";
            case "RIGHT.BRACKET":
            case "RIGHT_BRACKET":
                return "]";
            case "BACKSLASH":
                return "\\";
            case "SEMICOLON":
                return ";";
            case "APOSTROPHE":
                return "'";
            case "COMMA":
                return ",";
            case "PERIOD":
                return ".";
            case "SLASH":
                return "/";
            case "WORLD.1":
            case "WORLD_1":
                return "§";
            case "WORLD.2":
            case "WORLD_2":
                return "½";
            default:
                // Handle function keys (f1, f2, etc.)
                if (name.startsWith("F") && name.length() <= 3) {
                    return name;
                }
                // Handle numpad keys
                if (name.startsWith("KP_")) {
                    return "Num" + name.substring(3);
                }
                return name;
        }
    }
    
    /**
     * Gets the display name from a KeyMapping object
     */
    public static String getKeyDisplayName(KeyMapping keyMapping) {
        if (keyMapping == null) return "Unbound";
        return keyMapping.getTranslatedKeyMessage().getString();
    }
    
    /**
     * Updates the config file with current keybinding values from Minecraft's options
     * Call this when the config screen closes to persist any key changes
     */
    public static void syncToConfig() {
        // Keybindings are automatically saved by Minecraft's options system
        // This method is kept for API compatibility
        com.entwaypoints.config.EnhancedWaypointConfig.getInstance().save();
    }
}
