# SkinDeep Restricted

NeoForge 26.3 addon for Skin Deep 0.7.0. It does not modify, bundle, or redistribute Skin Deep.

## Configure restricted players

Install this addon alongside Skin Deep on **both the server and every client**. Start the game/server once, then open `config/skindeeprestricted-players.txt`.

Add one UUID per line:
```text
01234567-89ab-cdef-0123-456789abcdef
```

Restart the server and client after changing the list. The restriction is enforced server-side, so editing the local client config cannot bypass it.

## Restricted
- Skin Deep key mappings, including held-key checks.
- Skin Deep GUI screens.
- All client-to-server Skin Deep payloads: ability state, transfers, mob actions, skill purchases and ability-rule edits.
- Player-issued commands containing the `skindeep` command root, including nested `/execute ... run skindeep ...` forms.

## Preserved
- Server-to-client Skin Deep state and ability synchronization.
- Rendering, voxel swarm visuals, particles, animations, disguises and other visual effects.
- Normal Minecraft controls and unrelated commands.

All serverbound Skin Deep payloads from restricted UUIDs are denied, so newly added control packets are denied by default as well.
