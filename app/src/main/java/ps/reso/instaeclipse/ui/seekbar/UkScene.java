package ps.reso.instaeclipse.ui.seekbar;

/**
 * United Kingdom: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/uk.md
 */
final class UkScene {

    private UkScene() {}

    // UK: the band is a wet road with a dashed white line; a plain red double-decker drives
    // round it, lights on, while light rain falls across the ring.
    static final String RING = """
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
    static final String CHAT = """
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

    // UK: dark wet road with a dashed white line, one big red double-decker driving round.
    static final String SMALL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.22, 0.23, 0.26), float3(0.22, 0.23, 0.26), 1.0);
                float id;
                float2 g = cells(p, fit(3.0), 0.0, id);
                c = over(c, float3(0.92, 0.92, 0.88), fill(max(abs(g.x) - 0.7, abs(g.y) - 0.15)));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k);
                float body = sdBox(q - float2(0.0, 0.78), float2(0.72, 0.46)) - 0.06;
                float wh = min(sdCircle(q - float2(-0.42, 0.3), 0.15), sdCircle(q - float2(0.42, 0.3), 0.15));
                c = sInk(c, min(body, wh), k);
                c = sCol(c, body, k, float3(0.82, 0.1, 0.1));
                float win = max(abs(q.x) - 0.6, min(abs(q.y - 1.0) - 0.09, abs(q.y - 0.64) - 0.08));
                c = sCol(c, win, k, float3(0.98, 0.9, 0.62));
                c = sCol(c, wh, k, float3(0.08));
                return c;
            }
            """;
}
