package ps.reso.instaeclipse.ui.seekbar;

/**
 * India: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/india.md
 */
final class IndiaScene {

    private IndiaScene() {}

    // India: the band is a marigold garland, orange and yellow blooms with a leaf now and then;
    // three clay diyas ride round it, their flames bending as they move.
    static final String RING = """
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
    static final String CHAT = """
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

    // India: marigold garland band, one big clay diya with a flame bending as it rides.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(1.0, 0.55, 0.08), float3(1.0, 0.78, 0.16), fit(2.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float bowl = max(sdEllipse(q - float2(-0.05, 0.62), float2(0.5, 0.42)), q.y - 0.62);
                bowl = smin(bowl, sdSeg(q, float2(0.2, 0.55), float2(0.6, 0.66)) - 0.08, 0.08);
                float w = 0.08 * sin(uT * TAU * 2.0);
                float2 f = q - float2(0.52, 0.7);
                f.x += f.y * f.y * (0.35 + w * 2.0);
                float flame = sdEllipse(f - float2(0.0, 0.34), float2(0.2, 0.34 + w));
                c = sInk(c, min(bowl, flame), k);
                c = sCol(c, bowl, k, float3(0.72, 0.34, 0.16));
                c = sCol(c, max(bowl, abs(q.y - 0.5) - 0.05), k, float3(0.95, 0.72, 0.3));
                c = sCol(c, flame, k, float3(1.0, 0.78, 0.18));
                c = sCol(c, sdEllipse(f - float2(0.0, 0.26), float2(0.09, 0.16)), k, float3(1.0, 0.95, 0.7));
                return c;
            }
            """;
}
