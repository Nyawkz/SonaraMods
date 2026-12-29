#version 330 compatibility

uniform sampler2D colortex0;
uniform sampler2D depthtex0;
uniform float sunAngle;
uniform float rainStrength;
uniform float aspectRatio;

in vec2 texcoord;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 fragColor;

#define SG_SATURATION 1.08 // [0.90 0.96 1.00 1.04 1.08 1.12 1.16]
#define SG_CONTRAST 1.04 // [0.96 1.00 1.04 1.08 1.12]
#define SG_WARMTH 0.50 // [0.00 0.25 0.50 0.75 1.00]
#define SG_VIGNETTE 0.05 // [0.00 0.05 0.10 0.15 0.20]
#define SG_RAIN_TONE 0.50 // [0.00 0.25 0.50 0.75 1.00]
#define SG_SKY_GRADIENT 0.65 // [0.00 0.25 0.50 0.75 1.00]
#define SG_NIGHT_TINT 0.35 // [0.00 0.25 0.50 0.75 1.00]
#define SG_HORIZON_GLOW 0.50 // [0.00 0.25 0.50 0.75 1.00]

void main() {
    vec4 scene = texture(colortex0, texcoord);
    vec3 color = max(scene.rgb, vec3(0.0));

    float luminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(luminance), color, SG_SATURATION);
    color = (color - vec3(0.5)) * SG_CONTRAST + vec3(0.5);

    // Iris exposes sunAngle in radians; do not multiply by 2PI again.
    float sunHeight = sin(sunAngle);
    float dawnToDusk = smoothstep(-0.15, 0.15, -cos(sunAngle));
    float horizon = 1.0 - smoothstep(0.015, 0.24, abs(sunHeight));
    float night = smoothstep(0.05, 0.72, -sunHeight);
    float clearWeather = 1.0 - clamp(rainStrength, 0.0, 1.0);

    vec3 dawnTint = vec3(1.075, 0.94, 0.84);
    vec3 duskTint = vec3(1.10, 0.84, 0.72);
    vec3 zenithTint = vec3(0.88, 0.96, 1.08);
    vec3 nightTint = vec3(0.82, 0.90, 1.12);
    vec3 horizonTint = mix(dawnTint, duskTint, dawnToDusk);

    // Apply a continuous vertical gradient to sky pixels only.
    float depth = texture(depthtex0, texcoord).r;
    float skyMask = smoothstep(0.985, 0.99995, depth);
    float skyHeight = clamp((texcoord.y - 0.18) / 0.82, 0.0, 1.0);
    float gradient = smoothstep(0.0, 1.0, skyHeight) * SG_SKY_GRADIENT;
    vec3 skyTint = mix(horizonTint, zenithTint, gradient);
    skyTint = mix(skyTint, nightTint, night * SG_NIGHT_TINT);
    color = mix(color, color * skyTint, skyMask);

    float horizonGlow = (1.0 - smoothstep(0.0, 0.38, skyHeight))
                      * horizon * SG_HORIZON_GLOW * clearWeather * skyMask;
    color = mix(color, color * mix(vec3(1.0), horizonTint, 0.22), horizonGlow);

    float rainLuma = dot(color, vec3(0.2126, 0.7152, 0.0722));
    vec3 rainyColor = mix(vec3(rainLuma), color, 1.0 - SG_RAIN_TONE * 0.12);
    rainyColor *= vec3(0.96, 0.985, 1.025);
    color = mix(color, rainyColor, clamp(rainStrength, 0.0, 1.0));

    vec2 centered = texcoord * 2.0 - 1.0;
    centered.x *= aspectRatio;
    float radial = dot(centered, centered);
    float vignette = 1.0 - SG_VIGNETTE * smoothstep(0.28, 1.55, radial);
    color *= vignette;

    color = color / (vec3(1.0) + max(color, vec3(0.0)) * 0.055);
    fragColor = vec4(clamp(color, 0.0, 1.0), scene.a);
}
