# Stargaze Easy GPU Shader

Lightweight post-processing shaderpack for Minecraft 1.21.1, designed for Iris/Oculus and low-overhead rendering.

## Release 0.1.5

- The composite vertex shader now uses fullscreen UVs directly.
- Deep-shadow recovery now raises near-black tones with a soft threshold, making cave detail more visible without applying a global brightness increase.
- The composite pass contains no hard depth cutoff at the horizon.

**Lighting limitation:** Stargaze remains a lightweight single-pass shader. Cave visibility is post-process tonal recovery; it does not create real directional block shadows or shadow maps.

## Controls
- Color: saturation, contrast.
- Atmosphere: warmth, vignette, rain tone, night tint.
- Lighting: shadow lift / deep-shadow visibility.

## Profiles
- Potato: subtle dark-detail recovery.
- Balanced: clearer dark detail.
- Enhanced: strongest dark-detail recovery.

## Install
Put `stargaze-easy-gpu-shader-0.1.5.zip` into `.minecraft/shaderpacks/`, then select Stargaze in Iris/Oculus.
