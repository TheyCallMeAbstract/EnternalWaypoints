---
date: 2026-02-04
topic: "Ponder Preview System Restructuring"
status: draft
---

## Problem Statement

The current waypoint preview system uses a custom, manual OpenGL-based rendering pipeline. While functional, it is difficult to maintain, lacks smooth animation capabilities, and is hard to extend with cinematic features. We want to leverage the **Ponder library** (based on Create's pondering system) to create a more robust, animated, and visually appealing preview system.

## Constraints

- **Standalone Operation**: The mod must function without requiring the full Create mod.
- **Minecraft 1.21.10**: Must target the latest project version.
- **Performance**: Must remain efficient enough for use in list views and edit screens.
- **Compatibility**: Must handle cases where world data is unavailable or waypoints are in unloaded dimensions.

## Approach

We will replace the existing `WaypointPreviewRenderer` and its associated pipeline with a **Ponder-driven architecture**. This involves integrating the Ponder library as a standalone dependency and building a custom scene management layer on top of it.

**I'm choosing this approach because:**
- Ponder provides a battle-tested animation and camera system.
- It simplifies the rendering code by abstracting the low-level GL calls.
- It allows for "cinematic" previews (e.g., smooth orbits, block reveals) with minimal effort.

## Architecture

The new system follows a **Plugin-Scene-Widget** pattern:

**Plugin Layer**: Integrates with the Ponder library's registration system.
**Scene Layer**: Defines how waypoints are visualized in a 3D space.
**Widget Layer**: Provides the UI component for rendering these scenes.

## Components and Responsibilities

### `WaypointPonderPlugin`
- Registers all waypoint-related ponder scenes.
- Acts as the bridge between our mod's data and the Ponder engine.

### `WaypointSceneBuilder`
- Extends the standard Ponder scene builder with waypoint-specific logic.
- **Responsibilities**:
    - Capturing block snapshots from the world.
    - Placing and animating the Waypoint Marker.
    - Setting up the default "Orbit" camera animation.

### `PonderPreviewWidget`
- A reusable GUI component that renders a `PonderScene`.
- Handles mouse input for manual camera control (overriding the auto-orbit).
- Manages the lifecycle of the `PonderWorld` used for the preview.

### `WaypointSceneRegistry`
- A central registry to manage different preview "styles" (e.g., "Minimal", "Environment", "Cinematic").

## Data Flow

1. **Initialization**: On client startup, `WaypointPonderPlugin` registers the `WAYPOINT_PREVIEW` scene type.
2. **Trigger**: A user opens the Waypoint List or Edit screen.
3. **Capture**: The system captures a small region (e.g., 3x3x3) around the waypoint coordinates.
4. **Build**: `WaypointSceneBuilder` constructs a `PonderScene` using the captured blocks and adds a marker element.
5. **Tick/Render**: The `PonderPreviewWidget` ticks the scene (updating animations) and renders it using Ponder's rendering engine.

## Error Handling Strategy

- **Generic Environment**: If the waypoint location is not loaded, the system will use a "placeholder" environment (e.g., a simple grass platform).
- **Graceful Degradation**: If the 3D scene fails to load, the widget will automatically fall back to the existing 2D icon renderer.
- **Resource Management**: The `PonderWorld` and associated buffers will be cleared when the UI is closed to prevent memory leaks.

## Testing Strategy

- **Scene Logic**: Verify that `WaypointSceneBuilder` correctly translates waypoint coordinates into scene instructions.
- **Animation Smoothness**: Manual verification of `LerpedFloat` transitions.
- **Performance**: Measure frame time impact when multiple previews are active (if applicable).

## Open Questions

- **Dependency Source**: Confirm the exact Maven coordinates for the standalone Ponder library compatible with 1.21.10.
- **Multi-dimension Previews**: How to handle block data for waypoints in dimensions other than the current one? (Likely need a "cached" snapshot or a generic view).
