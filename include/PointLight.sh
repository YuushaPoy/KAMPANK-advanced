#ifndef POINTLIGHT_SH
#define POINTLIGHT_SH

#define PL_AKTIF 1
#define PL_AMBANG 0.84
#define PL_RES 192.0
#define PL_NEAR 0.15
#define PL_ALPHA 1
#define PL_TERANG 0.35
#define PL_GELAP 0.5
#define PL_WARNA vec3(1.0, 0.62, 0.3)
#define PL_NORMAL 0.08
#define PL_BIAS 0.06
#define PL_BIAS_D 0.012
#define PL_TINGGI 0.15
#define PL_DBG 1
#define PL_MALAM0 0.05
#define PL_MALAM1 0.15

uniform vec4 PointLight0;
uniform vec4 PointLight1;
uniform vec4 PointShadowPass;

//koordinat di ruang sisi kubus: xy = bidang, z = jarak searah sumbu sisi
vec3 plFace(float f, vec3 d) {
    vec3 q = vec3(d.x, d.y, d.z);
    if (f < 0.5) {
        q = vec3(-d.z, d.y, d.x);
    } else if (f < 1.5) {
        q = vec3(d.z, d.y, -d.x);
    } else if (f < 2.5) {
        q = vec3(d.x, -d.z, d.y);
    } else if (f < 3.5) {
        q = vec3(d.x, d.z, -d.y);
    } else if (f < 4.5) {
        q = vec3(d.x, d.y, d.z);
    } else {
        q = vec3(-d.x, d.y, -d.z);
    }
    return q;
}

//proyeksi perspektif 90 derajat, far = radius lampu
vec4 plClip(vec3 rel) {
    float f = PointShadowPass.x - 1.0;
    vec4 L = (PointShadowPass.y < 0.5) ? PointLight0 : PointLight1;
    vec3 q = plFace(f, rel - (L.xyz + vec3(0.0, PL_TINGGI, 0.0)));
    float fa = max(L.w, 1.0);
    float n = PL_NEAR;
#if BGFX_SHADER_LANGUAGE_GLSL
    return vec4(q.x, q.y, (fa + n) / (fa - n) * q.z - 2.0 * fa * n / (fa - n), q.z);
#else
    return vec4(q.x, q.y, fa / (fa - n) * q.z - fa * n / (fa - n), q.z);
#endif
}

//kedalaman peta jadi jarak linear
float plLinear(float dep, float fa) {
    float n = PL_NEAR;
#if BGFX_SHADER_LANGUAGE_GLSL
    float zc = dep * 2.0 - 1.0;
    float a = (fa + n) / (fa - n);
    float b = -2.0 * fa * n / (fa - n);
    return b / (zc - a);
#else
    return fa * n / (fa - dep * (fa - n));
#endif
}

#endif
