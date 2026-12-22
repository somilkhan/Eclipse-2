package io.github.somilkhan.instaeclipse2.ui.seekbar;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesD {

    private ScenesD() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 21: return JORDAN_RING;
            case 22: return PALESTINE_RING;
            case 23: return FRANCE_RING;
            case 24: return UK_RING;
            case 25: return ENGLAND_RING;
            case 26: return RUSSIA_RING;
            case 27: return INDIA_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 21: return JORDAN_CHAT;
            case 22: return PALESTINE_CHAT;
            case 23: return FRANCE_CHAT;
            case 24: return UK_CHAT;
            case 25: return ENGLAND_CHAT;
            case 26: return RUSSIA_CHAT;
            case 27: return INDIA_CHAT;
            default: return null;
        }
    }
    // Jordan: the band is Petra's rose sandstone with its swirling strata and a frieze of carved
    // Nabataean crow-steps; two camels with red-and-white shemagh saddle cloths walk round it.
    static final String JORDAN_RING = """
            float4 jorCamel(float4 c, float2 q) {
                // q: x forward, y up (towards the avatar), strokes. Feet on the band's inner edge.
                float s = sin(uT * TAU);
                float body = sdEllipse(q - float2(-0.05, 1.05), float2(0.74, 0.3));
                float hump = sdEllipse(q - float2(-0.14, 1.3), float2(0.4, 0.34));
                float d = smin(body, hump, 0.15);
                float neck = sdSeg(q, float2(0.55, 1.08), float2(0.9, 1.6)) - 0.14;
                float head = sdEllipse(q - float2(1.06, 1.64), float2(0.26, 0.13));
                d = smin(d, min(neck, head), 0.1);
                float l1 = sdSeg(q, float2(0.45, 1.0), float2(0.45 + 0.16 * s, 0.52));
                float l2 = sdSeg(q, float2(-0.5, 1.0), float2(-0.5 - 0.16 * s, 0.52));
                float l3 = sdSeg(q, float2(0.3, 1.0), float2(0.3 - 0.16 * s, 0.52));
                float l4 = sdSeg(q, float2(-0.62, 1.0), float2(-0.62 + 0.16 * s, 0.52));
                d = min(d, min(min(l1, l2), min(l3, l4)) - 0.08);
                d = min(d, sdSeg(q, float2(-0.76, 1.12), float2(-0.88, 0.8)) - 0.04);
                c = over(c, float3(0.18, 0.08, 0.05), fill(d - 0.13) * 0.9);
                float3 fur = mix(float3(0.62, 0.4, 0.22), float3(0.84, 0.62, 0.36), clamp(q.y - 0.8, 0.0, 1.0));
                c = over(c, fur, fill(d));
                // Saddle cloth: red-and-white shemagh checks with a fringe line.
                float2 sb = q - float2(-0.12, 1.12);
                float cloth = sdBox(sb, float2(0.26, 0.17));
                float chk = abs(step(0.5, fract(sb.x * 3.0)) - step(0.5, fract(sb.y * 3.0 + 0.25)));
                c = over(c, mix(float3(0.98, 0.95, 0.9), float3(0.78, 0.1, 0.12), chk), fill(cloth));
                c = over(c, float3(0.78, 0.1, 0.12), fill(abs(sb.y + 0.2) - 0.05) * step(abs(sb.x), 0.26));
                c = over(c, float3(0.1, 0.05, 0.03), fill(sdCircle(q - float2(1.12, 1.7), 0.06)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float id;
                float n = fit(1.5);
                float2 g = cells(p, n, 0.0, id);
                // Strata: wavy layers of rose, salmon and cream, a whole number of waves round.
                float st = sin(v * 5.0 + sin(a * TAU * floor(n / 5.0)) * 1.6);
                float3 rose = mix(float3(0.72, 0.33, 0.28), float3(0.9, 0.58, 0.45), 0.5 + 0.5 * st);
                rose = mix(rose, float3(0.96, 0.82, 0.64), smoothstep(0.8, 1.0, st) * 0.7);
                c = over(c, float3(0.25, 0.09, 0.07), fill(abs(v) - 0.62) * 0.9);
                c = over(c, rose, band(p));
                // Crow-steps: stepped merlons rising towards the photo, carved in shadow.
                float2 m = float2(abs(g.x), -v);
                float cs = min(sdBox(m - float2(0.0, -0.3), float2(0.5, 0.12)), sdBox(m - float2(0.0, -0.05), float2(0.3, 0.14)));
                cs = min(cs, sdBox(m - float2(0.0, 0.2), float2(0.12, 0.13)));
                c = over(c, float3(0.42, 0.15, 0.13), fill(cs) * band(p) * 0.85);
                // Two camels, one lap every 24 s.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float2 q = at(p, uT / 24.0 - fi * 3.4 / ringLen());
                    q.y = -q.y;
                    float sc = fi == 0.0 ? 1.3 : 1.1;
                    c = jorCamel(c, (q - float2(0.0, 0.5)) / sc + float2(0.0, 0.5));
                }
                return c;
            }
            """;

    // Jordan: Wadi Rum at sunset. Flat-topped red mesas, two dune ridges with sand blowing off
    // their crests, the Treasury carved into a rose cliff at the right, and once a loop a small
    // caravan walks the far ridge.
    static final String JORDAN_CHAT = """
            float3 jorTreasury(float3 c, float2 q) {
                // q: facade base centre, y up, width units.
                float3 lit = float3(0.93, 0.62, 0.5), dk = float3(0.45, 0.18, 0.16);
                c = mix(c, dk, fillp(sdBox(q - float2(0.0, 0.11), float2(0.075, 0.115)), 2.0) * 0.7);
                float lower = sdBox(q - float2(0.0, 0.04), float2(0.062, 0.04));
                float ped = max(sdBox(q - float2(0.0, 0.092), float2(0.05, 0.014)), (q.y - 0.08) * 0.9 + abs(q.x) * 0.5 - 0.026);
                float side = sdBox(float2(abs(q.x) - 0.048, q.y - 0.145), float2(0.016, 0.035));
                float thol = sdBox(q - float2(0.0, 0.145), float2(0.02, 0.035));
                float roof = max(abs(q.x) * 1.4 + (q.y - 0.2), -(q.y - 0.18));
                float f = min(min(lower, ped), min(min(side, thol), roof));
                c = mix(c, lit, fillp(f, 1.5));
                float col = abs(fract((q.x + 0.062) / 0.0207) - 0.5) * 0.0207;
                c = mix(c, dk * 1.2, fillp(col - 0.0025, 1.0) * fillp(lower, 1.0) * step(q.y, 0.07) * 0.8);
                c = mix(c, dk, fillp(sdBox(q - float2(0.0, 0.03), float2(0.009, 0.03)), 1.0) * 0.8);
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.36, 0.4, 0.52), float3(0.96, 0.66, 0.46), smoothstep(0.05, 0.72, y));
                // The low sun, breathing a little.
                float2 sp = float2(0.3, H * 0.69);
                float sd = length(uv - sp);
                c += float3(0.3, 0.16, 0.06) * exp(-sd * 5.0) * (0.85 + 0.15 * sin(t * TAU / 30.0));
                c = mix(c, float3(1.0, 0.88, 0.66), fillp(sd - 0.06, 3.0) * 0.9);
                // Mesas: flat tops, steep sides.
                float r = vnoise(float2(x * 40.0, 0.5)) * 0.008;
                float m = H * 0.73 - 0.1 * smoothstep(0.02, 0.07, x) * (1.0 - smoothstep(0.36, 0.42, x))
                        - 0.06 * smoothstep(0.52, 0.56, x) * (1.0 - smoothstep(0.7, 0.75, x)) - r;
                c = mix(c, mix(float3(0.62, 0.32, 0.3), float3(0.78, 0.42, 0.34), smoothstep(m, m + 0.12, uv.y)), fillp(m - uv.y, 2.0));
                // Far dune ridge and the caravan on it.
                float d1 = H * 0.79 + 0.025 * sin(x * 6.0 + 1.0) + 0.012 * sin(x * 13.0);
                float3 sand1 = float3(0.86, 0.5, 0.34);
                c = mix(c, sand1, fillp(d1 - uv.y, 2.0));
                float k = fract(t / 120.0);
                for (int i = 0; i < 3; i++) {
                    float cx = -0.15 + k * 1.3 - float(i) * 0.035;
                    float gy = H * 0.79 + 0.025 * sin(cx * 6.0 + 1.0) + 0.012 * sin(cx * 13.0);
                    float2 q = uv - float2(cx, gy);
                    float cam = min(sdEllipse(q - float2(0.0, -0.012), float2(0.011, 0.006)), sdSeg(q, float2(0.008, -0.013), float2(0.014, -0.02)) - 0.002);
                    cam = min(cam, abs(q.x) < 0.009 ? max(q.y - 0.0, -q.y - 0.012) * 1.0 + 0.0 * q.x : 1.0);
                    cam = min(cam, sdBox(float2(abs(abs(q.x) - 0.006), q.y + 0.004), float2(0.0012, 0.005)));
                    c = mix(c, float3(0.38, 0.17, 0.14), fillp(cam, 1.2) * 0.8);
                }
                // Near dune with a lit face and a shadow face, sand streaming off the crest.
                float d2 = H * 0.88 + 0.035 * sin(x * 4.0 - 2.0) + 0.015 * sin(x * 9.0 + 1.0);
                float slope = cos(x * 4.0 - 2.0) * 0.14 + cos(x * 9.0 + 1.0) * 0.135;
                float3 sand2 = mix(float3(0.95, 0.62, 0.4), float3(0.72, 0.36, 0.26), smoothstep(-0.05, 0.1, slope));
                c = mix(c, sand2, fillp(d2 - uv.y, 2.0));
                float drift = fbm(float2(x * 3.0 + sin(t * TAU / 120.0) * 2.0, (uv.y - d2) * 60.0));
                c = mix(c, float3(1.0, 0.8, 0.6), smoothstep(0.55, 0.8, drift) * fillp(abs(uv.y - d2 + 0.012) - 0.014, 10.0) * 0.35);
                // Rose cliff with the Treasury.
                float cl = 0.8 + 0.015 * sin(uv.y * 14.0) + 0.01 * vnoise(float2(0.5, uv.y * 30.0)) - 0.12 * smoothstep(H * 0.6, H * 0.56, uv.y) * 0.0;
                float top = H * 0.6 + (x - 0.8) * 0.25;
                float cliff = max(cl - x, top - uv.y);
                float3 rock = mix(float3(0.7, 0.32, 0.28), float3(0.82, 0.46, 0.38), 0.5 + 0.5 * sin(uv.y * 40.0 + sin(x * 20.0) * 2.0));
                c = mix(c, rock, fillp(cliff, 2.0));
                c = jorTreasury(c, float2(uv.x - 0.905, H * 0.9 - uv.y));
                return c;
            }
            """;

    // Palestine: the band is keffiyeh cloth, white with the black fishnet and bold edge lines; a
    // watermelon slice and an olive sprig travel round it together, the slice rocking gently.
    static final String PALESTINE_RING = """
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
    static final String PALESTINE_CHAT = """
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

    // France: the band is a wrought-iron balcony rail with paired scrolls; three gilded
    // fleurs-de-lis ride round it like railing finials, a slow glint passing over the gold.
    static final String FRANCE_RING = """
            float4 frLis(float4 c, float2 q, float gl) {
                // q: x forward, y up (towards the avatar), strokes. Foot on the band's inner edge.
                float2 m = float2(abs(q.x), q.y);
                float mid = max(sdCircle(m - float2(-0.3, 1.25), 0.5), sdCircle(m - float2(0.3, 1.25), 0.5));
                mid = max(mid, -(q.y - 0.7));
                float side = sdEllipse(rot(m - float2(0.42, 1.0), 0.55), float2(0.14, 0.36));
                side = min(side, sdCircle(m - float2(0.6, 0.72), 0.12));
                float bar = sdBox(q - float2(0.0, 0.7), float2(0.42, 0.08));
                float foot = max(sdCircle(m - float2(-0.12, 0.45), 0.22), sdCircle(m - float2(0.12, 0.45), 0.22));
                float d = min(min(mid, side), min(bar, foot));
                c = over(c, float3(0.12, 0.08, 0.04), fill(d - 0.13) * 0.9);
                float3 gold = mix(float3(0.72, 0.5, 0.18), float3(0.98, 0.82, 0.42), clamp(q.y * 0.5 + q.x * 0.2, 0.0, 1.0));
                gold = mix(gold, float3(1.0, 0.97, 0.85), gl);
                c = over(c, gold, fill(d));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                float id;
                float2 g = cells(p, fit(1.4), 0.0, id);
                // Iron: blue-black with a pewter rim so it reads on dark screens too.
                c = over(c, float3(0.62, 0.64, 0.68), fill(abs(v) - 0.6));
                c = over(c, float3(0.13, 0.14, 0.17), band(p));
                // A pair of C-scrolls back to back in every cell.
                float2 s = float2(abs(g.x) - 0.3, g.y);
                float sc = abs(length(s) - 0.24) - 0.055;
                sc = max(sc, -(s.x + 0.12));
                c = over(c, float3(0.5, 0.52, 0.58), fill(sc) * band(p));
                c = over(c, float3(0.5, 0.52, 0.58), fill(abs(abs(v) - 0.4) - 0.05));
                float glint = fract(uT / 6.0);
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float pos = uT / 24.0 + fi / 3.0;
                    float2 q = at(p, pos);
                    q.y = -q.y;
                    float sway = 0.08 * sin(uT * TAU / 3.0 + fi * 2.1);
                    q = rot(q - float2(0.0, 0.5), sway) + float2(0.0, 0.5);
                    float gl = smoothstep(0.25, 0.0, abs(q.x + q.y * 0.5 - (glint * 6.0 - 3.0))) * 0.8;
                    c = frLis(c, q * 0.7 + float2(0.0, 0.25), gl);
                }
                return c;
            }
            """;

    // France: Paris roofs at night. Blue zinc mansards with lit dormers and clay chimney pots
    // along the bottom, a lattice iron tower in the distance; once a minute it twinkles for a
    // few seconds with our own small lights.
    static final String FRANCE_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.12, 0.16, 0.27), float3(0.36, 0.38, 0.5), smoothstep(0.2, 0.85, y));
                c += float3(0.12, 0.08, 0.03) * smoothstep(0.65, 0.9, y);
                // Moon with a soft halo.
                float md = length(uv - float2(0.22, H * 0.16));
                c += float3(0.1, 0.11, 0.12) * exp(-md * 14.0);
                c = mix(c, float3(0.95, 0.93, 0.85), fillp(md - 0.035, 2.0));
                // The tower: curved legs, an arch between them, two platforms, a lattice of lighter lines.
                float2 q = float2(x - 0.72, H * 0.82 - uv.y);
                float h = clamp(q.y / 0.44, 0.0, 1.0);
                float w = 0.075 * (1.0 - h) * (1.0 - h) + 0.004;
                float tw = abs(q.x) - w;
                tw = max(tw, -q.y);
                tw = max(tw, q.y - 0.47);
                tw = max(tw, -sdEllipse(q - float2(0.0, -0.005), float2(0.042, 0.06)));
                float3 iron = float3(0.3, 0.3, 0.38);
                float lat = abs(fract((q.x + q.y) * 70.0) - 0.5) + abs(fract((q.x - q.y) * 70.0) - 0.5);
                iron += float3(0.08, 0.06, 0.03) * step(0.75, lat);
                c = mix(c, iron, fillp(tw, 1.5));
                float pl = min(abs(q.y - 0.06), abs(q.y - 0.17));
                c = mix(c, float3(0.42, 0.4, 0.42), fillp(max(pl - 0.003, abs(q.x) - w - 0.01), 1.0));
                // Twinkle: every 60 s for 6 s, small lights flicker over the iron.
                float on = smoothstep(0.0, 0.01, fract(t / 60.0)) * smoothstep(0.1, 0.08, fract(t / 60.0));
                float2 tc = floor(q * 260.0);
                float tk = step(0.93, hash2(tc + floor(t * 6.0)));
                c = mix(c, float3(1.0, 0.95, 0.8), tk * on * fillp(tw, 1.0));
                c += float3(0.3, 0.25, 0.15) * on * exp(-length(q - float2(0.0, 0.2)) * 9.0) * 0.4;
                // Roofs: limestone fronts, zinc mansards, dormers, chimney pots.
                float cw = 0.24;
                float ci = floor(x / cw);
                float lx = fract(x / cw) * cw;
                float rt = H * 0.84 - 0.03 * hash(ci * 2.3);
                float rh = 0.055;
                float ins = (uv.y - rt) / rh;
                float roof = max(max(abs(lx - cw * 0.5) - cw * 0.47 + (1.0 - clamp(ins, 0.0, 1.0)) * 0.018, rt - uv.y), uv.y - rt - rh);
                float wall = max(abs(lx - cw * 0.5) - cw * 0.49, rt + rh - uv.y);
                float3 stone = float3(0.44, 0.43, 0.46);
                c = mix(c, stone, fillp(wall, 1.5));
                float2 wv = float2(fract(lx / 0.04) - 0.5, fract((uv.y - rt - rh) / 0.05) - 0.5);
                float fw = step(abs(wv.x), 0.18) * step(abs(wv.y - 0.05), 0.3);
                float wl = step(fract(hash(floor(x / 0.04) * 1.3 + floor((uv.y - rt - rh) / 0.05) * 7.0) + t / 120.0), 0.16);
                c = mix(c, mix(float3(0.34, 0.35, 0.4), float3(1.0, 0.78, 0.46), wl), fw * fillp(wall + 0.01, 1.0) * (0.35 + 0.5 * wl));
                c = mix(c, float3(0.4, 0.46, 0.56), fillp(roof, 1.5));
                c = mix(c, float3(0.5, 0.56, 0.66), fillp(abs(uv.y - rt) - 0.002, 1.0) * fillp(roof - 0.002, 1.0));
                float dx = abs(fract(lx / 0.06) - 0.5) * 0.06;
                float dorm = max(max(dx - 0.009, rt + 0.018 - uv.y), uv.y - rt - 0.042);
                dorm = min(dorm, max(sdCircle(float2(dx, uv.y - rt - 0.018), 0.011), -dorm + 0.0));
                float dl = step(fract(hash(floor(x / 0.06) + 3.0) + t / 120.0), 0.35);
                c = mix(c, mix(float3(0.2, 0.22, 0.28), float3(1.0, 0.8, 0.5), dl), fillp(dorm, 1.2) * fillp(roof + 0.004, 1.0));
                float2 ch = float2(lx - cw * (0.18 + 0.6 * hash(ci * 5.1)), uv.y - rt);
                float stack = sdBox(ch + float2(0.0, 0.018), float2(0.016, 0.02));
                float pots = sdBox(float2(abs(fract(ch.x / 0.008) - 0.5) * 0.008, ch.y + 0.043), float2(0.0022, 0.006));
                pots = max(pots, abs(ch.x) - 0.014);
                c = mix(c, float3(0.6, 0.42, 0.34), fillp(min(stack, pots), 1.2));
                return c;
            }
            """;

    // UK: the band is a wet road with a dashed white line; a plain red double-decker drives
    // round it, lights on, while light rain falls across the ring.
    static final String UK_RING = """
            float4 ukBus(float4 c, float2 q) {
                // q: x forward, y up (towards the avatar), strokes. Wheels on the road.
                float bob = 0.03 * sin(uT * TAU * 2.0);
                float2 b = q - float2(0.0, 1.2 + bob);
                float body = sdBox(b, float2(1.75, 0.82)) - 0.12;
                c = over(c, float3(0.08, 0.04, 0.04), fill(body - 0.13) * 0.9);
                c = over(c, mix(float3(0.62, 0.05, 0.06), float3(0.86, 0.1, 0.1), clamp(b.y + 0.6, 0.0, 1.0)), fill(body));
                // Two rows of windows and a cream band between the decks.
                float wx = abs(fract((b.x + 1.75) / 0.6) - 0.5) * 0.6;
                float win = max(wx - 0.21, abs(abs(b.y - 0.02) - 0.4) - 0.17);
                win = max(win, abs(b.x) - 1.55);
                c = over(c, float3(0.16, 0.2, 0.26), fill(win));
                c = over(c, float3(0.95, 0.88, 0.7), fill(abs(b.y - 0.02) - 0.04) * step(abs(b.x), 1.7) * 0.8);
                // Headlamp and wheels.
                c = over(c, float3(1.0, 0.92, 0.55), fill(sdCircle(b - float2(1.72, -0.55), 0.13)));
                float wh = min(sdCircle(q - float2(1.05, 0.3), 0.34), sdCircle(q - float2(-1.1, 0.3), 0.34));
                c = over(c, float3(0.05), fill(wh));
                c = over(c, float3(0.6), fill(wh + 0.22));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                // Wet tarmac with a moving sheen and the dashed centre line.
                float n = fit(1.6);
                float sheen = 0.5 + 0.5 * sin((a * floor(n / 4.0) - uT / 6.0) * TAU);
                float3 road = mix(float3(0.17, 0.18, 0.2), float3(0.3, 0.32, 0.36), sheen * 0.6);
                c = over(c, float3(0.06), fill(abs(v) - 0.62));
                c = over(c, road, band(p));
                float id;
                float2 g = cells(p, n, 0.0, id);
                c = over(c, float3(0.92, 0.92, 0.88), fill(max(abs(g.x) - 0.4, abs(v) - 0.07)));
                // Rain: thin slanted streaks falling down the screen, only round the ring.
                float2 r = p / uW;
                float col = floor(r.x / 0.9 + r.y * 0.15);
                float fy = fract(r.y / 4.0 - uT / 2.0 + hash(col));
                float dx = abs(fract(r.x / 0.9 + r.y * 0.15) - 0.5) * 0.9;
                float drop = fill(dx - 0.05) * smoothstep(0.0, 0.1, fy) * step(fy, 0.32);
                float zone = smoothstep(-2.0, -1.4, v) * smoothstep(1.1, 0.7, v);
                float3 rc = uDark > 0.5 ? float3(0.7, 0.78, 0.9) : float3(0.35, 0.45, 0.6);
                c = over(c, rc, drop * zone * 0.4);
                float2 q = at(p, uT / 24.0);
                q.y = -q.y;
                c = ukBus(c, q * 0.95);
                return c;
            }
            """;

    // UK: a rainy evening street. Terraced houses with warm windows, a clock tower in the mist,
    // a red phone box under a street lamp, puddle reflections; a red bus passes once a loop.
    static final String UK_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.34, 0.38, 0.45), float3(0.55, 0.57, 0.6), smoothstep(0.0, 0.8, y));
                // Clock tower in the mist: shaft, lit clock face, belfry, spire.
                float2 q = float2(x - 0.24, H * 0.82 - uv.y);
                float tw = sdBox(q - float2(0.0, 0.2), float2(0.035, 0.2));
                tw = min(tw, sdBox(q - float2(0.0, 0.43), float2(0.042, 0.035)));
                tw = min(tw, max(abs(q.x) * 2.6 + (q.y - 0.56), 0.465 - q.y));
                tw = min(tw, sdBox(q - float2(0.0, 0.48), float2(0.03, 0.02)));
                c = mix(c, float3(0.42, 0.44, 0.5), fillp(tw, 1.5));
                float fc = sdCircle(q - float2(0.0, 0.43), 0.024);
                c = mix(c, float3(0.98, 0.88, 0.62), fillp(fc, 1.5) * 0.85);
                float hand = min(sdSeg(q, float2(0.0, 0.43), float2(0.0, 0.448)), sdSeg(q, float2(0.0, 0.43), float2(0.012, 0.43)));
                c = mix(c, float3(0.3, 0.26, 0.2), fillp(hand - 0.0015, 1.0) * fillp(fc, 1.0));
                // Terraced houses: pitched roofs, chimneys, warm windows.
                float cw = 0.16;
                float ci = floor(x / cw);
                float lx = (fract(x / cw) - 0.5) * cw;
                float top = H * 0.8;
                float hs = max(max(abs(lx) * 0.6 + top - 0.02 - uv.y, abs(lx) - cw * 0.5), 0.0 - 1.0);
                hs = min(hs, sdBox(float2(lx - 0.045, uv.y - top + 0.025), float2(0.01, 0.02)));
                c = mix(c, float3(0.36, 0.3, 0.3), fillp(hs, 1.5));
                float2 wv = float2(fract(lx / 0.05 + 0.5) - 0.5, fract((uv.y - top) / 0.06) - 0.5);
                float win = step(abs(wv.x), 0.2) * step(abs(wv.y), 0.25) * step(top + 0.02, uv.y) * step(uv.y, H * 0.92);
                float lit = step(fract(hash(floor(x / 0.05) + floor(uv.y / 0.06) * 9.0) + t / 120.0), 0.4);
                c = mix(c, mix(float3(0.25, 0.24, 0.27), float3(0.95, 0.75, 0.45), lit), win * 0.8);
                // Wet street with blurred reflections of the windows.
                float st = H * 0.93;
                float3 wet = mix(float3(0.24, 0.25, 0.28), float3(0.32, 0.31, 0.3), 0.5 + 0.5 * sin(x * 30.0 + sin(uv.y * 80.0 + t * TAU / 10.0) * 0.6));
                c = mix(c, wet, step(st, uv.y));
                // Red phone box under a lamp.
                float2 pb = float2(x - 0.82, st - uv.y);
                float box = sdBox(pb - float2(0.0, 0.065), float2(0.024, 0.065));
                box = min(box, sdEllipse(pb - float2(0.0, 0.13), float2(0.024, 0.008)));
                c = mix(c, float3(0.78, 0.12, 0.1), fillp(box, 1.5));
                float2 pg = float2(fract((pb.x + 0.018) / 0.012) - 0.5, fract(pb.y / 0.014) - 0.5);
                float glass = step(abs(pg.x), 0.3) * step(abs(pg.y), 0.3) * step(abs(pb.x), 0.017) * step(0.03, pb.y) * step(pb.y, 0.106);
                c = mix(c, float3(0.95, 0.85, 0.6), glass * 0.7);
                c = mix(c, float3(0.95, 0.92, 0.85), fillp(sdBox(pb - float2(0.0, 0.114), float2(0.016, 0.004)), 1.0) * 0.8);
                float2 lp = float2(x - 0.92, st - uv.y);
                c = mix(c, float3(0.2, 0.2, 0.22), fillp(sdBox(lp - float2(0.0, 0.1), float2(0.003, 0.1)), 1.0));
                c += float3(0.35, 0.28, 0.15) * exp(-length(lp - float2(0.0, 0.2)) * 18.0);
                c = mix(c, float3(1.0, 0.9, 0.65), fillp(sdCircle(lp - float2(0.0, 0.2), 0.008), 1.5));
                // The bus passes once a loop.
                float k = fract(t / 120.0);
                float2 bq = float2(x - (1.3 - k * 1.8), st + 0.005 - uv.y);
                float bus = sdBox(bq - float2(0.0, 0.06), float2(0.11, 0.055)) - 0.006;
                c = mix(c, float3(0.75, 0.1, 0.1), fillp(bus, 1.5));
                float bw = max(abs(fract(bq.x / 0.03) - 0.5) * 0.03 - 0.009, abs(abs(bq.y - 0.065) - 0.025) - 0.01);
                c = mix(c, float3(0.9, 0.78, 0.5), fillp(max(bw, abs(bq.x) - 0.1), 1.0) * 0.8);
                c = mix(c, float3(0.08), fillp(min(sdCircle(bq - float2(0.07, 0.006), 0.012), sdCircle(bq - float2(-0.07, 0.006), 0.012)), 1.0));
                // Rain: soft slanted streaks.
                float2 rr = float2(x + uv.y * 0.12, uv.y);
                float cl = floor(rr.x / 0.012);
                float fy = fract(rr.y / 0.25 - t / 2.0 + hash(cl));
                float rain = step(abs(fract(rr.x / 0.012) - 0.5), 0.08) * step(fy, 0.15) * step(0.6, hash(cl * 1.3));
                c = mix(c, float3(0.8, 0.85, 0.92), rain * 0.18);
                return c;
            }
            """;

    // England: the band is navy cloth with gold braid and red-and-white Tudor roses; a guard
    // in a scarlet tunic and tall bearskin cap marches round it, rifle at the shoulder.
    static final String ENGLAND_RING = """
            float4 enGuard(float4 c, float2 q) {
                // q: x forward, y up (towards the avatar), strokes. Feet on the band's inner edge.
                float s = sin(uT * TAU);
                float legs = min(sdSeg(q, float2(0.0, 0.95), float2(0.3 * s, 0.6)), sdSeg(q, float2(0.0, 0.95), float2(-0.3 * s, 0.6))) - 0.15;
                float tunic = sdBox(q - float2(0.0, 1.2), float2(0.3, 0.25)) - 0.08;
                float head = sdCircle(q - float2(0.1, 1.55), 0.18);
                float cap = sdEllipse(q - float2(0.0, 1.82), float2(0.4, 0.36));
                float gun = sdSeg(q, float2(0.4, 1.0), float2(0.44, 2.05)) - 0.06;
                float d = min(min(legs, tunic), min(min(head, cap), gun));
                c = over(c, float3(0.04, 0.03, 0.04), fill(d - 0.13) * 0.9);
                c = over(c, float3(0.1, 0.11, 0.17), fill(legs));
                c = over(c, mix(float3(0.7, 0.06, 0.08), float3(0.92, 0.14, 0.14), clamp(q.x * 2.0 + 0.5, 0.0, 1.0)), fill(tunic));
                c = over(c, float3(0.97, 0.96, 0.94), fill(abs(q.y - 1.0) - 0.06) * fill(tunic));
                c = over(c, float3(0.93, 0.74, 0.6), fill(head));
                c = over(c, float3(0.07, 0.07, 0.08), fill(cap));
                c = over(c, float3(0.4, 0.4, 0.46), fill(abs(cap + 0.05) - 0.03) * step(0.0, q.x + q.y - 2.0) * 0.8);
                c = over(c, float3(0.3, 0.26, 0.22), fill(gun));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                c = over(c, float3(0.05, 0.05, 0.09), fill(abs(v) - 0.62));
                c = over(c, float3(0.1, 0.14, 0.32), band(p));
                c = over(c, float3(0.9, 0.72, 0.3), fill(abs(abs(v) - 0.45) - 0.06));
                // Tudor roses: five red petals, five white, a gold heart.
                float id;
                float2 g = cells(p, fit(2.2), 0.0, id);
                float a = atan(g.y, g.x);
                float r = length(g);
                float pet = r - 0.4 * (0.82 + 0.18 * cos(a * 5.0));
                float inn = r - 0.24 * (0.8 + 0.2 * cos(a * 5.0 + PI));
                c = over(c, float3(0.06, 0.04, 0.06), fill(pet - 0.08) * 0.7);
                c = over(c, float3(0.82, 0.1, 0.14), fill(pet));
                c = over(c, float3(0.98, 0.96, 0.92), fill(inn));
                c = over(c, float3(0.95, 0.75, 0.25), fill(r - 0.08));
                for (int i = 0; i < 2; i++) {
                    float2 q = at(p, uT / 24.0 - float(i) * 1.6 / ringLen());
                    q.y = -q.y;
                    c = enGuard(c, q);
                }
                return c;
            }
            """;

    // England: a palace forecourt on a soft grey day. Pale stone front with a columned centre,
    // black railings with gilded tips, a sentry box with its guard; once a loop a mounted guard
    // rides slowly past behind the railings.
    static final String ENGLAND_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.62, 0.7, 0.8), float3(0.86, 0.86, 0.84), smoothstep(0.0, 0.75, y));
                float cl = fbm(float2(x * 2.0 + sin(t * TAU / 120.0) * 0.4, uv.y * 3.0));
                c = mix(c, float3(0.93, 0.93, 0.92), smoothstep(0.5, 0.8, cl) * (1.0 - y) * 0.6);
                // Palace front: long stone block, rows of windows, a columned centre, balustrade.
                float top = H * 0.7;
                float pf = max(top - uv.y, -1.0);
                float cx = abs(x - 0.5);
                float centre = max(cx - 0.14, top - 0.03 - uv.y);
                float ped = max(cx * 0.35 + top - 0.06 - uv.y, cx - 0.12);
                float bld = min(pf, min(centre, ped));
                c = mix(c, float3(0.82, 0.8, 0.74), fillp(bld, 1.5));
                c = mix(c, float3(0.72, 0.7, 0.65), fillp(abs(uv.y - top - 0.008) - 0.003, 1.0) * step(top, uv.y));
                float2 wv = float2(fract(x / 0.034) - 0.5, fract((uv.y - top) / 0.05) - 0.5);
                float win = step(abs(wv.x), 0.2) * step(abs(wv.y), 0.26) * step(top + 0.025, uv.y);
                c = mix(c, float3(0.52, 0.54, 0.58), win * step(0.15, cx) * 0.8);
                float colm = step(abs(fract(x / 0.02) - 0.5), 0.22) * step(cx, 0.12) * step(top + 0.005, uv.y);
                c = mix(c, float3(0.64, 0.62, 0.58), colm * 0.7);
                // Forecourt.
                float fy = H * 0.86;
                c = mix(c, float3(0.78, 0.74, 0.66), step(fy, uv.y));
                // Mounted guard riding past once a loop, behind the railings.
                float k = fract(t / 120.0);
                float2 hq = float2(x - (-0.2 + k * 1.4), fy + 0.005 - uv.y);
                float gait = sin(t * TAU / 1.5);
                float horse = sdEllipse(hq - float2(0.0, 0.06), float2(0.045, 0.022));
                horse = min(horse, sdSeg(hq, float2(0.035, 0.07), float2(0.055, 0.1)) - 0.009);
                horse = min(horse, sdEllipse(hq - float2(0.064, 0.098), float2(0.016, 0.008)));
                horse = min(horse, sdSeg(hq, float2(0.03, 0.05), float2(0.03 + 0.008 * gait, 0.0)) - 0.004);
                horse = min(horse, sdSeg(hq, float2(-0.03, 0.05), float2(-0.03 - 0.008 * gait, 0.0)) - 0.004);
                horse = min(horse, sdSeg(hq, float2(-0.045, 0.07), float2(-0.058, 0.04)) - 0.004);
                c = mix(c, float3(0.16, 0.12, 0.1), fillp(horse, 1.5));
                float rider = sdBox(hq - float2(0.0, 0.098), float2(0.01, 0.018)) - 0.003;
                c = mix(c, float3(0.75, 0.12, 0.12), fillp(rider, 1.2));
                c = mix(c, float3(0.85, 0.85, 0.82), fillp(sdCircle(hq - float2(0.0, 0.124), 0.008), 1.2));
                // Railings with gilded spear tips, stone piers every so often.
                float ry = H * 0.8;
                float bx = abs(fract(x / 0.018) - 0.5) * 0.018;
                float bar = max(bx - 0.0018, abs(uv.y - (ry + fy) * 0.5) - (fy - ry) * 0.5);
                c = mix(c, float3(0.1, 0.1, 0.12), fillp(bar, 1.0));
                float tip = max(bx * 1.6 + (ry - uv.y) * 0.6 - 0.002, uv.y - ry - 0.004);
                tip = max(tip, ry - 0.012 - uv.y);
                c = mix(c, float3(0.86, 0.68, 0.28), fillp(tip, 1.0));
                c = mix(c, float3(0.1, 0.1, 0.12), fillp(min(abs(uv.y - ry - 0.012), abs(uv.y - fy + 0.012)) - 0.002, 1.0));
                float px = abs(fract(x / 0.33 + 0.5) - 0.5) * 0.33;
                float pier = max(px - 0.018, ry - 0.03 - uv.y);
                c = mix(c, float3(0.8, 0.77, 0.7), fillp(max(pier, uv.y - fy), 1.5));
                c = mix(c, float3(0.86, 0.68, 0.28), fillp(sdCircle(float2(px, uv.y - ry + 0.042), 0.01), 1.2));
                // Sentry box with its guard.
                float2 sb = float2(x - 0.12, H * 0.95 - uv.y);
                float box = min(sdBox(sb - float2(0.0, 0.06), float2(0.028, 0.06)), max(abs(sb.x) * 0.5 + sb.y - 0.135, 0.12 - sb.y));
                c = mix(c, float3(0.2, 0.2, 0.24), fillp(box, 1.5));
                c = mix(c, float3(0.12, 0.12, 0.14), fillp(sdBox(sb - float2(0.0, 0.055), float2(0.02, 0.05)), 1.0));
                c = mix(c, float3(0.82, 0.14, 0.14), fillp(sdBox(sb - float2(0.0, 0.05), float2(0.009, 0.016)), 1.0));
                c = mix(c, float3(0.08, 0.08, 0.1), fillp(min(sdEllipse(sb - float2(0.0, 0.085), float2(0.01, 0.016)), sdBox(sb - float2(0.0, 0.018), float2(0.007, 0.016))), 1.0));
                return c;
            }
            """;

    // Russia: the band is khokhloma lacquer, black with gold curling grass and red berries;
    // three nesting matryoshka dolls, big to small, rock round it one after another.
    static final String RUSSIA_RING = """
            float4 ruDoll(float4 c, float2 q, float k) {
                // q: x forward, y up (towards the avatar), strokes. Base on the band's inner edge.
                float body = sdEllipse(q - float2(0.0, 0.95), float2(0.55, 0.48));
                float head = sdCircle(q - float2(0.0, 1.62), 0.4);
                float d = smin(body, head, 0.22);
                c = over(c, float3(0.1, 0.03, 0.02), fill(d - 0.13) * 0.9);
                float3 red = mix(float3(0.82, 0.1, 0.08), float3(0.12, 0.42, 0.28), k);
                c = over(c, red, fill(d));
                // Face, hair line, apron flower.
                c = over(c, float3(0.98, 0.88, 0.76), fill(sdCircle(q - float2(0.0, 1.6), 0.25)));
                c = over(c, float3(0.95, 0.4, 0.38), fill(sdCircle(float2(abs(q.x) - 0.12, q.y - 1.52), 0.05)) * 0.8);
                c = over(c, float3(0.15, 0.08, 0.05), fill(sdCircle(float2(abs(q.x) - 0.08, q.y - 1.64), 0.035)));
                c = over(c, float3(0.98, 0.86, 0.6), fill(sdEllipse(q - float2(0.0, 0.88), float2(0.3, 0.34))));
                float fa = atan(q.y - 0.9, q.x);
                float fl = length(q - float2(0.0, 0.9)) - 0.17 * (0.75 + 0.25 * cos(fa * 5.0));
                c = over(c, float3(0.86, 0.14, 0.12), fill(fl));
                c = over(c, float3(0.95, 0.72, 0.2), fill(sdCircle(q - float2(0.0, 0.9), 0.06)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                c = over(c, float3(0.72, 0.52, 0.2), fill(abs(v) - 0.62));
                c = over(c, float3(0.06, 0.05, 0.05), band(p));
                // Khokhloma: a gold vine waving along the band with curls, red berries in the bends.
                float id;
                float2 g = cells(p, fit(1.8), 0.0, id);
                float L = ringLen() / fit(1.8);
                float wave = 0.2 * sin(g.x / L * TAU);
                c = over(c, float3(0.92, 0.7, 0.24), fill(abs(v - wave) - 0.06));
                float2 cu = float2(g.x - L * 0.25, v + 0.12);
                float curl = abs(length(cu) - 0.14) - 0.04;
                curl = max(curl, -cu.x - 0.02);
                c = over(c, float3(0.92, 0.7, 0.24), fill(curl));
                float2 bq = float2(g.x + L * 0.25, v - 0.18);
                float be = min(sdCircle(bq, 0.13), sdCircle(bq - float2(0.16, 0.06), 0.1));
                c = over(c, float3(0.85, 0.1, 0.08), fill(be));
                c = over(c, float3(1.0, 0.7, 0.6), fill(sdCircle(bq - float2(-0.04, 0.04), 0.035)) * 0.8);
                // Dolls rock side to side as they go, one lap every 24 s.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float sc = 1.1 - fi * 0.22;
                    float2 q = at(p, uT / 24.0 - (fi * 1.55 + fi * fi * 0.1) / ringLen());
                    q.y = -q.y;
                    float rk = 0.18 * sin(uT * TAU / 1.5 + fi * 1.3);
                    q = rot(q - float2(0.0, 0.5), rk) / sc;
                    c = ruDoll(c, q + float2(0.0, 0.5), fi == 1.0 ? 1.0 : 0.0);
                }
                return c;
            }
            """;

    // Russia: a winter evening. Onion domes, gold, green and striped, stand over a snowy town at
    // the bottom, birches at the edge, slow snow falling and window light on the snow.
    static final String RUSSIA_CHAT = """
            float ruOnion(float2 q, float r) {
                // Onion bulb with a drawn-out tip, base at q.y = 0, y up.
                float b = sdCircle(q - float2(0.0, r), r);
                float tip = abs(q.x) - r * 0.95 * clamp(1.0 - (q.y - r) / (r * 1.5), 0.0, 1.0) * smoothstep(r * 3.0, r, q.y);
                tip = max(tip, r - q.y);
                return min(b, max(tip, q.y - r * 2.6));
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.3, 0.38, 0.52), float3(0.92, 0.78, 0.66), smoothstep(0.2, 0.85, y));
                // Snowy roofs and the church: drums with onion domes.
                float gy = H * 0.86;
                float town = gy - 0.03 - 0.02 * step(0.5, fract(x * 7.0)) - uv.y;
                c = mix(c, float3(0.5, 0.48, 0.55), fillp(town, 1.5));
                float3 cols = float3(0.0);
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float cx = 0.5 + fi * 0.14 - (fi == 3.0 ? 0.28 : 0.0);
                    float h = fi == 3.0 ? 0.24 : 0.11 + 0.035 * fi;
                    float r = fi == 3.0 ? 0.06 : 0.044;
                    float2 q = float2(x - cx, gy - h - uv.y);
                    float drum = sdBox(float2(q.x, q.y + h * 0.5), float2(r * 0.8, h * 0.5));
                    c = mix(c, float3(0.86, 0.82, 0.78), fillp(drum, 1.5));
                    float2 wq = float2(fract(q.x / (r * 0.5)) - 0.5, q.y + h * 0.3);
                    c = mix(c, float3(0.98, 0.8, 0.5), step(abs(wq.x), 0.18) * step(abs(wq.y), h * 0.12) * fillp(drum + 0.004, 1.0) * 0.8);
                    float on = ruOnion(q, r);
                    float3 dc = fi == 3.0 ? float3(0.92, 0.72, 0.3) : (fi == 1.0 ? float3(0.2, 0.5, 0.45) : float3(0.3, 0.42, 0.7));
                    dc = mix(dc, float3(0.95, 0.95, 0.92), fi == 0.0 ? step(0.5, fract((q.x + q.y) * 40.0)) * 0.8 : 0.0);
                    c = mix(c, dc * (0.85 + 0.3 * smoothstep(r, -r, q.x)), fillp(on, 1.5));
                    c = mix(c, float3(0.95, 0.97, 1.0), fillp(max(on, r * 1.15 - q.y), 1.0) * 0.6);
                    c = mix(c, float3(0.9, 0.72, 0.32), fillp(sdSeg(q, float2(0.0, r * 2.4), float2(0.0, r * 3.3)) - 0.0018, 1.0));
                }
                // Snow ground with soft drifts and warm window light.
                float sg = gy + 0.012 * sin(x * 9.0);
                c = mix(c, float3(0.93, 0.94, 0.98), fillp(sg - uv.y, 2.0));
                c = mix(c, float3(0.78, 0.82, 0.92), smoothstep(0.0, 0.08, uv.y - sg) * 0.4 * step(sg, uv.y));
                c += float3(0.12, 0.08, 0.0) * exp(-length((uv - float2(0.74, sg + 0.02)) * float2(4.0, 12.0))) * step(sg, uv.y);
                // Birches at the left edge, white with black marks.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float bx = 0.05 + fi * 0.09;
                    float w = 0.02 - fi * 0.005;
                    float tr = abs(x - bx - 0.008 * sin(uv.y * 6.0 + fi)) - w;
                    tr = max(tr, H * (0.62 + fi * 0.1) - uv.y);
                    float mk = step(0.8, hash(floor(uv.y / 0.01) + fi * 50.0)) * step(abs(x - bx - w * 0.3), w * 0.6);
                    c = mix(c, mix(float3(0.92, 0.9, 0.86), float3(0.15, 0.14, 0.14), mk), fillp(tr, 1.5));
                }
                // Slow snow: one layer of flakes on a grid, each drifting side to side.
                float2 s = float2(x * 14.0, uv.y * 14.0 - t / 120.0 * 28.0);
                float2 si = floor(s);
                float2 sf = fract(s) - 0.5;
                float hs = hash2(float2(si.x, mod(si.y, 28.0)));
                sf.x += 0.25 * sin(t * TAU / 10.0 + hs * 6.0);
                float flake = smoothstep(0.08, 0.03, length(sf + float2(hs - 0.5, 0.0) * 0.4)) * step(0.5, hs);
                c = mix(c, float3(1.0), flake * 0.35);
                return c;
            }
            """;

    // India: the band is a marigold garland, orange and yellow blooms with a leaf now and then;
    // three clay diyas ride round it, their flames bending as they move.
    static final String INDIA_RING = """
            float4 inDiya(float4 c, float2 q, float ph) {
                // q: x forward, y up (towards the avatar), strokes. Bowl on the band's inner edge.
                float bowl = max(sdEllipse(q - float2(0.0, 1.0), float2(0.55, 0.5)), q.y - 1.0);
                float spout = sdEllipse(q - float2(0.5, 1.0), float2(0.28, 0.11));
                float d = min(bowl, spout);
                float fl = sin(uT * TAU * 2.0 + ph) * 0.06;
                float2 f = q - float2(0.58, 1.28);
                float flame = smin(sdCircle(f, 0.2), sdSeg(f, float2(0.0, 0.0), float2(-0.14 + fl, 0.5)) - 0.03, 0.18);
                c = over(c, float3(0.2, 0.08, 0.03), fill(min(d, flame) - 0.13) * 0.9);
                c = over(c, mix(float3(0.58, 0.24, 0.12), float3(0.8, 0.4, 0.2), clamp(q.y - 0.5, 0.0, 1.0)), fill(d));
                c = over(c, float3(0.98, 0.9, 0.7), fill(sdCircle(float2(abs(fract(q.x / 0.28) - 0.5) * 0.28, q.y - 0.78), 0.05)) * fill(bowl + 0.08));
                c = over(c, float3(0.95, 0.72, 0.3), fill(abs(q.y - 0.98) - 0.05) * fill(d));
                c = over(c, float3(1.0, 0.62, 0.14), fill(flame));
                c = over(c, float3(1.0, 0.95, 0.7), fill(sdCircle(f - float2(-0.02, 0.04), 0.07)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                float id;
                float n = fit(0.95);
                float2 g = cells(p, n, 0.0, id);
                c = over(c, float3(0.34, 0.12, 0.02), fill(abs(v) - 0.62));
                // Ruffled blooms: petals as a wavy edge, darker heart, alternating colours.
                float a = atan(g.y, g.x);
                float r = length(g);
                float edge = r - 0.56 * (0.88 + 0.12 * sin(a * 9.0 + id));
                float3 col = mod(id, 2.0) < 1.0 ? float3(1.0, 0.55, 0.08) : float3(1.0, 0.78, 0.16);
                col *= 0.82 + 0.18 * sin(r * 30.0);
                // A leaf every 7th bloom.
                if (mod(id, 7.0) == 3.0) {
                    edge = sdEllipse(rot(g, 0.5), float2(0.55, 0.22));
                    col = float3(0.2, 0.5, 0.22);
                }
                c = over(c, float3(0.4, 0.14, 0.02), fill(edge - 0.06) * 0.8);
                c = over(c, col, fill(edge));
                c = over(c, float3(0.75, 0.32, 0.04), fill(r - 0.14) * step(mod(id, 7.0), 2.5 + step(3.5, mod(id, 7.0)) * 9.0));
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 q = at(p, uT / 24.0 + fi / 3.0);
                    q.y = -q.y;
                    c = inDiya(c, (q - float2(0.0, 0.5)) / 1.2 + float2(0.0, 0.5), fi * 2.0);
                }
                return c;
            }
            """;

    // India: evening aarti on the river. Temple spires and ghat steps at the top against a warm
    // sky, dark water below with a long glow, and leaf-boat diyas with marigolds drifting
    // slowly downstream, each with its trembling reflection.
    static final String INDIA_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float hz = H * 0.26;
                // Sky: deep blue at the top to marigold at the horizon.
                float3 c = mix(float3(0.16, 0.22, 0.36), float3(0.98, 0.62, 0.3), smoothstep(0.0, hz, uv.y));
                // Ghat: temple spires with an amalaka and kalash, steps to the water.
                float gt = hz - 0.03;
                float tem = 1.0;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float cx = 0.18 + fi * 0.32 + 0.04 * hash(fi);
                    float th = 0.12 + 0.05 * hash(fi * 3.0);
                    float2 q = float2(x - cx, gt - uv.y);
                    float hh = clamp(q.y / th, 0.0, 1.0);
                    float w = 0.04 * sqrt(max(1.0 - hh * hh, 0.0)) + 0.004;
                    float s = max(max(abs(q.x) - w, -q.y), q.y - th);
                    s = min(s, sdEllipse(q - float2(0.0, th), float2(0.014, 0.006)));
                    s = min(s, sdCircle(q - float2(0.0, th + 0.014), 0.006));
                    s = min(s, sdBox(q - float2(0.0, 0.02), float2(0.055, 0.02)));
                    tem = min(tem, s);
                }
                c = mix(c, float3(0.34, 0.2, 0.18), fillp(tem, 1.5));
                float steps = step(gt, uv.y) * step(uv.y, hz);
                c = mix(c, mix(float3(0.5, 0.32, 0.24), float3(0.62, 0.4, 0.28), step(0.5, fract((uv.y - gt) / 0.008))), steps);
                // Lamps lit along the ghat.
                float lx = abs(fract(x / 0.05) - 0.5) * 0.05;
                c = mix(c, float3(1.0, 0.85, 0.5), fillp(length(float2(lx, uv.y - gt + 0.004)) - 0.003, 1.5));
                // Water: dark teal, the sky's glow in a long column, slow ripples.
                if (uv.y > hz) {
                    float d = uv.y - hz;
                    float3 w = mix(float3(0.22, 0.24, 0.3), float3(0.08, 0.16, 0.2), smoothstep(0.0, 0.6, d));
                    float rp = fbm(float2(x * 4.0 + sin(t * TAU / 60.0) * 0.5, d * 40.0 / (0.3 + d)));
                    w += float3(0.5, 0.26, 0.1) * exp(-d * 6.0) * (0.6 + 0.4 * rp);
                    w += float3(0.05, 0.06, 0.06) * smoothstep(0.55, 0.75, rp);
                    c = w;
                    // Leaf-boat diyas drifting left to right, one pass per 120 s, nearer ones bigger.
                    for (int i = 0; i < 5; i++) {
                        float fi = float(i);
                        float dy = 0.15 + fi * 0.35 + 0.1 * hash(fi * 7.0);
                        float sc = 0.9 + dy * 0.5;
                        float px = fract(hash(fi * 3.3) + t / 120.0) * 1.4 - 0.2;
                        float2 q = (float2(x - px, uv.y - hz - dy)) / sc;
                        q.y += 0.002 * sin(t * TAU / 5.0 + fi);
                        float rf = exp(-abs(q.x) * 120.0) * step(0.0, q.y) * exp(-q.y * 14.0) * (0.6 + 0.4 * sin(q.y * 300.0 - t * TAU / 2.0));
                        c += float3(0.6, 0.35, 0.1) * rf * 0.6;
                        float leaf = max(sdEllipse(q - float2(0.0, 0.0), float2(0.05, 0.018)), -q.y - 0.006);
                        c = mix(c, float3(0.2, 0.36, 0.18), fillp(leaf, 1.5));
                        c = mix(c, float3(1.0, 0.6, 0.1), fillp(sdCircle(q - float2(-0.026, -0.01), 0.01), 1.2));
                        c = mix(c, float3(1.0, 0.78, 0.2), fillp(sdCircle(q - float2(0.026, -0.01), 0.009), 1.2));
                        c = mix(c, float3(0.7, 0.34, 0.18), fillp(max(sdEllipse(q - float2(0.0, -0.01), float2(0.014, 0.008)), q.y + 0.01), 1.2));
                        float2 fq = q - float2(0.0, -0.024);
                        float fl = smin(sdCircle(fq, 0.004), sdSeg(fq, float2(0.0), float2(0.0, -0.012)) - 0.001, 0.004);
                        c = mix(c, float3(1.0, 0.85, 0.45), fillp(fl, 1.2));
                        c += float3(0.3, 0.16, 0.04) * exp(-length(fq) * 60.0) * 0.5;
                    }
                }
                return c;
            }
            """;
}
