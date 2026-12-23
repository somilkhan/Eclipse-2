package ps.reso.instaeclipse.ui.seekbar;

/**
 * Palestine: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/palestine.md
 */
final class PalestineScene {

    private PalestineScene() {}

    // Palestine: the band is keffiyeh cloth, white with the black fishnet and bold edge lines; a
    // watermelon slice and an olive sprig travel round it together, the slice rocking gently.
    static final String RING = """
            float4 palMelon(float4 c, float2 q) {
                // q: x forward, y up (towards the avatar), strokes. Rind sits on the band.
                float2 m = q - float2(0.0, 1.5);
                float disc = sdCircle(m, 1.05);
                float hs = max(disc, m.y);
                c = over(c, float3(0.08, 0.06, 0.05), fill(hs - 0.13) * 0.9);
                c = over(c, float3(0.13, 0.48, 0.2), fill(hs));
                c = over(c, float3(0.95, 0.96, 0.86), fill(max(disc + 0.2, m.y)));
                c = over(c, float3(0.86, 0.15, 0.17), fill(max(disc + 0.3, m.y)));
                float2 s = float2(fract(m.x / 0.42 + 0.5) - 0.5, m.y + 0.38) * float2(0.42, 1.0);
                float seed = sdEllipse(s, float2(0.06, 0.1));
                c = over(c, float3(0.08, 0.05, 0.05), fill(seed) * step(abs(m.x), 0.6));
                return c;
            }
            float4 palOlive(float4 c, float2 q) {
                // A sprig: stem leaning forward, four leaves, one olive.
                float st = sdSeg(q, float2(-0.7, 0.5), float2(0.4, 1.4)) - 0.06;
                float d = st;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float2 b = mix(float2(-0.6, 0.58), float2(0.4, 1.4), fi / 3.0);
                    float side = fract(fi * 0.5) > 0.1 ? 1.0 : -1.0;
                    float2 l = rot(q - b, -0.69 + side * 0.95);
                    d = min(d, sdEllipse(l - float2(0.0, 0.34), float2(0.11, 0.34)));
                }
                float o = sdEllipse(q - float2(-0.05, 0.62), float2(0.16, 0.2));
                c = over(c, float3(0.08, 0.07, 0.04), fill(min(d, o) - 0.12) * 0.9);
                c = over(c, float3(0.42, 0.55, 0.3), fill(d));
                c = over(c, float3(0.2, 0.27, 0.12), fill(o));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                float id;
                float n = fit(0.8);
                float2 g = cells(p, n, 0.0, id);
                float cl = ringLen() / n;
                // Fishnet: two diagonals per cell, crossing in the middle of the band.
                float u = g.x / cl;
                float d1 = abs(fract(u + v / cl + 0.5) - 0.5) * cl;
                float d2 = abs(fract(u - v / cl + 0.5) - 0.5) * cl;
                float net = fill(min(d1, d2) - 0.07);
                c = over(c, float3(0.05), fill(abs(v) - 0.62));
                c = over(c, float3(0.97, 0.96, 0.93), band(p));
                c = over(c, float3(0.06), net * fill(abs(v) - 0.32));
                // Bold edge lines of the cloth.
                c = over(c, float3(0.06), fill(abs(abs(v) - 0.42) - 0.08));
                float pos = uT / 24.0;
                float2 q = at(p, pos);
                q.y = -q.y;
                float2 qb = at(p, pos - 2.0 / ringLen());
                qb.y = -qb.y;
                c = palOlive(c, (qb - float2(0.0, 0.5)) / 1.2 + float2(0.0, 0.5));
                float rk = 0.12 * sin(uT * TAU / 2.0);
                float2 qm = rot(q - float2(0.0, 0.5), rk) + float2(0.0, 0.5);
                c = palMelon(c, (qm - float2(0.0, 0.5)) / 1.05 + float2(0.0, 0.5));
                return c;
            }
            """;

    // Palestine: dusk over Jerusalem's hills. Stone houses step down the slope with the golden
    // Dome of the Rock among them, old olive trees in the front sway slowly and windows warm up
    // one by one as the evening goes on.
    static final String CHAT = """
            float3 palTree(float3 c, float2 q, float s, float t) {
                // q: trunk foot, y up, width units.
                float tr = sdSeg(q, float2(0.0, 0.0), float2(0.015 * s, 0.07 * s)) - 0.009 * s;
                tr = min(tr, sdSeg(q, float2(0.015 * s, 0.05 * s), float2(-0.02 * s, 0.09 * s)) - 0.006 * s);
                c = mix(c, float3(0.3, 0.24, 0.2), fillp(tr, 1.5));
                float sw = sin(t * TAU / 20.0 + q.x * 3.0) * 0.006 * s;
                float2 k = q - float2(sw, 0.13 * s);
                float n = vnoise(k * 60.0 / s + 3.0);
                float can = sdEllipse(k, float2(0.11, 0.065) * s) - n * 0.02 * s;
                float3 lf = mix(float3(0.36, 0.42, 0.3), float3(0.56, 0.62, 0.48), smoothstep(-0.03, 0.06, k.y / s) * n);
                c = mix(c, lf, fillp(can, 2.0));
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.24, 0.3, 0.44), float3(0.94, 0.7, 0.52), smoothstep(0.1, 0.78, y));
                // A thin new moon high up.
                float2 mp = uv - float2(0.78, H * 0.12);
                float moon = max(sdCircle(mp, 0.028), -sdCircle(mp - float2(0.012, -0.006), 0.026));
                c = mix(c, float3(0.98, 0.94, 0.82), fillp(moon, 1.5) * 0.9);
                // Far hill line.
                float h1 = H * 0.74 + 0.03 * sin(x * 3.0 + 0.4) + 0.01 * sin(x * 9.0);
                c = mix(c, float3(0.62, 0.5, 0.48), fillp(h1 - uv.y, 3.0));
                // Houses: two rows of flat roofed stone blocks stepping down the slope, warm windows.
                float base = H * 0.8 + 0.02 * sin(x * 4.0);
                c = mix(c, float3(0.6, 0.5, 0.42), fillp(base + 0.01 - uv.y, 2.0));
                for (int r = 0; r < 2; r++) {
                    float fr = float(r);
                    float cw = 0.07 - fr * 0.015;
                    float xx = x + fr * 0.031;
                    float ci = floor(xx / cw);
                    float hh = 0.025 + 0.035 * hash(ci * 3.7 + fr * 11.0) - fr * 0.012;
                    float hx = abs(fract(xx / cw) - 0.5) * cw;
                    float by = base + fr * 0.03;
                    float house = max(max(hx - cw * (0.3 + 0.2 * hash(ci + fr * 5.0)), by - hh - uv.y), uv.y - by - 0.012);
                    float3 stone = mix(float3(0.8, 0.66, 0.54), float3(0.9, 0.78, 0.64), hash(ci + fr)) * (1.0 - fr * 0.05);
                    c = mix(c, mix(stone * 0.8, stone, step(0.0, fract(xx / cw) - 0.5)), fillp(house, 1.5));
                    float2 wv = float2(fract(xx / 0.014) - 0.5, fract((uv.y - by) / 0.016) - 0.5);
                    float lit = step(fract(hash(floor(xx / 0.014) + floor(uv.y / 0.016) * 17.0 + fr) + t / 120.0), 0.22);
                    float win = step(abs(wv.x), 0.22) * step(abs(wv.y), 0.22);
                    c = mix(c, float3(1.0, 0.8, 0.46), win * lit * fillp(house + 0.006, 1.0) * 0.85);
                }
                // The Dome of the Rock: octagonal drum, tiled walls, gold dome, a crescent finial.
                float2 q = float2(x - 0.36, base - 0.06 - uv.y) / 1.3;
                float wall = sdBox(q - float2(0.0, 0.025), float2(0.07, 0.025));
                float drum = sdBox(q - float2(0.0, 0.06), float2(0.035, 0.012));
                float dome = max(sdEllipse(q - float2(0.0, 0.072), float2(0.036, 0.042)), -(q.y - 0.072));
                c = mix(c, float3(0.3, 0.2, 0.15), fillp(min(dome, min(wall, drum)) - 0.002, 1.5) * 0.7);
                c = mix(c, float3(0.84, 0.74, 0.62), fillp(sdBox(q - float2(0.0, -0.03), float2(0.1, 0.03)), 1.5));
                c = mix(c, float3(0.3, 0.45, 0.6), fillp(min(wall, drum), 1.5));
                c = mix(c, float3(0.78, 0.86, 0.9), fillp(abs(q.y - 0.04) - 0.003, 1.0) * fillp(wall, 1.0));
                c = mix(c, float3(0.98, 0.76, 0.22), fillp(dome, 1.5));
                c = mix(c, float3(1.0, 0.92, 0.6), fillp(sdEllipse(q - float2(-0.012, 0.095), float2(0.008, 0.014)), 3.0) * 0.6);
                c = mix(c, float3(0.94, 0.74, 0.3), fillp(sdSeg(q, float2(0.0, 0.112), float2(0.0, 0.13)) - 0.0018, 1.0));
                // Olive grove on the terraces in front.
                float g = H * 0.93 + 0.02 * sin(x * 5.0 + 1.0);
                c = mix(c, float3(0.55, 0.45, 0.36), fillp(g - uv.y, 2.0));
                c = palTree(c, float2(x - 0.12, g - uv.y + 0.01), 1.1, t);
                c = palTree(c, float2(x - 0.6, g - uv.y + 0.02), 0.85, t + 7.0);
                c = palTree(c, float2(x - 0.93, g - uv.y + 0.0), 1.2, t + 3.0);
                return c;
            }
            """;

    // Palestine: keffiyeh band, one big watermelon slice rocking round it.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.97, 0.96, 0.93), float3(0.12, 0.12, 0.12), fit(2.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.25);
                float r = 0.18 * sin(uT * TAU / 4.0), cr = cos(r), sr = sin(r);
                q = float2(cr * q.x + sr * q.y, -sr * q.x + cr * q.y);
                float2 m = q - float2(0.0, 0.7);
                float disc = max(sdCircle(m, 0.68), m.y);
                c = sPart(c, disc, k, float3(0.13, 0.48, 0.2));
                c = sCol(c, max(sdCircle(m, 0.55), m.y), k, float3(0.95, 0.96, 0.86));
                c = sCol(c, max(sdCircle(m, 0.47), m.y), k, float3(0.86, 0.15, 0.17));
                c = sCol(c, sdEllipse(float2(abs(m.x) - 0.2, m.y + 0.2), float2(0.06, 0.09)), k, float3(0.08, 0.05, 0.05));
                return c;
            }
            """;
}
