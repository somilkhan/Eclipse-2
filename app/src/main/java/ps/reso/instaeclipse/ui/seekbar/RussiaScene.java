package ps.reso.instaeclipse.ui.seekbar;

/**
 * Russia: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/russia.md
 */
final class RussiaScene {

    private RussiaScene() {}

    // Russia: the band is khokhloma lacquer, black with gold curling grass and red berries;
    // three nesting matryoshka dolls, big to small, rock round it one after another.
    static final String RING = """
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
    static final String CHAT = """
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

    // Russia: black and gold khokhloma band, one big red matryoshka rocking round it.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.08, 0.06, 0.05), float3(0.92, 0.7, 0.24), fit(3.0));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.22);
                float r = 0.2 * sin(uT * TAU / 2.0), cr = cos(r), sr = sin(r);
                q = float2(cr * q.x + sr * q.y, -sr * q.x + cr * q.y);
                float d = smin(sdEllipse(q - float2(0.0, 0.38), float2(0.42, 0.4)), sdCircle(q - float2(0.0, 0.88), 0.28), 0.1);
                c = sPart(c, d, k, float3(0.84, 0.12, 0.1));
                c = sCol(c, sdEllipse(q - float2(0.0, 0.32), float2(0.24, 0.24)), k, float3(0.98, 0.84, 0.5));
                c = sCol(c, sdCircle(q - float2(0.0, 0.88), 0.17), k, float3(0.98, 0.88, 0.76));
                return c;
            }
            """;
}
