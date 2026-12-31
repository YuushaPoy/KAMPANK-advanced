$input v_color0, v_texcoord0, v_worldPos, fclr, p

#include <bgfx_shader.sh>

SAMPLER2D_AUTOREG(s_SunMoonTexture);
uniform vec4 SunMoonColor;

#define SUN_P_SKALA 0.5
uniform vec4 FogAndDistanceControl;
uniform vec4 EnvPass;
uniform mat4 PrevViewProj;
SAMPLER2D_AUTOREG(s_PrevScreenBuffer);
SAMPLER2D_AUTOREG(s_EnvBuffer);

#define ENV_JARAK 64.0
#define ENV_TEPI0 0.95
#define ENV_TEPI1 0.8
#define ENV_CAMPUR 0.5

//panorama: satu texel dari arah, ambil dari layar frame lalu
vec4 envTexel(vec2 fc) {
    vec2 q = fc / max(EnvPass.yz, vec2(1.0, 1.0));
    float lon = (q.x - 0.5) * 6.2831853;
    float lat = (q.y - 0.5) * 3.1415927;
    vec3 dir = vec3(cos(lat) * cos(lon), sin(lat), cos(lat) * sin(lon));
    vec4 old = texture2DLod(s_EnvBuffer, q, 0.0);
    vec4 c = mul(PrevViewProj, vec4(dir * ENV_JARAK, 1.0));
    vec2 nd = c.xy / max(abs(c.w), 0.0001);
    float inside = (c.w > 0.0) ? 1.0 - smoothstep(ENV_TEPI1, ENV_TEPI0, max(abs(nd.x), abs(nd.y))) : 0.0;
    vec3 cur = texture2DLod(s_PrevScreenBuffer, clamp(nd * 0.5 + 0.5, 0.002, 0.998), 0.0).rgb;
    float k = inside * ((old.a > 0.5) ? ENV_CAMPUR : 1.0);
    return vec4(mix(old.rgb, cur, k), max(old.a, step(0.01, inside)));
}

//lingkaran: 1 di tengah, memudar di tepi radius
highp float bulat(highp vec2 q, highp float blur, highp float radius) {
    return 1.0 - smoothstep(radius - blur, radius, length(q));
}

void main() {
    float tebal = texture2D(s_SunMoonTexture, v_texcoord0).a;

    float hujan = smoothstep(0.66, 0.3, FogAndDistanceControl.x) * step(0.01, FogAndDistanceControl.x);
    float siang = pow(clamp(1.0 - fclr.r * 1.2, 0.0, 1.0), 0.4);
    float malam = pow(clamp(1.0 - fclr.r * 1.5, 0.0, 1.0), 1.2);
    float sore = clamp(fclr.r - fclr.g, 0.0, 0.5) * 2.0;

    //inti
    highp vec2 q = p.xz * SUN_P_SKALA;
    highp float inti = bulat(q * 1.5, 0.02, 0.05);
    //glow
    highp float glow = bulat(q, 1.0, 0.4);

    vec3 col = vec3_splat(inti);
    col += glow * 0.21 * (1.0 - malam);

    //bloom
    float blomA = clamp(1.0 - length(q - vec2(0.32, 0.0)) * 0.9, 0.0, 1.9);
    float blomB = clamp(1.0 - length(q + vec2(0.32, 0.0)) * 0.9, 0.0, 1.9);
    col += max(blomA, blomB) * 0.8 * glow * siang * (1.0 - malam) * (1.0 - sore);

    vec4 hasil = vec4(col, tebal * mix(1.0, 0.0, hujan));
    if (EnvPass.x > 0.5) {
        hasil = envTexel(gl_FragCoord.xy);
    }
    gl_FragColor = hasil;
}
