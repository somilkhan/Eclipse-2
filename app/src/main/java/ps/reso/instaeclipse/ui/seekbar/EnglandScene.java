package ps.reso.instaeclipse.ui.seekbar;

/**
 * England: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/england.md
 */
final class EnglandScene {

    private EnglandScene() {}

    // England: the band is navy cloth with gold braid and red-and-white Tudor roses; a guard
    // in a scarlet tunic and tall bearskin cap marches round it, rifle at the shoulder.
    static final String RING = """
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
    static final String CHAT = """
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

    // England: navy and gold band, one Queen's Guard in a red tunic and a tall black bearskin.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.1, 0.14, 0.34), float3(0.9, 0.72, 0.3), fit(3.0));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU);
                float legs = min(sdSeg(q, float2(-0.1, 0.45), float2(-0.1 - 0.1 * s, 0.2)),
                        sdSeg(q, float2(0.1, 0.45), float2(0.1 + 0.1 * s, 0.2))) - 0.09;
                float tunic = sdBox(q - float2(0.0, 0.66), float2(0.25, 0.22)) - 0.05;
                float gun = sdSeg(q, float2(0.28, 0.6), float2(0.28, 1.25)) - 0.06;
                float head = sdCircle(q - float2(0.05, 1.0), 0.17);
                float cap = sdEllipse(q - float2(-0.02, 1.3), float2(0.22, 0.28));
                c = sInk(c, min(min(legs, min(tunic, gun)), min(head, cap)), k);
                c = sCol(c, legs, k, float3(0.22, 0.24, 0.34));
                c = sCol(c, gun, k, float3(0.7, 0.72, 0.76));
                c = sCol(c, tunic, k, float3(0.9, 0.1, 0.12));
                c = sCol(c, max(tunic, abs(q.y - 0.55) - 0.06), k, float3(0.97, 0.96, 0.94));
                c = sCol(c, head, k, float3(0.95, 0.76, 0.62));
                c = sCol(c, cap, k, float3(0.07, 0.07, 0.08));
                return c;
            }
            """;
}
