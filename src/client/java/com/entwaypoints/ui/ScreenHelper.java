package com.entwaypoints.ui;

import net.minecraft.client.Minecraft;

public class ScreenHelper {
    public static void openConfigScreen(Minecraft client) {
        client.setScreen(new WaypointConfigScreen(client.screen));
    }
}
