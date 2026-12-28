#ifndef SHADOWMAP_FS_SH
#define SHADOWMAP_FS_SH

#include <ShadowMap.sh>

SAMPLER2D_HIGHP_AUTOREG(s_ShadowMap, 0);
SAMPLER2D_HIGHP_AUTOREG(s_ShadowColor, 0);
SAMPLER2D_HIGHP_AUTOREG(s_ShadowAll, 0);

//satu texel peta: 1 = ada penutup
float smTap(vec2 tt, float ci, float s, float zr, float kz, float zb) {
    vec2 uv = (vec2(clamp(tt.x, 0.0, s - 1.0) + ci * s, clamp(tt.y, 0.0, s - 1.0)) + 0.5) / vec2(3.0 * s, s);
    return step(zb, (zr - texture2DLod(s_ShadowMap, uv, 0.0).x) * kz);
}

//warna tembus (kaca/air) di texel pusat, 1 = tidak ada
vec3 smTint(vec2 uv, float zr, float kz, float zb) {
#if SM_CAST_TRANS
    float gA = texture2DLod(s_ShadowAll, uv, 0.0).x;
    if ((zr - gA) * kz <= zb) {
        return vec3_splat(1.0);
    }
    float gO = texture2DLod(s_ShadowMap, uv, 0.0).x;
    float gl = clamp((gO - gA) * kz * 50.0, 0.0, 1.0);
    vec3 tint = vec3_splat(1.0);
    if (gl > 0.0) {
        vec3 c = texture2DLod(s_ShadowColor, uv, 0.0).xyz;
        tint = pow(c / max(max(c.x, c.y), max(c.z, 0.001)), vec3_splat(SM_TINT_SAT)) * SM_TINT_GELAP;
    }
    tint = mix(tint, vec3_splat(1.0), smoothstep(SM_TINT_FADE0, SM_TINT_FADE1, (zr - gA) * kz));
    return mix(vec3_splat(1.0), tint, gl);
#else
    return vec3_splat(1.0);
#endif
}

//warna tembus di texel bulat tt (dipakai untuk interpolasi bilinear tepi bayangan kaca)
vec3 smTintAt(vec2 tt, float ci, float s, float zr, float kz, float zb) {
    vec2 uv = (vec2(clamp(tt.x, 0.0, s - 1.0) + ci * s, clamp(tt.y, 0.0, s - 1.0)) + 0.5) / vec2(3.0 * s, s);
    return smTint(uv, zr, kz, zb);
}

//penutup tersaring: pcf tent 4x4, interior diloncati
float smOcc(vec2 t, float ci, float s, float zr, float kz, float zb) {
#if SM_PCF
    vec2 f = fract(t);
    vec2 b = floor(t);
    float c4 = smTap(b, ci, s, zr, kz, zb);
    float c0 = smTap(b + vec2(-1.0, -1.0), ci, s, zr, kz, zb);
    float c1 = smTap(b + vec2(2.0, -1.0), ci, s, zr, kz, zb);
    float c2 = smTap(b + vec2(-1.0, 2.0), ci, s, zr, kz, zb);
    float c3 = smTap(b + vec2(2.0, 2.0), ci, s, zr, kz, zb);
    float c5 = smTap(b + vec2(1.0, 1.0), ci, s, zr, kz, zb);
    if (c0 == c1 && c1 == c2 && c2 == c3 && c3 == c4 && c4 == c5) {
        return c0;
    }
    vec4 wx = max(vec4_splat(0.0), 1.5 - abs(vec4(-1.0, 0.0, 1.0, 2.0) - f.x));
    vec4 wy = max(vec4_splat(0.0), 1.5 - abs(vec4(-1.0, 0.0, 1.0, 2.0) - f.y));
    wx /= (wx.x + wx.y + wx.z + wx.w);
    wy /= (wy.x + wy.y + wy.z + wy.w);
    float sum = 0.0;
    for (int j = 0; j < 4; j++) {
        float wyj = (j == 0) ? wy.x : ((j == 1) ? wy.y : ((j == 2) ? wy.z : wy.w));
        float row = 0.0;
        for (int i = 0; i < 4; i++) {
            float wxi = (i == 0) ? wx.x : ((i == 1) ? wx.y : ((i == 2) ? wx.z : wx.w));
            row += wxi * smTap(b + vec2(float(i) - 1.0, float(j) - 1.0), ci, s, zr, kz, zb);
        }
        sum += wyj * row;
    }
    return sum;
#else
    return smTap(floor(t + 0.5), ci, s, zr, kz, zb);
#endif
}

//satu cascade: p = posisi peta, ci = cascade, rad = radius cascade, g = kemiringan bidang untuk bias
vec3 smCasc(vec2 p, float ci, float zr, float rad, float g) {
    float s = ShadowRes.x;
    float tx = 2.0 * rad / s;
    float kz = 2.0 * (ShadowCull.y * 0.75);
#if SM_PCF
    float zb = 0.012 + tx * g * SM_BIAS_PCF;
#else
    float zb = 0.012 + tx * g * 0.5;
#endif
    vec2 t = (p * 0.5 + 0.5) * s - 0.5;
    vec3 res = vec3_splat(1.0 - smOcc(t, ci, s, zr, kz, zb));
#if SM_CAST_TRANS
#if SM_TINT_PCF
    vec2 tb = floor(t);
    vec2 tf = fract(t);
    vec3 k00 = smTintAt(tb, ci, s, zr, kz, zb);
    vec3 k10 = smTintAt(tb + vec2(1.0, 0.0), ci, s, zr, kz, zb);
    vec3 k01 = smTintAt(tb + vec2(0.0, 1.0), ci, s, zr, kz, zb);
    vec3 k11 = smTintAt(tb + vec2(1.0, 1.0), ci, s, zr, kz, zb);
    res *= mix(mix(k00, k10, tf.x), mix(k01, k11, tf.x), tf.y);
#else
    res *= smTintAt(floor(t + 0.5), ci, s, zr, kz, zb);
#endif
#endif
    return res;
}

vec3 smSample(vec2 p0, float ci, float zr, float g) {
    float sc = smSkala(ci);
    return smCasc(p0 * sc + smFase(ci), ci, zr, ShadowCull.x * 0.5 / sc, g);
}

//terang bayangan: 1 = kena cahaya, 0 = gelap penuh
vec3 smLit(vec4 sh, vec3 n, vec3 l) {
    if (sh.w <= 0.0) {
        return vec3_splat(1.0);
    }
    highp float ndl = dot(n, l);
    highp float k = clamp(ndl / 0.15, 0.0, 1.0);
    k = mix(1.0, k * k * (3.0 - 2.0 * k), sh.w);
    if (k <= 0.0) {
        return vec3_splat(0.0);
    }
    if (sh.z <= 0.0 || sh.z >= 1.0) {
        return vec3_splat(k);
    }
    highp vec2 p0 = (sh.xy * 2.0 - 1.0) * 1.5;
    highp float m = max(abs(p0.x), abs(p0.y));
    if (m >= 0.98) {
        return vec3_splat(k);
    }
    float g = clamp(sqrt(max(1.0 - ndl * ndl, 0.0)) / max(ndl, 0.1), 0.0, 2.5);
    float ci = 2.0;
    if (m * 4.0 < 0.96) {
        ci = 0.0;
    } else if (m * 2.0 < 0.96) {
        ci = 1.0;
    }
    vec3 vis = smSample(p0, ci, sh.z, g);
    if (ci < 1.5) {
        float sc = smSkala(ci);
        float bl = smoothstep(0.78, 0.96, m * sc);
        if (bl > 0.0) {
            vis = mix(vis, smSample(p0, ci + 1.0, sh.z, g), bl);
        }
    }
    float edge = 1.0 - smoothstep(0.80, 0.98, m);
    return min(mix(vec3_splat(1.0), vis, sh.w * edge), vec3_splat(k));
}

//kekuatan bayangan 0..1 dari hasil smLit
float smGelap(vec3 lit) {
    return 1.0 - (lit.x + lit.y + lit.z) / 3.0;
}

#endif


#define SM_REF_SHADOW 0

//pantulan langit dan awan: hilang kalau di dalam goa atau ruangan (skylight), tidak ikut shadowmap
float smRefVis(vec4 sh, vec3 l, float d, float uvy)
{
    float langit = smoothstep(0.95, 1.0, uvy);
#if SM_AKTIF && SM_REF_SHADOW
    float w = sh.w * (1.0 - saturate((d - SM_JARAK * 0.6) / (SM_JARAK * 0.4)));
    if (w > 0.0) {
        float vis = 1.0 - smGelap(smLit(sh, vec3(0.0, 1.0, 0.0), l));
        return mix(langit, vis * smoothstep(0.2, 0.5, uvy), w);
    }
#endif
    return langit;
}
