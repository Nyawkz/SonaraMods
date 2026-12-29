#version 330 compatibility
// Strong default contrast/exposure so the grade is perceptible without relying on a preset change.
uniform sampler2D colortex0;
uniform float sunAngle;
uniform float rainStrength;
in vec2 texcoord;
/* RENDERTARGETS: 0 */
layout(location=0) out vec4 fragColor;
#define SG_SATURATION 1.14 // [0.90 0.96 1.00 1.08 1.14 1.20 1.26]
#define SG_CONTRAST 1.18 // [0.96 1.00 1.06 1.10 1.14 1.18 1.22]
#define SG_EXPOSURE 1.12 // [0.85 0.95 1.00 1.08 1.16 1.24]
#define SG_WARMTH 0.70 // [0.00 0.25 0.50 0.70 0.85 1.00]
#define SG_VIGNETTE 0.06 // [0.00 0.04 0.06 0.10 0.15 0.20]
#define SG_RAIN_TONE 0.65 // [0.00 0.25 0.50 0.65 0.80 1.00]
#define SG_NIGHT_TINT 0.55 // [0.00 0.25 0.50 0.65 0.80 1.00]
#define SG_SHADOW_LIFT 1.00 // [0.00 0.25 0.50 0.75 1.00]
#define SG_SHADOW_DEPTH 0.28 // [0.00 0.10 0.20 0.28 0.36 0.45]
#define SG_HIGHLIGHT_GLOW 0.22 // [0.00 0.10 0.20 0.30 0.40]
void main(){
 vec4 scene=texture(colortex0,texcoord);
 vec3 color=max(scene.rgb,vec3(0.0));
 float luma=dot(color,vec3(0.2126,0.7152,0.0722));
 float night=smoothstep(0.06,0.82,-sin(sunAngle));
 color=(color-vec3(0.18))*SG_CONTRAST+vec3(0.18);
 color*=SG_EXPOSURE*mix(1.0,0.92,night*SG_NIGHT_TINT);
 float shadowMask=1.0-smoothstep(0.035,0.42,luma);
 float highlightMask=smoothstep(0.48,1.25,luma);
 color=mix(color,color*vec3(0.78,0.88,1.12),shadowMask*SG_SHADOW_DEPTH);
 color=mix(color,color*vec3(1.10,1.025,0.91),highlightMask*SG_HIGHLIGHT_GLOW*SG_WARMTH);
 float adjustedLuma=dot(color,vec3(0.2126,0.7152,0.0722));
 vec3 caveFloor=vec3(0.105,0.125,0.165);
 float caveMask=1.0-smoothstep(0.012,0.24,adjustedLuma);
 color=mix(color,max(color,caveFloor),clamp(SG_SHADOW_LIFT*caveMask,0.0,1.0));
 float gray=dot(color,vec3(0.2126,0.7152,0.0722));
 color=mix(vec3(gray),color,SG_SATURATION);
 vec3 dayTint=vec3(1.055,1.015,0.965),nightTint=vec3(0.78,0.87,1.12);
 color*=mix(dayTint,nightTint,night*SG_NIGHT_TINT);
 float rain=clamp(rainStrength,0.0,1.0)*SG_RAIN_TONE;
 vec3 rainy=mix(color,vec3(gray)*vec3(0.88,0.94,1.04),0.24);
 color=mix(color,rainy,rain);
 vec2 centered=texcoord*2.0-1.0;
 float radial=dot(centered,centered);
 color*=1.0-SG_VIGNETTE*smoothstep(0.22,1.50,radial);
 color=color/(vec3(1.0)+max(color,vec3(0.0))*0.12);
 fragColor=vec4(clamp(color,0.0,1.0),scene.a);
}
