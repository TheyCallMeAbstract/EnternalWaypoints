# Implementation Plan: Ponder Preview Restructuring

Restructure the waypoint preview system to use the Ponder library for smooth, cinematic 3D previews while maintaining standalone compatibility.

## Phase 1: Infrastructure & Dependencies

- [ ] **Modify `build.gradle`**
    - Add Ponder maven repository: `https://maven.createmod.net/`
    - Add dependency: `modImplementation "net.createmod.ponder:ponder-fabric:1.21.1"`
    - Include dependency for standalone: `include "net.createmod.ponder:ponder-fabric:1.21.1"`
- [ ] **Refresh Gradle** and verify dependency resolution.

## Phase 2: Core Ponder Integration

- [ ] **Implement `WaypointPonderPlugin`**
    - Create `com.entwaypoints.ponder.WaypointPonderPlugin`
    - Register `WAYPOINT_PREVIEW` scene type.
- [ ] **Implement `WaypointSceneBuilder`**
    - Create `com.entwaypoints.ponder.WaypointSceneBuilder`
    - Add methods for world capture and marker animation.
    - Setup default "Orbit" camera instruction.

## Phase 3: UI Components

- [ ] **Implement `PonderPreviewWidget`**
    - Create `com.entwaypoints.render.PonderPreviewWidget`
    - Integrate `PonderScene` and `PonderWorld`.
    - Implement rendering and input handling.
- [ ] **Refactor `WaypointPreviewRenderer`**
    - Switch from custom pipeline to `PonderPreviewWidget`.
    - Keep 2D fallback as a safety measure.

## Phase 4: Integration & Cleanup

- [ ] **Update UI Screens**
    - Update `WaypointListScreen` to use the new widget.
    - Update `WaypointEditScreen` to use the new widget.
- [ ] **Remove Legacy Pipeline**
    - Delete `WaypointPreviewPipeline.java`
    - Delete `PreviewCamera.java`
    - Delete `PreviewViewport.java`
    - Delete `PreviewBlock.java`
    - Delete `ProjectionBuilder.java`
    - Delete `RenderStateManager.java`
    - Delete `MouseInputHandler.java`

## Phase 5: Verification

- [ ] **Standalone Check**: Verify mod works without Create mod installed.
- [ ] **Visual Polish**: Ensure camera transitions and block reveals are smooth.
