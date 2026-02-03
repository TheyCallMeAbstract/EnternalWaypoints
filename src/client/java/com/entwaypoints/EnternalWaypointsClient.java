package com.entwaypoints;

import net.fabricmc.api.ClientModInitializer;

public class EnternalWaypointsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		com.entwaypoints.features.ChatWaypointManager.init();
		com.entwaypoints.features.PingWaypointManager.init();
		com.entwaypoints.features.DynamicWaypointSelector.init();
		com.entwaypoints.features.KeybindManager.init();
		com.entwaypoints.render.WaypointRenderer.init();
		com.entwaypoints.config.EnhancedWaypointConfig.load();
	}
}
