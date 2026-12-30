# SkinDeep Restricted 1.1.0

NeoForge 26.3 addon for Skin Deep 0.7.0. This addon does not modify, bundle, or redistribute Skin Deep.

## Install

Install this addon alongside Skin Deep on the dedicated server and every client.

## Live in-game management

Operators (permission level 2+) can use:

- `/skindeeprestricted add <nickname>` — immediately restrict a player.
- `/skindeeprestricted remove <nickname>` — immediately restore controls.
- `/skindeeprestricted list` — list restricted nicknames.
- `/skindeeprestricted reload` — reload the text file and synchronize every online client.

Changes made with add/remove are saved to disk immediately and synchronized to all connected clients. No restart is required. If the file is edited externally, run reload once.

## File

`config/skindeeprestricted-players.txt`

One Minecraft nickname per line. Nicknames are case-insensitive; valid names contain 1–16 Latin letters, digits or underscores. Lines beginning with `#` are comments.

## Restricted

- Skin Deep key mappings, including held-key checks.
- Skin Deep GUI screens.
- All client-to-server Skin Deep payloads.
- Player-issued commands containing the `skindeep` command root, including nested `/execute ... run skindeep ...` forms.

## Preserved

- Server-to-client Skin Deep state and ability synchronization.
- Rendering, voxel swarm visuals, particles, animations, disguises and other visual effects.
- Normal Minecraft controls and unrelated commands.

The server sends its current nickname list to clients when they join and whenever the list changes. The server-side payload gate remains authoritative.
