# Sonara's Bizarre Adventure

Minecraft 1.21.1 · NeoForge · Java 21

## Current gameplay
- The **Sonara's Bizarre Adventure — Disks** creative tab contains Empty Disk and five Stand Disks.
- Right-click a Stand Disk to acquire that Stand. Right-click Empty Disk to extract your current Stand.
- Press **Q** to summon or dismiss your Stand. While you own a Stand, Q is reserved for the Stand command instead of dropping the held item.
- Press **V** to use your Stand's signature ability.
- Stands are server-owned, non-colliding projections that smoothly follow their owner. They are rendered only for clients whose players own a Stand.
- Each Stand has a custom layered model, its own generated texture palette, a distinct head silhouette, and multiple synchronized animation states.
- Stand behavior is modular: ordinary Stands use simple follow behavior; Whitesnake has a separate autonomous controller that reacts to threats against its owner.

## First ability set
- Star Platinum — close-range Ora barrage.
- The World — short-range time-stop effect (strong movement and mining slowdown).
- Whitesnake — extracts a player Stand into its corresponding disk; autonomously retaliates against an attacker who hurts its owner.
- C-Moon — local gravity inversion.
- Hierophant Green — long-range Emerald Splash.

## Build
GitHub Actions generates the Gradle Wrapper, builds the mod on Java 21, verifies all disk models and generated textures in the JAR, and publishes the release.
