package ps.reso.instaeclipse.ui.seekbar;

/**
 * Jordan: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/jordan.md
 */
final class JordanScene {

    private JordanScene() {}

    // Jordan: the band is Petra's rose sandstone with its swirling strata and a frieze of carved
    // Nabataean crow-steps; two camels with red-and-white shemagh saddle cloths walk round it.
    static final String RING = """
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
    static final String CHAT = """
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

    // Jordan: one big camel on a rose sandstone band.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.86, 0.5, 0.4), float3(0.72, 0.36, 0.3), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU * 0.5);
                float d = smin(sdEllipse(q - float2(-0.05, 0.62), float2(0.62, 0.26)),
                        sdEllipse(q - float2(-0.12, 0.84), float2(0.32, 0.26)), 0.12);
                d = smin(d, sdSeg(q, float2(0.45, 0.66), float2(0.72, 1.08)) - 0.12, 0.08);
                d = min(d, sdEllipse(q - float2(0.84, 1.1), float2(0.22, 0.12)));
                d = min(d, sdSeg(q, float2(0.36, 0.6), float2(0.36 + 0.1 * s, 0.22)) - 0.09);
                d = min(d, sdSeg(q, float2(-0.44, 0.6), float2(-0.44 - 0.1 * s, 0.22)) - 0.09);
                c = sPart(c, d, k, float3(0.8, 0.56, 0.32));
                // Red saddle cloth, the one detail kept.
                c = sCol(c, sdBox(q - float2(-0.1, 0.7), float2(0.2, 0.13)), k, float3(0.8, 0.12, 0.14));
                return c;
            }
            """;
}
