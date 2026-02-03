package com.entwaypoints.features;

import com.entwaypoints.data.Waypoint;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class DynamicWaypointSelector {
    private static KeyMapping cycleKey;
    private static Waypoint selectedWaypoint;

    public static void init() {
        cycleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.entwaypoints.cycle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_BRACKET,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cycleKey.consumeClick()) {
                cycleNextWaypoint();
            }
        });
    }

    private static void cycleNextWaypoint() {
        List<Waypoint> waypoints = ChatWaypointManager.getWaypoints();
        if (waypoints.isEmpty()) {
            selectedWaypoint = null;
            return;
        }

        if (selectedWaypoint == null) {
            selectedWaypoint = waypoints.get(0);
        } else {
            int index = waypoints.indexOf(selectedWaypoint);
            if (index == -1 || index == waypoints.size() - 1) {
                selectedWaypoint = waypoints.get(0);
            } else {
                selectedWaypoint = waypoints.get(index + 1);
            }
        }
    }

    public static Waypoint getSelectedWaypoint() {
        // Validate selection
        if (selectedWaypoint != null && (selectedWaypoint.isExpired() || !ChatWaypointManager.getWaypoints().contains(selectedWaypoint))) {
            selectedWaypoint = null;
        }
        return selectedWaypoint;
    }
}
