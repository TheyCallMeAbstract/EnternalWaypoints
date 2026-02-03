package com.entwaypoints.features;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import com.entwaypoints.config.WaypointConfig;
import com.entwaypoints.data.Waypoint;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class PingWaypointManager {
    private static KeyMapping pingKey;
    private static boolean isPingPressed = false;
    private static Waypoint previewWaypoint;

    public static void init() {
        pingKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.entwaypoints.ping",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean currentlyPressed = pingKey.isDown();
            
            if (currentlyPressed && !isPingPressed) {
                // Key just pressed
                isPingPressed = true;
                if (WaypointConfig.getInstance().previewEnabled) {
                    updatePreview(client);
                }
            } else if (!currentlyPressed && isPingPressed) {
                // Key just released
                isPingPressed = false;
                handleRelease(client);
                previewWaypoint = null;
            } else if (currentlyPressed && isPingPressed) {
                // Key held
                if (WaypointConfig.getInstance().previewEnabled) {
                    updatePreview(client);
                }
            }
        });
    }

    private static void updatePreview(Minecraft client) {
        if (client.player == null || client.level == null) return;
        
        BlockPos pos = getAimedBlockPos(client.player, WaypointConfig.getInstance().maxPingDistance);
        if (pos != null) {
            // Create or update preview waypoint
            // Use a distinct color for preview (e.g., Cyan)
            previewWaypoint = new Waypoint("Aiming...", pos, Color.CYAN, 0);
        } else {
            previewWaypoint = null;
        }
    }

    private static void handleRelease(Minecraft client) {
        if (client.player == null || client.level == null) return;

        // If auto-share is enabled, send coordinates
        if (WaypointConfig.getInstance().autoSharePing) {
            BlockPos pos = getAimedBlockPos(client.player, WaypointConfig.getInstance().maxPingDistance);
            if (pos != null) {
                String msg = String.format("x: %d, y: %d, z: %d", pos.getX(), pos.getY(), pos.getZ());
                client.player.connection.sendChat(msg);
            }
        }
    }

    public static Waypoint getPreviewWaypoint() {
        return previewWaypoint;
    }

    private static BlockPos getAimedBlockPos(Player player, double distance) {
        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 viewVec = player.getViewVector(1.0F);
        Vec3 endPos = eyePos.add(viewVec.x * distance, viewVec.y * distance, viewVec.z * distance);

        BlockHitResult hitResult = player.level().clip(new ClipContext(
                eyePos,
                endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            return hitResult.getBlockPos();
        }
        return null;
    }
}
