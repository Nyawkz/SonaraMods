# SkinDeep Restricted Fabric 1.2.0

Fabric addon for Skin Deep 0.7.0, Minecraft 1.21.11.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.20.1 or newer
- Fabric API 0.141.0+1.21.11 or newer
- Skin Deep 0.7.0

Install this addon on the dedicated server and every client.

## Player restrictions

The server keeps a case-insensitive nickname list in:

`config/skindeeprestricted-players.txt`

Operators can manage it without restarting:

- `/skindeeprestricted add <nickname>`
- `/skindeeprestricted remove <nickname>`
- `/skindeeprestricted list`
- `/skindeeprestricted reload`

Changes are saved immediately and synchronized to all connected clients. Editing the file manually requires `/skindeeprestricted reload`.

Restricted players continue receiving Skin Deep state and visual synchronization. Their Skin Deep key mappings, Skin Deep GUI screens, serverbound Skin Deep ability payloads and `/skindeep` commands are blocked. Normal Minecraft input, unrelated commands, rendering, particles, animations, disguises and other visual effects remain enabled.

The addon does not bundle or redistribute Skin Deep.

Cloud build toolchain: Fabric Loom 1.19.7 / Gradle 9.8.0.

Build runtime: Java 25.

Permission and payload mixin fixes included.
