package ps.reso.instaeclipse.ui.seekbar;

/**
 * France: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/france.md
 */
final class FranceScene {

    private FranceScene() {}

    // France: the band is a wrought-iron balcony rail with paired scrolls; three gilded
    // fleurs-de-lis ride round it like railing finials, a slow glint passing over the gold.
    static final String RING = """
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
    static final String CHAT = """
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

    // France: iron rail band, one big gilded fleur-de-lis riding round it.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.16, 0.17, 0.21), float3(0.5, 0.52, 0.58), fit(3.0));
                float k = 2.6;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.05 * sin(uT * TAU / 3.0);
                float2 s = float2(abs(q.x), q.y);
                float d = min(sdEllipse(q - float2(0.0, 0.88), float2(0.17, 0.46)),
                        max(sdCircle(s - float2(0.3, 0.74), 0.27), -sdCircle(s - float2(0.47, 0.9), 0.24)));
                d = min(d, sdBox(q - float2(0.0, 0.52), float2(0.4, 0.08)));
                d = min(d, sdEllipse(q - float2(0.0, 0.3), float2(0.13, 0.13)));
                float gl = fract(uT / 4.0);
                float3 gold = mix(float3(0.85, 0.64, 0.26), float3(1.0, 0.92, 0.65), exp(-pow((q.x + q.y - 3.0 * gl * 2.0 + 1.0) * 3.0, 2.0)));
                c = sPart(c, d, k, gold);
                return c;
            }
            """;
}
