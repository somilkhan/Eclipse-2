package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Small rings for the music vibes 38-41, see {@link ScenesSmall}. */
final class ScenesSmallC {

    private ScenesSmallC() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 38: return MIC_SMALL;
            case 39: return KEYS_SMALL;
            case 40: return ORBIT_SMALL;
            case 41: return PLANE_SMALL;
            default: return null;
        }
    }

    // Mic Drop: notebook paper and ruled-blue band; the fox's head sticker bobs at the bottom.
    static final String MIC_SMALL = """
            float sTri(float2 p, float2 a, float2 b, float2 c) {
                float2 e0 = b - a, e1 = c - b, e2 = a - c, v0 = p - a, v1 = p - b, v2 = p - c;
                float2 q0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 q1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 q2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float s = sign(e0.x * e2.y - e0.y * e2.x);
                float2 d = min(min(float2(dot(q0, q0), s * (v0.x * e0.y - v0.y * e0.x)), float2(dot(q1, q1), s * (v1.x * e1.y - v1.y * e1.x))), float2(dot(q2, q2), s * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * sign(d.y);
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.97, 0.95, 0.88), float3(0.56, 0.65, 0.88), fit(2.0));
                c = over(c, float3(1.0), fill(abs(rv(p) + 0.22) - 0.08) * band(p) * 0.5);
                float k = 4.0;
                float g = 0.5 * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - (1.5 + 0.08 * abs(sin(uT * PI))) * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                float2 m = float2(abs(q.x), q.y);
                float head = smin(sdEllipse(q - float2(0.0, 0.02), float2(0.46, 0.38)), sdEllipse(m - float2(0.26, -0.12), float2(0.28, 0.22)), 0.08);
                float ear = sTri(m, float2(0.1, 0.22), float2(0.46, 0.1), float2(0.36, 0.66)) - 0.03;
                c = sInk(c, min(head, ear), k);
                float3 nn = normalize(float3(q / 0.5, sqrt(max(1.0 - dot(q, q) / 0.28, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                float3 fur = float3(0.96, 0.52, 0.16) * (0.6 + 0.5 * lit);
                c = sCol(c, ear, k, m.y > 0.48 ? float3(0.22, 0.12, 0.08) : fur);
                c = sCol(c, head, k, fur);
                c = sCol(c, max(head, sdEllipse(m - float2(0.24, -0.16), float2(0.24, 0.17))), k, float3(0.99, 0.96, 0.91) * (0.78 + 0.25 * lit));
                c = sCol(c, sdEllipse(q - float2(0.0, -0.1), float2(0.07, 0.05)), k, INK);
                c = sCol(c, sdEllipse(m - float2(0.17, 0.06), float2(0.055, 0.075)), k, INK);
                c = over(c, float3(1.0), fill((length((q - float2(-0.2, 0.2)) / float2(1.4, 1.0)) - 0.06) * k) * 0.7);
                return c;
            }
            """;
    // Storm Keys: ivory and black key band; the panda's head sticker nods at the bottom.
    static final String KEYS_SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.95, 0.93, 0.87), float3(0.95, 0.93, 0.87), 1.0);
                float id;
                float2 g = cells(p, fit(1.2), 0.0, id);
                float bk = sdBox(float2(g.x, g.y + 0.12), float2(0.38, 0.42));
                float o = mod(id, 7.0);
                c = over(c, float3(0.1, 0.1, 0.11), fill(bk) * (1.0 - step(abs(o - 2.0), 0.5)) * step(o, 5.5) * band(p));
                c = over(c, float3(1.0), fill(abs(rv(p) - 0.3) - 0.06) * band(p) * 0.5);
                float k = 4.0;
                float2 ctr = float2(0.0, 1.0) * (uR - 1.5 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q = rot(q, 0.08 * sin(uT * TAU / 2.0));
                float2 m = float2(abs(q.x), q.y);
                float head = sdEllipse(q, float2(0.48, 0.4));
                float ear = sdCircle(m - float2(0.36, 0.34), 0.17);
                c = sInk(c, min(head, ear), k);
                float3 nn = normalize(float3(q / 0.5, sqrt(max(1.0 - dot(q, q) / 0.28, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                c = sCol(c, ear, k, float3(0.12, 0.12, 0.13) * (0.7 + 0.6 * lit));
                c = sCol(c, head, k, float3(0.97, 0.97, 0.96) * (0.68 + 0.36 * lit));
                c = sCol(c, sdEllipse(rot(m - float2(0.19, 0.03), -0.55), float2(0.13, 0.095)), k, INK);
                c = sCol(c, sdCircle(m - float2(0.19, 0.05), 0.035), k, float3(1.0));
                c = sCol(c, sdEllipse(q - float2(0.0, -0.14), float2(0.075, 0.05)), k, INK);
                c = over(c, float3(1.0), fill((length((q - float2(-0.22, 0.2)) / float2(1.4, 1.0)) - 0.06) * k) * 0.7);
                return c;
            }
            """;
    // Orbit: blue and violet space band; the helmet sticker (white shell, dark visor, gold rim) floats at the bottom.
    static final String ORBIT_SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.27, 0.35, 0.88), float3(0.5, 0.24, 0.74), fit(3.0));
                c = over(c, float3(1.0), fill(abs(rv(p) + 0.24) - 0.07) * band(p) * 0.4);
                float k = 4.0;
                float2 ctr = float2(0.0, 1.0) * (uR - (1.55 + 0.1 * sin(uT * TAU / 6.0)) * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                float hel = sdCircle(q, 0.46);
                float ant = sdSeg(q, float2(-0.2, 0.4), float2(-0.3, 0.6)) - 0.03;
                c = sInk(c, min(hel, ant), k);
                c = sCol(c, ant, k, float3(0.8));
                c = sCol(c, sdCircle(q - float2(-0.3, 0.62), 0.07), k, float3(1.0, 0.45, 0.25));
                float3 nn = normalize(float3(q / 0.5, sqrt(max(1.0 - dot(q, q) / 0.25, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                c = sCol(c, hel, k, float3(0.96, 0.96, 0.98) * (0.66 + 0.38 * lit));
                float vd = sdEllipse(q - float2(0.03, 0.0), float2(0.32, 0.24));
                c = sCol(c, vd - 0.05, k, float3(0.98, 0.78, 0.35));
                c = sCol(c, vd, k, mix(float3(0.1, 0.08, 0.3), float3(0.5, 0.24, 0.74), clamp(0.5 - q.y * 2.0, 0.0, 1.0)));
                c = over(c, float3(1.0), fill((length((q - float2(-0.1, 0.09)) / float2(1.6, 1.0)) - 0.05) * k) * 0.85);
                return c;
            }
            """;
    // Paper Plane: sunshine yellow and orange band; the bunny head sticker with its long ears at the bottom.
    static final String PLANE_SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(1.0, 0.84, 0.29), float3(1.0, 0.56, 0.2), fit(3.0));
                c = over(c, float3(1.0), fill(abs(rv(p) + 0.24) - 0.07) * band(p) * 0.45);
                float k = 3.8;
                float2 ctr = float2(0.0, 1.0) * (uR - 1.35 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                float sw = 0.1 * sin(uT * TAU / 3.0);
                float2 e1 = rot(q - float2(0.22, 0.18), 0.38 + sw), e2 = rot(q - float2(-0.22, 0.18), -0.38 + sw);
                float ear1 = sdEllipse(e1 - float2(0.0, 0.3), float2(0.12, 0.3)), ear2 = sdEllipse(e2 - float2(0.0, 0.3), float2(0.12, 0.3));
                float head = sdEllipse(q - float2(0.0, -0.02), float2(0.44, 0.36));
                c = sInk(c, min(min(ear1, ear2), head), k);
                float3 nn = normalize(float3(q / 0.5, sqrt(max(1.0 - dot(q, q) / 0.25, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                float3 fur = float3(0.99, 0.96, 0.91) * (0.66 + 0.36 * lit);
                c = sCol(c, ear1, k, fur);
                c = sCol(c, ear2, k, fur);
                c = sCol(c, sdEllipse(e1 - float2(0.0, 0.32), float2(0.05, 0.2)), k, float3(1.0, 0.66, 0.72));
                c = sCol(c, sdEllipse(e2 - float2(0.0, 0.32), float2(0.05, 0.2)), k, float3(1.0, 0.66, 0.72));
                c = sCol(c, head, k, fur);
                float2 m = float2(abs(q.x), q.y);
                c = sCol(c, sdEllipse(m - float2(0.16, 0.0), float2(0.05, 0.065)), k, INK);
                c = sCol(c, sdEllipse(q - float2(0.0, -0.1), float2(0.06, 0.04)), k, float3(0.98, 0.45, 0.55));
                c = over(c, float3(1.0), fill((length((q - float2(-0.2, 0.12)) / float2(1.4, 1.0)) - 0.06) * k) * 0.8);
                return c;
            }
            """;
}
