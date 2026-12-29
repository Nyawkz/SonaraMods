#version 330 compatibility

uniform sampler2D colortex0;
uniform float sunAngle;
uniform float rainStrength;
uniform float aspectRatio;

in vec2 texcoord;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 fragColor;

// [0.90 0.96 1.00 1.04 1.08 1.12 1.16] Color intensity without costly lighting passes.
#define SG_SATURATION 1.08 // [0.90 0.96 1.00 1.04 1.08 1.12 1.16] Color saturation
#define SG_CONTRAST 1.04 // [0.96 1.00 1.04 1.08 1.12] Contrast
#define SG_WARMTH 0.50 // [0.00 0.25 0.50 0.75 1.00] Sunrise and sunset warmth
#define SG_VIGNETTE 0.05 // [0.00 0.05 0.10 0.15 0.20] Edge shading
#define SG_RAIN_TONE 0.50 // [0.00 0.25 0.50 0.75 1.00] Cool rainy-weather tone

const float SG_PI2 = 6.28318530718;

void main() {
    vec4 scene = texture(colortex0, texcoord);
    vec3 color = max(scene.rgb, vec3(0.0));

    // A restrained saturation and contrast adjustment.
    float luminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(luminance), color, SG_SATURATION);
    color = (color - vec3(0.5)) * SG_CONTRAST + vec3(0.5);

    // sunAngle: 0 = sunrise, 0.25 = noon, 0.5 = sunset, 0.75 = midnight.
    float sunHeight = sin(sunAngle * SG_PI2);
    float horizon = 1.0 - smoothstep(0.015, 0.24, abs(sunHeight));
    float night = smoothstep(0.02, 0.72, -sunHeight);
    float clearWeather = 1.0 - clamp(rainStrength, 0.0, 1.0);

    vec3 dawnTint = vec3(1.0, 0.90, 0.78);
    vec3 duskTint = vec3(1.0, 0.78, 0.62);
    vec3 nightTint = vec3(0.80, 0.88, 1.0);
    vec3 horizonTint = mix(dawnTint, duskTint, smoothstep(0.0, 0.5, sunAngle));

    color *= mix(vec3(1.0), horizonTint, horizon * SG_WARMTH * clearWeather * 0.22);
    color *= mix(vec3(1.0), nightTint, night * 0.16);

    // Rain cools the image very slightly without crushing block colors.
    float rainLuma = dot(color, vec3(0.2126, 0.7152, 0.0722));
    vec3 rainyColor = mix(vec3(rainLuma), color, 1.0 - SG_RAIN_TONE * 0.12);
    rainyColor *= vec3(0.96, 0.985, 1.025);
    color = mix(color, rainyColor, clamp(rainStrength, 0.0, 1.0));

    // One inexpensive radial vignette; aspect correction keeps it circular.
    vec2 centered = texcoord * 2.0 - 1.0;
    centered.x *= aspectRatio;
    float radial = dot(centered, centered);
    float vignette = 1.0 - SG_VIGNETTE * smoothstep(0.28, 1.55, radial);
    color *= vignette;

    // Soft highlight compression; avoids a harsh clipping look.
    color = color / (vec3(1.0) + max(color, vec3(0.0)) * 0.055);
    fragColor = vec4(clamp(color, 0.0, 1.0), scene.a);
}
