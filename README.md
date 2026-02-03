# EternalWaypoints

A standalone Fabric mod that implements OdinFabric-compatible waypoint sharing and rendering.

## Features

- **Chat Waypoints**: Automatically parses coordinates from chat messages (Party and All chat) matching OdinFabric format.
- **Ping Waypoints**: Press `P` to ping the block you are looking at. This sends the coordinates to chat, creating a waypoint for everyone.
- **Dynamic Selection**: Press `]` (Right Bracket) to cycle through active waypoints.
- **Rendering**: Renders beacons with distance text and selection highlighting.

## Usage

1. **Install**: Drop the jar into your `mods` folder.
2. **Ping**: Look at a block and press `P`.
3. **Share**: Type coordinates in chat (e.g., `x: 100, y: 64, z: -200`) or use the ping feature.
4. **Select**: Press `]` to cycle through waypoints.

## Configuration

Configuration is stored in `config/entwaypoints.json`.
