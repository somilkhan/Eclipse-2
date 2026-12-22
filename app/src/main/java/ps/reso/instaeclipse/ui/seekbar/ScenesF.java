package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesF {

    private ScenesF() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 34: return SNOOP_RING;
            case 35: return CAIRO_RING;
            case 36: return JOSH_RING;
            case 37: return REVIVE_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 34: return SNOOP_CHAT;
            case 35: return CAIRO_CHAT;
            case 36: return JOSH_CHAT;
            case 37: return REVIVE_CHAT;
            default: return null;
        }
    }

    // ART-BEGIN
    // Snoop Dogg: a sunset band with palm silhouettes; a lowrider hops round it on its hydraulics.
    static final String SNOOP_RING = """
            // Palm: q x along the ring, y outwards from the road (inner band edge), strokes.
            float snoopPalm(float2 q, float lean) {
                // q: x along the ring, y up from the road towards the photo, strokes.
                float tx = q.x - lean * q.y * q.y * 0.26;
                float trunk = abs(tx) - (0.15 - q.y * 0.04);
                trunk = max(trunk, max(-q.y, q.y - 1.25));
                float2 h = q - float2(lean * 0.41, 1.25);
                h.x = abs(h.x);
                float fr = sdCircle(h, 0.13);
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 m = float2(0.3 - fi * 0.11, 0.2 + fi * 0.08);
                    float2 e = float2(0.68 - fi * 0.26, -0.02 + fi * 0.27);
                    float w = 0.1 - fi * 0.012;
                    fr = min(fr, min(sdSeg(h, float2(0.0), m) - w, sdSeg(h, m, e) - w * 0.6));
                }
                return min(trunk, fr);
            }
            float4 snoopCar(float4 c, float2 q, float3 paint) {
                // q: x forward, y outwards, strokes; wheels touch y = 0.
                float body = sdBox(q - float2(0.0, 0.42), float2(1.25, 0.17)) - 0.06;
                float roof = sdBox(q - float2(-0.2, 0.72), float2(0.5, 0.13)) - 0.06;
                float d = min(body, roof);
                float w1 = sdCircle(q - float2(0.78, 0.2), 0.2);
                float w2 = sdCircle(q - float2(-0.78, 0.2), 0.2);
                float wh = min(w1, w2);
                c = over(c, float3(0.12, 0.05, 0.08), fill(min(d, wh) - 0.12));
                c = over(c, paint, fill(d));
                c = over(c, mix(paint, float3(1.0, 0.9, 0.75), 0.55), fill(abs(q.y - 0.47) - 0.035) * fill(body) * 0.9);
                c = over(c, float3(0.98, 0.86, 0.6), fill(sdBox(q - float2(-0.2, 0.72), float2(0.4, 0.07))) * 0.7);
                c = over(c, float3(0.08, 0.05, 0.06), fill(wh));
                c = over(c, float3(0.9, 0.85, 0.8), fill(min(sdCircle(q - float2(0.78, 0.2), 0.08), sdCircle(q - float2(-0.78, 0.2), 0.08))));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                // Sunset sky: gold at the road, deep orange, rose at the outer rim; sun stripes.
                float k = clamp(0.5 - v, 0.0, 1.0);
                float3 sky = mix(float3(1.0, 0.74, 0.3), float3(0.93, 0.36, 0.2), smoothstep(0.1, 0.6, k));
                sky = mix(sky, float3(0.7, 0.2, 0.28), smoothstep(0.6, 1.0, k));
                float st = step(0.5, fract(v * 3.0 + 0.2)) * smoothstep(0.2, 0.9, k);
                sky = mix(sky, sky * 0.86, st * 0.5);
                c = over(c, sky, b);
                float3 ink = float3(0.17, 0.06, 0.12);
                // Palms in a row, leaning a little, swaying every 6 s.
                float id;
                float n = fit(7.0);
                float2 q = cells(p, n, 0.0, id);
                q.y = 0.5 - v;
                float lean = (hash(id * 3.7) - 0.5) * 0.9 + 0.12 * sin(uT * TAU / 6.0 + id);
                float sc = 0.85 + 0.25 * hash(id * 1.3);
                float pm = snoopPalm(q / sc, lean) * sc;
                c = over(c, float3(1.0, 0.6, 0.3), fill(pm - 0.1) * 0.75);
                c = over(c, ink, fill(pm));
                // The road: a dark line at the inner edge.
                c = over(c, ink, fill(abs(v - 0.52) - 0.12));
                // The lowrider: one lap in 12 s, front hopping on its hydraulics every 1.5 s.
                float2 cq = at(p, uT / 12.0);
                cq.y = 0.62 - cq.y;
                float hop = max(0.0, sin(uT * TAU / 1.5));
                hop = hop * hop;
                cq = rot(cq - float2(-0.8, 0.0), -0.32 * hop) + float2(-0.8, 0.0);
                cq.y -= 0.18 * hop;
                c = snoopCar(c, cq / 1.45, float3(0.12, 0.42, 0.5));
                return c;
            }
            """;

    // Snoop Dogg: a West-coast sunset boulevard, palms swaying, a lowrider cruising past once a minute.
    static final String SNOOP_CHAT = """
            float snoopPalmC(float2 q, float s, float sway) {
                // q from the trunk base, y up, width units.
                q /= s;
                q.y = -q.y;
                float tx = q.x - sway * q.y * q.y * 2.2;
                float trunk = abs(tx) - (0.011 - q.y * 0.012);
                trunk = max(trunk, max(-q.y, q.y - 0.42));
                float2 h = q - float2(sway * 0.39, 0.42);
                float fr = 9.0;
                for (int i = 0; i < 6; i++) {
                    float ang = -2.0 + float(i) * 0.8 + sway * 1.5;
                    float2 r = rot(h, ang);
                    r.x += r.y * r.y * 0.6;
                    fr = min(fr, sdEllipse(r - float2(0.0, 0.08), float2(0.014, 0.09)));
                }
                return min(trunk, fr) * s;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                // Sky: dusk teal at the top to rose and gold at the horizon.
                float3 c = mix(float3(0.16, 0.24, 0.36), float3(0.78, 0.38, 0.36), smoothstep(0.0, 0.7, y));
                c = mix(c, float3(1.0, 0.72, 0.4), smoothstep(0.55, 0.82, y));
                float hz = H * 0.84;
                // Big low sun with cut stripes, behind the boulevard.
                float2 so = float2(0.5, hz - 0.06);
                float sd = sdCircle(uv - so, 0.22);
                float cut = step(0.55, fract((uv.y - so.y) * 28.0)) * smoothstep(-0.02, 0.18, uv.y - so.y);
                c = mix(c, float3(1.0, 0.84, 0.5), fillp(sd, 2.0) * (1.0 - cut));
                // Thin cloud streaks drifting.
                float cl = vnoise(float2(uv.x * 3.0 + t / 60.0, uv.y * 30.0));
                c = mix(c, float3(0.95, 0.6, 0.55), smoothstep(0.62, 0.8, cl) * smoothstep(0.2, 0.6, y) * 0.25);
                float3 ink = float3(0.2, 0.08, 0.14);
                // Boulevard and far hills.
                float hill = hz - 0.02 - 0.02 * vnoise(float2(uv.x * 5.0, 1.0));
                c = mix(c, mix(ink, c, 0.45), step(hill, uv.y));
                c = mix(c, ink, step(hz, uv.y));
                c = mix(c, float3(0.95, 0.75, 0.4), fillp(abs(uv.y - hz - 0.05) - 0.002, 1.0) * step(0.5, fract(uv.x * 8.0 - t / 10.0)) * 0.5);
                // Palms along the sides.
                float sw = sin(t * TAU / 12.0) * 0.04;
                float pd = snoopPalmC(uv - float2(0.08, hz), 1.25, 0.06 + sw);
                pd = min(pd, snoopPalmC(uv - float2(0.25, hz), 0.75, -0.04 + sw * 0.8));
                pd = min(pd, snoopPalmC(uv - float2(0.9, hz), 1.1, -0.08 + sw));
                pd = min(pd, snoopPalmC(uv - float2(0.72, hz), 0.6, 0.03 + sw * 0.7));
                c = mix(c, ink, fillp(pd, 1.5));
                // The lowrider cruising past once a minute, low and slow, with a gentle hop.
                float k = fract(t / 60.0);
                float2 q = uv - float2(-0.3 + k * 1.6, hz + 0.035);
                q.y += 0.006 * max(0.0, sin(t * TAU / 2.0));
                float car = min(sdBox(q, float2(0.12, 0.012)) - 0.006, sdBox(q - float2(-0.02, -0.025), float2(0.05, 0.012)) - 0.006);
                float wh = min(sdCircle(q - float2(0.075, 0.016), 0.014), sdCircle(q - float2(-0.075, 0.016), 0.014));
                c = mix(c, float3(0.1, 0.36, 0.42), fillp(car, 1.5));
                c = mix(c, float3(1.0, 0.85, 0.6), fillp(abs(q.y + 0.002) - 0.0015, 1.0) * fillp(car, 1.0) * 0.7);
                c = mix(c, float3(0.06, 0.03, 0.05), fillp(wh, 1.5));
                return c;
            }
            """;
    // ART-END
}
