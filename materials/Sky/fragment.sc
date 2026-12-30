$input v_color0, v_texcoord0, v_worldPos, fclr, p, waktu

#include <bgfx_shader.sh>

uniform vec4 FogAndDistanceControl;
uniform vec4 GameTimeOfDay;

#define SUN_GLOW_LANGIT 1
#define SUN_GLOW_LANGIT_KUAT 1.0
#define SUN_GLOW_FOG 0.55
#define SUN_GLOW_SAT 0.85

float hash(vec2 q) {
    return fract(sin(dot(q, vec2(127.1, 311.7))) * 43758.5453);
}

float bayer2(vec2 a) {
    a = floor(a);
    return fract(a.x / 2.0 + a.y * a.y * 0.75);
}
float bayer4(vec2 a) {
    return bayer2(0.5 * a) * 0.25 + bayer2(a);
}
float bayer8(vec2 a) {
    return bayer4(0.5 * a) * 0.25 + bayer2(a);
}

float nbJarak(vec3 c, vec3 r) {
    vec3 d = c - r;
    return dot(d, d);
}

vec3 nbMix3(vec3 a, vec3 b, vec3 c, vec3 d, vec3 e, vec4 w, float wb) {
    return a * w.x + b * w.y + c * w.z + d * w.w + e * wb;
}

vec3 sunGlowDir() {
    float a = 6.283185 * (floor(fract(GameTimeOfDay.x) * 720.0 + 0.001) / 720.0);
    vec3 l = vec3(-sin(a), cos(a), 0.0);
    float c = cos(0.7853982);
    float sn = sin(0.7853982);
    return vec3(c * l.x + sn * l.z, l.y, -sn * l.x + c * l.z);
}

vec3 applySunGlow(vec3 rd, vec3 sunDir, vec3 baseCol, vec3 glowColor, float sunsetFactor, float rainFactor, float amt) {
    float hl = length(rd.xz);
    float sunHz = length(sunDir.xz);
    vec2 sunDirNormXZ = (sunHz > 0.0001) ? (sunDir.xz / sunHz) : vec2(1.0, 0.0);
    float az = (hl > 0.0001) ? dot(rd.xz / hl, sunDirNormXZ) : 0.0;
    float sunAmt = max(dot(rd, sunDir), 0.0);
    float sAmt = max(sunAmt, 0.0001);
    float s2 = sAmt * sAmt;
    float s4 = s2 * s2;
    float s16 = s4 * s4;
    float s64 = s16 * s16 * s16 * s16;
    float azPos = max(az * 0.5 + 0.5, 0.0001);
    float band = exp(-abs(rd.y) * 6.0) * pow(azPos, 1.5) * sunsetFactor * (1.0 - rainFactor);
    float glowWeight = band * 0.40 + s4 * 0.18 + s16 * 0.32 + s64 * 0.45;
    float horFade = smoothstep(-0.20, 0.05, rd.y);
    float finalGlow = glowWeight * horFade;
    vec3 hasil = baseCol * (1.0 - clamp(glowWeight * 0.70, 0.0, 0.50) * horFade) + glowColor * finalGlow;
    return mix(baseCol, hasil, amt);
}

void main() {
    vec4 diffuse = v_color0;

#if !defined(INSTANCING)

    float day = pow(max(min(1.0 - fclr.r * 1.2, 1.0), 0.0), 0.4);
    float night = pow(max(min(1.0 - fclr.r * 1.5, 1.0), 0.0), 1.2);
    highp float dusk = clamp(fclr.r - fclr.g, 0.0, 0.5) * 2.0;

    vec2 rf = vec2(0.5 + 20.0 / FogAndDistanceControl.z, 1.0);
    vec2 rt = clamp((FogAndDistanceControl.xy - rf) / (vec2(0.23, 0.7) - rf), 0.0, 1.0);
    float rk = rt.x * rt.y;
    float rain = rk * rk * (3.0 - 2.0 * rk);
    rain *= step(0.01, FogAndDistanceControl.x);

    float grad = clamp(length(p.xz) * 1.6, 0.1, 1.0);

    float fogSat = max(fclr.r, max(fclr.g, fclr.b)) - min(fclr.r, min(fclr.g, fclr.b));
    float fogLum = dot(fclr.rgb, vec3_splat(0.333));
    float skySat = max(v_color0.r, max(v_color0.g, v_color0.b)) - min(v_color0.r, min(v_color0.g, v_color0.b));
    float skyGray = 1.0 - smoothstep(0.05, 0.2, skySat);
    float rainGray = (1.0 - smoothstep(0.05, 0.2, fogSat)) * smoothstep(0.15, 0.4, fogLum) * skyGray;
    float nS = smoothstep(0.3, 0.6, night);
    float rS = smoothstep(0.1, 0.4, max(rain, rainGray)) * (1.0 - nS);
    float duS = smoothstep(0.2, 0.6, dusk) * (1.0 - rS) * (1.0 - nS);
    float pS = smoothstep(0.3, 0.6, day) * (1.0 - rS) * (1.0 - duS) * (1.0 - nS);

    vec4 cPagi = mix(vec4(0.1, 0.5, 1.0, 1.0) * 0.7, vec4_splat(1.0), grad);
    vec4 cSore = mix(vec4(0.1, 0.5, 1.0, 1.0) * 0.2, vec4(1.0, 0.8, 0.1, 1.0), grad);
    vec4 cHujan = mix(vec4(0.3, 0.3, 0.3, 1.0) * 1.5, vec4(0.2, 0.2, 0.2, 1.0), grad);
    vec4 cMalam = mix(vec4(0.1, 0.1, 0.1, 1.0), vec4(0.1, 0.5, 1.0, 1.0), grad);
    diffuse = (cPagi * (pS + 0.0001) + cSore * duS + cHujan * rS + cMalam * nS) / (pS + 0.0001 + duS + rS + nS);

    vec3 d = normalize(v_worldPos);

    vec2 base = d.xz / max(d.y, 0.02);
#if (1)
    float dh = bayer8(gl_FragCoord.xy);
#else
    float dh = hash(base * 999.0);
#endif

    float shd = 0.0;
    float mm = 1.0;
    float sc = 1.4;
    for (int i = 0; i < 12; i++) {
        sc /= 1.009;
        mm *= 0.96;
        float awan = step(0.88, hash(floor(base * sc + vec2_splat(dh * (0.02) + waktu * 0.04))));
        shd = mix(shd, mm, awan);
    }
    float awanMask = shd * smoothstep(0.0, 0.12, d.y) * (1.0 - rS) * (1.0 - nS);
    diffuse.rgb = mix(diffuse.rgb, vec3_splat(1.0), awanMask);

#if SUN_GLOW_LANGIT
    {
        //glow matahari
        vec3 sgS = normalize(sunGlowDir());
        float sgAmt = smoothstep(-0.05, 0.05, sgS.y) * (1.0 - nS) * SUN_GLOW_LANGIT_KUAT;
        vec3 sgCol = mix(vec3(1.0, 0.95, 0.85), vec3(1.0, 0.55, 0.2), duS);
        vec3 sgFog = fclr.rgb / max(max(fclr.r, max(fclr.g, fclr.b)), 0.05);
        sgCol *= mix(vec3_splat(1.0), sgFog, SUN_GLOW_FOG);
        sgCol = mix(vec3_splat(dot(sgCol, vec3(0.299, 0.587, 0.114))), sgCol, SUN_GLOW_SAT);
        diffuse.rgb = applySunGlow(d, sgS, diffuse.rgb, sgCol, duS, rS, saturate(sgAmt));
    }
#endif

    bool nether = (fclr.r > fclr.b && fclr.r < 0.5 && fclr.b < 0.2 && fclr.g < fclr.r * (0.4));

    float nbD0 = nbJarak(fclr.rgb, (vec3(0.200, 0.031, 0.031)));
    float nbD1 = nbJarak(fclr.rgb, (vec3(0.200, 0.012, 0.012)));
    float nbD2 = nbJarak(fclr.rgb, (vec3(0.100, 0.016, 0.096)));
    float nbD3 = nbJarak(fclr.rgb, (vec3(0.106, 0.278, 0.271)));
    float nbD4 = nbJarak(fclr.rgb, (vec3(0.408, 0.373, 0.439)));
    float nbDmin = min(min(min(nbD0, nbD1), min(nbD2, nbD3)), nbD4);
    float nbWastes = 1.0 / (nbD0 + (0.0005));
    float nbCrimson = 1.0 / (nbD1 + (0.0005));
    float nbWarped = 1.0 / (nbD2 + (0.0005));
    float nbSoul = 1.0 / (nbD3 + (0.0005));
    float nbBasalt = 1.0 / (nbD4 + (0.0005));
    float nbSum = nbWastes + nbCrimson + nbWarped + nbSoul + nbBasalt;
    float nbConf = 1.0 - smoothstep((0.06), (0.15), sqrt(nbDmin));
    float nbWarpedOK = 1.0 - smoothstep(0.25, 0.45, fclr.g / max(min(fclr.r, fclr.b), 0.001));
    nbWastes = nbWastes / nbSum * nbConf;
    nbCrimson = nbCrimson / nbSum * nbConf;
    nbWarped = nbWarped / nbSum * nbConf;
    nbSoul = nbSoul / nbSum * nbConf;
    nbBasalt = nbBasalt / nbSum * nbConf;
    vec4 nbG = vec4(nbWastes + (1.0 - nbConf), nbCrimson, nbWarped, nbSoul);
    float nbGB = nbBasalt;
    float nbGerbang = ((1) == 0) ? 1.0 : step(FogAndDistanceControl.x, 0.00999);
    float nbLamaSoft = (1.0 - smoothstep((0.4) * 0.85, (0.4) * 1.15, fclr.g / max(fclr.r, 0.0001)))
        * smoothstep(0.0, 0.02, fclr.r - fclr.b)
        * (1.0 - smoothstep(0.46, 0.5, fclr.r))
        * (1.0 - smoothstep(0.17, 0.2, fclr.b));
    float nbNW = nbLamaSoft;
#if (1)
    float nbExt = nbSoul * float((1)) + nbBasalt * float((0)) + nbWarped * nbWarpedOK * float((1));
    nbNW = max(nbNW, smoothstep(0.3, 0.9, nbExt * nbGerbang));
#endif
    nether = nbNW > 0.5;
    bool udw = (FogAndDistanceControl.x < 0.01) && (fclr.r < fclr.g * (0.5)) && (fclr.b > fclr.g) && (fclr.r < 0.35);
    if (!(nether)) {
        if (udw) {
            float udwDay = smoothstep(0.03, 0.25, dot(fclr.rgb, vec3_splat(0.333)));
            float udwHg = 0.64 / (12.566 * pow(max(1.36 - 1.2 * d.y, 0.01), 1.5));
            vec3 udwFogCol = (vec3(0.02, 0.42, 0.38)) * (0.05 + udwDay * 0.2) * (2.0);
            udwFogCol *= 1.0 + (6.0) * udwHg * udwDay;
            diffuse.rgb = udwFogCol;
        }
    }

#if (1)
    if (nbNW > 0.001) {
        float nT = smoothstep(0.0, (0.8), d.y);
#if (1)
        vec3 nHor = nbMix3((vec3(0.65, 0.08, 0.05)), (vec3(0.75, 0.05, 0.06)), (vec3(0.06, 0.07, 0.13)), (vec3(0.05, 0.17, 0.21)), (vec3(0.20, 0.19, 0.23)), nbG, nbGB);
        vec3 nZen = nbMix3((vec3(0.28, 0.03, 0.03)), (vec3(0.30, 0.02, 0.04)), (vec3(0.03, 0.03, 0.07)), (vec3(0.02, 0.08, 0.11)), (vec3(0.09, 0.08, 0.11)), nbG, nbGB);
#else
        vec3 nHor = (vec3(0.65, 0.08, 0.05));
        vec3 nZen = (vec3(0.28, 0.03, 0.03));
#endif
        vec3 nSky = mix(nHor, nZen, nT);
        vec2 nb = d.xz / max(d.y + 0.35, 0.1);
        vec2 ni = floor(nb * 2.2 + vec2(waktu * 0.03, waktu * 0.02));
        vec2 nf = fract(nb * 2.2 + vec2(waktu * 0.03, waktu * 0.02));
        nf = nf * nf * (3.0 - 2.0 * nf);
        float nn = mix(mix(hash(ni), hash(ni + vec2(1.0, 0.0)), nf.x), mix(hash(ni + vec2(0.0, 1.0)), hash(ni + vec2(1.0, 1.0)), nf.x), nf.y);
        nSky *= 1.0 + (nn - 0.5) * (0.12) * 2.0 * nT;
        diffuse.rgb = mix(diffuse.rgb, nSky, nbNW);
    }
#endif
#if (0)
    diffuse.rgb = vec3(FogAndDistanceControl.x, FogAndDistanceControl.y, nbConf);
#endif
#endif

    gl_FragColor = diffuse;
}