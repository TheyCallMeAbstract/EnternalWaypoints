package com.entwaypoints.features;

import com.entwaypoints.ui.WaypointConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class KeybindManager {
    public static KeyMapping configKey;
    public static KeyMapping clearKey;

    public static void init() {
        configKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.entwaypoints.config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyMapping.Category.MISC
        ));

        clearKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.entwaypoints.clear",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_DELETE,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (configKey.consumeClick()) {
                client.setScreen(new WaypointConfigScreen(client.screen));
            }
            
            while (clearKey.consumeClick()) {
                ChatWaypointManager.clear();
                if (client.player != null) {
                    client.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Waypoints cleared"), true);
                }
            }
        });
    }
}
