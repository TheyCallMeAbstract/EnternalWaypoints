# EnternalWaypoints

A standalone Fabric mod for Minecraft that provides a lightweight, OdinFabric-compatible waypoint system. This mod allows players to share, track, and customize waypoints with ease.

> **Note**: This mod was created at the request of **EnternalForever**.
> **Warning**: This is a **prototype** version and is **not production ready**. Expect bugs and potential breaking changes.

## Features

- **Chat Waypoint Parsing**: Automatically detects and creates waypoints from coordinates shared in chat (Party and All chat) using the OdinFabric format (`x: 100, y: 64, z: -200`).
- **Ping System**: Look at any block and press `P` to ping it. This will:
    - Show a preview of the waypoint while holding the key.
    - Automatically share the coordinates to chat upon release.
- **Dynamic Waypoint Selection**: Press `]` (Right Bracket) to cycle through active waypoints. The selected waypoint is highlighted for better visibility.
- **Customizable Rendering**:
    - High-quality beacon rendering for waypoints.
    - Configurable beam and frame appearance (width, height, opacity, textures).
    - Distance labels that show how far you are from each waypoint.
    - Selection highlighting to distinguish the currently tracked waypoint.
- **Advanced Configuration**:
    - Full control over rendering distances and performance settings.
    - Preset system with pre-defined styles: **Classic**, **Neon**, and **Subtle**.
    - Customizable keybindings for all major functions.
- **Lightweight**: This version has been stripped of heavy dependencies (like Ponder) to ensure maximum performance and compatibility.

## Keybindings (Default)

- **P**: Ping a block and share to chat.
- **]**: Cycle through active waypoints.
- **K**: Open the configuration screen.

## Installation

1. Ensure you have [Fabric Loader](https://fabricmc.net/) installed.
2. Download the latest `.jar` file.
3. Place the file in your Minecraft `mods` folder.

## Configuration

Access the configuration menu in-game by pressing `K`. Settings are saved in `config/entwaypoints-enhanced.json`.

---
*Disclaimer: This mod is not affiliated with OdinFabric.*
