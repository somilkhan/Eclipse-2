package io.github.somilkhan.instaeclipse2.ui.seekbar;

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
                float cl = vnoise(float2(uv.x * 3.0 + 0.6 * sin(t * TAU / 120.0), uv.y * 30.0));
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

    // Cairokee: the ring is the Nile at dusk, gold light on the water; a felucca sails round it.
    static final String CAIRO_RING = """
            float cairoTri(float2 p, float2 a, float2 b, float2 c) {
                float2 e0 = b - a, e1 = c - b, e2 = a - c;
                float2 v0 = p - a, v1 = p - b, v2 = p - c;
                float2 q0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 q1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 q2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float s = sign(e0.x * e2.y - e0.y * e2.x);
                float2 d = min(min(float2(dot(q0, q0), s * (v0.x * e0.y - v0.y * e0.x)),
                                   float2(dot(q1, q1), s * (v1.x * e1.y - v1.y * e1.x))),
                                   float2(dot(q2, q2), s * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * sign(d.y);
            }
            float4 cairoBoat(float4 c, float2 q) {
                // q: x forward, y up towards the photo, strokes; waterline at y = 0.
                float hull = max(sdEllipse(q - float2(0.0, 0.12), float2(0.95, 0.32)), q.y - 0.16);
                hull = max(hull, -(q.y + 0.3 - 0.25 * q.x * q.x));
                float mast = sdSeg(q, float2(-0.1, 0.1), float2(-0.1, 1.35)) - 0.05;
                float sail = cairoTri(q, float2(1.05, 0.38), float2(-0.7, 1.8), float2(-0.45, 0.4));
                float all = min(min(hull, mast), sail);
                float3 ink = float3(0.1, 0.07, 0.1);
                c = over(c, ink, fill(all - 0.13));
                c = over(c, mix(float3(0.96, 0.9, 0.78), float3(1.0, 0.8, 0.55), clamp(q.y * 0.5, 0.0, 1.0)), fill(sail));
                c = over(c, float3(0.86, 0.72, 0.56), fill(abs(q.x + 0.45 - (q.y - 0.4) * 0.18) - 0.03) * fill(sail) * 0.5);
                c = over(c, ink, fill(mast));
                c = over(c, float3(0.45, 0.24, 0.12), fill(hull));
                c = over(c, float3(0.78, 0.5, 0.25), fill(abs(q.y - 0.08) - 0.04) * fill(hull));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                // The Nile at dusk: deep blue water, warmer near the outer bank, gold light streaks drifting.
                float k = clamp(0.5 - v, 0.0, 1.0);
                float3 w = mix(float3(0.16, 0.3, 0.44), float3(0.07, 0.15, 0.27), k);
                float n = fit(4.0);
                float s = sin((a * n - uT / 4.0) * TAU) * 0.5 + sin((a * n * 2.0 + uT / 3.0) * TAU + v * 3.0) * 0.5;
                float lane = abs(fract(v * 1.5 + 0.25 + 0.1 * sin(a * n * TAU)) - 0.5);
                w = mix(w, float3(0.98, 0.72, 0.38), smoothstep(0.55, 0.95, s) * smoothstep(0.25, 0.1, lane) * 0.85);
                c = over(c, float3(0.06, 0.08, 0.12), fill(abs(v) - 0.62));
                c = over(c, w, b);
                // A felucca sails round once every 24 s, rocking on the swell.
                float2 q = at(p, uT / 24.0);
                q.y = -q.y;
                q.y -= 0.12;
                q = rot(q, 0.06 * sin(uT * TAU / 3.0));
                c = cairoBoat(c, q / 1.2);
                return c;
            }
            """;

    // Cairokee: Cairo at dusk over the Nile, domes and minarets, feluccas drifting, lights on the water.
    static final String CAIRO_CHAT = """
            float cairoTriC(float2 p, float2 a, float2 b, float2 c) {
                float2 e0 = b - a, e1 = c - b, e2 = a - c;
                float2 v0 = p - a, v1 = p - b, v2 = p - c;
                float2 q0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 q1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 q2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float s = sign(e0.x * e2.y - e0.y * e2.x);
                float2 d = min(min(float2(dot(q0, q0), s * (v0.x * e0.y - v0.y * e0.x)),
                                   float2(dot(q1, q1), s * (v1.x * e1.y - v1.y * e1.x))),
                                   float2(dot(q2, q2), s * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * sign(d.y);
            }
            float cairoSky(float x, out float kind) {
                // Skyline height above the horizon, width units; kind 1 = minaret.
                kind = 0.0;
                float cx = x * 22.0;
                float id = floor(cx), f = fract(cx);
                float h = 0.02 + 0.07 * hash(id * 1.37) * hash(id * 2.1);
                // Domes.
                float dm = 9.0;
                float dx = fract(x * 3.0 + 0.2) - 0.5;
                float hd = sqrt(max(0.0, 0.0036 - dx * dx * 0.36)) + 0.05;
                if (abs(dx) < 0.1 && hash(floor(x * 3.0 + 0.2)) > 0.3) h = max(h, hd);
                // Minarets: a wide base, a slim shaft and a pointed cap.
                float mx = abs(fract(x * 5.0 + 0.55) - 0.5) * 0.2;
                float mid = floor(x * 5.0 + 0.55);
                if (hash(mid * 5.3) > 0.3) {
                    float mh = 0.15 + 0.07 * hash(mid * 9.1);
                    if (mx < 0.022) h = max(h, mh * 0.45);
                    if (mx < 0.016) h = max(h, mh * 0.75);
                    if (mx < 0.01) h = max(h, mh + 0.035 * (1.0 - mx / 0.01));
                }
                return h;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float hz = H * 0.7;
                float y = uv.y / hz;
                // Dusk: deep blue above, rose and amber down to the horizon.
                float3 c = mix(float3(0.12, 0.17, 0.3), float3(0.62, 0.38, 0.4), smoothstep(0.2, 0.85, y));
                c = mix(c, float3(0.98, 0.66, 0.38), smoothstep(0.8, 1.0, y));
                float cl = vnoise(float2(uv.x * 2.5 + 0.6 * sin(t * TAU / 120.0), uv.y * 14.0));
                c = mix(c, float3(0.95, 0.62, 0.5), smoothstep(0.6, 0.8, cl) * smoothstep(0.4, 0.8, y) * 0.3);
                // Skyline silhouette with warm windows.
                float kind;
                float sh = cairoSky(uv.x, kind);
                float3 ink = float3(0.17, 0.12, 0.17);
                float above = hz - uv.y;
                float inS = fillp(above - sh, 1.2) * step(0.0, above);
                float2 wg = float2(uv.x * 90.0, uv.y * 60.0);
                float win = step(0.8, hash2(floor(wg))) * step(0.004, above) * step(above, sh - 0.006);
                win *= smoothstep(0.35, 0.15, abs(fract(wg.x) - 0.5)) * smoothstep(0.35, 0.15, abs(fract(wg.y) - 0.5));
                win *= 0.6 + 0.4 * sin(t * TAU / 30.0 + hash2(floor(wg)) * 6.0);
                c = mix(c, ink, inS);
                c = mix(c, float3(1.0, 0.78, 0.42), win * 0.8);
                // The Nile: dark water with the sky's glow and lights stretched in it.
                if (uv.y > hz) {
                    float d = (uv.y - hz) / (H - hz);
                    float3 wc = mix(float3(0.36, 0.26, 0.32), float3(0.08, 0.12, 0.2), smoothstep(0.0, 0.7, d));
                    float r = vnoise(float2(uv.x * 40.0, uv.y * 260.0 - 3.0 * sin(t * TAU / 20.0)));
                    float lit = step(0.5, sin(uv.x * 90.0 + 1.3) * 0.5 + sin(uv.x * 37.0) * 0.5);
                    wc = mix(wc, float3(1.0, 0.72, 0.4), smoothstep(0.62, 0.85, r) * lit * (1.0 - d) * 0.7);
                    wc = mix(wc, float3(0.8, 0.55, 0.45), smoothstep(0.7, 0.9, r) * 0.15);
                    c = wc;
                    c = mix(c, ink, fillp(abs(uv.y - hz) - 0.003, 1.2) * 0.7);
                }
                // Two feluccas drifting in opposite directions.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float dir = fi == 0.0 ? 1.0 : -1.0;
                    float s = fi == 0.0 ? 1.0 : 0.7;
                    float bx = fract(t / 120.0 * dir + fi * 0.45) * 1.4 - 0.2;
                    float2 q = (uv - float2(bx, hz + 0.07 + fi * 0.09)) / s;
                    q.x *= dir;
                    q.y -= 0.003 * sin(t * TAU / 6.0 + fi * 2.0);
                    float hull = max(sdEllipse(q - float2(0.0, -0.004), float2(0.07, 0.024)), -q.y - 0.006);
                    float sail = cairoTriC(q, float2(0.065, -0.012), float2(-0.06, -0.17), float2(-0.04, -0.014));
                    c = mix(c, ink, fillp(min(hull, sail) - 0.002, 1.5));
                    c = mix(c, float3(0.95, 0.86, 0.72), fillp(sail, 1.2) * 0.9);
                    c = mix(c, float3(0.42, 0.24, 0.14), fillp(hull, 1.2));
                }
                return c;
            }
            """;

    // Josh A: a thorny black-rose stem; a dark rose travels round shedding petals, a small moon watches.
    static final String JOSH_RING = """
            float4 joshRose(float4 c, float2 q) {
                // q: rose centre at 0, strokes.
                float a = atan(q.y, q.x), r = length(q);
                float outer = r - 0.95 * (0.82 + 0.18 * abs(cos(a * 2.5)));
                float3 ink = float3(0.06, 0.03, 0.04);
                // Two leaves.
                float lf = min(sdEllipse(rot(q - float2(-0.95, -0.35), 0.5), float2(0.55, 0.22)), sdEllipse(rot(q - float2(0.9, -0.45), -0.6), float2(0.5, 0.2)));
                c = over(c, ink, fill(min(outer, lf) - 0.14));
                c = over(c, float3(0.13, 0.22, 0.13), fill(lf));
                float3 red = mix(float3(0.2, 0.02, 0.06), float3(0.5, 0.06, 0.12), clamp(r, 0.0, 1.0));
                c = over(c, red, fill(outer));
                // The petals curl in a spiral to the heart.
                float sp = fract(a / TAU * 2.0 + r * 1.35);
                float curl = smoothstep(0.08, 0.0, abs(sp - 0.5) - 0.02) * step(r, 0.85);
                c = over(c, float3(0.72, 0.16, 0.22), curl * fill(outer) * 0.85);
                c = over(c, float3(0.1, 0.01, 0.03), fill(sdCircle(q, 0.18)) * 0.8);
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float3 ink = float3(0.06, 0.04, 0.05);
                // Thorny stem: two edges of thorns, alternating in and out.
                float id;
                float2 q = cells(p, fit(2.4), 0.0, id);
                float sd = sign(mod(id, 2.0) - 0.5);
                float2 tq = float2(q.x, q.y * sd - 0.3);
                float th = max(abs(tq.x + tq.y * 0.35) - (0.32 - tq.y * 0.5), max(-tq.y, tq.y - 0.62));
                float stem = min(abs(v) - 0.3, th);
                c = over(c, ink, fill(stem - 0.13));
                float3 st = mix(float3(0.09, 0.13, 0.1), float3(0.2, 0.27, 0.19), clamp(0.5 - v * 1.5, 0.0, 1.0));
                c = over(c, st, fill(stem));
                c = over(c, float3(0.42, 0.5, 0.36), fill(abs(v + 0.08) - 0.04) * fill(abs(v) - 0.3) * 0.6);
                // A small full moon resting on the stem.
                float2 mq = at(p, 0.125);
                float md = sdCircle(mq - float2(0.0, 0.25), 0.62);
                c = over(c, ink, fill(md - 0.12));
                c = over(c, mix(float3(0.95, 0.93, 0.85), float3(0.8, 0.79, 0.74), clamp(mq.x * 0.6 + 0.4, 0.0, 1.0)), fill(md));
                c = over(c, float3(0.74, 0.72, 0.68), fill(sdCircle(mq - float2(-0.15, 0.4), 0.16)) * 0.7);
                // Dark petals drifting off behind the rose.
                float pos = uT / 24.0;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float k = fract(uT / 3.0 + fi / 3.0);
                    float2 pq = at(p, pos) + float2(1.2 + k * 3.2, -0.2 - sin(k * PI) * 1.0 + k * 0.3);
                    pq = rot(pq, k * 4.0 + fi);
                    float pd = sdEllipse(pq, float2(0.34, 0.2));
                    float fa = smoothstep(0.0, 0.1, k) * (1.0 - smoothstep(0.7, 1.0, k));
                    c = over(c, ink, fill(pd - 0.1) * fa);
                    c = over(c, float3(0.45, 0.06, 0.12), fill(pd) * fa);
                }
                // The rose travels round once in 24 s, turning a little.
                float2 rq = at(p, pos);
                rq = rot(rq, 0.2 * sin(uT * TAU / 4.0));
                c = joshRose(c, rq / 1.45);
                return c;
            }
            """;

    // Josh A: a quiet night under a big soft full moon, dark rose petals falling slowly.
    static final String JOSH_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                // Night: deep blue-grey, a little lighter round the moon.
                float3 c = mix(float3(0.09, 0.11, 0.17), float3(0.04, 0.05, 0.08), uv.y / H);
                float2 mo = float2(0.7, 0.36);
                float md = length(uv - mo);
                c += float3(0.16, 0.16, 0.18) * exp(-md * 4.0) * 0.6;
                // The full moon, soft edged, with faint seas.
                float3 moon = float3(0.93, 0.91, 0.84);
                float sea = vnoise((uv - mo) * 9.0 + 3.0);
                moon = mix(moon, float3(0.78, 0.77, 0.74), smoothstep(0.5, 0.75, sea) * 0.7);
                c = mix(c, moon, fillp(md - 0.17, 4.0));
                // Thin clouds drift across it.
                float cl = fbm(float2(uv.x * 2.2 - 0.8 * sin(t * TAU / 120.0), uv.y * 7.0));
                c = mix(c, float3(0.2, 0.21, 0.26), smoothstep(0.55, 0.8, cl) * 0.55);
                // A rose stem rising at the bottom left.
                float2 sq = uv - float2(0.0, H);
                float sx = 0.09 + 0.05 * sin(-sq.y * 7.0);
                float stem = abs(sq.x - sx) - 0.008;
                stem = max(stem, -sq.y - 0.42);
                float th = 9.0;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float yy = -0.08 - fi * 0.09;
                    float s = mod(fi, 2.0) < 0.5 ? 1.0 : -1.0;
                    float xx = 0.09 + 0.05 * sin(-yy * 7.0);
                    float2 tp = float2(sq.x - xx, sq.y - yy);
                    tp.x *= s;
                    th = min(th, max(abs(tp.y + tp.x * 0.5) - (0.012 - tp.x * 0.5), max(-tp.x, tp.x - 0.022)));
                }
                float2 rh = sq - float2(0.09 + 0.05 * sin(0.46 * 7.0), -0.47);
                float ra = atan(rh.y, rh.x), rr = length(rh);
                float rose = rr - 0.07 * (0.82 + 0.18 * abs(cos(ra * 2.5)));
                float3 ink = float3(0.05, 0.04, 0.06);
                c = mix(c, ink, fillp(min(stem, th), 1.5));
                c = mix(c, float3(0.26, 0.04, 0.08), fillp(rose, 1.5));
                float sp = fract(ra / TAU * 2.0 + rr * 19.0);
                c = mix(c, float3(0.45, 0.08, 0.14), smoothstep(0.1, 0.0, abs(sp - 0.5) - 0.02) * fillp(rose + 0.006, 1.0) * 0.8);
                // Dark petals falling slowly, turning as they go.
                for (int i = 0; i < 6; i++) {
                    float fi = float(i);
                    float per = fi < 3.0 ? 30.0 : 40.0;
                    float k = fract(t / per + hash(fi * 3.3));
                    float x = fract(hash(fi * 7.1) + 0.05 * sin(k * TAU * 2.0 + fi));
                    float2 pc = float2(x, -0.05 + k * (H + 0.1));
                    float2 q = rot(uv - pc, k * TAU * 2.0 + fi);
                    float s = 0.6 + 0.4 * hash(fi * 1.9);
                    q.x *= 0.5 + 0.5 * abs(cos(k * TAU * 3.0 + fi));
                    float pd = sdEllipse(q, float2(0.018, 0.011) * s);
                    c = mix(c, float3(0.3, 0.05, 0.09), fillp(pd, 1.5) * 0.9);
                    c = mix(c, float3(0.52, 0.1, 0.16), fillp(abs(pd + 0.002) - 0.001, 1.0) * 0.5);
                }
                return c;
            }
            """;

    // Lil Revive: a black band with a fire-red heartbeat traced round; a phoenix feather rides the beat.
    static final String REVIVE_RING = """
            // One heartbeat across a cell, x in strokes from the cell centre, returns the line height.
            float reviveBeat(float x) {
                float y = 0.08 * exp(-(x + 1.5) * (x + 1.5) * 6.0) + 0.1 * exp(-(x - 1.3) * (x - 1.3) * 4.0);
                return y;
            }
            float reviveQrs(float2 q) {
                float d = sdSeg(q, float2(-0.45, 0.0), float2(-0.2, -0.16));
                d = min(d, sdSeg(q, float2(-0.2, -0.16), float2(0.02, 0.85)));
                d = min(d, sdSeg(q, float2(0.02, 0.85), float2(0.24, -0.75)));
                d = min(d, sdSeg(q, float2(0.24, -0.75), float2(0.45, 0.0)));
                return d;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                // Charcoal band with a faint ember grain.
                float g = hash2(floor(float2(a * ringLen() * 2.0, v * 3.0)));
                float3 coal = mix(float3(0.07, 0.05, 0.05), float3(0.16, 0.07, 0.05), g * 0.6 + 0.2 * (0.5 - abs(v)));
                c = over(c, float3(0.02), fill(abs(v) - 0.62));
                c = over(c, coal, b);
                c = over(c, float3(0.5, 0.08, 0.05), fill(abs(abs(v) - 0.5) - 0.04) * 0.7);
                // The heartbeat line, traced round every 4 s: gold at the pen, red behind, dark red where old.
                float n = fit(7.0);
                float id;
                float2 q = cells(p, n, 0.0, id);
                float flatD = abs(q.y - reviveBeat(q.x));
                if (abs(q.x) < 0.45) flatD = 9.0;
                float d = min(flatD, reviveQrs(q)) - 0.1;
                float h = fract(uT / 4.0);
                float age = fract(h - a);
                float hot = 1.0 - smoothstep(0.0, 0.55, age);
                float3 lc = mix(float3(0.42, 0.06, 0.05), float3(0.95, 0.16, 0.08), hot);
                lc = mix(lc, float3(1.0, 0.78, 0.35), smoothstep(0.06, 0.0, age));
                c = over(c, float3(0.9, 0.18, 0.08), fill(d - 0.14) * hot * 0.3);
                c = over(c, lc, fill(d));
                // Embers flying off behind the pen.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float k = fract(uT / 1.5 + fi / 3.0);
                    float2 eq = at(p, h) + float2(0.6 + k * 1.6 + fi * 0.3, -0.2 - k * (0.8 + fi * 0.2));
                    float ed = sdCircle(eq, 0.12 * (1.0 - k));
                    c = over(c, mix(float3(1.0, 0.8, 0.4), float3(0.9, 0.2, 0.05), k), fill(ed) * (1.0 - k));
                }
                // A phoenix feather rides the pen, following the beat.
                float hx = (fract(h * n) - 0.5) * ringLen() / n;
                float hy = reviveBeat(hx);
                if (abs(hx) < 0.45) hy = 0.85 * smoothstep(0.45, 0.0, abs(hx - 0.02));
                float2 fq = at(p, h);
                fq.y = -fq.y;
                fq -= float2(0.0, -hy);
                fq = rot(fq - float2(-0.1, 0.0), -0.5 + 0.12 * sin(uT * TAU / 1.0)) ;
                fq = fq / 1.4;
                fq.x += 0.75;
                float fe = sdEllipse(fq, float2(0.95, 0.32));
                fe = max(fe, -sdEllipse(fq - float2(-0.85, 0.12), float2(0.3, 0.12)));
                c = over(c, float3(0.06, 0.02, 0.02), fill(fe - 0.13));
                float3 fc = mix(float3(0.78, 0.08, 0.04), float3(1.0, 0.62, 0.18), smoothstep(-0.7, 0.8, fq.x));
                float barb = step(0.5, fract(fq.x * 3.0 + abs(fq.y) * 2.5));
                fc = mix(fc, fc * 0.78, barb * 0.6);
                c = over(c, fc, fill(fe));
                c = over(c, float3(1.0, 0.88, 0.6), fill(max(abs(fq.y + 0.02 * fq.x) - 0.035, abs(fq.x) - 0.95)) * 0.9);
                return c;
            }
            """;

    // Lil Revive: dark night, embers rising slowly, a faint phoenix-wing glow at the bottom.
    static final String REVIVE_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                // Night going warm towards the bottom.
                float3 c = mix(float3(0.05, 0.04, 0.05), float3(0.1, 0.04, 0.04), smoothstep(0.3, 1.0, y));
                float breathe = 0.75 + 0.25 * sin(t * TAU / 12.0);
                // Phoenix wings: two fans of long feathers rising from the bottom centre.
                float2 w = uv - float2(0.5, H + 0.05);
                w.x = abs(w.x);
                float fan = 9.0;
                float tip = 0.0;
                for (int i = 0; i < 6; i++) {
                    float fi = float(i);
                    float ang = -0.3 - fi * 0.2 + 0.02 * sin(t * TAU / 12.0 + fi);
                    float2 r = rot(w, ang);
                    float L = 0.8 - fi * 0.07;
                    float d = sdEllipse(r - float2(0.0, -L * 0.5), float2(0.04 + 0.008 * fi, L * 0.5));
                    fan = min(fan, d);
                    tip = max(tip, smoothstep(L * 0.4, L, -r.y) * step(d, 0.0));
                }
                float glow = exp(-max(fan, 0.0) * 18.0);
                c += float3(0.42, 0.08, 0.04) * glow * 0.45 * breathe;
                float3 wc = mix(float3(0.45, 0.07, 0.04), float3(0.95, 0.45, 0.14), tip);
                c = mix(c, wc, fillp(fan, 2.0) * 0.55 * breathe);
                c = mix(c, c * 0.7, fillp(abs(fan + 0.004) - 0.0015, 1.0) * 0.6);
                // A slow heat haze at the bottom.
                float hz = vnoise(float2(uv.x * 5.0, uv.y * 3.0 + 1.5 * sin(t * TAU / 40.0)));
                c += float3(0.12, 0.03, 0.02) * hz * smoothstep(0.6, 1.0, y);
                // Embers rising slowly, drifting side to side.
                for (int i = 0; i < 6; i++) {
                    float fi = float(i);
                    float per = fi < 3.0 ? 20.0 : 30.0;
                    float k = fract(t / per + hash(fi * 2.7));
                    float x = hash(fi * 5.9) * 0.9 + 0.05 + 0.03 * sin(k * TAU * 2.0 + fi * 1.7);
                    float2 e = float2(x, H * (1.02 - k * 0.9));
                    float d = length(uv - e);
                    float fade = smoothstep(0.0, 0.1, k) * (1.0 - smoothstep(0.55, 1.0, k));
                    float3 ec = mix(float3(1.0, 0.75, 0.35), float3(0.85, 0.2, 0.06), k);
                    c += ec * exp(-d * 90.0) * 0.5 * fade;
                    c = mix(c, ec, fillp(d - 0.006, 1.5) * fade);
                }
                return c;
            }
            """;
    // ART-END
}
