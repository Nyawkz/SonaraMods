# Stargaze Easy GPU Shader

Lightweight shaderpack for Minecraft 1.21.1.

## Release 0.1.3
The depth-buffer sky mask has been removed. The previous horizon split came from classifying sky pixels using a hard depth threshold; the composite pass now grades the whole frame without a sky/geometry boundary.

A new **Shadow Lift** setting recovers detail in very dark pixels, including caves. This is post-process tonal recovery, not a dynamic light source and not a shadow map. Stargaze still uses one fullscreen composite pass and does not yet produce real directional cast shadows on blocks. Enhanced changes image grading only.

## Controls
- Color: saturation, contrast.
- Atmosphere: warmth, vignette, rain tone, night tint.
- Lighting: shadow lift.

## Profiles
- Potato: minimal processing.
- Balanced: moderate grading and shadow lift.
- Enhanced: stronger grading and shadow lift, same single-pass cost.

## Install
Put `stargaze-easy-gpu-shader-0.1.3.zip` into `.minecraft/shaderpacks/`, then select Stargaze in Iris/Oculus.
