# Stargaze Easy GPU Shader

Lightweight, low-overhead post-processing shaderpack for Minecraft 1.21.1 (Iris/Oculus).

## Release 0.1.6

The Balanced profile is the intended default after selecting the pack; contrast and exposure are deliberately stronger than the previous release (Balanced exposure: 1.12).

- A visible cinematic grade: deeper contrast, stronger color separation, warm highlights and cool shadows.
- Stronger cave-detail recovery without lifting the whole frame into gray.
- Distinct day/night tint, rain desaturation and a soft highlight shoulder.
- Fullscreen texture coordinates remain direct.

**Lighting limitation:** this is still a single composite pass. It changes the image after rendering and cannot cast real directional block shadows or create shadow maps. The shadow controls tune screen-space tonal depth and cave visibility, not physical lighting.

## Controls
- Color: saturation, contrast, exposure.
- Atmosphere: warmth, vignette, rain tone, night tint, highlight glow.
- Lighting: cave shadow lift and shadow depth.

## Profiles
- Potato: lower-cost, restrained grade.
- Balanced: clear cinematic color separation.
- Enhanced: strongest contrast and color treatment.

## Install
Put `stargaze-easy-gpu-shader-0.1.6.zip` into `.minecraft/shaderpacks/`, then select Stargaze in Iris/Oculus.
