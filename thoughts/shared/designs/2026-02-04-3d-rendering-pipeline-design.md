# 3D Rendering Pipeline Design

**Date:** 2026-02-04
**Topic:** Waypoint GUI 3D Preview Rendering Pipeline
**Status:** draft

---

## Problem Statement

The current waypoint GUI preview system fails to render a proper 3D view because:
- No perspective projection matrix → flat appearance
- Missing depth buffer → incorrect occlusion
- No GL state management → corrupted UI rendering
- Broken camera interaction → no user control
- Incorrect coordinate mapping → wrong size/position

**Goal:** Implement a complete 3D rendering pipeline that renders waypoint beacons with proper depth, perspective, and user interaction in a GUI preview widget.

---

## Constraints

**Non-negotiables:**
- Must work within Fabric API 1.21.10 (no external 3D libraries)
- Must integrate seamlessly with existing GUI rendering
- Must not interfere with main UI rendering (state isolation)
- Must support mouse interaction (rotate/zoom)
- Must match the visual appearance of in-world waypoints

**Limitations:**
- Minecraft's GUI rendering uses 2D coordinates
- OpenGL state must be carefully managed
- Performance is critical (preview renders every frame)
- Limited to Fabric's provided rendering abstractions

---

## Approach

**Chosen approach:** Build a self-contained 3D rendering pipeline using Fabric API's built-in rendering capabilities (PoseStack, RenderSystem, BufferBuilder).

**Why this approach:**
- Fabric API 1.21.10 already includes all necessary 3D rendering utilities
- `PoseStack`, `RenderSystem`, and `BufferBuilder` are battle-tested
- No additional library dependencies means easier maintenance
- Direct integration with Minecraft's rendering context

**Alternatives considered but rejected:**
- External OpenGL wrappers: Would add unnecessary complexity
- Orthographic projection: Doesn't provide proper depth perception
- Direct LWJGL calls: Breaks Fabric's abstraction layer, risky for updates

---

## Architecture Overview

The preview widget becomes a **mini rendering pipeline** that mirrors how Minecraft renders the 3D world, but isolated to a sub-viewport.

**Core insight:** We're creating a self-contained rendering context with its own viewport, projection matrix, camera, and state management—completely separate from the 2D UI pipeline.

```
┌─────────────────────────────────────┐
│   WaypointConfigScreen (2D UI)     │
│                                     │
│   ┌───────────────────────────┐    │
│   │   PreviewViewport (2D)    │    │
│   │                           │    │
│   │  ┌─────────────────────┐  │    │
│   │  │  3D Rendering      │  │    │
│   │  │  Context            │  │    │
│   │  │                     │  │    │
│   │  │  • Viewport         │  │    │
│   │  │  • Scissor          │  │    │
│   │  │  • Projection       │  │    │
│   │  │  • Camera           │  │    │
│   │  │  • Depth Buffer     │  │    │
│   │  │                     │  │    │
│   │  │  Render: Environment │  │    │
│   │  │          + Beacon   │  │    │
│   │  └─────────────────────┘  │    │
│   └───────────────────────────┘    │
│                                     │
│   ┌───────────────────────────┐    │
│   │   Config Widgets (2D)     │    │
│   └───────────────────────────┘    │
└─────────────────────────────────────┘
```

---

## Key Components

### 1. PreviewViewport (NEW)

**Responsibilities:**
- Define the 2D screen rectangle for 3D rendering
- Manage scissor test to clip rendering to this rectangle
- Coordinate system: screen pixels (origin at top-left)
- Provide viewport dimensions for projection matrix calculation

**Key methods:**
- `getRectangle()` - Returns screen bounds (x, y, width, height)
- `contains(int mouseX, int mouseY)` - Mouse hit testing
- `enableScissor(GuiGraphics)` - Set up scissor test
- `disableScissor(GuiGraphics)` - Disable scissor test

**Properties:**
- `int x` - Screen X position (pixels)
- `int y` - Screen Y position (pixels)
- `int width` - Preview width (pixels)
- `int height` - Preview height (pixels)

---

### 2. PreviewCamera (REDESIGN)

**Responsibilities:**
- Manage camera position (distance from target)
- Manage camera rotation (yaw/pitch)
- Handle user interaction (mouse drag, scroll)
- Provide view matrix for rendering

**Key methods:**
- `rotate(float deltaX, float deltaY)` - Update rotation
- `zoom(float delta)` - Update distance
- `getViewMatrix(PoseStack)` - Apply camera transforms to pose stack
- `reset()` - Reset to default view
- `isMouseControlActive()` - Check if mouse is controlling camera

**Behavior:**
- Drag inside preview: rotate camera (yaw/pitch)
- Scroll over preview: zoom in/out
- Clamp pitch to -89° to +89° (prevent gimbal lock)
- Distance range: 5.0 to 50.0 world units

**Properties:**
- `float yaw` - Horizontal rotation (degrees)
- `float pitch` - Vertical rotation (degrees)
- `float distance` - Distance from target (world units)
- `float rotationSpeed` - Sensitivity for rotation
- `float zoomSpeed` - Sensitivity for zoom

---

### 3. RenderStateManager (NEW)

**Responsibilities:**
- Push/pop OpenGL state to isolate preview rendering
- Enable/disable depth testing
- Manage blend modes
- Ensure proper state cleanup (critical for UI integrity)

**Key states to manage:**
- Depth test: Enable before render, disable after
- Depth function: GL_LEQUAL
- Depth mask: True (write to depth buffer)
- Blend mode: Set up for transparency
- Fog: Disable (preview doesn't need fog)

**Methods:**
- `pushState()` - Save current GL state
- `setupDepthBuffer()` - Enable depth testing
- `setupBlendMode()` - Configure transparency
- `popState()` - Restore GL state
- `tryRender(Runnable renderTask)` - Safe rendering wrapper with guaranteed cleanup

**Critical implementation detail:**
All state changes must be wrapped in try-finally blocks to guarantee cleanup, even if rendering throws an exception.

---

### 4. ProjectionBuilder (NEW)

**Responsibilities:**
- Build perspective projection matrix
- Calculate proper FOV, near/far planes
- Handle aspect ratio for non-square previews

**Projection parameters:**
- FOV: 60 degrees
- Near clip: 0.1 units
- Far clip: 100 units
- Aspect ratio: viewport width / viewport height

**Methods:**
- `buildProjection(PoseStack, float viewportWidth, float viewportHeight)` - Set up perspective matrix
- `calculateAspectRatio(float width, float height)` - Compute aspect ratio
- `getProjectionMatrix()` - Return the final projection matrix

**Implementation approach:**
Use `PoseStack.last().pose()` to get the matrix, then apply perspective transformation using JOML's Matrix4f utilities (included with Minecraft).

---

### 5. WaypointPreviewPipeline (NEW)

**Responsibilities:**
- Orchestrate the entire 3D rendering pipeline
- Coordinate viewport, camera, projection, and state
- Render environment and beacon in proper order
- Handle buffer management and flushing

**Rendering pipeline flow:**
1. Enable scissor for preview area
2. Push OpenGL state
3. Setup viewport
4. Setup projection matrix (perspective)
5. Setup camera (view matrix)
6. Render environment (platform, blocks)
7. Render beacon (frame + beam)
8. Flush buffers
9. Pop OpenGL state
10. Disable scissor

**Methods:**
- `render(GuiGraphics, int screenWidth, int screenHeight)` - Main entry point
- `renderEnvironment(PoseStack, MultiBufferSource)` - Draw preview environment
- `renderBeacon(PoseStack, MultiBufferSource)` - Draw beacon frame and beam
- `flushBuffers(MultiBufferSource)` - Submit vertex buffers to GPU

---

### 6. MouseInputHandler (NEW)

**Responsibilities:**
- Detect mouse events within preview rectangle
- Route events to camera (drag/scroll)
- Prevent mouse events from propagating to UI when controlling camera

**Events to handle:**
- `mouseClicked`: Check if inside preview
- `mouseDragged`: Update camera rotation
- `mouseScrolled`: Update camera zoom
- `mouseReleased`: End camera control

**Methods:**
- `handleMouseEvent(MouseEvent, double mouseX, double mouseY)` - Route to camera
- `isHovering(double mouseX, double mouseY)` - Hit testing
- `captureInput()` - Prevent UI from handling input

---

## Data Flow

### 1. UI Render Cycle (Every Frame)

```
WaypointConfigScreen.render()
│
├─> Render 2D widgets (sliders, buttons, etc.)
│
└─> WaypointPreviewPipeline.render()
    │
    ├─> PreviewViewport.enableScissor()
    │     └─> Set scissor rectangle for preview area
    │
    ├─> RenderStateManager.pushState()
    │     ├─> Save current GL state
    │     ├─> Enable depth test
    │     └─> Setup blend mode
    │
    ├─> ProjectionBuilder.buildProjection()
    │     └─> Set up perspective projection matrix
    │
    ├─> PreviewCamera.getViewMatrix()
    │     └─> Apply camera transforms (translate, rotate)
    │
    ├─> renderEnvironment()
    │     ├─> Push pose stack
    │     ├─> Draw platform (grass blocks)
    │     ├─> Draw pillar (stone blocks)
    │     └─> Pop pose stack
    │
    ├─> renderBeacon()
    │     ├─> Push pose stack
    │     ├─> Draw beacon frame (wireframe/filled)
    │     ├─> Draw beacon beam (transparent quads)
    │     └─> Pop pose stack
    │
    ├─> flushBuffers()
    │     └─> Submit all vertices to GPU
    │
    ├─> RenderStateManager.popState()
    │     └─> Restore original GL state
    │
    └─> PreviewViewport.disableScissor()
          └─> Disable scissor test
```

### 2. Mouse Input Cycle (User Interaction)

```
WaypointConfigScreen.mouse*()
│
└─> MouseInputHandler.handleEvent()
      ├─> Check if mouse is inside preview rectangle
      └─> If yes:
            ├─> MouseDrag → PreviewCamera.rotate()
            └─> MouseScroll → PreviewCamera.zoom()
│
└─> If no, pass event to UI widgets
```

---

## Error Handling Strategy

### State Corruption Prevention

**Problem:** Failing to restore OpenGL state will corrupt the UI.

**Solution:**
```java
RenderStateManager.tryRender(() -> {
    pushState();
    try {
        // Rendering code here
    } finally {
        popState();
    }
});
```

**Key guarantees:**
- `popState()` always runs in `finally` block
- Scissor always disabled, even if rendering fails
- Depth test always disabled after preview

### Viewport/Scissor Mismatch

**Problem:** Scissor rectangle doesn't match projection, causing clipping issues.

**Solution:**
- Use same rectangle for both scissor and viewport
- Validate rectangle bounds before setting up
- Add logging for debugging (dev mode only)

### Matrix Stack Overflow

**Problem:** Forgetting to `popPose()` causes stack overflow.

**Solution:**
- Use try-finally blocks for every `pushPose()`
- Consider using Java's try-with-resources pattern
- Add validation: check stack depth after rendering

### Memory Leaks

**Problem:** Vertex buffers not flushed, accumulating GPU memory.

**Solution:**
- Always call `bufferSource.endBatch()` after rendering
- Use `BufferSource` with proper lifecycle management
- Monitor buffer usage during development

### Fallback Behavior

**Problem:** 3D preview fails, but mod should still work.

**Solution:**
- Wrap preview rendering in try-catch
- On failure: Log error + show fallback 2D preview
- Continue rendering UI normally
- Don't crash the entire screen

---

## Testing Strategy

### Unit Testing

**Matrix transformations:**
- Verify projection matrix produces correct FOV
- Test aspect ratio calculations
- Validate camera rotation clamping

**Coordinate mapping:**
- Screen to world coordinate conversion
- Viewport boundary calculations
- Scissor rectangle alignment

### Integration Testing

**State isolation:**
- Render preview, then verify UI still renders correctly
- Test multiple preview widgets on one screen
- Verify depth buffer doesn't affect other rendering

**User interaction:**
- Mouse drag updates camera yaw/pitch correctly
- Scroll updates camera distance within bounds
- Click outside preview doesn't affect camera

### Visual Testing

**Depth perception:**
- Beacon appears in front of platform
- Objects further away appear smaller
- No rendering order artifacts

**Perspective correctness:**
- Parallel lines converge at vanishing point
- Objects rotate around proper pivot
- Foreshortening is accurate

**State isolation:**
- UI elements outside preview don't flicker
- No color bleeding from preview to UI
- Scissor cleanly clips preview edges

### Performance Testing

**Frame rate:**
- Preview rendering doesn't cause stutter
- No memory leaks after extended use
- Frame time consistent across screen sizes

**GPU usage:**
- Vertex buffers flushed properly
- No unnecessary state changes
- Efficient batching of geometry

---

## Implementation Phases

### Phase 1: Foundation
- Create `PreviewViewport` class
- Create `RenderStateManager` class
- Add scissor rectangle setup in `WaypointConfigScreen`

### Phase 2: Projection and Camera
- Create `ProjectionBuilder` with perspective matrix
- Redesign `PreviewCamera` for proper 3D transforms
- Test camera rotation and zoom

### Phase 3: Pipeline Integration
- Create `WaypointPreviewPipeline` orchestrator
- Wire up all components
- Test basic 3D rendering

### Phase 4: User Interaction
- Create `MouseInputHandler`
- Connect mouse events to camera
- Test drag/scroll controls

### Phase 5: Polish
- Add state isolation validation
- Performance optimization
- Error handling and fallbacks

---

## Open Questions

**Q1:** Should the preview use the same shader pipeline as the main world renderer?

**Answer:** Yes, use `RenderType.beaconBeam()` for the beacon to match in-world appearance exactly. Use `RenderType.lines()` for wireframe. This ensures consistency without custom shaders.

**Q2:** Should we support different environment themes (day/night, different biomes)?

**Answer:** No. Keep it simple: grass platform + stone pillar. The preview is for beacon appearance, not environmental context. Adding biomes complicates rendering unnecessarily.

**Q3:** Should the preview auto-rotate like the current implementation?

**Answer:** Yes, but make it optional. Auto-rotation is useful for showcasing the beacon, but users should be able to disable it for manual inspection.

**Q4:** What should happen if the preview fails to initialize?

**Answer:** Show a fallback 2D preview (static image or icon) and log the error. The config screen should remain functional even without 3D preview.

---

## Fabric API Dependencies

**Required modules (all included in fabric-api):**
- `net.fabricmc.fabric.api.client.rendering.v1` - Rendering API
- `com.mojang.blaze3d.vertex.PoseStack` - Matrix transformations
- `com.mojang.blaze3d.systems.RenderSystem` - GL state management
- `com.mojang.blaze3d.vertex.BufferBuilder` - Vertex buffer management
- `org.joml.Matrix4f` - Matrix math (included with Minecraft)

**No external dependencies required.** All 3D rendering capabilities are built into Fabric API 1.21.10.
