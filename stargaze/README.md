# Stargaze Easy GPU Shader

**Beautiful Minecraft. Minimal GPU load.**

Stargaze is a lightweight shaderpack for Minecraft 1.21.1, designed around a strict GPU budget. It targets Iris and compatible shader loaders such as Oculus where the same shader format is supported.

## Release 0.1.1

This initial build uses one fullscreen composite pass. It adds restrained color grading, a a continuous depth-masked sky gradient, correctly timed sunrise and sunset warmth, configurable night tint, horizon glow, weather-aware color adjustment, and an optional vignette. The shader samples the existing depth buffer but does not allocate shadow maps or additional render targets and does not use compute shaders, temporal accumulation, screen-space reflections, volumetrics, or bloom.

The goal is to establish a reliable low-cost baseline before adding more expensive features behind explicit settings.

## Controls

Separate Color, Atmosphere, and Sky settings expose saturation, contrast, warmth, vignette, rain tone, sky gradient, night tint, and horizon glow. Enhanced increases atmosphere intensity while retaining the same single-pass pipeline.

## Profiles

- **Potato** — neutral image, lowest post-processing intensity.
- **Balanced** — slightly richer color and atmosphere.
- **Enhanced** — stronger color separation and atmosphere; still the same single-pass pipeline.

These profiles adjust image processing, not the number of GPU passes. They should not be interpreted as guaranteed FPS tiers.

## Install

1. Install Iris (or a compatible shader loader) for Minecraft 1.21.1.
2. Put `stargaze-easy-gpu-shader-0.1.1.zip` into `.minecraft/shaderpacks/`.
3. Select **Stargaze Easy GPU Shader** in the shader menu.

Do not extract the ZIP.

## Compatibility

- Minecraft 1.21.1
- Iris shader format (GLSL 330 compatibility)
- NeoForge users can use a compatible Iris/Oculus setup; the shaderpack itself is loader-independent.

## Known limitations in 0.1.0

No dynamic shadows, water reflections, waving foliage, volumetric clouds, or bloom yet. Those features will only be considered if they can be implemented without violating Stargaze's low-GPU target.
