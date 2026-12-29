#version 330 compatibility
uniform sampler2D colortex0;
uniform float sunAngle;
uniform float rainStrength;
in vec2 texcoord;
/* RENDERTARGETS: 0 */
layout(location=0) out vec4 fragColor;
#define SG_SATURATION 1.08 // [0.90 0.96 1.00 1.04 1.08 1.12 1.16]
#define SG_CONTRAST 1.04 // [0.96 1.00 1.04 1.08 1.12]
#define SG_WARMTH 0.50 // [0.00 0.25 0.50 0.75 1.00]
#define SG_VIGNETTE 0.04 // [0.00 0.05 0.10 0.15 0.20]
#define SG_RAIN_TONE 0.50 // [0.00 0.25 0.50 0.75 1.00]
#define SG_NIGHT_TINT 0.25 // [0.00 0.25 0.50 0.75 1.00]
#define SG_SHADOW_LIFT 0.72 // [0.00 0.25 0.50 0.75 1.00]
void main(){
 vec4 scene=texture(colortex0,texcoord);vec3 color=max(scene.rgb,vec3(0.0));
 float luminance=dot(color,vec3(0.2126,0.7152,0.0722));
 color=mix(vec3(luminance),color,SG_SATURATION);color=(color-vec3(0.5))*SG_CONTRAST+vec3(0.5);
 // No depth-mask sky split: depth discontinuities at the horizon caused the persistent horizontal seam.
 float night=smoothstep(0.08,0.78,-sin(sunAngle));
 vec3 warmth=mix(vec3(1.035,1.005,0.965),vec3(0.985,0.995,1.025),night);
 color*=mix(vec3(1.0),warmth,SG_WARMTH*0.35);
 color*=mix(vec3(1.0),vec3(0.86,0.91,1.08),night*SG_NIGHT_TINT*0.28);
 // Recover near-black detail without turning caves into daylight.
 float shadowMask=1.0-smoothstep(0.012,0.25,luminance);
 color=mix(color,color+vec3(0.038,0.047,0.062)*shadowMask,SG_SHADOW_LIFT);
 float rainLuma=dot(color,vec3(0.2126,0.7152,0.0722));
 vec3 rainy=mix(vec3(rainLuma),color,1.0-SG_RAIN_TONE*0.12)*vec3(0.96,0.985,1.025);
 color=mix(color,rainy,clamp(rainStrength,0.0,1.0));
 vec2 centered=texcoord*2.0-1.0;float radial=dot(centered,centered);
 color*=1.0-SG_VIGNETTE*smoothstep(0.28,1.55,radial);
 color=color/(vec3(1.0)+max(color,vec3(0.0))*0.055);
 fragColor=vec4(clamp(color,0.0,1.0),scene.a);
}