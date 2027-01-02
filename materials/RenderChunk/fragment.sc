$input v_clipPosition, v_worldPosition, v_color0, v_ditheringAndMaskTinting, v_fog, v_lightmapUV, v_texcoord0, v_worldPos, p, v_shadow, v_sun

#include <bgfx_shader.sh>
#include <MinecraftRenderer.Materials/DitherUtil.dragonh>
#include <ShadowMapFS.sh>
#include <PointLight.sh>

uniform vec4 FogColor;
uniform vec4 FogAndDistanceControl;

//fog bawah air

//normalmap metalic

//specular matahari dari tekstur SunMoon Minecraft (register 4)
//nether (gaya crimson: merah, fog tebal, cahaya hangat)

//coloring: warna dominan dan saturasi (0 = semua senada, 1 = warna asli texture)

//light: kegelapan area tanpa cahaya blok (1 = tidak digelapkan) dan warna cahaya dari sumber

//fog: warna dan pengali ketebalan (HARUS sama dengan NBG_FOG_* di Sky supaya cakrawala menyatu)

//fog hujan

float hashLangit(vec2 q) {
    return fract(sin(dot(q, vec2(127.1, 311.7))) * 43758.5453);
}

float udwFog(float d) {
    return (1.0) * (1.0 - exp(-d * (0.09)));
}

#define UDW_SERAP vec3(0.20, 0.075, 0.045)
#define UDW_TERANG 1.25
#define UDW_DALAM 14.0

vec3 udwKabut(vec3 col, vec3 sc, float d) {
    vec3 t = exp(-d * UDW_SERAP);
    return col * t + sc * (1.0 - t);
}

vec3 udwWarna(float skyL) {
    float dp = saturate((0.9375 - skyL) / 0.45);
    return exp(-UDW_SERAP * (2.0 + dp * UDW_DALAM)) * UDW_TERANG;
}

float lightFalloff(float x) {
    x = saturate((x - (0.2)) / (1.0 - (0.2)));
    return pow(x, (1.6));
}
uniform vec4 DitherParams;
uniform vec4 DitherParams2[3];
uniform vec4 ViewPositionAndTime;
uniform vec4 GameTimeOfDay;

#define SSR_DASAR 0.45
#define SSR_KUAT 1.4
#define SSR_OMBAK 0.3
#define KACA_HALUS 1
#define GENANGAN 1
#define GENANGAN_AMBANG 0.55
#define GENANGAN_KUAT 1.0
#define GENANGAN_DINDING 1.0
#define GENANGAN_DINDING_TINGGI 0.4
#define RIAK_ON 1
#define RIAK_UKURAN 1.0
#define RIAK_KECEPATAN 1.1
#define RIAK_DISTORSI 1.1
#define RIAK_TERANG 0.35
#define BASAH_ON 1
#define BASAH_GELAP 0.22
#define BASAH_SAT 0.15
#define SM_AWAN_ON 0
#define DIR_JAUH 1
#define DIR_JAUH_GELAP 0.87
#define DIR_JAUH_SIANG0 0.35
#define DIR_JAUH_SIANG1 0.75
#define SM_AWAN 0.85
#define SNELL_MATAHARI 1
#define SNELL_MATAHARI_UKURAN 0.055
#define SNELL_MATAHARI_KUAT 1.0
#define SNELL_MATAHARI_REDAM 0.015
#define SNELL_DBG 0
#define FOG_MATAHARI 1
#define FOG_MATAHARI_POW 5.0
#define FOG_MATAHARI_KUAT 0.35
#define UDW_MATAHARI 1
#define UDW_MATAHARI_POW 4.0
#define UDW_MATAHARI_KUAT 0.45
#define KILAU 1
#define KILAU_KUAT 2.0
#define KILAU_TAJAM 60.0
#define KILAU_PADAT 0.14
#define KILAU_END 1
#define KILAU_END_PADAT 0.10
#define KILAU_END_KUAT 1.6
#define NB_KEDIP 0.14
#define NB_KABUT_DENYUT 0.18
#define NB_LAMPU_KECIL 1
#define NB_LAMPU_BATAS 0.3
#define END_RIM 1
#define END_RIM_KUAT 0.8
#define GLOSI 1
#define GLOSI_KUAT 0.45
#define PANAS 1
#define PANAS_GAIN 5.0
#define PANAS_KUAT 0.85
#define PANAS_ORANYE0 0.08
#define PANAS_ORANYE1 0.22
#define PANAS_AMP 0.006
#define SSR_METAL 1
#define SSR_K_LANGKAH 20
#define SSR_K_RASIO 1.2
#define SSR_K_TEBAL 0.22
#define SSR_K_JAUH0 10.0
#define SSR_K_JAUH1 24.0
#define BLOOM_DATA 1
#define BLOOM_N 8
#define BLOOM_JARAK 80.0
#define BLOOM_R 0.07
#define BLOOM_KUAT 2.2
#define SSR_M_LANGKAH 9
#define SSR_M_RASIO 1.55
#define SSR_M_T0 0.22
#define SSR_M_DEKAT_N 3
#define SSR_M_RASIO_DEKAT 1.3
#define SSR_M_REFINE 2
#define SSR_M_BURAM_N 4
#define SSR_M_JAUH0 14.0
#define SSR_M_JAUH1 30.0
#define SSR_M_TEBAL 0.12
#define SSR_M_TEBAL_LINTAS 0.06
#define SSR_M_KONT 0.25
#define SSR_M_CERMIN 0.0
#define SSR_M_HUJAN 0.7
#define SHEET_DBG 0
#define NM_JARAK 20.0
#define SSR_M_JARAK_PIX0 14.0
#define SSR_M_JARAK_PIX1 26.0
#define SHEET_KONF 0.12
#define SHEET_JMAX 1.5
#define SSR_M_BURAM0 0.006
#define SSR_M_BURAM1 0.004
#define SSR_M_BURAM_MAX 0.06
#define SSR_M_KASAR_KALI 2.5
#define SSR_M_TINGGI 0.12
#define SSR_M_ISI_ON 1
#define SSR_M_ISI_KUAT 0.55
#define SSR_M_ISI_BURAM 0.03
#define SSR_M_KASAR_TURUNAN 0.35
#define SSR_M_REKURSIF 0.75
#define SSR_M_LAMPU0 0.4
#define SSR_M_LAMPU1 0.8
#define SSR_M_NORMALMAP 0.3
#define WATER_SPEC_KASAR 0.2
#define AIR_TEMBUS 1
#define AIR_REFRAKSI 0.25
#define AIR_SERAP vec3(0.30, 0.09, 0.04)
#define AIR_KERUH 0.10
#define AIR_BUIH 0.0
#define AIR_CAUSTIC_GELAP 0.0
#define AIR_CAUSTIC_TERANG 0.7
#define AIR_CAUSTIC_DINDING 0.75
#define KACA_REFRAKSI 1
#define KACA_TEKSTUR 0.12
#define KACA_SUDUT 0.015
#define KACA_MAKS 0.02
#define PORTAL_NETHER 1
#define PORTAL_KUAT 0.006
#define PORTAL_TEMBUS 0.6
#define AIR_CAUSTIC_NEAR 14.0
#define AIR_CAUSTIC_FAR 36.0
#define AIR_CAUSTIC_DALAM_A 1.5
#define AIR_CAUSTIC_DALAM_B 6.0
#define SPEC_PBR_RELIEF 0
#define SPEC_DISTORSI 1.5
#if SPEC_PBR_RELIEF
#define SPEC_NORMAL Nm
#else
#define SPEC_NORMAL N
#endif

SAMPLER2D_AUTOREG(s_MatTexture);
SAMPLER2D_AUTOREG(s_LightMapTexture);
#if defined(TRANSPARENT) && !defined(SEASONS)
SAMPLER2D_AUTOREG(s_ScreenBuffer);
SAMPLER2D_HIGHP_AUTOREG(s_SceneDepthBuffer, 0);
#endif
#if (SSR_METAL || BLOOM_DATA) && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
SAMPLER2D_AUTOREG(s_PrevScreenBuffer);
SAMPLER2D_HIGHP_AUTOREG(s_PrevSceneDepthBuffer, 0);
uniform mat4 PrevViewProj;
uniform vec4 CameraPosition;
uniform vec4 LastCameraPosition;
SAMPLER2D_AUTOREG(s_PrevDataBuffer);
uniform vec4 DataPass;
#endif
#if PL_AKTIF && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
SAMPLER2D_HIGHP_AUTOREG(s_PointShadow, 0);

//x = kekuatan menurut jarak, y = terlihat lampu (0 tertutup), z = permukaan menghadap lampu
vec3 plHitung(vec4 L, float li, vec3 wp, vec3 Nn) {
    vec3 r = vec3(0.0, 1.0, 1.0);
    if (L.w > 0.5) {
        vec3 d = wp - (L.xyz + vec3(0.0, PL_TINGGI, 0.0));
        float dist = length(d);
        float att = saturate(1.0 - dist / L.w);
        if (att > 0.0) {
            vec3 dd = (wp + Nn * PL_NORMAL) - (L.xyz + vec3(0.0, PL_TINGGI, 0.0));
            vec3 ad = abs(dd);
            float f = 5.0;
            if (ad.x >= ad.y && ad.x >= ad.z) {
                f = (dd.x > 0.0) ? 0.0 : 1.0;
            } else if (ad.y >= ad.z) {
                f = (dd.y > 0.0) ? 2.0 : 3.0;
            } else {
                f = (dd.z > 0.0) ? 4.0 : 5.0;
            }
            vec3 q = plFace(f, dd);
            float vis = 1.0;
            if (q.z > PL_NEAR) {
                vec2 s = q.xy / q.z * 0.5 + 0.5;
                float row = li * 2.0 + floor(f / 3.0);
                float col = f - 3.0 * floor(f / 3.0);
                float tepi = 1.0 / PL_RES;
                float sum = 0.0;
                float zr = q.z - PL_BIAS - q.z * PL_BIAS_D;
                for (int k = 0; k < 4; ++k) {
                    vec2 o = vec2((k < 2) ? -0.5 : 0.5, (k == 0 || k == 2) ? -0.5 : 0.5) * tepi;
                    vec2 sk = clamp(s + o, vec2_splat(0.5 * tepi), vec2_splat(1.0 - 0.5 * tepi));
                    float dep = texture2DLod(s_PointShadow, vec2((col + sk.x) / 3.0, (row + sk.y) / 4.0), 0.0).x;
                    float zs = (dep > 0.9999) ? 1000.0 : plLinear(dep, L.w);
                    sum += step(zr, zs);
                }
                vis = sum * 0.25;
            }
            vec3 ld = normalize(-d);
            float hadap = smoothstep(0.0, 0.3, dot(Nn, ld));
            r = vec3(att, vis, hadap);
        }
    }
    return r;
}

#if PL_DBG == 2
//merah = terhalang peta, kuning = sama dengan peta, cyan = lebih dekat dari peta, biru = peta kosong di arah ini, abu = di luar jangkauan
vec3 plDebug(vec4 L, float li, vec3 wp, vec3 Nn) {
    vec3 d = wp - (L.xyz + vec3(0.0, PL_TINGGI, 0.0));
    if (length(d) > L.w) {
        return vec3(0.15, 0.15, 0.15);
    }
    vec3 dd = (wp + Nn * PL_NORMAL) - (L.xyz + vec3(0.0, PL_TINGGI, 0.0));
    vec3 ad = abs(dd);
    float f = 5.0;
    if (ad.x >= ad.y && ad.x >= ad.z) {
        f = (dd.x > 0.0) ? 0.0 : 1.0;
    } else if (ad.y >= ad.z) {
        f = (dd.y > 0.0) ? 2.0 : 3.0;
    } else {
        f = (dd.z > 0.0) ? 4.0 : 5.0;
    }
    vec3 q = plFace(f, dd);
    if (q.z <= PL_NEAR) {
        return vec3(1.0, 0.0, 1.0);
    }
    vec2 s = q.xy / q.z * 0.5 + 0.5;
    float row = li * 2.0 + floor(f / 3.0);
    float col = f - 3.0 * floor(f / 3.0);
    float dep = texture2DLod(s_PointShadow, vec2((col + s.x) / 3.0, (row + s.y) / 4.0), 0.0).x;
    if (dep > 0.9999) {
        return vec3(0.0, 0.0, 1.0);
    }
    float diff = q.z - plLinear(dep, L.w);
    float bias = PL_BIAS + q.z * PL_BIAS_D;
    if (diff > bias) {
        return vec3(saturate(0.4 + diff * 0.3), 0.0, 0.0);
    }
    if (diff < -bias) {
        return vec3(0.0, 0.8, 0.8);
    }
    return vec3(0.8, 0.8, 0.0);
}
#endif
#endif
#if defined(SEASONS)
SAMPLER2D_AUTOREG(s_SeasonsTexture);
#endif

#if defined(TRANSPARENT) && !defined(SEASONS)
highp float airDz(highp vec4 c);
highp vec2 airUv(highp vec4 c);

vec3 ssrPantul(vec3 base, vec3 wp, vec3 nd, float kuat, vec2 fxy)
{
    float d = sqrt(dot(wp, wp));
    if (d < 0.0001 || d > 96.0) {
        return base;
    }
    float jarak = 1.0 - smoothstep(64.0, 96.0, d);
    vec3 rd = wp / d;
    vec3 dx = dFdx(wp);
    vec3 dy = dFdy(wp);
    vec3 cr = (dx.yzx * dy.zxy) - (dx.zxy * dy.yzx);
    float cl = sqrt(dot(cr, cr));
    vec3 fn = vec3(0.0, 1.0, 0.0);
    if (cl >= 1e-08) {
        vec3 nr = cr / cl;
        vec3 ab = abs(nr);
        if (ab.y >= ab.x && ab.y >= ab.z) {
            fn = vec3(0.0, (nr.y < 0.0) ? -1.0 : 1.0, 0.0);
        } else if (ab.x >= ab.z) {
            fn = vec3((nr.x < 0.0) ? -1.0 : 1.0, 0.0, 0.0);
        } else {
            fn = vec3(0.0, 0.0, (nr.z < 0.0) ? -1.0 : 1.0);
        }
    }
    float f1 = 1.0 - abs(dot(rd, fn));
    float f5 = (f1 * f1) * ((f1 * f1) * f1);
    if (f5 <= 0.02) {
        return base;
    }
    float miring = smoothstep(0.02, 0.25, f5);
    vec3 nn = fn;
    if (dot(nd, nd) > 0.5) {
        nn = nd;
    }
    vec3 R = rd - 2.0 * dot(nn, rd) * nn;
    highp vec4 k1 = mul(u_viewProj, vec4(wp, 1.0));
    highp vec4 k2 = mul(u_viewProj, vec4(wp * 2.0, 1.0));
    highp float kw1 = max(k1.w, 0.0001);
    highp float kd1 = airDz(k1);
    highp float kb = (kd1 - airDz(k2)) * 2.0 * kw1;
    highp float ka = kd1 - kb / kw1;
    float t = 0.5 * (0.7 + 0.3 * fract(52.9829189 * fract(dot(fxy, vec2(0.06711056, 0.00583715)))));
    vec2 hitUv = vec2(0.5, 0.5);
    float hit = 0.0;
    float hitT = 0.0;
    for (int i = 0; i < SSR_K_LANGKAH; i++) {
        highp vec4 c = mul(u_viewProj, vec4(wp + R * t, 1.0));
        if (c.w <= 0.0) {
            break;
        }
        highp vec2 uv = airUv(c);
        if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) {
            break;
        }
        highp float dS = texture2DLod(s_SceneDepthBuffer, uv, 0.0).r;
        if (dS < 0.9995) {
            highp float wS = max(kb / min(dS - ka, -0.0000001), 0.0001);
            highp float r = c.w / wS;
            if (r > 1.0 && r < 1.0 + SSR_K_TEBAL) {
                hit = 1.0;
                hitUv = uv;
                hitT = t;
                break;
            }
        }
        t *= SSR_K_RASIO;
    }
    if (hit < 0.5) {
        return base;
    }
    vec2 em = min(hitUv, 1.0 - hitUv);
    float tepi = smoothstep(0.0, 0.08, min(em.x, em.y));
    float jauhHit = 1.0 - smoothstep(SSR_K_JAUH0, SSR_K_JAUH1, hitT);
    vec3 col = texture2DLod(s_ScreenBuffer, hitUv, 0.0).xyz;
    return mix(base, col, clamp(max(f5, SSR_DASAR) * SSR_KUAT * kuat, 0.0, 1.0) * tepi * jauhHit * miring * jarak);
}

//kedalaman air
highp float airDz(highp vec4 c)
{
    highp float z = c.z / c.w;
#if (BGFX_SHADER_LANGUAGE_GLSL ? 1 : 0)
    z = z * 0.5 + 0.5;
#endif
    return z;
}

highp vec2 airUv(highp vec4 c)
{
    highp vec2 u = (c.xy / c.w) * 0.5 + 0.5;
#if (BGFX_SHADER_LANGUAGE_GLSL ? 0 : 1)
    u.y = 1.0 - u.y;
#endif
    return u;
}

float causticRay(vec3 pp, vec3 nn);

vec2 airCaustic(vec3 wp, vec3 pl, vec3 dwx, vec3 dwy)
{
    float lenW = sqrt(dot(wp, wp));
    float jarak = 1.0 - smoothstep(AIR_CAUSTIC_NEAR, AIR_CAUSTIC_FAR, lenW);
    if (jarak < 0.001) {
        return vec2_splat(0.0);
    }
    highp vec4 c1 = mul(u_viewProj, vec4(wp, 1.0));
    highp vec4 cx = mul(u_viewProj, vec4(wp + dwx, 1.0));
    highp vec4 cy = mul(u_viewProj, vec4(wp + dwy, 1.0));
    highp vec4 c2 = mul(u_viewProj, vec4(wp * 2.0, 1.0));
    highp float w1 = max(c1.w, 0.0001);
    highp float d1 = airDz(c1);
    highp float b = (d1 - airDz(c2)) * 2.0 * w1;
    highp float a = d1 - b / w1;
    highp vec2 uv0 = clamp(airUv(c1), 0.002, 0.998);
    highp vec2 uvX = clamp(airUv(cx), 0.002, 0.998);
    highp vec2 uvY = clamp(airUv(cy), 0.002, 0.998);
    highp float d0 = texture2DLod(s_SceneDepthBuffer, uv0, 0.0).r;
    if (d0 > 0.9995) {
        return vec2_splat(0.0);
    }
    highp float dX = texture2DLod(s_SceneDepthBuffer, uvX, 0.0).r;
    highp float dY = texture2DLod(s_SceneDepthBuffer, uvY, 0.0).r;
    highp float w0 = b / min(d0 - a, -0.0000001);
    highp float wX = b / min(dX - a, -0.0000001);
    highp float wY = b / min(dY - a, -0.0000001);
    highp vec3 s0 = wp * (w0 / w1);
    highp vec3 sX = (wp + dwx) * (wX / max(cx.w, 0.0001));
    highp vec3 sY = (wp + dwy) * (wY / max(cy.w, 0.0001));
    highp vec3 nn = cross(sX - s0, sY - s0);
    float nl = sqrt(dot(nn, nn));
    vec3 n = (nl > 0.000001) ? nn / nl : vec3(0.0, 1.0, 0.0);
    if (n.y < 0.0) {
        n = -n;
    }
    float dv = max(w0 - w1, 0.0) / w1 * abs(wp.y);
    float dalam = 1.0 - smoothstep(AIR_CAUSTIC_DALAM_A, AIR_CAUSTIC_DALAM_B, dv);
    float k = dalam * jarak * mix(AIR_CAUSTIC_DINDING, 1.0, smoothstep(0.3, 0.8, n.y));
    if (k < 0.001 || dv < 0.02) {
        return vec2_splat(0.0);
    }
    return vec2(causticRay(pl + (s0 - wp), n), k);
}

vec3 kacaSelisih(vec3 wp, vec2 off)
{
    highp vec4 c1 = mul(u_viewProj, vec4(wp, 1.0));
    highp vec4 c2 = mul(u_viewProj, vec4(wp * 2.0, 1.0));
    highp float w1 = max(c1.w, 0.0001);
    highp float d1 = airDz(c1);
    highp float b = (d1 - airDz(c2)) * 2.0 * w1;
    highp float a = d1 - b / w1;
    highp vec2 uv0 = clamp(airUv(c1), 0.002, 0.998);
    highp vec2 uvO = clamp(uv0 + off, 0.002, 0.998);
    highp float dO = texture2DLod(s_SceneDepthBuffer, uvO, 0.0).r;
    highp float wO = b / min(dO - a, -0.0000001);
    if (wO < w1 || dO > 0.9995) {
        return vec3_splat(0.0);
    }
    return texture2DLod(s_ScreenBuffer, uvO, 0.0).rgb - texture2DLod(s_ScreenBuffer, uv0, 0.0).rgb;
}

vec4 airTembus(vec3 wp, vec2 gradOmbak, float refr)
{
    highp vec4 c1 = mul(u_viewProj, vec4(wp, 1.0));
    highp vec4 c2 = mul(u_viewProj, vec4(wp * 2.0, 1.0));
    highp float w1 = max(c1.w, 0.0001);
    highp float d1 = airDz(c1);
    highp float d2 = airDz(c2);
    highp float b = (d1 - d2) * 2.0 * w1;
    highp float a = d1 - b / w1;
    highp vec2 uv0 = clamp(airUv(c1), 0.002, 0.998);
    float lenW = sqrt(dot(wp, wp));
    highp vec2 uvF = clamp(uv0 + gradOmbak * (refr / (1.0 + lenW * 0.05)), 0.002, 0.998);
    highp float dF = texture2DLod(s_SceneDepthBuffer, uvF, 0.0).r;
    highp float den = min(dF - a, -0.0000001);
    highp float wF = b / den;
    if (wF < w1) {
        uvF = uv0;
        dF = texture2DLod(s_SceneDepthBuffer, uvF, 0.0).r;
        den = min(dF - a, -0.0000001);
        wF = b / den;
    }
    float t = clamp((wF - w1) * lenW / w1, 0.0, 64.0);
    if (dF > 0.9995) {
        t = 64.0;
    }
    return vec4(texture2DLod(s_ScreenBuffer, uvF, 0.0).rgb, t);
}
#endif

//metalic

//fajar senja

//glow

//glow di nether

//sun glow terrain

//bayangan awan

//refleksi awan di air

vec3 ACESFilm(vec3 x) {
    float a = 3.0;
    float b = 0.001;
    float c = 3.1;
    float d = 0.48;
    float e = 0.1;
    return ((x * (a * x + b)) / (x * (c * x + d) + e));
}

vec3 Tm(vec3 x) {
#if defined(ALPHA_TEST)
    float a = 3.0;
#else
    float a = 4.1;
#endif
    float b = 0.01;
    float c = 2.6;
    float d = 0.56;
    float e = 0.4;
    vec3 hasil = (x * (a * x + b)) / (x * (c * x + d) + e);
    return hasil;
}

//saturation
vec3 saturation(vec3 rgb, float adjustment) {
    vec3 W = vec3(0.2125, 0.7154, 0.0721);
    vec3 intensity = vec3_splat(dot(rgb, W));
    return mix(intensity, rgb, adjustment);
}

float endFogAmt(vec4 f) {
    float ungu = smoothstep(0.0, 0.012, min(f.r, f.b) - f.g);
    float gelap = 1.0 - smoothstep(0.05, 0.14, max(f.r, max(f.g, f.b)));
    float hasil = ungu * gelap;
#if (1)

    hasil *= smoothstep(0.25, 0.45, f.g / max(min(f.r, f.b), 0.001));
#endif
    return hasil;
}
bool endFog(vec4 f) {
    return endFogAmt(f) > 0.01;
}

#if (!defined(SEASONS) || defined(ALPHA_TEST))
//hash, fresnel, genangan
float hash12(vec2 q) {
    vec3 p3 = fract(vec3(q.xyx) * 0.13);
    p3 += dot(p3, p3.yzx + 3.333);
    return fract((p3.x + p3.y) * p3.z);
}

//dither Bayer 8x8
float bayer2(vec2 a) {
    a = floor(a);
    return fract(a.x * 0.5 + a.y * a.y * 0.75);
}

float bayer4(vec2 a) {
    return bayer2(0.5 * a) * 0.25 + bayer2(a);
}

float bayer8(vec2 a) {
    return bayer4(0.5 * a) * 0.25 + bayer2(a);
}

vec3 fresnel(vec3 f0, float NdotV) {
    return f0 + (1.0 - f0) * pow(saturate(1.0 - NdotV), 5.0);
}

float genangan(vec2 q) {
    vec2 g = q / 4.0;
    vec2 id = floor(g);
    vec2 f = fract(g) - 0.5;
    vec2 c = (vec2(hash12(id + 7.3), hash12(id + 13.1)) - 0.5) * 0.2;
    vec2 hs = 0.15 + 0.17 * vec2(hash12(id + 3.7), hash12(id + 9.9));
    vec2 d = abs(f - c) - (hs - 0.1);
    float sd = length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - 0.1;
    return step(0.7, hash12(id)) * (1.0 - smoothstep(-0.04, 0.04, sd));
}

//air
vec3 satuR(vec3 v, float val) {
    vec3 sat = vec3_splat(dot(v, vec3_splat(1.0 / 3.0)));
    return mix(sat, v, val);
}

float noiseTile(vec2 x, float per) {
    vec2 i = floor(x);
    vec2 f = fract(x);
    vec2 i0 = i - per * floor(i / per);
    vec2 i1 = i + vec2(1.0, 1.0);
    i1 = i1 - per * floor(i1 / per);
    float a = hash12(i0);
    float b = hash12(vec2(i1.x, i0.y));
    float c = hash12(vec2(i0.x, i1.y));
    float d = hash12(i1);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

//ombak air

float ombakAir(vec2 pxz, float tm) {
    float g = tm * (1.0);
    float w1 = sin(dot(pxz, vec2(2.0, 1.0)) * (0.39269908) + g * 1.3);
    float w2 = sin(dot(pxz, vec2(-1.0, 3.0)) * (0.39269908) - g * 1.7);
    float w3 = sin(dot(pxz, vec2(4.0, -3.0)) * (0.39269908) + g * 2.3);
    float h = w1 * 0.5 + w2 * 0.3 + w3 * 0.2;
    return 0.5 + 0.5 * h;
}

//glow
float oreGlowCode(float a) {
    int c = int(a * 255.0 + 0.5);
    return (c == 252) ? 1.0 : ((c == 253) ? 0.4 : 0.0);
}

//bloom
#if BLOOM_DATA && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
vec2 bloomUv(vec3 wp, vec2 fragXY) {
    vec2 sz = max(vec2(textureSize(s_PrevSceneDepthBuffer, 0)), vec2_splat(1.0));
    vec2 uv = fragXY / sz;
    vec4 pc = mul(PrevViewProj, vec4(wp + (CameraPosition.xyz - LastCameraPosition.xyz), 1.0));
    if (pc.w > 0.0) {
        vec2 puv = pc.xy / pc.w * 0.5 + 0.5;
        if (puv.x > 0.0 && puv.x < 1.0 && puv.y > 0.0 && puv.y < 1.0) {
            uv = puv;
        }
    }
    return uv;
}

vec3 bloomPrev(vec2 uv, vec2 fragXY) {
    float ang0 = 6.2831853 * fract(52.9829189 * fract(dot(fragXY, vec2(0.06711056, 0.00583715))));
    vec3 sum = vec3_splat(0.0);
    float wsum = 0.0;
    for (int i = 0; i < BLOOM_N; i++) {
        float f = (float(i) + 0.5) / float(BLOOM_N);
        float a = ang0 + float(i) * 2.3999632;
        vec2 o = vec2(cos(a) * 0.5625, sin(a)) * (BLOOM_R * f * f);
        vec2 suv = clamp(uv + o, vec2(0.002, 0.002), vec2(0.998, 0.998));
        float w = 1.0 - f * 0.6;
        sum += texture2DLod(s_PrevDataBuffer, suv, 0.0).rgb * w;
        wsum += w;
    }
    return sum / max(wsum, 0.0001);
}
#endif

vec3 glowBloom(vec3 g) {
    g *= (1.6);
    float l = dot(g, vec3(0.299, 0.587, 0.114));
    float w = smoothstep((0.4), 1.0, l) * (0.6);
    return mix(g, vec3_splat(l * 1.15), w);
}

#if SSR_METAL && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
vec4 ssrEval(vec3 o, vec3 R, float t) {
    vec4 c = mul(PrevViewProj, vec4(o + R * t, 1.0));
    if (c.w <= 0.0) {
        return vec4(-1.0, -1.0, -1.0, 1.0);
    }
    vec2 uv = c.xy / c.w * 0.5 + 0.5;
    highp float dRay = c.z / c.w;
#if BGFX_SHADER_LANGUAGE_GLSL
    dRay = dRay * 0.5 + 0.5;
#endif
    highp float dScn = texture2DLod(s_PrevSceneDepthBuffer, clamp(uv, 0.001, 0.999), 0.0).r;
    highp float r = (1.0 - dScn) / max(1.0 - dRay, 0.000001);
    return vec4(uv, r, c.w);
}

vec4 ssrIsi(vec2 uvL, float jit, float isiK) {
#if SSR_M_ISI_ON
    if (uvL.x < 0.0 || isiK < 0.01) {
        return vec4_splat(0.0);
    }
    vec2 uvc = clamp(uvL, 0.002, 0.998);
    float a0 = jit * 6.2831853;
    vec2 d = vec2(cos(a0), sin(a0) * 2.0) * SSR_M_ISI_BURAM;
    vec3 c = texture2DLod(s_PrevScreenBuffer, uvc, 0.0).rgb;
    c += texture2DLod(s_PrevScreenBuffer, clamp(uvc + d, 0.002, 0.998), 0.0).rgb;
    c += texture2DLod(s_PrevScreenBuffer, clamp(uvc - d, 0.002, 0.998), 0.0).rgb;
    return vec4(c * (1.0 / 3.0), SSR_M_ISI_KUAT * isiK);
#else
    return vec4_splat(0.0);
#endif
}

vec4 ssrMetal(vec3 wp, vec3 R, vec3 N, vec2 fragXY, float rgh) {
    vec3 camDelta = CameraPosition.xyz - LastCameraPosition.xyz;
    float jit = fract(52.9829189 * fract(dot(fragXY, vec2(0.06711056, 0.00583715))));
    float t = SSR_M_T0 * (0.9 + 0.2 * jit);
    vec3 o = wp + N * 0.03 + camDelta;
    float tPrev = t;
    bool behindPrev = false;
    float wSPrev = 0.0;
    vec2 uvLast = vec2(-1.0, -1.0);
    float isiK = 1.0 - smoothstep(-0.7, -0.3, N.y);
    for (int i = 0; i < SSR_M_LANGKAH; i++) {
        vec4 e = ssrEval(o, R, t);
        if (e.x < -0.5) {
            return ssrIsi(uvLast, jit, isiK);
        }
        vec2 uv = e.xy;
        if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) {
            return ssrIsi(uvLast, jit, isiK);
        }
        uvLast = uv;
        float r = e.z;
        float wS = e.w / max(r, 0.0001);
        bool behind = r > 1.0;
        bool kena = false;
        float rDN = dot(R, N);
        if (behind && r < 1.0 + SSR_M_TEBAL && rDN * t > SSR_M_TINGGI) {
            kena = true;
        } else if (i > 0 && behind != behindPrev && abs(wS - wSPrev) < SSR_M_KONT * wS) {
            float lo = tPrev;
            float hi = t;
            for (int k = 0; k < SSR_M_REFINE; k++) {
                float mid = (lo + hi) * 0.5;
                vec4 em = ssrEval(o, R, mid);
                if ((em.z > 1.0) == behindPrev) {
                    lo = mid;
                } else {
                    hi = mid;
                }
            }
            vec4 ev = ssrEval(o, R, hi);
            if (abs(ev.z - 1.0) < SSR_M_TEBAL_LINTAS && rDN * hi > SSR_M_TINGGI) {
                t = hi;
                kena = true;
            }
        }
        if (kena) {
            vec4 eh = ssrEval(o, R, t);
            vec2 uvh = clamp(eh.xy, 0.0, 1.0);
            vec2 em = min(uvh, 1.0 - uvh);
            float edge = smoothstep(0.0, 0.08, min(em.x, em.y));
            float jauh = 1.0 - smoothstep(SSR_M_JAUH0, SSR_M_JAUH1, t);
            float metalHit = texture2DLod(s_PrevDataBuffer, uvh, 0.0).a;
            float bKali = mix(1.0, SSR_M_KASAR_KALI, rgh);
            float bRad = min((SSR_M_BURAM0 + SSR_M_BURAM1 * t) * bKali, SSR_M_BURAM_MAX * bKali);
            float bAng = jit * 6.2831853;
            vec3 bSum = texture2DLod(s_PrevScreenBuffer, uvh, 0.0).rgb;
            float bW = 1.0;
            for (int bi = 0; bi < SSR_M_BURAM_N; bi++) {
                float bR = sqrt((float(bi) + 0.5) * (1.0 / float(SSR_M_BURAM_N)));
                float bT = float(bi) * 2.3999632 + bAng;
                vec2 bUv = clamp(uvh + vec2(cos(bT), sin(bT) * 2.0) * (bR * bRad), 0.001, 0.999);
                float bK = 1.0 - bR * 0.6;
                bSum += texture2DLod(s_PrevScreenBuffer, bUv, 0.0).rgb * bK;
                bW += bK;
            }
            return vec4(bSum / bW, edge * jauh * mix(1.0, SSR_M_REKURSIF, metalHit));
        }
        behindPrev = behind;
        wSPrev = wS;
        tPrev = t;
        t *= (i < SSR_M_DEKAT_N) ? SSR_M_RASIO_DEKAT : SSR_M_RASIO;
    }
    return ssrIsi(uvLast, jit, isiK);
}

#endif

float glowTeduh(vec3 wp, vec3 Ng, vec2 uv1, vec4 vsh, vec3 vsun) {
    float sh = 0.0;
#if SM_AKTIF
    vec3 smN = Ng;
    if (dot(smN, wp) > 0.0) {
        smN = -smN;
    }
    float smSky = saturate(uv1.y * 1.2);
    if (smSky > 0.0 && vsh.w > 0.0 && dot(wp, wp) < SM_JARAK * SM_JARAK) {
        sh = smGelap(smLit(vsh, smN, normalize(vsun))) * smSky * (1.0 - saturate((sqrt(dot(wp, wp)) - SM_JARAK * 0.6) / (SM_JARAK * 0.4)));
    }
#endif
    return saturate(sh) * (1.0 - uv1.x);
}

float gnHash(vec2 q) {
    return fract(sin(dot(q, vec2(127.1, 311.7))) * 43758.5453);
}

float gnNoise(vec2 x, float per) {
    vec2 i = floor(x);
    vec2 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    vec2 i0 = i - per * floor(i / per);
    vec2 i1 = (i + 1.0) - per * floor((i + 1.0) / per);
    float a = gnHash(i0);
    float b = gnHash(vec2(i1.x, i0.y));
    float c = gnHash(vec2(i0.x, i1.y));
    float d = gnHash(i1);
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float klHash(vec3 q) {
    q = fract(q * vec3(0.1031, 0.1030, 0.0973));
    q += dot(q, q.yxz + 33.33);
    return fract((q.x + q.y) * q.z);
}

float gnGenangan(vec2 pxz) {
    float n = gnNoise(pxz / 4.0, 4.0) * 0.65 + gnNoise(pxz / 2.0, 8.0) * 0.35;
    return smoothstep(GENANGAN_AMBANG, GENANGAN_AMBANG + 0.12, n);
}

vec3 gnRiak(vec2 pxz, float tm) {
    vec2 g = pxz * (1.0 / RIAK_UKURAN);
    vec2 c = floor(g);
    vec2 f = g - c;
    float h0 = klHash(vec3(c, 3.7));
    vec2 ctr = vec2(0.4 + 0.2 * klHash(vec3(c, 11.1)), 0.4 + 0.2 * klHash(vec3(c, 23.9)));
    float life = fract(tm * RIAK_KECEPATAN + h0);
    float act = step(0.3, klHash(vec3(c, 41.3)));
    vec2 dv = f - ctr;
    float d = length(dv);
    float x = d - life * 0.4;
    float env = exp(-x * x * 180.0) * (1.0 - life) * act;
    float dh = cos(x * 32.0) * env;
    vec2 dir = dv / max(d, 0.0001);
    return vec3(dir * dh, env * (0.5 + 0.5 * cos(x * 32.0)));
}

vec3 sunGlowDir() {
    float a = 6.283185 * (floor(fract(GameTimeOfDay.x) * 720.0 + 0.001) / 720.0);
    vec3 l = vec3(-sin(a), cos(a), 0.0);
    float c = cos((0.7853982));
    float sn = sin((0.7853982));
    return vec3(c * l.x + sn * l.z, l.y, -sn * l.x + c * l.z);
}

float glowFactor(float lenK, float skyL, float wkS, float malamS, float teduhS) {
    float fade = 1.0 - smoothstep(0.6, 1.0, lenK / FogAndDistanceControl.z);
    float naungan = 1.0 - smoothstep((0.55), (0.90), skyL);
    float malamTerbuka = (1.0 - smoothstep(0.1, 0.4, wkS)) * (1.0);
    naungan = max(max(naungan, malamTerbuka), teduhS);
    float terang = mix((0.35), 1.0, malamS) * naungan;
    float pulse = 1.0 + (0.08) * sin(ViewPositionAndTime.w * 1.5);
    return terang * fade * pulse;
}

float glowNether(float gf, float lenK, float fogEnd) {
    float fade = 1.0 - smoothstep((0.85), 1.0, lenK / max(fogEnd, 1.0));
    return max(gf, (0.9) * fade) * (1.5);
}

float nbJarak(vec3 c, vec3 r) {
    vec3 d = c - r;
    return dot(d, d);
}

vec3 nbMix3(vec3 a, vec3 b, vec3 c, vec3 d, vec3 e, vec4 w, float wb) {
    return a * w.x + b * w.y + c * w.z + d * w.w + e * wb;
}
float nbMix1(float a, float b, float c, float d, float e, vec4 w, float wb) {
    return a * w.x + b * w.y + c * w.z + d * w.w + e * wb;
}

float hashAwan(vec2 q) {
    return fract(sin(dot(q, vec2(127.1, 311.7))) * 43758.5453);
}

//bayangan awan
float awanBayang(vec2 awBase, vec2 fc) {
    float awDh = bayer8(fc);
    return step(0.88, hashAwan(floor(awBase * 1.33 + awDh * (0.02) + ViewPositionAndTime.w * (0.04))));
}

#if defined(ALPHA_TEST) || defined(OPAQUE) || defined(TRANSPARENT)
//refleksi awan di logam
float awanBerlapis(vec2 awBase, float awOff) {
    float awSc = 1.2572858875738833;
    float awMm = 0.6127097573297671;
    float awShd = 0.0;
    for (int awI = 0; awI < 12; awI++) {
        if (step(0.88, hashAwan(floor(awBase * awSc + awOff))) > 0.5) {
            awShd = awMm;
            break;
        }
        awSc *= 1.009;
        awMm *= 1.0416666666666667;
    }
    return awShd;
}

float awanLapis(vec2 awBase, float spd, vec2 fc) {
    float awDh = bayer8(fc);
    return awanBerlapis(awBase, awDh * 0.02 + ViewPositionAndTime.w * spd);
}

float awanRefMetal(vec3 awR, float spd, vec2 fc) {
    vec3 awN = normalize(awR);
    vec2 awBase = vec2((1.0) * awN.x, (1.0) * awN.z) / max(awN.y, 0.02) * (1.0);
    return awanLapis(awBase, spd, fc) * smoothstep(0.0, 0.12, awN.y);
}

float awanRef(vec3 awR, float spd, vec2 fc) {
    vec2 awBase = vec2((1.0) * awR.x, (1.0) * awR.z) / max(awR.y, 0.02);
    return awanLapis(awBase, spd, fc) * smoothstep(0.0, 0.12, awR.y);
}

//caustic (noise tile: lattice lipat seperti aslinya, konstanta dipilih supaya periodik tiap 16 blok = ukuran chunk)
vec3 vmatCaustic(vec3 v) {
    return vec3(-v.y + 2.0 * v.z, 3.0 * v.x - 2.0 * v.y + v.z, v.x + 2.0 * v.y + 2.0 * v.z);
}

float causticRay(vec3 pp, vec3 nn) {
    float tm = ViewPositionAndTime.w;
    vec3 an = abs(nn);
    vec2 uv = pp.xz;
    if (an.y < max(an.x, an.z)) {
        uv = (an.x > an.z) ? vec2(pp.z, pp.y) : vec2(pp.x, pp.y);
    }
    uv -= tm * 0.06;
    vec3 q = vec3(uv, tm * 0.3);
    q = vmatCaustic(q) * 0.5;
    float l5 = length(vec3_splat(0.5) - fract(q));
    q = vmatCaustic(q) * 0.375;
    float l4 = length(vec3_splat(0.5) - fract(q));
    q = vmatCaustic(q) * 0.3333333;
    float l3 = length(vec3_splat(0.5) - fract(q));
    float c = smoothstep(0.2, 1.0, pow(min(min(l5, l4), l3), 3.0) * 4.0);
    c *= mix(0.6, 1.0, saturate(dot(nn, -(vec3(0.324617, -0.927478, 0.185496)))));
    return c;
}

#endif
#endif

vec3 cotangent_frame(vec3 N, vec3 normalmap) {
    float a = abs(N.y) + N.z;
    return vec3(normalmap.x * a + normalmap.z * N.x,
                normalmap.z * N.y,
                -normalmap.x * N.x + normalmap.y * N.y + normalmap.z * N.z);
}

//tbn
vec3 tbn_frame(vec3 T, vec3 B, vec3 N, vec3 normalmap) {
    return T * normalmap.x + B * normalmap.y + N * normalmap.z;
}

vec3 tangentSumbu(vec3 nn) {
    vec3 t = vec3(1.0, 0.0, 0.0);
    if (nn.x > 0.0) {
        t = vec3(0.0, 0.0, -1.0);
    } else if (-nn.x > 0.0) {
        t = vec3(0.0, 0.0, 1.0);
    } else if (nn.z < 0.0) {
        t = vec3(-1.0, 0.0, 0.0);
    }
    return t;
}

//ggx
vec3 ggxSunSpec(vec3 N, vec3 V, vec3 L, float roughness, vec3 F0) {
    vec3 result = vec3_splat(0.0);
    float NdotL = max(dot(N, L), 0.0);
    float NdotV = max(dot(N, V), 0.001);
    if (NdotL > 0.0) {
        vec3 H = normalize(V + L);
        float NdotH = max(dot(N, H), 0.0);
        float VdotH = max(dot(V, H), 0.0);
        float alpha = max(roughness * roughness, 0.002);
        float alpha2 = alpha * alpha;
        float denom = NdotH * NdotH * (alpha2 - 1.0) + 1.0;
        float D = alpha2 / max(3.14159265 * denom * denom, 0.000001);
        float Gv = (2.0 * NdotV) / (NdotV + sqrt(alpha2 + (1.0 - alpha2) * NdotV * NdotV));
        float Gl = (2.0 * NdotL) / (NdotL + sqrt(alpha2 + (1.0 - alpha2) * NdotL * NdotL));
        vec3 F = F0 + (vec3_splat(1.0) - F0) * pow(1.0 - VdotH, 5.0);
        float spec = D * Gv * Gl * NdotL / max(4.0 * NdotV * NdotL, 0.0001);
        result = F * spec;
    }
    return result;
}

vec3 normalmapDecode(vec4 tex, float kuat) {
    if (tex.r <= 0.0 && tex.g <= 0.0 && tex.b <= 0.0) {
        tex.rgb = vec3(0.5, 0.5, 1.0);
    }
    vec3 nm = tex.rgb * 2.0 - 1.0;
    nm.xy *= kuat * (vec2(1.0, 1.0));
    nm.z = max(nm.z, 0.2);
    return normalize(nm);
}

vec3 normalmapN(vec3 N, vec3 T, vec3 B, vec3 normalmap) {
#if (0) > 0
    return normalize(tbn_frame(T, B, N, normalmap));
#else
    return normalize(cotangent_frame(N, normalmap));
#endif
}

vec3 nmV(vec3 N, vec3 T, vec3 B, vec3 raw, float kuat) {
    return normalmapN(N, T, B, vec3(raw.xy * kuat, raw.z));
}

//sheet
vec3 sheetLocal(vec3 pp, vec3 nn, vec2 uv, vec2 ext) {
    vec3 an = abs(nn);
    vec2 w = (an.y > 0.5) ? pp.xz : ((an.x > 0.5) ? vec2(pp.z, pp.y) : vec2(pp.x, pp.y));
    vec2 dwx = dFdx(w);
    vec2 dwy = dFdy(w);
    float cuA = dFdx(uv.x) * dwx.x + dFdy(uv.x) * dwy.x;
    float cuB = dFdx(uv.x) * dwx.y + dFdy(uv.x) * dwy.y;
    float cvA = dFdx(uv.y) * dwx.x + dFdy(uv.y) * dwy.x;
    float cvB = dFdx(uv.y) * dwx.y + dFdy(uv.y) * dwy.y;
    bool lurus = (abs(cuA) + abs(cvB)) >= (abs(cuB) + abs(cvA));
    float su = lurus ? cuA : cuB;
    float sv = lurus ? cvB : cvA;
    float wu = lurus ? w.x : w.y;
    float wv = lurus ? w.y : w.x;
    vec2 locD = vec2(su >= 0.0 ? fract(wu) : fract(-wu), sv >= 0.0 ? fract(wv) : fract(-wv));
    float det = abs(dwx.x * dwy.y - dwx.y * dwy.x);
    float konf = det / max(length(dwx) * length(dwy), 0.000001);
    float jMax = max(length(dwx), length(dwy));
    if (konf < SHEET_KONF || jMax > SHEET_JMAX) {
        return vec3(fract(uv / ext), 1.0);
    }
    return vec3(locD, 0.0);
}

void main() {
#if defined(DEPTH_ONLY) || defined(DEPTH_ONLY_OPAQUE) || defined(DEPTH_ONLY_ALPHA_TEST)
    #if defined(ALPHA_TEST)
    vec4 diffuse = texture2D(s_MatTexture, v_texcoord0);
    if (diffuse.a < 0.5) {
        discard;
    }
    #endif
    gl_FragColor = vec4_splat(0.0);
    return;
#else

    //peta bayangan
#if SM_AKTIF
#if defined(TRANSPARENT)
    if (ShadowTransparentPass.x > 0.5) {
        vec4 smC = texture2D(s_MatTexture, v_texcoord0) * v_color0;
        if (smC.a < 0.1) {
            discard;
        }
        gl_FragColor = smC;
        return;
    }
#elif defined(OPAQUE) || defined(ALPHA_TEST)
    if (ShadowPass.x > 0.5) {
    #if defined(ALPHA_TEST)
        if (texture2D(s_MatTexture, v_texcoord0).a < 0.5) {
            discard;
        }
    #endif
        gl_FragColor = vec4(1.0, 1.0, 1.0, 0.0);
        return;
    }
#endif
#endif

#if PL_AKTIF && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
    if (PointShadowPass.x > 0.5) {
    #if defined(ALPHA_TEST)
        if (texture2D(s_MatTexture, v_texcoord0).a < 0.5) {
            discard;
        }
    #endif
        gl_FragColor = vec4_splat(0.0);
        return;
    }
#endif

    //sheet
    vec2 uvS = v_texcoord0;
    bool sheetOn = false;
    vec2 sheetLoc = vec2(0.0, 0.0);
    vec4 sheetData = vec4(0.0, 0.0, 0.0, 0.0);
    vec3 sheetEmi = vec3(0.0, 0.0, 0.0);
    vec4 sheetNrm = vec4(0.5, 0.5, 1.0, 1.0);
    vec3 nmRaw = vec3(0.0, 0.0, 1.0);
#if (1) && (defined(OPAQUE) || defined(ALPHA_TEST))
    vec3 sheetNg = normalize(cross(dFdx(p.xyz), dFdy(p.xyz)));
    vec2 sheetAtlas = vec2(textureSize(s_MatTexture, 0));
    if ((vec2(0.0, 0.0)).x > 0.5) {
        sheetAtlas = (vec2(0.0, 0.0));
    }
    vec2 sheetExt = vec2((32.0), (32.0)) / sheetAtlas;
    vec3 sheetL3 = sheetLocal(p.xyz, sheetNg, v_texcoord0, sheetExt);
    sheetLoc = clamp(sheetL3.xy, vec2(0.001, 0.001), vec2(0.999, 0.999));
    vec4 sheetRaw = texture2DLod(s_MatTexture, v_texcoord0, 0.0);
    if (int(sheetRaw.w * 255.0 + 0.5) == (249)) {
        sheetOn = true;
        vec2 sheetOrg = v_texcoord0 - sheetLoc * sheetExt;
        uvS = sheetOrg + sheetLoc * 0.5 * sheetExt;
        sheetData = texture2DLod(s_MatTexture, sheetOrg + (vec2(0.0, 0.5) + sheetLoc * 0.5) * sheetExt, 0.0);
        sheetEmi = texture2DLod(s_MatTexture, sheetOrg + (vec2(0.5, 0.5) + sheetLoc * 0.5) * sheetExt, 0.0).rgb;
        if (dot(v_worldPos, v_worldPos) < NM_JARAK * NM_JARAK) {
            sheetNrm = texture2DLod(s_MatTexture, sheetOrg + ((vec2(0.5, 0.0)) + sheetLoc * 0.5) * sheetExt, 0.0);
            if (sheetNrm.r <= 0.0 && sheetNrm.g <= 0.0 && sheetNrm.b <= 0.0) {
                sheetNrm.rgb = vec3(0.5, 0.5, 1.0);
            }
            nmRaw = sheetNrm.rgb * 2.0 - 1.0;
            nmRaw.z = max(nmRaw.z, 0.2);
            nmRaw.xy *= 1.0 - smoothstep(NM_JARAK * 0.45, NM_JARAK, length(v_worldPos));
        }
    }
#endif

    vec4 diffuse = texture2D(s_MatTexture, uvS);
#if SHEET_DBG && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
    if (sheetOn) {
        diffuse.rgb = mix(diffuse.rgb, (sheetL3.z > 0.5) ? vec3(1.0, 0.0, 0.0) : vec3(0.0, 1.0, 0.0), 0.5);
    }
#endif
    bool portalNeth = (diffuse.b > 0.3) && (diffuse.r > diffuse.g * 1.25) && (diffuse.b > diffuse.g * 1.6) && (diffuse.b >= diffuse.r);

#if defined(ALPHA_TEST)
    bool ditherDiscard = false;
    #if defined(DITHERING)
    if (v_ditheringAndMaskTinting.x > 0.5) {
        ditherDiscard = evaluateDitherDiscard(v_clipPosition, v_worldPosition.xyz, ViewPositionAndTime.xyz, u_view, DitherParams, DitherParams2[2]);
    }
    #endif
    if (ditherDiscard || diffuse.a < 0.5) {
        discard;
    }
#endif

#if defined(SEASONS)
    diffuse.rgb *= mix(vec3_splat(1.0), texture2D(s_SeasonsTexture, v_color0.xy).rgb * 2.0, v_color0.b);
    diffuse.rgb *= v_color0.a;
    diffuse.a = 1.0;
#else
    if (v_ditheringAndMaskTinting.y > 0.5) {
        diffuse.rgb = mix(diffuse.rgb, diffuse.rgb * v_color0.rgb, diffuse.a) * v_color0.a;
        diffuse.a = 1.0;
    } else {
#if defined(OPAQUE)

        vec3 _aoMul = v_color0.rgb;
        if (abs(v_color0.g - v_color0.r) < 0.002) {
            float ao = mix(0.55, 0.8, smoothstep(0.3, 0.7, v_color0.g));
            float terbuka = smoothstep(0.55, 0.9, v_lightmapUV.y);
            terbuka = max(terbuka, step(FogAndDistanceControl.x, 0.00999) * (1.0 - endFogAmt(v_fog)));
            ao = mix(0.8, ao, terbuka);
            _aoMul = vec3_splat(ao);
        }
        diffuse.rgb *= _aoMul;
#else
        diffuse.rgb *= v_color0.rgb;
#endif
        #if !defined(TRANSPARENT)
            diffuse.a = 1.0;
        #else
            diffuse.a *= v_color0.a;
        #endif
    }
#endif

#if defined(TRANSPARENT) && defined(DITHERING)
    if (v_ditheringAndMaskTinting.x > 0.5) {
        if (evaluateDitherDiscard(v_clipPosition, v_worldPosition.xyz, ViewPositionAndTime.xyz, u_view, DitherParams, DitherParams2[2])) {
            diffuse.a = 0.0;
        }
    }
#endif

#if defined(ALPHA_TEST) || (defined(OPAQUE) && !defined(SEASONS))
    float _endF = endFogAmt(v_fog);
    vec2 _lmUV = v_lightmapUV;
    _lmUV.x = lightFalloff(_lmUV.x);
    _lmUV.x *= mix(1.0, (0.55), _endF);
    vec3 _lm = texture2D(s_LightMapTexture, _lmUV).rgb;
    if (_endF > 0.001) {
        float _lmL = dot(_lm, vec3(0.2125, 0.7154, 0.0721));
        vec3 _lmE = mix(vec3_splat(_lmL), _lm, (0.35));
        _lmE = mix(_lmE, _lmL * (vec3(1.1, 0.9, 1.55)), saturate(v_lightmapUV.x) * (0.85));
        _lm = mix(_lm, _lmE, _endF);
    }
    diffuse.rgb *= _lm;
#else
    vec2 _lmUV2 = v_lightmapUV;
    _lmUV2.x = lightFalloff(_lmUV2.x);
    diffuse.rgb *= texture2D(s_LightMapTexture, _lmUV2).rgb;
#endif
    diffuse.rgb = mix(diffuse.rgb, FogColor.rgb, v_fog.a);

#if (!defined(SEASONS) || defined(ALPHA_TEST))
    vec4 _finalColor = diffuse;

#if defined(SEASONS)
    vec4 color = vec4(0.0, 1.0, 0.0, 1.0);
    vec4 kolor = color;
#else
    vec4 color = v_color0;
    vec4 kolor = v_color0;
#endif
    vec3 Ng = normalize(cross(dFdx(p.xyz), dFdy(p.xyz)));
    vec3 N = Ng;
    vec3 nmT = vec3(1.0, 0.0, 0.0);
    vec3 nmB = vec3(0.0, 0.0, 1.0);
#if (0) == 1
    nmT = tangentSumbu(Ng);
    nmB = normalize(cross(nmT, Ng));
#elif (0) == 2
    {
        vec3 dp1 = dFdx(p.xyz);
        vec3 dp2 = dFdy(p.xyz);
        vec2 duv1 = dFdx(v_texcoord0);
        vec2 duv2 = dFdy(v_texcoord0);
        vec3 dp2perp = cross(dp2, Ng);
        vec3 dp1perp = cross(Ng, dp1);
        nmT = dp2perp * duv1.x + dp1perp * duv2.x;
        nmB = dp2perp * duv1.y + dp1perp * duv2.y;
        float invmax = inversesqrt(max(max(dot(nmT, nmT), dot(nmB, nmB)), 0.000000001));
        nmT *= invmax;
        nmB *= invmax;
    }
#endif
    vec2 uv1 = v_lightmapUV;
    vec4 fclr = v_fog;
    vec4 fctl = FogAndDistanceControl;
    float Apa = 0.6;
    vec3 ks = v_clipPosition.xyz;
    vec3 wp = v_worldPos;
    float lenKs = length(-ks);
    float lenWp = length(wp);
    vec3 V = normalize(-wp);
    float NdotV = clamp(dot(N, V), 0.001, 1.0);
#if (1) && (!defined(SEASONS) || defined(ALPHA_TEST)) && (defined(OPAQUE) || defined(ALPHA_TEST))
    vec4 oreTex = sheetRaw;
#else
    vec4 oreTex = texture2DLod(s_MatTexture, uvS, 0.0);
#endif
    if (sheetOn) {
        float sheetGlow = step(0.004, max(sheetEmi.r, max(sheetEmi.g, sheetEmi.b)));
        oreTex = vec4(sheetEmi, mix(249.0, 252.0, sheetGlow) / 255.0);
    }

#if BLOOM_DATA && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
    if (DataPass.x > 1.5) {
    #if PL_AKTIF
        //scan lampu: a = sumber cahaya, rgb = jarak (clip w) 24 bit
        float plSrc = step(PL_AMBANG, v_lightmapUV.x);
        float plV = floor(clamp(1.0 / gl_FragCoord.w, 0.0, 255.9) / 256.0 * 16777215.0 + 0.5);
        float plR = floor(plV / 65536.0);
        float plG = floor((plV - plR * 65536.0) / 256.0);
        float plB = plV - plR * 65536.0 - plG * 256.0;
        gl_FragColor = vec4(plR, plG, plB, 255.0 * plSrc) / 255.0 * plSrc;
    #else
        gl_FragColor = vec4_splat(0.0);
    #endif
        return;
    }
    if (DataPass.x > 0.5) {
        float dpGlow = (v_ditheringAndMaskTinting.y > 0.5) ? 0.0 : oreGlowCode(oreTex.w);
        float dpWk = clamp((texture2D(s_LightMapTexture, vec2(0.0, 1.0)).r - 0.5) * 2.0, 0.0, 1.0);
        float dpLit = smoothstep(0.1, 0.4, dpWk) * smoothstep(0.55, 0.9, uv1.y) * (1.0 - glowTeduh(wp, Ng, uv1, v_shadow, v_sun));
        dpGlow *= 1.0 - dpLit;
        float dpMetal = ((int(oreTex.w * 255.0 + 0.5) == 250) || (sheetOn && sheetData.g > 0.02)) ? 1.0 : 0.0;
        gl_FragColor = vec4(oreTex.rgb * dpGlow, dpMetal);
        return;
    }
#endif

    float goa = smoothstep(0.5, 0.0, uv1.y);
    float wk = texture2D(s_LightMapTexture, vec2(0.0, 1.0)).r;
    wk = clamp((wk - 0.5) * 2.0, 0.0, 1.0);
    float siangd = wk * uv1.y;
    float malamd = 1.0 - wk * uv1.y;
    float glowShN = 0.0;
    float sored = 0.5 - abs(0.5 - wk) * uv1.y;
    vec2 rf = vec2(0.5 + 20.0 / FogAndDistanceControl.z, 1.0);
    vec2 rt = clamp((FogAndDistanceControl.xy - rf) / (vec2(0.23, 0.7) - rf), 0.0, 1.0);
    float rk = rt.x * rt.y;
    float hujand = rk * rk * (3.0 - 2.0 * rk);
    bool nether = (fclr.r > fclr.b && fclr.r < 0.5 && fclr.b < 0.2 && fclr.g < fclr.r * (0.4));

    vec3 nbC = fclr.rgb;
    float nbD0 = nbJarak(nbC, (vec3(0.200, 0.031, 0.031)));
    float nbD1 = nbJarak(nbC, (vec3(0.200, 0.012, 0.012)));
    float nbD2 = nbJarak(nbC, (vec3(0.100, 0.016, 0.096)));
    float nbD3 = nbJarak(nbC, (vec3(0.106, 0.278, 0.271)));
    float nbD4 = nbJarak(nbC, (vec3(0.408, 0.373, 0.439)));
    float nbDmin = min(min(min(nbD0, nbD1), min(nbD2, nbD3)), nbD4);
    float nbWastes = 0.0;
    float nbCrimson = 0.0;
    float nbWarped = 0.0;
    float nbSoul = 0.0;
    float nbBasalt = 0.0;
    float nbConf = 0.0;
    float nbWarpedOK = 1.0 - smoothstep(0.25, 0.45, fclr.g / max(min(fclr.r, fclr.b), 0.001));
    if (nbDmin < 0.0225) {
        nbWastes = 1.0 / (nbD0 + (0.0005));
        nbCrimson = 1.0 / (nbD1 + (0.0005));
        nbWarped = 1.0 / (nbD2 + (0.0005));
        nbSoul = 1.0 / (nbD3 + (0.0005));
        nbBasalt = 1.0 / (nbD4 + (0.0005));
        float nbSum = nbWastes + nbCrimson + nbWarped + nbSoul + nbBasalt;
        nbConf = 1.0 - smoothstep((0.06), (0.15), sqrt(nbDmin));
        nbWastes = nbWastes / nbSum * nbConf;
        nbCrimson = nbCrimson / nbSum * nbConf;
        nbWarped = nbWarped / nbSum * nbConf;
        nbSoul = nbSoul / nbSum * nbConf;
        nbBasalt = nbBasalt / nbSum * nbConf;
    }

    vec4 nbG = vec4(nbWastes + (1.0 - nbConf), nbCrimson, nbWarped, nbSoul);
    float nbGB = nbBasalt;
    float nbGerbang = ((1) == 0) ? 1.0 : step(fctl.x, 0.00999);

    float nbLimG = (0.4);
#if (1)
    nbLimG = mix((0.4), (0.6), step(fctl.x, 0.00999));
#endif
    float nbLamaSoft = (1.0 - smoothstep(nbLimG * 0.85, nbLimG * 1.15, fclr.g / max(fclr.r, 0.0001)))
        * smoothstep(0.0, 0.02, fclr.r - fclr.b)
        * (1.0 - smoothstep(0.46, 0.5, fclr.r))
        * (1.0 - smoothstep(0.17, 0.2, fclr.b));
    float nbNW = nbLamaSoft;
#if (1)
    nbNW = max(nbNW, smoothstep(0.3, 0.9, (nbSoul + nbBasalt + nbWarped * nbWarpedOK * float((1))) * nbGerbang));
#endif
    nether = nbNW > 0.5;
    float endF = endFogAmt(fclr);
    bool akhir = endF > 0.01;
#if defined(TRANSPARENT)
    bool udw = (fctl.x == 0.0) && !akhir;
#else
    bool udw = (fctl.x < 0.01) && !akhir;
#endif
    float isnether = nbNW;
    float isudw = step(fctl.x, 0.00999) * (akhir ? 0.0 : 1.0);
    float isakhir = endF;

    float uwTop = smoothstep(0.9275, 0.9365, uv1.y);
    float uwBawah = 1.0 - smoothstep(0.7, 1.2, wp.y);
    float uwIn = mix(1.0, uwBawah, uwTop);

    float udwDay = smoothstep(0.1, 0.7, wk);
    vec3 udwFogCol = vec3_splat(0.0);
    if (udw) {
        vec3 udwV = normalize(wp);
        float udwHg = 0.64 / (12.566 * pow(max(1.36 - 1.2 * udwV.y, 0.01), 1.5));
        udwFogCol = (vec3(0.02, 0.42, 0.38)) * (0.05 + udwDay * 0.2) * (2.0);
        udwFogCol *= 1.0 + (6.0) * udwHg * udwDay;
        udwFogCol *= mix(0.6, 1.0, saturate(0.5 + 0.5 * udwV.y));
    }

    float duskK = sqrt(max(min(1.0 - FogColor.b * 1.2, 1.0), 0.0)) * uv1.y;
    float fogA = mix(1.0, FogColor.a, (1.0));
    vec3 camRz = vec3(mul(u_view, vec4(1.0, 0.0, 0.0, 0.0)).z, mul(u_view, vec4(0.0, 1.0, 0.0, 0.0)).z, mul(u_view, vec4(0.0, 0.0, 1.0, 0.0)).z);
    vec3 camFwd = normalize(camRz) * ((dot(camRz, wp) < 0.0) ? -1.0 : 1.0);
    float sunLihat = clamp((camFwd.x - camFwd.z) * (4.0), -1.0, 1.0);
    bool sunManual = abs((0.0)) > 0.5;
    float sideR = sunManual ? step(0.0, (0.0)) : saturate(sunLihat);
    float sideS = sunManual ? 1.0 - sideR : saturate(-sunLihat);
    float sunrise = duskK * fogA * sideR;
    sunrise *= uv1.y;
    float sunset = duskK * fogA * sideS;
    sunset *= uv1.y;
    float duskWarm = smoothstep((0.08), (0.25), FogColor.r - FogColor.b);
    float duskWk = smoothstep((0.10), (0.30), wk) * (1.0 - smoothstep((0.95), 1.0, wk));
    float twiGate = (1.0 - hujand) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - isudw) * smoothstep(0.15, 0.4, max(fclr.r, max(fclr.g, fclr.b))) * duskWarm * duskWk;
    sunrise *= twiGate;
    sunset *= twiGate;
    float duskAmt = saturate(sunrise + sunset);
    float duskW = saturate(duskAmt * (2.0));
    float sunSide = (sunrise - sunset) / max(sunrise + sunset, 0.0001);
    float sunFace = saturate(max(max(sunSide * N.x, -sunSide * N.z), N.y)) * duskW;
    float sunDark = saturate(max(max(-sunSide * N.x, sunSide * N.z), -N.y)) * duskW;
    float sunDbg = step(0.5, (0.0)) * (1.0 - step(1.5, (0.0)));

    float winDusk = sqrt(max(min(1.0 - FogColor.b * 1.2, 1.0), 0.0)) * fogA * twiGate;
    float winFace = saturate(max(max(sunSide * N.x, -sunSide * N.z), N.y * 0.8));
    float winSky = smoothstep((0.12), (0.4), uv1.y) * (1.0 - smoothstep((0.7), (0.95), uv1.y));
    float winAmt = 0.0;
    if (winDusk > 0.0) {
        float winPola = mix(1.0, 0.5 + 0.5 * sin((p.x + p.z) * (1.5707963)), (0.6));
        winAmt = winDusk * winFace * winSky * winPola * (0.45);
    }
#if (1)
    vec3 specS = normalize(sunGlowDir());
    
#if (0)
    vec3 specCol = mix(vec3_splat(1.0), vec3(1.0, 0.65, 0.35), duskW) * (0.3);
#else
    vec3 specCol = mix(vec3(1.0, 0.95, 0.8), vec3(1.0, 0.6, 0.25), duskW) * (0.3);
#endif
    float specGate = smoothstep(-0.05, 0.05, specS.y);
#endif
    float soreHujan = (1.0 - smoothstep(0.0, 0.35, hujand)) * smoothstep(0.05, 0.2, max(fclr.r, max(fclr.g, fclr.b)) - min(fclr.r, min(fclr.g, fclr.b)));
    float soreWin = smoothstep((0.35), (0.9), 4.0 * wk * (1.0 - wk)) * soreHujan;
    vec4 fogS = mix(v_fog, vec4((vec3(1.0, 0.82, 0.3)), v_fog.a), duskW * (0.75) * soreWin);
#if FOG_MATAHARI
    {
        float fgG = pow(saturate(dot(normalize(wp), specS)), FOG_MATAHARI_POW) * specGate;
        float fgGate = (1.0 - hujand) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - isudw) * smoothstep(0.1, 0.4, wk);
        fogS.rgb += mix(vec3(1.0, 0.95, 0.8), vec3(1.0, 0.6, 0.25), duskW) * (fgG * fgGate * FOG_MATAHARI_KUAT);
    }
#endif
#if UDW_MATAHARI
    //kabut matahari air
    if (udw) {
        float ugG = pow(saturate(dot(normalize(wp), specS)), UDW_MATAHARI_POW) * specGate * udwDay;
        udwFogCol += vec3(0.35, 0.85, 0.8) * ugG * UDW_MATAHARI_KUAT;
    }
#endif

#if defined(OPAQUE)
    float dudan = smoothstep(0.55, 0.1, fctl.r) * uv1.y;

#if !SM_AKTIF
    //dirlight
    float dir = max(N.x, -N.z);
    _finalColor.xyz *= mix(vec3_splat(0.75), vec3_splat(0.65), dir * (1.0 - pow(v_lightmapUV.x * 0.9, 4.7)) * (1.0 - goa) * (1.0 - hujand) * (1.0 - malamd) * (1.0 - duskW));
#else
    _finalColor.xyz *= SM_EXPOS;
#if DIR_JAUH
    {
        //dirlight
        vec3 dlS = vec3(v_sun.x, 0.0, v_sun.z);
        float dlM = length(dlS);
        dlS /= max(dlM, 0.0001);
        float dlD = saturate(-dot(N, dlS)) * smoothstep(DIR_JAUH_SIANG0, DIR_JAUH_SIANG1, dlM) * smoothstep(SM_JARAK * 0.6, SM_JARAK, length(wp));
        _finalColor.xyz *= mix(1.0, DIR_JAUH_GELAP, dlD * (1.0 - pow(v_lightmapUV.x * 0.9, 4.7)) * (1.0 - goa) * (1.0 - hujand) * (1.0 - malamd) * (1.0 - duskW));
    }
#endif
#endif

    float dusG = (1.0 - pow(v_lightmapUV.x * 0.9, 4.7)) * (1.0 - goa) * (1.0 - hujand);
    _finalColor.xyz *= mix(vec3_splat(1.0), (vec3(1.3, 1.1, 0.8)), sunFace * dusG);
    _finalColor.xyz *= mix(vec3_splat(1.0), (vec3(0.7, 0.72, 0.85)), sunDark * dusG);
    _finalColor.xyz *= mix(vec3_splat(1.0), (vec3(1.15, 1.0, 0.7)), duskW * (0.6) * soreWin);

    _finalColor.xyz += _finalColor.xyz * (vec3(1.0, 0.62, 0.28)) * winAmt;
    _finalColor.xyz = mix(_finalColor.xyz, vec3(1.0, 0.0, 0.0), sunFace * sunDbg);
    _finalColor.xyz = mix(_finalColor.xyz, vec3(0.0, 0.0, 1.0), sunDark * sunDbg);

    if (!akhir) {
        _finalColor.rgb *= vec3_splat(1.7);
        _finalColor.rgb = saturation(_finalColor.rgb, 1.2);
        if (!(udw)) {
            _finalColor.xyz *= ACESFilm(_finalColor.xyz);
        }
        _finalColor.xyz = Tm(_finalColor.xyz);
        if (color.a == 0.0) {
            _finalColor.rgb *= 1.1;
        }
    }

    float shadowRaw = smoothstep(1.0, 0.95, uv1.y);
    float shadow = shadowRaw;
    vec3 smKol = vec3(0.0, 0.0, 0.12);
#if SM_AKTIF
    vec3 smN = Ng;
    if (dot(smN, wp) > 0.0) {
        smN = -smN;
    }
    float smSky = saturate(uv1.y * 1.2);
    shadow = 0.0;
    if (smSky > 0.0 && v_shadow.w > 0.0 && dot(wp, wp) < SM_JARAK * SM_JARAK) {
        vec3 smL3 = smLit(v_shadow, smN, normalize(v_sun));
        float smT = max(max(smL3.x, smL3.y), smL3.z);
        vec3 smCh = smL3 / max(smT, 0.001);
        smKol = mix(smKol, _finalColor.rgb * smCh * 0.5, saturate(smT * 3.0) * saturate((max(smCh.x, max(smCh.y, smCh.z)) - min(smCh.x, min(smCh.y, smCh.z))) * 2.0));
        shadow = smGelap(smL3) * smSky * (1.0 - saturate((sqrt(dot(wp, wp)) - SM_JARAK * 0.6) / (SM_JARAK * 0.4)));
    }
#endif
    float nolight = (1.0 - uv1.x);
    shadow *= nolight;
#if SM_AWAN_ON
    if (N.y > -0.5) {
        float awA = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - shadowRaw);
        if (awA > 0.001) {
            float awD = (40.0) / sqrt(dot(wp.xz, wp.xz) + (40.0) * (40.0));
            shadow *= 1.0 - awanBayang(wp.xz / (40.0), gl_FragCoord.xy) * smoothstep(0.0, 0.12, awD) * awA * SM_AWAN;
        }
    }
#endif
    shadow *= (1.0-hujand)*(1.0-hujand)*(1.0-hujand)*(1.0-hujand)*(1.0-hujand);
#if !SM_MALAM
    shadow *= (1.0-malamd)*(1.0-malamd)*(1.0-malamd)*(1.0-malamd)*(1.0-malamd);
#endif
    shadow = mix(0.0, 0.65, shadow);
    glowShN = saturate(shadow / 0.65);
    _finalColor.rgb = mix(_finalColor.rgb, smKol, shadow);

#if PL_AKTIF && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
    {
        //point light
        float plMalam = 1.0 - smoothstep(PL_MALAM0, PL_MALAM1, cos(6.283185 * fract(GameTimeOfDay.x)));
        float plDbgT = 0.0;
        float plDbgG = 0.0;
        if (plMalam > 0.001 && PointLight0.w > 0.5) {
            vec3 plN = N;
            if (dot(plN, wp) > 0.0) {
                plN = -plN;
            }
            vec3 pl0 = plHitung(PointLight0, 0.0, v_worldPos, plN);
            vec3 pl1 = plHitung(PointLight1, 1.0, v_worldPos, plN);
            float plTerang = pl0.x * pl0.x * pl0.y * pl0.z + pl1.x * pl1.x * pl1.y * pl1.z;
            float plTutup = pl0.x * (1.0 - pl0.y) + pl1.x * (1.0 - pl1.y);
            _finalColor.rgb *= 1.0 + PL_WARNA * (PL_TERANG * plTerang * plMalam);
            _finalColor.rgb *= 1.0 - saturate(PL_GELAP * plTutup * plMalam);
            plDbgT = saturate(plTutup);
            plDbgG = saturate(plTerang);
        }
#if PL_DBG == 2
        {
            vec3 plDbgC = vec3(0.0, 0.0, 0.0);
            if (plMalam > 0.001 && PointLight0.w > 0.5) {
                vec3 plN2 = N;
                if (dot(plN2, wp) > 0.0) {
                    plN2 = -plN2;
                }
                plDbgC = plDebug(PointLight0, 0.0, v_worldPos, plN2);
            }
            _finalColor.rgb = mix(_finalColor.rgb, plDbgC, 0.92);
        }
#elif PL_DBG
        _finalColor.rgb = mix(_finalColor.rgb, vec3(plDbgT, plDbgG, (PointLight0.w > 0.5) ? 0.25 : 0.0), 0.85);
#endif
    }
#endif

    float awKena = 0.0;
#if (1)
    if (N.y > -0.5) {
        float bAktif = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - shadowRaw);
        if (bAktif > 0.001) {
            float bDy = (40.0) / sqrt(dot(wp.xz, wp.xz) + (40.0) * (40.0));
            float bMask = awanBayang(wp.xz / (40.0), gl_FragCoord.xy) * smoothstep(0.0, 0.12, bDy);
            awKena = bMask * bAktif;
            float awGelap = (0.38) * bMask * bAktif;
            _finalColor.rgb = mix(_finalColor.rgb, vec3(0.0, 0.0, 0.12), saturate(awGelap));
        }
    }
#endif

#if (1)
    if (sheetOn && (0.0) > 0.0) {
        vec3 reliefN = nmV(N, nmT, nmB, nmRaw, (5.0));
        vec3 reliefL = normalize((vec3(0.4, 0.8, 0.45)));
        float reliefD = dot(reliefN, reliefL) - dot(N, reliefL);
        float reliefLit = mix(0.4, 1.0, max(siangd, uv1.x));
        _finalColor.rgb *= clamp(1.0 + reliefD * (0.0) * reliefLit, 0.3, 1.8);
    }
#endif

    float metalAmt = sheetOn ? saturate(sheetData.g * (2.5)) : 1.0;
    bool metalic = (int(oreTex.w * 255.0 + 0.5) == 250) || (sheetOn && sheetData.g > (0.02));
    if (v_ditheringAndMaskTinting.y > 0.5) {
        metalic = false;
    }
    float refVis = smRefVis(v_shadow, normalize(v_sun), sqrt(dot(wp, wp)), uv1.y);
    float metalAktif = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * refVis;
    if (metalic && metalAktif > 0.001) {
        vec3 sebelumMetal = _finalColor.rgb;

        vec3 Nm = N;
        if (sheetOn) {
            Nm = nmV(N, nmT, nmB, nmRaw, (0.25));
        }
        vec3 NmR = N;
        if (sheetOn) {
            NmR = nmV(N, nmT, nmB, nmRaw, (1.5));
        }
        vec3 NmG = N;
        if (sheetOn) {
            NmG = nmV(N, nmT, nmB, nmRaw, SPEC_DISTORSI);
        }
        float NdotVm = clamp(dot(Nm, V), 0.001, 1.0);
        vec3 fr = fresnel(vec3_splat(0.3), NdotVm) * metalAmt;
        vec3 Rn = reflect(-V, N);
        vec3 Rm = reflect(-V, Nm);
        vec3 RmR = reflect(-V, NmR);
        vec3 NmC = N;
        if (sheetOn) {
            NmC = nmV(N, nmT, nmB, nmRaw, (1.5) * (0.3));
        }

        if (N.y > 0.5) {
            _finalColor.rgb = mix(_finalColor.rgb, mix(_finalColor.rgb, mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3_splat(1.1), saturate(lenKs / 70.0 + (Rn.y - RmR.y) * (0.25))), fr), siangd * (1.0 - hujand));
            _finalColor.rgb = mix(_finalColor.rgb, mix(_finalColor.rgb, mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3(1.0, 0.8, 0.1), saturate(lenKs / 70.0 + (Rn.y - RmR.y) * (0.25))), fr), sored * (1.0 - hujand));

            if (!udw) {
                vec3 awRv = reflect(wp, NmC);
                if (awRv.y > 0.0) {
                    float awMask = awanRefMetal(awRv, 0.04, gl_FragCoord.xy) * (1.0);
                    vec3 awHasil = mix(_finalColor.rgb, vec3_splat(1.0), awMask);
                    _finalColor.rgb = mix(_finalColor.rgb, awHasil, fr);
                }
            }
        }

        if (max(abs(N.x), abs(N.z)) > 0.5) {
            float awEl = RmR.y;
            float awAtas = smoothstep(-(0.15), (0.15), awEl);
            vec3 sisiAtas = mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3_splat(1.1), clamp(length(RmR.xz) / max(abs(RmR.y), 0.1 / max(lenWp, 0.001)) * 0.1, 0.05, 0.7));
            vec3 sisiBawah = vec3(212.0, 232.0, 255.0) / 255.0;
            _finalColor.rgb = mix(_finalColor.rgb, mix(sisiBawah, sisiAtas, awAtas), fr);

            vec3 soreAtas = vec3(0.1, 0.5, 1.0) * 1.2;
            vec3 soreBawah = vec3(1.0, 0.8, 0.1);
            _finalColor.rgb = mix(_finalColor.rgb, mix(soreBawah, soreAtas, awAtas), fr * sored * (1.0 - hujand));
        }

        if (wp.y > -0.05 && !udw && max(abs(N.x), abs(N.z)) > 0.5) {
            vec3 awR = reflect(-V, NmC);
            if (awR.y > 0.0) {
                float awMask = awanRef(awR, (0.04), gl_FragCoord.xy);
                vec3 awHasil = mix(_finalColor.rgb, vec3_splat(1.0), awMask);
                _finalColor.rgb = mix(_finalColor.rgb, awHasil, fr);
            }
        }

        vec3 NmD = N;
        if (sheetOn) {
            NmD = nmV(N, nmT, nmB, nmRaw, (5.0));
        }
        vec3 reliefLd = normalize((vec3(0.4, 0.8, 0.45)));
        float reliefLambat = dot(NmD, reliefLd) - dot(N, reliefLd);
        float reliefGelap = saturate((Rn.y - RmR.y) * 3.0 + max(-reliefLambat, 0.0) * (2.0));
        _finalColor.rgb *= 1.0 - (0.5) * reliefGelap * fr.x;

#if (1)
        _finalColor.rgb += specCol * ggxSunSpec(NmG, V, specS, 0.18, vec3_splat(0.3) * metalAmt) * specGate * pow(1.0 - saturate(shadow / 0.65), 2.0) * (1.0 - awKena);
#endif
        _finalColor.rgb = mix(sebelumMetal, _finalColor.rgb, metalAktif);
    }
#if SSR_METAL && !defined(SEASONS)
    {
        float ssrAktif = max(smoothstep(0.05, 0.3, wk), smoothstep(SSR_M_LAMPU0, SSR_M_LAMPU1, uv1.x)) * mix(1.0, SSR_M_HUJAN, hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - smoothstep(SSR_M_JARAK_PIX0, SSR_M_JARAK_PIX1, length(wp)));
        if (metalic && ssrAktif > 0.001) {
            vec3 NmS = N;
            if (sheetOn) {
                NmS = nmV(N, nmT, nmB, nmRaw, (0.25));
            }
            float NdotVs = clamp(dot(NmS, V), 0.001, 1.0);
            vec3 frS = fresnel(vec3_splat(0.3), NdotVs) * metalAmt;
            float ssrRgh = sheetOn ? saturate(sheetData.b + (1.0 - metalAmt) * SSR_M_KASAR_TURUNAN) : 0.0;
            vec4 ssrM = ssrMetal(wp, normalize(mix(reflect(-V, N), reflect(-V, NmS), SSR_M_NORMALMAP)), N, gl_FragCoord.xy, ssrRgh);
            _finalColor.rgb = mix(_finalColor.rgb, ssrM.rgb, ssrM.a * saturate(mix(frS.x * 1.3, 1.0, SSR_M_CERMIN) * saturate(metalAmt)) * ssrAktif);
        }
    }
#endif

#if BASAH_ON && !defined(SEASONS)
    {
        int bsC = int(oreTex.w * 255.0 + 0.5);
        float bsW = hujand * smoothstep(0.7, 0.95, uv1.y) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * ((bsC == 252 || bsC == 253) ? 0.0 : 1.0) * (metalic ? 0.0 : 1.0);
        float bsL = dot(_finalColor.rgb, vec3(0.299, 0.587, 0.114));
        vec3 bsC2 = mix(vec3_splat(bsL), _finalColor.rgb, 1.0 + BASAH_SAT);
        _finalColor.rgb = mix(_finalColor.rgb, bsC2 * (1.0 - BASAH_GELAP), bsW);
    }
#endif

#if (GENANGAN || GLOSI) && !defined(SEASONS)
    {
        float gnNv = saturate(dot(N, V));
        float gnFr = 0.3 + 0.7 * pow(1.0 - gnNv, 3.0);
        float gnW = 0.0;
#if GENANGAN
        gnW = hujand * smoothstep(0.7, 0.95, uv1.y) * smoothstep(0.7, 0.95, N.y) * gnGenangan(p.xz) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (metalic ? 0.0 : 1.0);
        float gnWd = hujand * smoothstep(0.7, 0.95, uv1.y) * (1.0 - smoothstep(0.15, 0.45, abs(N.y))) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (metalic ? 0.0 : 1.0);
        if (gnWd > 0.01) {
            float gnWm = gnGenangan(p.xz + N.xz * 0.3);
            float gnWh = 1.0 - smoothstep(0.0, GENANGAN_DINDING_TINGGI, fract(p.y));
            _finalColor.rgb *= 1.0 - 0.3 * GENANGAN_DINDING * gnWd * gnWm * gnWh;
        }
#endif
        float glW = 0.0;
#if GLOSI
        bool glOn = (int(oreTex.w * 255.0 + 0.5) == 251) && (v_ditheringAndMaskTinting.y < 0.5);
        glW = glOn ? max(smoothstep(0.05, 0.3, wk), smoothstep(SSR_M_LAMPU0, SSR_M_LAMPU1, uv1.x)) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) : 0.0;
#endif
        float gnTot = max(gnW * GENANGAN_KUAT, glW * GLOSI_KUAT);
        if (gnTot > 0.01) {
            _finalColor.rgb *= 1.0 - 0.3 * gnW;
            vec3 gnRp = vec3_splat(0.0);
#if RIAK_ON
            if (gnW > 0.05) {
                gnRp = gnRiak(p.xz, ViewPositionAndTime.w) * gnW;
            }
#endif
            vec3 gnNr = normalize(N + vec3(gnRp.x, 0.0, gnRp.y) * RIAK_DISTORSI);
            vec4 gnS = ssrMetal(wp, reflect(-V, gnNr), N, gl_FragCoord.xy, 0.0);
            float gnK = saturate(gnTot * gnFr);
            _finalColor.rgb = mix(_finalColor.rgb, gnS.rgb, gnK * gnS.a);
            _finalColor.rgb = mix(_finalColor.rgb, FogColor.rgb, gnK * (1.0 - gnS.a) * smoothstep(0.6, 0.9, uv1.y));
            _finalColor.rgb += gnRp.z * RIAK_TERANG * (FogColor.rgb * 0.6 + 0.4);
        }
    }
#endif

#if KILAU && !defined(SEASONS)
    if (int(oreTex.w * 255.0 + 0.5) == 248) {
        vec3 klC = floor(p.xyz * 16.0 + N * 0.5);
        float klH = klHash(klC);
        if (klH > 1.0 - KILAU_PADAT) {
            vec3 klN = normalize(N + (vec3(klHash(klC + 7.1), klHash(klC + 13.7), klHash(klC + 21.3)) - 0.5) * 1.2);
            float klR = saturate(dot(reflect(-V, klN), specS));
            float klGate = specGate * smoothstep(0.1, 0.4, wk) * (1.0 - hujand) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - isudw) * smoothstep(0.5, 0.9, uv1.y) * (1.0 - shadow);
            _finalColor.rgb += vec3(1.0, 0.97, 0.9) * (pow(klR, KILAU_TAJAM) * KILAU_KUAT * klGate);
        }
    }
#endif

#if KILAU_END && !defined(SEASONS)
    if (isakhir > 0.5 && int(oreTex.w * 255.0 + 0.5) == 248) {
        vec3 keC = floor(p.xyz * 16.0 + N * 0.5);
        float keH = klHash(keC);
        if (keH > 1.0 - KILAU_END_PADAT) {
            float keB = pow(0.5 + 0.5 * sin(ViewPositionAndTime.w * 2.2 + keH * 90.0), 10.0);
            _finalColor.rgb += mix(vec3(0.75, 0.5, 1.0), vec3_splat(1.0), keB) * keB * KILAU_END_KUAT * (1.0 - saturate(lenWp / 48.0));
        }
    }
#endif

#if (0) == 1
    if (metalic) {
        _finalColor.rgb = vec3(1.0, 0.0, 1.0);
    }
#elif (0) == 2
    if (metalic) {
        _finalColor.rgb = vec3_splat(metalAktif);
    }
#elif (0) == 3
    {
        float dbgA = oreTex.w * 255.0;
        _finalColor.rgb = (dbgA > 254.5) ? vec3(0.0, 1.0, 0.0) : ((abs(dbgA - 250.0) < 0.5) ? vec3(1.0, 0.0, 1.0) : vec3(1.0, 0.0, 0.0));
    }
#elif (0) == 4
    if (metalic && metalAktif > 0.001 && N.y > 0.5) {
        vec3 dbgRd = normalize(wp);
        vec3 dbgRf = reflect(dbgRd, N);
        vec4 dbgC = mul(u_viewProj, vec4(wp + dbgRf * (18.0), 1.0));
        if (dbgC.w <= 0.0) {
            _finalColor.rgb = vec3(1.0, 0.0, 0.0);
        } else {
            vec2 dbgUV = dbgC.xy / dbgC.w * 0.5 + 0.5;
#if (BGFX_SHADER_LANGUAGE_GLSL ? 0 : 1)
            dbgUV.y = 1.0 - dbgUV.y;
#endif
            if (dbgUV.x < 0.0 || dbgUV.x > 1.0 || dbgUV.y < 0.0 || dbgUV.y > 1.0) {
                _finalColor.rgb = vec3(1.0, 1.0, 0.0);
            } else {
                vec2 dbgF = clamp(1.0 - abs(1.0 - abs(dbgUV)), 0.002, 0.998);
                _finalColor.rgb = texture2DLod(s_ScreenBuffer, dbgF, 0.0).rgb;
            }
        }
    }
#endif

    if (!(udw && nether && akhir)) {
        _finalColor.rgb += vec3(-0.2, -0.1, -0.05) * dudan * (1.0 - malamd);

#if !GENANGAN || defined(SEASONS)
        if (hujand > 0.0) {
            float langitTerbuka = smoothstep(0.88, 0.94, uv1.y);
            float gn = genangan(p.xz) * langitTerbuka * hujand * step(0.5, N.y);
            vec3 gnBasah = mix(_finalColor.rgb, vec3_splat(dot(_finalColor.rgb, vec3_splat(0.333))), 0.4) * 0.7;
            vec3 gnKilap = mix(gnBasah, FogColor.rgb * 1.2 + 0.1, fresnel(vec3_splat(0.15), NdotV));
            _finalColor.rgb = mix(_finalColor.rgb, gnKilap, gn);
        }
#endif
    }

    if (!(akhir) && uv1.x > 0.688) {
        float jitB = bayer8(gl_FragCoord.xy);
        float Lb = uv1.x + (jitB - 0.5) * 0.0625;
        float core = smoothstep(0.72, 0.94, Lb);
        core *= core;
        float night = 1.0 - siangd * 0.8;
        float flick = 0.9 + 0.1 * sin(ViewPositionAndTime.w * 3.0 + p.x * 0.7 + p.z * 0.7);
        float glow = core * night * flick * (1.0 - saturate(lenWp / 80.0));
        _finalColor.rgb += vec3(1.0, 0.55, 0.2) * glow * 0.6 * (1.0 - saturate(_finalColor.rgb));
    }

    float endK = (fctl.x < 0.01) ? (0.55) : 1.0;

    if (udw && !(nether && akhir)) {
        _finalColor.rgb *= udwWarna(uv1.y);
        _finalColor.rgb += _finalColor.rgb * (vec3(0.0, 0.7, 1.0) * 1.15) * pow(v_lightmapUV.x * 0.5, 4.7);
        _finalColor.xyz *= ACESFilm(_finalColor.xyz);

        float skyMax = 0.9375;
        float topBand = smoothstep(skyMax - 0.01, skyMax - 0.001, uv1.y);
        float belowEye = 1.0 - smoothstep(0.7, 1.2, wp.y);
        float inWater = mix(1.0, belowEye, topBand);
        float lit = smoothstep(skyMax - 0.24, skyMax - 0.02, uv1.y);
        float cmask = inWater * lit * (1.0 - saturate(lenKs / 20.0));
        if (cmask > 0.001) {
            _finalColor.rgb += vec3(0.6, 0.9, 1.0) * causticRay(p, N) * 0.35 * cmask;
        }
    }

    if (nbNW > 0.001) {
        vec3 nBefore = _finalColor.rgb;
        float nUx = uv1.x;
#if NB_LAMPU_KECIL
        //lampu kecil
        nUx = saturate((uv1.x - NB_LAMPU_BATAS) / (1.0 - NB_LAMPU_BATAS));
        vec3 nLm0 = texture2D(s_LightMapTexture, vec2(lightFalloff(uv1.x), uv1.y)).rgb;
        vec3 nLm1 = texture2D(s_LightMapTexture, vec2(lightFalloff(nUx), uv1.y)).rgb;
        _finalColor.rgb *= min(nLm1 / max(nLm0, vec3_splat(0.02)), vec3_splat(1.0));
#endif
#if (1)
#if (1)
        vec3 nTint = nbMix3((vec3(1.35, 0.55, 0.45)), (vec3(1.28, 0.58, 0.52)), (vec3(0.78, 1.00, 1.08)), (vec3(0.72, 0.96, 1.08)), (vec3(0.98, 0.95, 1.02)), nbG, nbGB);
        float nSat = nbMix1((0.35), (0.55), (0.72), (0.66), (0.50), nbG, nbGB);
        float nGelap = nbMix1((0.35), (0.35), (0.40), (0.22), (0.30), nbG, nbGB);
        vec3 nCahaya = nbMix3((vec3(1.00, 0.45, 0.15)), (vec3(1.00, 0.30, 0.12)), (vec3(0.18, 0.60, 0.55)), (vec3(0.12, 0.50, 0.72)), (vec3(1.00, 0.55, 0.25)), nbG, nbGB);
        vec3 nFogWarna = nbMix3((vec3(0.65, 0.08, 0.05)), (vec3(0.75, 0.05, 0.06)), (vec3(0.06, 0.07, 0.13)), (vec3(0.05, 0.17, 0.21)), (vec3(0.20, 0.19, 0.23)), nbG, nbGB);
        float nTerang = nbMix1((1.08), (1.08), (0.84), (0.88), (0.88), nbG, nbGB);
        float nFogD = nbMix1((1.0), (0.85), (0.70), (0.90), (1.00), nbG, nbGB);
#else
        vec3 nTint = (vec3(1.35, 0.55, 0.45));
        float nSat = (0.35);
        float nGelap = (0.35);
        vec3 nCahaya = (vec3(1.0, 0.45, 0.15));
        vec3 nFogWarna = (vec3(0.65, 0.08, 0.05));
        float nTerang = 1.0;
        float nFogD = 1.0;
#endif

        float nL = dot(_finalColor.rgb, vec3(0.299, 0.587, 0.114));
        vec3 nCol = mix(vec3_splat(nL) * nTint, _finalColor.rgb * nTint, nSat);
        nCol = mix(nCol, _finalColor.rgb, smoothstep(0.8, 1.0, uv1.x) * (0.6));

        float nLight = smoothstep((0.15), (0.75), nUx);
        nCol *= mix(nGelap, 1.0, nLight);
        float nPh = p.x * 0.45 + p.z * 0.35 + p.y * 0.5;
        float nT = ViewPositionAndTime.w;
        float nPulse = 1.0 + NB_KEDIP * (0.55 * sin(nT * 1.9 + nPh) + 0.3 * sin(nT * 4.3 + nPh * 1.7) + 0.15 * sin(nT * 9.1 + nPh * 2.3));
        nCol += nCahaya * pow(nUx, (7.0)) * (0.9) * nPulse * (1.0 - saturate(nCol));
        nCol = Tm(nCol) * (1.05) * nTerang;

        float nDist = lenKs / max(fctl.z, 1.0);
        vec3 nFogDekat = clamp(fclr.rgb * (vec3(2.6, 1.8, 1.8)), 0.0, 1.0);
#if (1)
        float nFarK = nbMix1((0.0), (0.0), (1.0), (1.0), (1.0), nbG, nbGB);
        vec3 nFogCol = mix(nFogWarna, fclr.rgb, smoothstep((0.7), 1.0, nDist) * nFarK);
#elif (1)
        vec3 nFogCol = nFogWarna;
#else
        vec3 nFogCol = mix(nFogDekat, fclr.rgb, smoothstep((0.7), 1.0, nDist));
#endif
        float nFog = (1.0 - exp(-lenKs * (0.045) * nFogD * (1.0 + NB_KABUT_DENYUT * sin(ViewPositionAndTime.w * 0.5)))) * (0.95);
        _finalColor.rgb = mix(nCol, nFogCol, saturate(nFog));
#else
        _finalColor.rgb *= vec3(1.5, 0.9, 0.0) * (1.0 - sored);
        _finalColor.rgb += vec3_splat(0.2);
        _finalColor.rgb = Tm(_finalColor.rgb) * 0.9;
        vec3 fogn = mix(_finalColor.rgb, fclr.rgb * vec3(1.5, 1.0, 0.0), clamp(lenKs / fctl.z * 1.5, 0.1, 0.2));
        _finalColor.rgb = fogn;
#endif
        _finalColor.rgb = mix(nBefore, _finalColor.rgb, nbNW);
    }

    {
        float oreGlow = oreGlowCode(oreTex.w);
        if (v_ditheringAndMaskTinting.y > 0.5) {
            oreGlow = 0.0;
        }
        if (oreGlow > 0.0) {
            float gf = glowFactor(lenKs, uv1.y, wk, malamd, glowShN);
            gf = mix(gf, glowNether(gf, lenKs, FogAndDistanceControl.z), nbNW);
            _finalColor.rgb = mix(_finalColor.rgb, oreTex.rgb * (0.25), saturate(oreGlow * gf * (1.0)));
            _finalColor.rgb += glowBloom(oreTex.rgb * oreGlow * (0.85) * gf);
        }
    }

    if (akhir) {
        vec3 ec = _finalColor.rgb * (4.0) * endK;
        ec = saturation(ec, (0.7));
        vec3 eo = max(ec - vec3_splat((0.7)), vec3_splat(0.0));
        float ek = 1.0 - (0.7);
        ec = min(ec, vec3_splat((0.7))) + ek * (vec3_splat(1.0) - exp(-eo / ek));

        float drl = max(max(-N.x, -N.z), -N.y);
        ec *= mix(vec3_splat(0.95), vec3_splat(0.5), drl * (1.0 - v_lightmapUV.x));
#if END_RIM
        float erim = saturate(dot(N, normalize(vec3(-0.6040, 0.7660, -0.2198))));
        ec += ec * vec3(0.5, 0.2, 1.0) * erim * END_RIM_KUAT * (1.0 - v_lightmapUV.x * 0.7);
#endif
        _finalColor.rgb = mix(_finalColor.rgb, ec, endF);
    }

#elif defined(ALPHA_TEST)
    float dirAlpha = (max(min(N.r - N.b, 1.0), 0.0) + max(min(N.b - N.r, 1.0), 0.0));

    if (kolor.g > kolor.r) {
        _finalColor.rgb *= max(1.1, 1.0 - dirAlpha);
    }
    if (!akhir) {
        _finalColor.rgb *= vec3_splat(1.7);
        _finalColor.rgb = saturation(_finalColor.rgb, 1.2);
        _finalColor.xyz *= ACESFilm(_finalColor.xyz);
        _finalColor.xyz = Tm(_finalColor.xyz);
    }


    //dirlight
    vec3 dlSun = vec3(v_sun.x, 0.0, v_sun.z);
    dlSun /= max(length(dlSun), 0.0001);
    float dirS = saturate(-dot(N, dlSun));
    if (!(kolor.g > kolor.r)) {
        _finalColor.xyz *= mix(vec3_splat(0.95), vec3_splat(0.558), dirS * (1.0 - v_lightmapUV.x) * (1.0 - dirAlpha) * (1.0 - duskW));
#if SM_AKTIF
        _finalColor.xyz *= SM_EXPOS_ALPHA;
#endif
    }

    float dusG = (1.0 - pow(v_lightmapUV.x * 0.9, 4.7)) * (1.0 - goa) * (1.0 - hujand);
    _finalColor.xyz *= mix(vec3_splat(1.0), (vec3(1.3, 1.1, 0.8)), sunFace * dusG);
    _finalColor.xyz *= mix(vec3_splat(1.0), (vec3(0.7, 0.72, 0.85)), sunDark * dusG);
    _finalColor.xyz *= mix(vec3_splat(1.0), (vec3(1.15, 1.0, 0.7)), duskW * (0.6) * soreWin);

    _finalColor.xyz += _finalColor.xyz * (vec3(1.0, 0.62, 0.28)) * winAmt;
    _finalColor.xyz = mix(_finalColor.xyz, vec3(1.0, 0.0, 0.0), sunFace * sunDbg);
    _finalColor.xyz = mix(_finalColor.xyz, vec3(0.0, 0.0, 1.0), sunDark * sunDbg);
    //dirlight
    if (kolor.g > kolor.r) {
        _finalColor.rgb = mix(_finalColor.rgb, _finalColor.rgb * 0.55, dirS * (1.0 - v_lightmapUV.x));
    }

    float shadowRaw = smoothstep(1.0, 0.95, uv1.y);
    float shadow = shadowRaw;
#if SM_AKTIF
    vec3 smN = Ng;
    if (dot(smN, wp) > 0.0) {
        smN = -smN;
    }
    float smSky = saturate(uv1.y * 1.2);
    shadow = 0.0;
    #if SM_ALPHA
    //rumput dan tanaman silang (diagonal) dihitung seperti tanah di bawahnya
    float smTanam = step(0.3, abs(smN.x)) * step(0.3, abs(smN.z));
    smN = mix(smN, vec3(0.0, 1.0, 0.0), smTanam);
    if (smSky > 0.0 && v_shadow.w > 0.0 && dot(wp, wp) < SM_JARAK * SM_JARAK) {
        shadow = smGelap(smLit(v_shadow, smN, normalize(v_sun))) * smSky * (1.0 - saturate((sqrt(dot(wp, wp)) - SM_JARAK * 0.6) / (SM_JARAK * 0.4)));
    }
    #endif
#endif
    shadow *= (1.0 - uv1.x);
    shadow *= (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand);
#if SM_AKTIF && !SM_MALAM
    shadow *= (1.0 - malamd) * (1.0 - malamd) * (1.0 - malamd) * (1.0 - malamd) * (1.0 - malamd);
#endif
    shadow = mix(0.0, SM_KUAT, shadow);
    glowShN = saturate(shadow / max(SM_KUAT, 0.01));
    float endK = (fctl.x < 0.01) ? (0.55) : 1.0;

    float awKena = 0.0;
#if (1)
    if (N.y > -0.5) {
        float bAktif = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - shadowRaw);
        if (bAktif > 0.001) {
            float bDy = (40.0) / sqrt(dot(wp.xz, wp.xz) + (40.0) * (40.0));
            float bMask = awanBayang(wp.xz / (40.0), gl_FragCoord.xy) * smoothstep(0.0, 0.12, bDy);
            awKena = bMask * bAktif;
            _finalColor.rgb = mix(_finalColor.rgb, vec3(0.0, 0.0, 0.12), (0.38) * bMask * bAktif);
        }
    }
#endif

    float metalAmt = sheetOn ? saturate(sheetData.g * (2.5)) : 1.0;
    bool metalic = (int(oreTex.w * 255.0 + 0.5) == 250) || (sheetOn && sheetData.g > (0.02));
    if (v_ditheringAndMaskTinting.y > 0.5) {
        metalic = false;
    }
    float refVis = smRefVis(v_shadow, normalize(v_sun), sqrt(dot(wp, wp)), uv1.y);
    float metalAktif = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * refVis;
    if (metalic && metalAktif > 0.001) {
        vec3 sebelumMetal = _finalColor.rgb;

        vec3 Nm = N;
        if (sheetOn) {
            Nm = nmV(N, nmT, nmB, nmRaw, (0.25));
        }
        vec3 NmG = N;
        if (sheetOn) {
            NmG = nmV(N, nmT, nmB, nmRaw, SPEC_DISTORSI);
        }
        float NdotVm = clamp(dot(Nm, V), 0.001, 1.0);
        vec3 fr = fresnel(vec3_splat(0.3), NdotVm) * metalAmt;
        vec3 Rn = reflect(-V, N);
        vec3 Rm = reflect(-V, Nm);

        if (N.y > 0.5) {
            _finalColor.rgb = mix(_finalColor.rgb, mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3_splat(1.1), saturate(lenKs / 90.0 + (Rn.y - Rm.y) * (0.25))), fr);

            if (!udw) {
                vec3 awRv = reflect(wp, Nm);
                if (awRv.y > 0.0) {
                    float awMask = awanRefMetal(awRv, 0.04, gl_FragCoord.xy) * (1.0);
                    vec3 awHasil = mix(_finalColor.rgb, vec3_splat(1.0), awMask);
                    _finalColor.rgb = mix(_finalColor.rgb, awHasil, fr);
                }
            }
        }

        if (max(abs(N.x), abs(N.z)) > 0.5) {
            float awEl = Rm.y;
            float awAtas = smoothstep(-(0.15), (0.15), awEl);
            vec3 sisiAtas = mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3_splat(1.1), clamp(length(Rm.xz) / max(abs(Rm.y), 0.1 / max(lenWp, 0.001)) * 0.1, 0.05, 0.7));
            vec3 sisiBawah = vec3(212.0, 232.0, 255.0) / 255.0;
            _finalColor.rgb = mix(_finalColor.rgb, mix(sisiBawah, sisiAtas, awAtas), fr);

            vec3 soreAtas = vec3(0.1, 0.5, 1.0) * 1.2;
            vec3 soreBawah = vec3(1.0, 0.8, 0.1);
            _finalColor.rgb = mix(_finalColor.rgb, mix(soreBawah, soreAtas, awAtas), fr * sored * (1.0 - hujand));
        }

        if (wp.y > -0.05 && !udw && max(abs(N.x), abs(N.z)) > 0.5) {
            vec3 awR = reflect(-V, Nm);
            if (awR.y > 0.0) {
                float awMask = awanRef(awR, (0.04), gl_FragCoord.xy);
                vec3 awHasil = mix(_finalColor.rgb, vec3_splat(1.0), awMask);
                _finalColor.rgb = mix(_finalColor.rgb, awHasil, fr);
            }
        }

#if (1)
        _finalColor.rgb += specCol * ggxSunSpec(NmG, V, specS, 0.18, vec3_splat(0.3) * metalAmt) * specGate * pow(1.0 - saturate(shadow / 0.65), 2.0) * (1.0 - awKena);
#endif
        _finalColor.rgb = mix(sebelumMetal, _finalColor.rgb, metalAktif);
    }
#if SSR_METAL && !defined(SEASONS)
    {
        float ssrAktif = max(smoothstep(0.05, 0.3, wk), smoothstep(SSR_M_LAMPU0, SSR_M_LAMPU1, uv1.x)) * mix(1.0, SSR_M_HUJAN, hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - smoothstep(SSR_M_JARAK_PIX0, SSR_M_JARAK_PIX1, length(wp)));
        if (metalic && ssrAktif > 0.001) {
            vec3 NmS = N;
            if (sheetOn) {
                NmS = nmV(N, nmT, nmB, nmRaw, (0.25));
            }
            float NdotVs = clamp(dot(NmS, V), 0.001, 1.0);
            vec3 frS = fresnel(vec3_splat(0.3), NdotVs) * metalAmt;
            float ssrRgh = sheetOn ? saturate(sheetData.b + (1.0 - metalAmt) * SSR_M_KASAR_TURUNAN) : 0.0;
            vec4 ssrM = ssrMetal(wp, normalize(mix(reflect(-V, N), reflect(-V, NmS), SSR_M_NORMALMAP)), N, gl_FragCoord.xy, ssrRgh);
            _finalColor.rgb = mix(_finalColor.rgb, ssrM.rgb, ssrM.a * saturate(mix(frS.x * 1.3, 1.0, SSR_M_CERMIN) * saturate(metalAmt)) * ssrAktif);
        }
    }
#endif

    if (akhir) {
        vec3 ec = _finalColor.rgb * (4.0) * endK;
        ec = saturation(ec, (0.7));
        vec3 eo = max(ec - vec3_splat((0.7)), vec3_splat(0.0));
        float ek = 1.0 - (0.7);
        ec = min(ec, vec3_splat((0.7))) + ek * (vec3_splat(1.0) - exp(-eo / ek));

        float drl = max(-N.x, -N.z);
        ec *= mix(vec3_splat(0.85), vec3_splat(0.65), drl * (1.0 - pow(v_lightmapUV.x * 0.9, 4.7)));
        _finalColor.rgb = mix(_finalColor.rgb, ec, endF);
    }

    if (udw) {
        _finalColor.rgb *= udwWarna(uv1.y);
        _finalColor.rgb += _finalColor.rgb * (vec3(0.0, 0.7, 1.0) * 1.15) * pow(v_lightmapUV.x * 0.9, 4.7);

        float skyMax = 0.9375;
        float topBand = smoothstep(skyMax - 0.01, skyMax - 0.001, uv1.y);
        float belowEye = 1.0 - smoothstep(0.7, 1.2, wp.y);
        float inWater = mix(1.0, belowEye, topBand);
        float lit = smoothstep(skyMax - 0.24, skyMax - 0.02, uv1.y);
        float cmask = inWater * lit * (1.0 - saturate(lenKs / 20.0));
        if (cmask > 0.001) {
            _finalColor.rgb += vec3(0.6, 0.9, 1.0) * causticRay(p, N) * 0.35 * cmask;
        }
    }

    {
        float oreGlow = oreGlowCode(oreTex.w);
        if (oreGlow > 0.0) {
            float gf = glowFactor(lenKs, uv1.y, wk, malamd, glowShN);
            gf = mix(gf, glowNether(gf, lenKs, FogAndDistanceControl.z), nbNW);
            _finalColor.rgb = mix(_finalColor.rgb, oreTex.rgb * (0.25), saturate(oreGlow * gf * (1.0)));
            _finalColor.rgb += glowBloom(oreTex.rgb * oreGlow * (0.85) * gf);
        }
    }

#elif defined(TRANSPARENT)
    vec3 snSunAdd = vec3_splat(0.0);
    vec3 snDbg = vec3_splat(0.0);
    float snDbgOn = 0.0;
    bool banyu = (kolor.b > kolor.g || kolor.b > kolor.r);

    if (!(banyu)) {
        if (!akhir) {
            _finalColor.rgb *= vec3_splat(1.7);
            _finalColor.rgb = saturation(_finalColor.rgb, 1.2);
            if (!(udw)) {
                _finalColor.xyz *= ACESFilm(_finalColor.xyz);
            }
            _finalColor.xyz = Tm(_finalColor.xyz);
        }

        float shadowRaw = smoothstep(1.0, 0.95, uv1.y);
        float shadow = shadowRaw;
        shadow *= (1.0 - uv1.x);
        shadow *= (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand);
        shadow = mix(0.0, 0.65, shadow);

    #if (1)
        if (N.y > -0.5) {
            float bAktif = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * (1.0 - shadowRaw);
            if (bAktif > 0.001) {
                float bDy = (40.0) / sqrt(dot(wp.xz, wp.xz) + (40.0) * (40.0));
                float bMask = awanBayang(wp.xz / (40.0), gl_FragCoord.xy) * smoothstep(0.0, 0.12, bDy);
                _finalColor.rgb = mix(_finalColor.rgb, vec3(0.0, 0.0, 0.12), (0.38) * bMask * bAktif);
            }
        }
    #endif

        float refTutup = smRefVis(v_shadow, normalize(v_sun), sqrt(dot(wp, wp)), uv1.y);
        float refAktif = smoothstep(0.05, 0.3, wk) * (1.0 - hujand) * (1.0 - isudw) * (1.0 - isnether) * (1.0 - isakhir) * refTutup;
        vec3 sebelumRef = _finalColor.rgb;
        if (refAktif > 0.0) {
            vec3 fr = fresnel(vec3_splat(0.3), NdotV);

            if (N.y > 0.5) {
                _finalColor.rgb = mix(_finalColor.rgb, mix(_finalColor.rgb, mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3_splat(1.1), saturate(lenWp / 70.0)), fr), siangd * (1.0 - hujand));
                _finalColor.rgb = mix(_finalColor.rgb, mix(_finalColor.rgb, mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3(1.0, 0.8, 0.1), saturate(lenWp / 70.0)), fr), sored * (1.0 - hujand));

                if (!udw) {
                    float awShd = awanRefMetal(vec3(wp.x, -wp.y, wp.z), (0.04), gl_FragCoord.xy);
                    float awSiang = smoothstep(0.2, 0.8, wk);
                    float awMask = awShd * (0.3) * refTutup * (1.0 - hujand) * awSiang;
                    vec3 awHasil = mix(_finalColor.rgb, vec3_splat(1.0), awMask);
                    _finalColor.rgb = mix(_finalColor.rgb, awHasil, fresnel(vec3_splat(0.4), NdotV));
                }
            }

            if (max(abs(N.x), abs(N.z)) > 0.5) {
                float awEl = wp.y / max(lenWp, 0.001);
                float awAtas = smoothstep(-(0.15), (0.15), awEl);
                vec3 sisiAtas = mix(vec3(0.1, 0.5, 1.0) * 1.2, vec3_splat(1.1), clamp(length(wp.xz) / max(abs(wp.y), 0.1) * 0.1, 0.05, 0.7));
                vec3 sisiBawah = vec3(212.0, 232.0, 255.0) / 255.0;
                _finalColor.rgb = mix(_finalColor.rgb, mix(sisiBawah, sisiAtas, awAtas), fr);

                vec3 soreAtas = vec3(0.1, 0.5, 1.0) * 1.2;
                vec3 soreBawah = vec3(1.0, 0.8, 0.1);
                _finalColor.rgb = mix(_finalColor.rgb, mix(soreBawah, soreAtas, awAtas), fr * sored * (1.0 - hujand));

                if (wp.y > -0.05 && !udw) {
                    float awMask = awanRef(reflect(-V, N), (0.04), gl_FragCoord.xy);
                    _finalColor.rgb = mix(_finalColor.rgb, mix(_finalColor.rgb, vec3_splat(1.0), awMask), fr);
                }
            }
    #if (1)
            _finalColor.rgb += specCol * ggxSunSpec(N, V, specS, 0.12, vec3_splat(0.3)) * specGate;
    #endif
        _finalColor.rgb = mix(sebelumRef, _finalColor.rgb, refAktif);
        }

        if (!udw) {
            _finalColor.rgb = ssrPantul(_finalColor.rgb, wp, vec3_splat(0.0), 1.0, gl_FragCoord.xy);
        }
    }

    if (banyu) {
        vec3 f0 = vec3_splat(0.05);
        float tm = ViewPositionAndTime.w;

        float wave = ombakAir(p.xz, tm) * 0.85;

        _finalColor = vec4(0.3, 0.5, 1.0, 1.0) * 0.7 * siangd * (1.0 - hujand);
        _finalColor += vec4(0.3, 0.5, 0.7, 1.2) * 0.5 * malamd * (1.0 - hujand);
        _finalColor.rgb += vec3_splat(0.5) * 0.3 * hujand;
        _finalColor.rgb += vec3(0.1, 0.5, 1.0) * sored * (1.0 - hujand);
        _finalColor.rgb = satuR(_finalColor.rgb, 1.2) * siangd * (1.0 - goa);
        _finalColor.rgb += vec3(0.3, 0.5, 0.7) * goa;

        float gradAir = mix(0.1, 1.0, smoothstep((20.0), (100.0), lenWp));
        vec3 airMalam = mix(vec3_splat(0.1), vec3(0.1, 0.5, 1.0), gradAir);
        _finalColor.rgb += airMalam * malamd * (1.0 - hujand) * (1.0 - goa) * 0.6;

        _finalColor.a = lenWp / 15.0;
        _finalColor.a *= 1.5;

        _finalColor.rgb += wave * 0.1 * vec3(0.3, 0.5, 1.0) * 0.7 * malamd;
        _finalColor.rgb += wave * 0.1 * vec3_splat(1.0) * 0.3 * hujand;

        float rdY = normalize(wp).y;
        float rGrad = clamp(sqrt(max(1.0 - rdY * rdY, 0.0)) * 1.6, 0.1, 1.0);
        vec3 airHujan = mix(vec3_splat(0.45), vec3_splat(0.2), rGrad);
        _finalColor.rgb = mix(_finalColor.rgb, airHujan + wave * 0.03, hujand * smoothstep(0.1, 0.4, wk) * (1.0 - isudw));

        _finalColor.rgb += (wave - 0.42) * 0.5 * (0.25) * vec3(0.45, 0.7, 1.0) * siangd * (1.0 - hujand);

        _finalColor.rgb = mix(_finalColor.rgb, (vec3(0.38, 0.40, 0.43)), goa * (1.0));
        vec3 airBadan = _finalColor.rgb;

        float shadowAir = smoothstep(1.0, 0.95, uv1.y);
        shadowAir *= (1.0 - uv1.x);
        shadowAir *= (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand) * (1.0 - hujand);
        shadowAir = mix(0.0, 0.65, shadowAir);
        float skyOpenAir = smRefVis(v_shadow, normalize(v_sun), sqrt(dot(wp, wp)), uv1.y);
        float airFrK = skyOpenAir;

        float rpX = 0.0;
        float rpZ = 0.0;
        float rpSpec = specGate * (1.0 - hujand) * airFrK;
        if (N.y > 0.5 && !udw && rpSpec > 0.0) {
            rpX = ombakAir(p.xz + vec2(0.06, 0.0), tm) * 0.85 - wave;
            rpZ = ombakAir(p.xz + vec2(0.0, 0.06), tm) * 0.85 - wave;
        }

        if (N.y > 0.5 && !udw) {
            vec3 awWn = normalize(vec3(wp.x, -wp.y, wp.z));
            float awDy = awWn.y;
            vec2 awBase = vec2((1.0) * awWn.x, (1.0) * awWn.z) / max(awWn.y, 0.02) * (1.0) + wave * 0.05;
            float awSiang = smoothstep(0.2, 0.8, wk);
            float awShd = 0.0;
            if (awSiang > 0.0 && awDy > 0.0 && hujand < 1.0) {
                awShd = awanLapis(awBase, (0.04), gl_FragCoord.xy);
            }
            float awMask = awShd * smoothstep(0.0, 0.12, awDy) * (0.3) * skyOpenAir * (1.0 - hujand) * awSiang;
            vec3 awHasil = mix(_finalColor.rgb, vec3_splat(1.0), awMask);
            _finalColor.rgb = mix(_finalColor.rgb, awHasil, fresnel(vec3_splat(0.4), NdotV));
        }

        _finalColor.rgb = mix(_finalColor.rgb, _finalColor.rgb * vec3(0.7, 0.82, 1.0), shadowAir * (0.6 + wave * 0.4));

        _finalColor.rgb += fresnel(f0, NdotV) * 0.7 * (1.0 - malamd) * skyOpenAir * airFrK;


#if (1)
        if (N.y > 0.5 && !udw && rpSpec > 0.0) {
            float wRx = rpX;
            float wRz = rpZ;
            vec3 Nw = normalize(vec3(-wRx, 0.06 / max((0.15), 0.001), -wRz));
            vec3 spC = ggxSunSpec(Nw, V, specS, WATER_SPEC_KASAR, f0);
            float spF = max(fresnel(vec3_splat(0.2), NdotV).x, (0.75));
            float spK = spF * specGate * (1.0 - hujand) * airFrK;

            vec3 sVec = specCol * spC * spK;
            float sMax = max(sVec.r, max(sVec.g, sVec.b));
            float aNew = max(_finalColor.a, saturate(sMax * (2.0)));
            _finalColor.rgb += sVec / max(aNew, 0.001);
            _finalColor.a = aNew;
        }
#endif

        vec2 sg = p.xz * 5.0 + wave * 0.15;
        vec2 sid = floor(sg);
        vec2 sfr = fract(sg) - 0.5;
        float sr = hash12(sid + 17.0);
        vec2 sof = (vec2(hash12(sid + 3.1), hash12(sid + 8.7)) - 0.5) * 0.5;
        float sdot = smoothstep(0.12, 0.0, length(sfr - sof)) * step(0.93, sr);
        float skedip = 0.5 + 0.5 * sin(tm * 2.5 + sr * 60.0);
        float starAir = sdot * skedip * malamd * (1.0 - hujand) * (1.0 - goa) * step(0.5, N.y);
        starAir *= 1.0 - smoothstep(30.0, 80.0, lenWp);
        _finalColor.rgb += vec3(0.8, 0.9, 1.0) * starAir * 1.2;
        _finalColor.a = max(_finalColor.a, starAir * 0.9);

        float uw = float(fctl.x == 0.0 && fctl.y < 0.8 && (FogColor.z > FogColor.x || FogColor.y > FogColor.x));
        if (uw > 0.5 && N.y < -0.5) {
            _finalColor.rgb = mix(_finalColor.rgb, vec3(0.1, 0.45, 0.9), 0.85);
            _finalColor.rgb += fresnel(f0, NdotV) * 0.5 * (1.0 - malamd) * airFrK;

            _finalColor.a = lenWp / 15.0 + wave * 0.05;
            _finalColor.a *= 1.5;

            vec3 snellAir = _finalColor.rgb;
            float snellDay = smoothstep(0.05, 0.4, wk);
            vec3 snellV = normalize(wp);
            float snellCos = snellV.y + wave * (0.02);
            float snellWin = smoothstep((0.661) - (0.03), (0.661) + (0.03), snellCos);
            float snellRim = smoothstep((0.03) * 3.0, 0.0, abs(snellCos - (0.661)));

            float sinW = sqrt(max(1.0 - saturate(snellCos) * saturate(snellCos), 0.0));
            float sinA = min(sinW * (1.333), 1.0);
            float cosA = sqrt(max(1.0 - sinA * sinA, 0.0));
            float sinAD = clamp(sinA + wave * (0.02), 0.0, 1.0);
            vec2 hdir = normalize(snellV.xz + vec2(0.0001, 0.0001));
            vec3 dA = vec3(hdir.x * sinA, cosA, hdir.y * sinA);
            float sGrad = clamp(pow(sinAD, (3.0)) * 1.6, 0.1, 1.0);
            vec3 cPagiS = mix(vec3(0.1, 0.5, 1.0) * 0.7, mix(vec3(0.1, 0.5, 1.0) * 0.7, vec3_splat(1.0), (0.3)), sGrad);
            vec3 cSoreS = mix(vec3(0.1, 0.5, 1.0) * 0.2, vec3(1.0, 0.8, 0.1), sGrad);
            vec3 cMalamS = mix(vec3_splat(0.1), vec3(0.1, 0.5, 1.0) * (0.45), sGrad);
            float sDay = smoothstep(0.15, 0.7, wk);
            vec3 langitS = mix(cMalamS, cPagiS, sDay);
            langitS = mix(langitS, cSoreS, saturate(sored * 2.0) * 0.7);

            vec2 cBase = dA.xz / max(dA.y, 0.02) + vec2_splat(wave * (0.02));
            float cShd = 0.0;
            if (sDay > 0.0 && dA.y > 0.0) {
                cShd = awanBerlapis(cBase, tm * 0.04);
            }
            float cMask = cShd * smoothstep(0.0, 0.12, dA.y) * sDay;
            langitS = mix(langitS, vec3_splat(1.0), cMask) * (1.0);
            langitS = mix(langitS, snellAir * (0.3 + 0.7 * snellDay), smoothstep((0.55), 1.0, sinAD) * mix((0.9), (0.6), sDay));

#if SNELL_MATAHARI
            {
                vec3 snS = (dot(v_sun, v_sun) > 0.25) ? normalize(v_sun) : normalize(sunGlowDir());
                vec2 snP = (snS.y > 0.05) ? (snS.xz / snS.y) : vec2(100.0, 100.0);
                float snA = length(cBase - snP);
                float snDisc = 1.0 - smoothstep(SNELL_MATAHARI_UKURAN * 0.7, SNELL_MATAHARI_UKURAN, snA);
                float snHalo = exp(-snA * snA * 16.0);
                vec3 snC = mix(vec3(1.0, 0.97, 0.85), vec3(1.0, 0.6, 0.2), saturate(sored * 2.0));
                float snV = smoothstep(0.02, 0.15, dA.y) * snellDay;
                snDbg = vec3(snDisc, saturate(snS.y), snellDay);
                snDbgOn = snellWin;
                snSunAdd = snC * (snDisc * 1.6 + snHalo * 0.5) * snV * snellWin * SNELL_MATAHARI_KUAT * (1.0 - cMask * 0.6);
            }
#endif

            vec2 stP = dA.xz * (80.0);
            vec2 stI = floor(stP);
            float stH = hashLangit(stI + vec2(7.3, 7.3));
            vec2 stO = (vec2(hashLangit(stI + vec2(3.1, 3.1)), hashLangit(stI + vec2(8.7, 8.7))) - 0.5) * 0.5;
            float stD = smoothstep(0.12, 0.0, length(fract(stP) - 0.5 - stO));
            float stKedip = 0.5 + 0.5 * sin(tm * 2.5 + stH * 60.0);
            float stM = step(1.0 - (0.07), stH) * stD * stKedip * (1.0 - snellDay) * smoothstep(0.05, 0.25, dA.y);
            langitS += vec3_splat(stM * (1.0));

            vec3 snellTir = snellAir * (0.5) * (0.3 + 0.7 * snellDay);
            _finalColor.rgb = mix(snellTir, langitS, snellWin) + vec3(0.2, 0.45, 0.6) * snellRim * 0.4 * snellDay;
            _finalColor.a = mix(0.95, 1.0, snellWin);
        }

        if (!udw) {
            vec3 ssrNd = vec3_splat(0.0);
            float ssrWx = 0.0;
            float ssrWz = 0.0;
            vec2 ssrPw = (N.y > 0.5) ? p.xz : vec2(p.x + p.z, p.y);
            float ssrW0 = ombakAir(ssrPw, tm) * 0.85;
            ssrWx = ombakAir(ssrPw + vec2(0.06, 0.0), tm) * 0.85 - ssrW0;
            ssrWz = ombakAir(ssrPw + vec2(0.0, 0.06), tm) * 0.85 - ssrW0;
            if (N.y > 0.5) {
                ssrNd = normalize(vec3(-ssrWx * SSR_OMBAK, 0.4, -ssrWz * SSR_OMBAK));
            }
#if AIR_TEMBUS
            vec4 airTb = airTembus(wp, vec2(ssrWx, ssrWz), AIR_REFRAKSI);
            float airT = airTb.a;
            float airFak = 1.0;
            float airCsK = siangd * (1.0 - hujand) * (1.0 - goa);
            vec3 airDX = dFdx(wp) * 2.0;
            vec3 airDY = dFdy(wp) * 2.0;
            if (N.y > 0.5 && airCsK > 0.01) {
                vec2 airCv = airCaustic(wp, p, airDX, airDY);
                float airCf = airCv.y * airCsK;
                airFak = 1.0 - airCf * AIR_CAUSTIC_GELAP * (1.0 - airCv.x) + airCf * AIR_CAUSTIC_TERANG * airCv.x;
            }
            vec3 airBawah = airTb.rgb * airFak * exp(-airT * AIR_SERAP);
            float airKeruh = 1.0 - exp(-airT * AIR_KERUH);
            vec3 airPantulan = (_finalColor.rgb - airBadan) * saturate(_finalColor.a);
            vec3 airHasil = mix(airBawah, airBadan, airKeruh) + airPantulan;
            float airBuih = (N.y > 0.5) ? (1.0 - smoothstep(0.0, 0.6 + 0.4 * saturate(wave), airT)) * AIR_BUIH * mix(0.35, 1.0, siangd) * (1.0 - hujand * 0.5) : 0.0;
            _finalColor.rgb = mix(airHasil, vec3(0.92, 0.97, 1.0), saturate(airBuih));
            _finalColor.a = 1.0;
#endif
            _finalColor.rgb = ssrPantul(_finalColor.rgb, wp, ssrNd, 1.0, gl_FragCoord.xy);
        }
    }

    {
        float oreGlow = oreGlowCode(oreTex.w);
        if (v_ditheringAndMaskTinting.y > 0.5) {
            oreGlow = 0.0;
        }
        if (oreGlow > 0.0) {
            float gf = glowFactor(lenKs, uv1.y, wk, malamd, glowShN);
            gf = mix(gf, glowNether(gf, lenKs, FogAndDistanceControl.z), nbNW);
            _finalColor.rgb = mix(_finalColor.rgb, oreTex.rgb * (0.25), saturate(oreGlow * gf * (1.0)));
            _finalColor.rgb += glowBloom(oreTex.rgb * oreGlow * (0.85) * gf);
        }
    }
#endif

#if defined(OPAQUE)
    if (!(akhir)) {
        vec4 fgst = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(1.1, 1.1, 1.1, 1.0)), Apa * saturate(lenKs / 100.0)), (1.0 - hujand));
        _finalColor = fgst;
        _finalColor = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(0.8, 0.8, 0.8, 1.0)), Apa * saturate(lenKs / 20.0)), dudan);
        _finalColor = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(0.8, 0.8, 0.8, 1.0)), Apa * saturate(lenKs / (20.0))), hujand);
        if (udw) {
            _finalColor.rgb = udwKabut(_finalColor.rgb, udwFogCol, lenKs);
            _finalColor.a = mix(_finalColor.a, 1.0, udwFog(lenKs));
        }
    }
#elif defined(ALPHA_TEST)
    _finalColor = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(1.1, 1.1, 1.1, 1.0)), Apa * saturate(length(-ks) / 100.0)), (1.0 - hujand));
    _finalColor = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(0.8, 0.8, 0.8, 1.0)), Apa * saturate(length(-ks) / (20.0))), hujand);
    if (udw) {
        _finalColor.rgb = udwKabut(_finalColor.rgb, udwFogCol, lenKs);
            _finalColor.a = mix(_finalColor.a, 1.0, udwFog(lenKs));
    }
#elif defined(TRANSPARENT)
    _finalColor = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(1.1, 1.1, 1.1, 1.0)), Apa * saturate(length(-wp) / 100.0)), (1.0 - hujand));
    _finalColor = mix(_finalColor, mix(_finalColor, fogS * sqrt(vec4(0.8, 0.8, 0.8, 1.0)), Apa * saturate(length(-wp) / (20.0))), hujand);
#if KACA_REFRAKSI && !defined(SEASONS)
    {
        float kcLum = dot(_finalColor.rgb, vec3(0.299, 0.587, 0.114));
        vec2 kcGrad = vec2(dFdx(kcLum), dFdy(kcLum));
#if KACA_HALUS
        {
            vec2 kcTs = 1.0 / vec2(textureSize(s_MatTexture, 0));
            vec3 kcLw = vec3(0.299, 0.587, 0.114);
            float kcLx = dot(texture2DLod(s_MatTexture, v_texcoord0 + vec2(kcTs.x, 0.0), 0.0).rgb - texture2DLod(s_MatTexture, v_texcoord0 - vec2(kcTs.x, 0.0), 0.0).rgb, kcLw) * 0.5;
            float kcLy = dot(texture2DLod(s_MatTexture, v_texcoord0 + vec2(0.0, kcTs.y), 0.0).rgb - texture2DLod(s_MatTexture, v_texcoord0 - vec2(0.0, kcTs.y), 0.0).rgb, kcLw) * 0.5;
            vec2 kcDx = dFdx(v_texcoord0);
            vec2 kcDy = dFdy(v_texcoord0);
            vec2 kcG = vec2(kcLx, kcLy) / kcTs;
            kcGrad = vec2(dot(kcG, kcDx), dot(kcG, kcDy));
        }
#endif
        vec2 kcNv = mul(u_view, vec4(N, 0.0)).xy;
        if (!banyu && !udw && _finalColor.a < 0.98) {
            vec2 kcOff = kcGrad * KACA_TEKSTUR + kcNv * ((1.0 - saturate(NdotV)) * KACA_SUDUT);
#if PORTAL_NETHER
            if (portalNeth) {
                float kcT = ViewPositionAndTime.w;
                vec2 kcSw = vec2(sin(p.y * 5.0 + p.x * 3.0 + p.z * 3.0 + kcT * 1.4), cos(p.y * 4.0 - p.x * 2.0 + p.z * 2.0 - kcT * 1.1));
                kcOff = kcSw * PORTAL_KUAT;
            }
#endif
            float kcLen = sqrt(dot(kcOff, kcOff));
            kcOff *= min(1.0, KACA_MAKS / max(kcLen, 0.000001)) / (1.0 + lenWp * 0.05);
            vec3 kcD = kacaSelisih(wp, kcOff);
            float kcW = (1.0 - _finalColor.a) / max(_finalColor.a, 0.25);
#if PORTAL_NETHER
            if (portalNeth) {
                kcW = max(kcW, PORTAL_TEMBUS);
            }
#endif
            _finalColor.rgb += kcD * kcW;
        }
    }
#endif
    if (udw) {
        _finalColor.rgb = ssrPantul(_finalColor.rgb, wp, vec3_splat(0.0), 1.0, gl_FragCoord.xy);
        _finalColor.rgb = udwKabut(_finalColor.rgb, udwFogCol, lenWp);
    }
    _finalColor.rgb += snSunAdd * exp(-lenWp * SNELL_MATAHARI_REDAM);
#if SNELL_DBG
    _finalColor.rgb = mix(_finalColor.rgb, snDbg, snDbgOn);
#endif
#endif

    if ((0.0) > 1.5) {
        float dbgT = ViewPositionAndTime.w / 1200.0;
        _finalColor.rgb = ((0.0) > 4.5) ? vec3(fract(dbgT), mod(floor(dbgT), 8.0) / 7.0, fract(ViewPositionAndTime.w / 60.0)) : (((0.0) > 3.5) ? vec3(duskW, duskWarm, duskWk) : (((0.0) > 2.5) ? vec3_splat(FogColor.a) : FogColor.rgb));
    }

#if (0)
    {
        vec3 nbWarna = nbWastes * vec3(1.0, 0.5, 0.1) + nbCrimson * vec3(1.0, 0.0, 0.0) + nbWarped * vec3(0.5, 0.0, 1.0) + nbSoul * vec3(0.0, 1.0, 1.0) + nbBasalt * vec3(0.8, 0.8, 0.8);
        vec3 nbDbg = nbWarna;
        if ((0) == 2) nbDbg = vec3_splat(nbConf);
        if ((0) == 3) nbDbg = vec3(fctl.x, fctl.y, 0.0);
        if ((0) == 4) nbDbg = fclr.rgb;
        if ((0) == 5) nbDbg = vec3(nbLamaSoft, nbNW, nbConf);
        _finalColor.rgb = nbDbg;
    }
#endif

#if BLOOM_DATA && (defined(OPAQUE) || defined(ALPHA_TEST)) && !defined(SEASONS)
    vec2 blUv = bloomUv(wp, gl_FragCoord.xy);
    vec3 blm = vec3_splat(0.0);
    if (lenWp < BLOOM_JARAK) {
        blm = bloomPrev(blUv, gl_FragCoord.xy);
    }
#if PANAS
    {
        float pnS = saturate((blm.r - blm.g - blm.b * 0.5) * PANAS_GAIN) * (1.0 - isudw) * (1.0 - hujand);
        pnS *= smoothstep(PANAS_ORANYE0, PANAS_ORANYE1, (blm.g - blm.b) / max(blm.r, 0.01));
        if (pnS > 0.02) {
            float pnT = ViewPositionAndTime.w;
            vec2 pnO = vec2(sin(wp.y * 7.0 + wp.x * 2.3 + pnT * 3.1), cos(wp.y * 5.0 + wp.z * 2.9 - pnT * 2.4)) * (PANAS_AMP * pnS);
            vec3 pnC = texture2DLod(s_PrevScreenBuffer, clamp(blUv + pnO, vec2(0.003, 0.003), vec2(0.997, 0.997)), 0.0).rgb;
            _finalColor.rgb = mix(_finalColor.rgb, pnC, saturate(pnS * PANAS_KUAT));
        }
    }
#endif
#if defined(OPAQUE)
    {
        //bloom tertutup
        float blSky = smoothstep(0.35, 0.85, uv1.y);
        float blBawah = smoothstep(-0.3, -0.7, N.y);
        float blLampu = smoothstep(0.3, 0.8, uv1.x);
        blm *= 1.0 - wk * max(1.0 - blSky, blBawah) * (1.0 - blLampu);
    }
#endif
    _finalColor.rgb += blm * (BLOOM_KUAT * (1.0 - 0.5 * wk));
#endif

#if defined(OPAQUE)
    _finalColor.a = 1.0;
#endif
#if defined(OPAQUE) || defined(ALPHA_TEST)
    if (any(isnan(_finalColor.rgb)) || any(isinf(_finalColor.rgb))) {
        _finalColor.rgb = vec3_splat(0.0);
    }
#endif

    diffuse = _finalColor;
#endif

    gl_FragColor = diffuse;
#endif
}
