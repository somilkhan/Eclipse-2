package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Music vibes 42-45: rings and chat scenes, see {@link SceneShaders}. */
final class ScenesF {

    private ScenesF() {}

    static final String LOWRIDER_RING = """
            // Lowrider: a sunset-sky tube with gold wheels, notes and stars riding round it. The dog in
            // shades and a bucket hat sits on the band at the bottom right; a candy-paint lowrider
            // drives round the inside of the loop once per 12 s, hopping on its hydraulics.
            float3 lrN(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 lrLit(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                float3 c = alb * (0.34 + 0.72 * dif + 0.22 * wr) + float3(1.0, 0.96, 0.86) * s;
                return clamp(c + float3(1.0, 0.62, 0.5) * rim * 0.35, 0.0, 1.0);
            }
            float4 lrCar(float4 c, float2 q, float3 L) {
                // q: x forward, y towards the photo, strokes. Wheels on the band, body bouncing.
                float hop = 0.2 * pow(abs(sin(uT * TAU / 1.5)), 3.0), tl = 0.12 * sin(uT * TAU / 1.5) * hop * 4.0;
                float2 b = rot(q - float2(0.0, 0.42 + hop), tl);
                float body = sdBox(b, float2(1.15, 0.13)) - 0.1;
                float cab = sdBox(b - float2(-0.2, 0.3), float2(0.42, 0.08)) - 0.1;
                float2 w1 = q - float2(0.68, 0.2), w2 = q - float2(-0.72, 0.2);
                float wh = min(length(w1), length(w2)) - 0.21;
                float all = min(min(body, cab), wh);
                c = over(c, float3(0.07, 0.04, 0.09), fill(all - 0.1));
                float2 eb = b / float2(1.25, 0.23);
                float3 bn = normalize(float3(sign(eb) * pow(clamp(abs(eb), 0.0, 1.0), float2(5.0)) * 0.9, 1.0));
                float3 paint = mix(float3(0.36, 0.1, 0.5), float3(0.72, 0.28, 0.8), clamp(b.y * 2.0 + 0.5, 0.0, 1.0));
                float3 pc = lrLit(paint, bn, L, 1.2, 40.0);
                // candy flake + a pin-stripe down the side
                pc += 0.08 * step(0.92, hash2(floor(b * 18.0))) + float3(1.0, 0.8, 0.4) * fill(abs(b.y + 0.02) - 0.025) * 0.6;
                c = over(c, pc, fill(body));
                float2 ec = (b - float2(-0.2, 0.3)) / float2(0.52, 0.18);
                float3 cn = normalize(float3(sign(ec) * pow(clamp(abs(ec), 0.0, 1.0), float2(4.0)) * 0.9, 1.0));
                float3 gl = mix(float3(0.98, 0.7, 0.4), float3(0.45, 0.25, 0.6), clamp(0.5 - ec.y, 0.0, 1.0));
                c = over(c, lrLit(mix(paint, gl, step(abs(ec.y), 0.55) * step(abs(ec.x), 0.85)), cn, L, 1.4, 50.0), fill(cab));
                // Chrome wire wheels: the sunset reflected, spokes turning, a sharp glint.
                for (int i = 0; i < 2; i++) {
                    float2 w = i == 0 ? w1 : w2;
                    float r = length(w);
                    float3 tn = lrN(w, float2(0.0), float2(0.21));
                    c = over(c, float3(0.05, 0.04, 0.06), fill(r - 0.21));
                    float3 ch = mix(float3(0.45, 0.3, 0.5), float3(1.0, 0.86, 0.6), clamp(tn.y * 0.5 + 0.5, 0.0, 1.0));
                    float sp = abs(sin(atan(w.y, w.x) * 6.0 + uT * TAU * 2.0));
                    ch *= 0.75 + 0.3 * smoothstep(0.7, 1.0, sp);
                    c = over(c, lrLit(ch, tn, L, 1.6, 60.0), fill(r - 0.13));
                }
                float gx = fract(uT / 3.0) * 3.4 - 1.7;
                float gs = exp(-dot(b - float2(gx, 0.12), b - float2(gx, 0.12)) * 60.0);
                return over(c, float3(1.0, 0.97, 0.9), gs * fill(body) * 0.9);
            }
            float4 lrDog(float4 c, float2 u, float3 L) {
                // u: upright, y up, strokes.
                float sw = 0.12 * sin(uT * TAU / 3.0);
                float2 m = float2(abs(u.x), u.y);
                float head = sdEllipse(u, float2(1.0, 0.86));
                float2 ea = rot(m - float2(0.95, -0.28), 0.28 + sw * sign(u.x));
                float ear = sdEllipse(ea, float2(0.3, 0.7));
                float mz = sdEllipse(u - float2(0.0, -0.36), float2(0.56, 0.38));
                float crown = max(sdEllipse(u - float2(0.0, 0.62), float2(0.82, 0.5)), 0.5 - u.y);
                float brim = sdBox(u - float2(0.0, 0.56), float2(1.08, 0.03)) - 0.14;
                float hat = min(crown, brim);
                float all = min(min(min(head, ear), hat), mz);
                c = over(c, float3(0.09, 0.05, 0.03), fill(all - 0.11));
                float3 n;
                n = lrN(ea, float2(0.0), float2(0.3, 0.7));
                c = over(c, lrLit(float3(0.5, 0.29, 0.14), n, L, 0.2, 12.0), fill(ear));
                n = lrN(u, float2(0.0), float2(1.0, 0.86));
                c = over(c, lrLit(float3(0.86, 0.62, 0.34), n, L, 0.25, 16.0), fill(head));
                c = over(c, float3(0.35, 0.18, 0.08), fill(mz - 0.05) * 0.3);
                n = lrN(u, float2(0.0, -0.36), float2(0.56, 0.38));
                c = over(c, lrLit(float3(0.98, 0.9, 0.76), n, L, 0.3, 16.0), fill(mz));
                n = lrN(u, float2(0.0, -0.2), float2(0.17, 0.11));
                c = over(c, lrLit(float3(0.07, 0.05, 0.05), n, L, 1.2, 40.0), fill(sdEllipse(u - float2(0.0, -0.2), float2(0.17, 0.11))));
                c = over(c, float3(0.2, 0.1, 0.06), fill(abs(length(u - float2(0.0, -0.34)) - 0.2) - 0.03) * step(u.y, -0.4));
                // Square shades: black lenses, a teal sheen sweeping across every 6 s.
                float sh = min(sdBox(m - float2(0.38, 0.1), float2(0.28, 0.17)) - 0.04, sdBox(u - float2(0.0, 0.18), float2(0.14, 0.035)));
                c = over(c, float3(0.03, 0.02, 0.03), fill(sh - 0.06));
                float sx = fract(uT / 6.0) * 3.0 - 1.5;
                float sv = smoothstep(0.12, 0.0, abs(u.x + u.y * 0.6 - sx)) + 0.5 * smoothstep(0.05, 0.0, abs(u.x + u.y * 0.6 - sx + 0.2));
                float3 lens = mix(float3(0.08, 0.06, 0.1), float3(0.4, 0.78, 0.72), clamp(u.y - 0.05, 0.0, 1.0) * 0.6);
                c = over(c, lens + float3(0.9, 1.0, 0.95) * sv * 0.8, fill(sh));
                // Bucket hat: teal canvas, a dark band.
                n = lrN(u, float2(0.0, 0.55), float2(0.85, 0.6));
                float3 hc = mix(float3(0.4, 0.78, 0.72), float3(0.18, 0.18, 0.2), fill(abs(u.y - 0.72) - 0.08) * step(0.0, -crown));
                c = over(c, lrLit(float3(0.32, 0.66, 0.6), lrN(u, float2(0.0, 0.56), float2(1.24, 0.19)), L, 0.3, 14.0), fill(brim));
                c = over(c, lrLit(hc, n, L, 0.35, 14.0), fill(crown));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                if (v > 1.15 || v < -4.2) return c;
                c = over(c, float3(0.1, 0.04, 0.12), fill(abs(v) - 0.64) * 0.85);
                // Sunset tube: gold at the outer edge to purple inside, soft bands, lit from the top left.
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float spc = pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 36.0);
                float s = 0.5 - v;
                float3 sky = mix(float3(0.98, 0.8, 0.38), float3(0.96, 0.44, 0.4), clamp(s * 1.6 - 0.2, 0.0, 1.0));
                sky = mix(sky, float3(0.52, 0.26, 0.6), clamp(s * 2.0 - 1.0, 0.0, 1.0));
                sky *= 0.93 + 0.07 * smoothstep(0.3, 0.7, fract(s * 4.0 + 0.1 * sin(a * TAU * 3.0 + uT * TAU / 12.0)));
                float3 col = sky * (0.5 + 0.62 * dif) + float3(1.0, 0.95, 0.85) * spc * 0.45;
                c = over(c, col, band(p));
                // Riders: gold wheels (spinning), notes and stars, embossed on the band.
                float id;
                float n = fit(2.6);
                float2 g = cells(p, n, uT / 24.0, id);
                float kind = mod(id, 3.0);
                float d, sp = 0.6;
                float3 mc;
                if (kind < 0.5) {
                    float r = length(g), an = atan(g.y, g.x) + uT * TAU / 2.0;
                    d = max(r - 0.32, -(r - 0.1));
                    d = min(d, max(r - 0.3, abs(sin(an * 4.0)) * r - 0.035));
                    mc = float3(1.0, 0.8, 0.3);
                } else if (kind < 1.5) {
                    d = min(sdEllipse(rot(g - float2(-0.1, -0.15), -0.4), float2(0.16, 0.11)), sdBox(g - float2(0.04, 0.05), float2(0.03, 0.22)));
                    d = min(d, sdBox(rot(g - float2(0.14, 0.22), 0.5), float2(0.12, 0.03)));
                    mc = float3(0.3, 0.12, 0.4); sp = 0.9;
                } else {
                    float an = atan(g.y, g.x) + uT * TAU / 6.0;
                    d = length(g) - 0.3 * (0.5 + 0.5 * pow(abs(cos(an * 2.5)), 3.0));
                    mc = float3(1.0, 0.96, 0.72);
                }
                float3 en = normalize(float3(-g * 1.2, 1.0));
                c = over(c, float3(0.2, 0.06, 0.2), fill(d - 0.05) * band(p) * 0.5);
                c = over(c, mc * (0.6 + 0.55 * max(dot(en, normalize(float3(-0.5, 0.6, 0.7))), 0.0)) + sp * 0.25 * smoothstep(0.1, 0.0, length(g + float2(0.08, -0.08))), fill(d) * band(p));
                // The lowrider, one lap every 12 s.
                float pos = uT / 12.0 + 0.1;
                float2 q = at(p, pos) / 1.5;
                float gg = pos * TAU;
                float2 tg = float2(cos(gg), sin(gg)), nr = float2(sin(gg), -cos(gg)), ls = normalize(float2(-0.55, -0.83));
                if (abs(q.x) < 1.7 && q.y < 0.6 && q.y > -1.6) {
                    q.y = -q.y;
                    c = over(c, float3(0.0), 0.3 * exp(-dot(q / float2(1.5, 0.35), q / float2(1.5, 0.35))) * band(p));
                    c = lrCar(c, q, normalize(float3(dot(ls, tg), -dot(ls, nr), 0.75)));
                }
                // The dog, sitting on the band at the bottom right, nodding to the beat.
                float ga = 0.375 * TAU;
                float2 ctr = float2(sin(ga), -cos(ga)) * (uR - 1.3 * uW);
                const float S = 2.1;
                float2 u = (p - ctr) / (uW * S);
                u.y = -u.y;
                if (length(u) < 1.75) {
                    c = over(c, float3(0.0), 0.35 * exp(-dot((u - float2(0.25, -0.85)) / float2(1.1, 0.35), (u - float2(0.25, -0.85)) / float2(1.1, 0.35))) * band(p));
                    u = rot(u - float2(0.0, -0.8), 0.06 * sin(uT * TAU / 1.5)) + float2(0.0, -0.8);
                    c = lrDog(c, u, normalize(float3(-0.5, 0.6, 0.7)));
                }
                return c;
            }
            """;

    static final String LOWRIDER_CHAT = """
            // Lowrider: a boulevard at sunset. The low sun sits on a hazy skyline, palms frame the
            // sides with fronds lit from behind, and a candy-paint lowrider rolls past every 60 s,
            // hopping on its hydraulics, chrome wheels throwing glints.
            float3 lrBev(float2 q, float2 b, float e) {
                float2 r = q / b;
                return normalize(float3(sign(r) * pow(clamp(abs(r), 0.0, 1.0), float2(e)) * 0.9, 1.0));
            }
            float lrPalm(float2 q, float s, float ph) {
                // q from the trunk foot, y up, width units scaled by s. Returns the distance.
                q /= s;
                float bend = 0.05 * q.y * q.y;
                float tr = abs(q.x - bend) - mix(0.022, 0.012, clamp(q.y, 0.0, 1.0));
                float d = max(tr, max(-q.y, q.y - 1.0));
                float2 t = q - float2(0.05, 1.0);
                for (int i = 0; i < 8; i++) {
                    float fi = float(i);
                    float an = mix(-0.35, 3.49, fi / 7.0) + 0.05 * sin(uT * TAU / 10.0 + fi + ph);
                    float2 dir = float2(cos(an), sin(an));
                    float2 p1 = dir * 0.2, p2 = p1 + float2(dir.x * 0.2, dir.y * 0.04 - 0.16);
                    float2 pa = t - p1, ba = p2 - p1;
                    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
                    float d1 = sdSeg(t, float2(0.0), p1) - 0.036, d2 = length(pa - ba * h) - 0.036 * (1.0 - h);
                    float fr = min(d1, d2) + 0.004 * smoothstep(0.3, 1.0, abs(sin(dot(t, dir.yx * float2(1.0, -1.0)) * 70.0)));
                    d = min(d, fr);
                }
                d = min(d, length(t + float2(0.0, 0.03)) - 0.04);
                return d * s;
            }
            float3 scene(float2 uv) {
                float H = uH(), x = uv.x, hz = H - 0.56, rd = H - 0.3;
                float a = uT * TAU / 120.0;
                // Sky: night purple at the top through coral to gold at the horizon, soft cloud bands.
                float s = clamp(uv.y / hz, 0.0, 1.0);
                float3 c = mix(float3(0.2, 0.1, 0.3), float3(0.62, 0.28, 0.5), smoothstep(0.0, 0.6, s));
                c = mix(c, float3(0.98, 0.52, 0.4), smoothstep(0.5, 0.88, s));
                c = mix(c, float3(1.0, 0.8, 0.42), smoothstep(0.86, 1.0, s));
                float2 sp = float2(0.5, hz - 0.03);
                float sd = length(uv - sp);
                c += float3(1.0, 0.6, 0.3) * 0.45 * exp(-sd * 5.0) * step(uv.y, hz + 0.1);
                float cl = fbm(float2(x * 2.5 + cos(a) * 0.4, uv.y * 12.0 + sin(a) * 0.4));
                c = mix(c, mix(float3(0.95, 0.5, 0.55), float3(1.0, 0.82, 0.6), s), smoothstep(0.55, 0.8, cl) * smoothstep(0.35, 0.8, s) * 0.45);
                c += float3(1.0, 0.95, 0.85) * step(0.995, hash2(floor(uv * 260.0))) * (1.0 - smoothstep(0.0, 0.35, s)) * (0.5 + 0.5 * sin(uT * TAU / 6.0 + hash2(floor(uv * 260.0)) * 40.0));
                // The low sun, banded by thin haze, half behind the skyline.
                float3 sun = mix(float3(1.0, 0.92, 0.55), float3(1.0, 0.5, 0.35), smoothstep(-0.18, 0.04, uv.y - sp.y));
                float bands = step(0.0, uv.y - sp.y + 0.05) * step(0.6, fract((uv.y - sp.y) * 40.0 + uT / 20.0));
                c = mix(c, sun * (1.0 - 0.25 * bands), fillp(sd - 0.2, 1.5));
                // Hazy skyline on the horizon (far, so washed into the sky).
                float bx = floor(x * 22.0);
                float bh = 0.02 + 0.05 * hash(bx) * (0.5 + abs(x - 0.5));
                float3 haze = mix(float3(0.62, 0.3, 0.45), float3(0.9, 0.5, 0.45), 0.4);
                c = mix(c, haze, step(hz - bh, uv.y) * step(uv.y, hz) * 0.75);
                if (uv.y > hz) {
                    // Boulevard: warm asphalt catching the sun in a long streak, dashed centre line.
                    float d = uv.y - hz;
                    float3 g = mix(float3(0.55, 0.3, 0.38), float3(0.16, 0.08, 0.14), smoothstep(0.0, 0.5, d));
                    g += float3(1.0, 0.6, 0.35) * 0.35 * exp(-abs(x - 0.5) * (4.0 + 40.0 * d)) * smoothstep(0.0, 0.05, d);
                    g *= 0.92 + 0.08 * vnoise(float2(x * 80.0, d * 300.0));
                    float lane = step(abs(uv.y - (hz + 0.2)), 0.004) * step(0.5, fract(x * 6.0));
                    c = mix(g, float3(1.0, 0.85, 0.55), lane * 0.6);
                    c = mix(c, float3(0.7, 0.45, 0.45), step(abs(uv.y - rd), 0.008));
                    if (uv.y > rd + 0.008) c = mix(float3(0.3, 0.16, 0.2), float3(0.12, 0.06, 0.1), smoothstep(0.0, 0.3, uv.y - rd)) * (0.9 + 0.1 * vnoise(uv * 90.0));
                }
                // The lowrider, rolling left to right every 60 s, bouncing as it goes.
                float k = fract(uT / 60.0);
                float cx = mix(-0.4, 1.4, clamp(k / 0.45, 0.0, 1.0));
                float hop = 0.012 * pow(abs(sin(uT * TAU / 1.5)), 3.0);
                float2 q = (uv - float2(cx, hz + 0.31)) / 1.6;
                if (abs(q.x) < 0.25 && q.y > -0.12 && q.y < 0.05) {
                    q.y = -q.y;
                    c *= 1.0 - 0.5 * exp(-dot(q / float2(0.2, 0.012), q / float2(0.2, 0.012)));
                    float tl = 0.15 * sin(uT * TAU / 1.5) * hop * 30.0 / 0.36;
                    float2 b = rot(q - float2(0.0, 0.045 + hop), tl * 0.1);
                    float body = sdBox(b, float2(0.17, 0.016)) - 0.012;
                    float cab = sdBox(b - float2(-0.03, 0.04), float2(0.06, 0.012)) - 0.012;
                    float3 L = normalize(float3(0.5 - cx, 0.4, 0.6));
                    float3 n = lrBev(b, float2(0.18, 0.028), 5.0);
                    float3 pt = mix(float3(0.3, 0.08, 0.42), float3(0.7, 0.26, 0.78), clamp(b.y / 0.03 + 0.5, 0.0, 1.0));
                    float dif = max(dot(n, L), 0.0);
                    float3 pc = pt * (0.35 + 0.8 * dif) + float3(1.0, 0.85, 0.6) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 50.0);
                    pc += float3(1.0, 0.7, 0.4) * pow(clamp(1.0 - n.z, 0.0, 1.0), 2.0) * 0.4;
                    pc += float3(1.0, 0.8, 0.4) * fillp((abs(b.y + 0.002) - 0.0015) * 1.6, 1.0) * 0.5;
                    float3 cn = lrBev(b - float2(-0.03, 0.04), float2(0.072, 0.024), 4.0);
                    float3 win = mix(float3(1.0, 0.72, 0.45), float3(0.3, 0.15, 0.35), clamp(b.y / 0.05, 0.0, 1.0));
                    float3 cc = mix(pt, win, step(abs(b.x + 0.03), 0.06) * step(abs(b.y - 0.04), 0.009)) * (0.4 + 0.8 * max(dot(cn, L), 0.0));
                    c = mix(c, float3(0.06, 0.03, 0.08), fillp((min(body, cab) - 0.002) * 1.6, 1.0));
                    c = mix(c, cc, fillp((cab) * 1.6, 1.0));
                    c = mix(c, pc, fillp((body) * 1.6, 1.0));
                    for (int i = 0; i < 2; i++) {
                        float2 w = q - float2(i == 0 ? 0.11 : -0.11, 0.022);
                        float r = length(w);
                        float3 wn = normalize(float3(w / 0.022, sqrt(max(1.0 - dot(w, w) / 0.000484, 0.0))));
                        float sp2 = smoothstep(0.6, 1.0, abs(sin(atan(w.y, w.x) * 6.0 + uT * TAU)));
                        float3 ch = mix(float3(0.45, 0.25, 0.45), float3(1.0, 0.85, 0.6), wn.y * 0.5 + 0.5) * (0.7 + 0.3 * sp2);
                        ch += pow(max(dot(wn, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 60.0);
                        c = mix(c, float3(0.04, 0.03, 0.05), fillp((r - 0.022) * 1.6, 1.0));
                        c = mix(c, ch, fillp((r - 0.014) * 1.6, 1.0));
                    }
                }
                // Palms at the sides, backlit: dark plum with a warm rim on the side facing the sun.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float side = i == 1 ? -1.0 : 1.0;
                    float fx = i == 0 ? 0.07 : (i == 1 ? 0.95 : 0.2);
                    float sc = i == 2 ? 0.42 : 0.6 + 0.08 * fi;
                    float2 q2 = float2((x - fx) * side, H - 0.12 - (i == 2 ? 0.1 : 0.0) - uv.y);
                    float pd = lrPalm(q2, sc, fi);
                    float pr = lrPalm(q2 + float2(0.006 * (0.5 - fx) * side * 2.0, -0.004), sc, fi);
                    float3 pc2 = mix(float3(0.16, 0.06, 0.16), float3(0.3, 0.15, 0.25), i == 2 ? 0.6 : 0.0);
                    pc2 = mix(pc2, float3(1.0, 0.62, 0.35), clamp((pr - pd) * uRes.x * 0.25, 0.0, 1.0) * 0.9);
                    c = mix(c, pc2, fillp(pd, 1.2));
                }
                return c;
            }
            """;

    static final String CAIRO_ROCK_RING = """
            // Cairo Rock: the Nile at dusk as the band, gold sun-glitter running along the water, red
            // picks, paw prints and notes riding round it. The sand cat (wide flat head, low black-tipped
            // ears, big eyes ringed white) sits at the bottom right with its red guitar's headstock
            // rising behind; a little felucca sails round the inside once per 12 s.
            float3 crN(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float crTri(float2 p, float2 p0, float2 p1, float2 p2) {
                float2 e0 = p1 - p0, e1 = p2 - p1, e2 = p0 - p2, v0 = p - p0, v1 = p - p1, v2 = p - p2;
                float2 pq0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 pq1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 pq2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float s = sign(e0.x * e2.y - e0.y * e2.x);
                float2 d = min(min(float2(dot(pq0, pq0), s * (v0.x * e0.y - v0.y * e0.x)), float2(dot(pq1, pq1), s * (v1.x * e1.y - v1.y * e1.x))), float2(dot(pq2, pq2), s * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * sign(d.y);
            }
            float3 crLit(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                float3 c = alb * (0.34 + 0.72 * dif + 0.22 * wr) + float3(1.0, 0.96, 0.86) * s;
                return clamp(c + float3(1.0, 0.7, 0.35) * rim * 0.35, 0.0, 1.0);
            }
            float4 crCat(float4 c, float2 u, float3 L) {
                // u: upright, y up, strokes.
                float2 m = float2(abs(u.x), u.y);
                // The guitar headstock behind the head: neck, a plain paddle, three pegs a side.
                float2 g = rot(u - float2(0.55, 0.6), -0.5);
                float neck = sdBox(g - float2(0.0, 0.5), float2(0.09, 0.5));
                float pad = sdBox(g - float2(0.0, 1.22), float2(0.17, 0.26)) - 0.06;
                float2 pg = float2(abs(g.x) - 0.3, g.y - 1.22 - 0.17 * clamp(floor((g.y - 1.22) / 0.17 + 0.5), -1.0, 1.0));
                float peg = length(pg) - 0.065;
                float head = sdEllipse(u, float2(1.08, 0.8));
                float2 ea = rot(m - float2(0.92, 0.3), -0.55);
                float ear = max(-ea.x - 0.12, abs(ea.y) * 0.85 + ea.x * 0.62 - 0.2) - 0.06;
                float all = min(min(min(head, ear), min(neck, pad)), peg);
                c = over(c, float3(0.1, 0.05, 0.03), fill(all - 0.11));
                float3 n = crN(g, float2(0.0, 0.9), float2(0.18, 0.9));
                c = over(c, crLit(float3(0.85, 0.85, 0.8), crN(pg, float2(0.0), float2(0.065)), L, 1.0, 40.0), fill(peg));
                c = over(c, crLit(float3(0.35, 0.2, 0.12), n, L, 0.6, 30.0), fill(neck));
                c = over(c, crLit(float3(0.85, 0.08, 0.12), crN(g, float2(0.0, 1.22), float2(0.23, 0.32)), L, 1.4, 50.0), fill(pad));
                c = over(c, float3(0.96, 0.92, 0.85), fill(abs(g.x) - 0.012) * step(abs(g.y - 0.55), 0.5) * fill(neck) * 0.8);
                // Ears low on the sides, black tips.
                n = crN(ea, float2(0.0), float2(0.34, 0.26));
                float3 ec = mix(float3(0.88, 0.72, 0.48), float3(0.08, 0.06, 0.05), smoothstep(0.08, 0.2, ea.x));
                c = over(c, crLit(ec, n, L, 0.2, 12.0), fill(ear));
                n = crN(u, float2(0.0), float2(1.08, 0.8));
                float3 fur = mix(float3(0.88, 0.72, 0.48), float3(0.99, 0.95, 0.88), smoothstep(-0.05, -0.45, u.y));
                // Forehead bars and a reddish line from each eye across the cheek.
                float bars = step(abs(fract(u.x * 4.0 + 0.5) - 0.5), 0.12) * step(0.45, u.y) * step(abs(u.x), 0.4);
                fur = mix(fur, float3(0.42, 0.26, 0.15), bars * 0.85);
                fur = mix(fur, float3(0.75, 0.42, 0.25), fill(abs(m.y + 0.04 + 0.25 * (m.x - 0.62)) - 0.035) * step(0.62, m.x) * step(m.x, 0.95));
                c = over(c, crLit(fur, n, L, 0.25, 16.0), fill(head));
                // Big greenish-yellow eyes ringed white, catching the light.
                float2 eq = m - float2(0.38, 0.08);
                c = over(c, float3(0.99, 0.97, 0.92), fill(sdEllipse(eq, float2(0.26, 0.24))));
                c = over(c, float3(0.12, 0.08, 0.05), fill(abs(sdEllipse(eq, float2(0.2, 0.18))) - 0.018));
                float3 en = crN(eq, float2(0.0), float2(0.19, 0.17));
                c = over(c, crLit(mix(float3(0.7, 0.75, 0.2), float3(0.45, 0.6, 0.2), clamp(-eq.y * 3.0 + 0.5, 0.0, 1.0)), en, L, 0.0, 10.0), fill(sdEllipse(eq, float2(0.19, 0.17))));
                c = over(c, float3(0.05, 0.04, 0.03), fill(sdEllipse(eq, float2(0.06, 0.14))));
                c = over(c, float3(1.0), fill(length(eq - float2(-0.06, 0.07)) - 0.045));
                // Muzzle, pink nose, whiskers.
                c = over(c, crLit(float3(0.99, 0.95, 0.88), crN(m, float2(0.13, -0.33), float2(0.2, 0.16)), L, 0.3, 16.0), fill(sdEllipse(m - float2(0.13, -0.33), float2(0.2, 0.16))));
                c = over(c, float3(0.82, 0.45, 0.45), fill(sdEllipse(u - float2(0.0, -0.21), float2(0.09, 0.06))));
                float wk = min(sdSeg(m, float2(0.3, -0.33), float2(0.85, -0.25)), sdSeg(m, float2(0.3, -0.38), float2(0.85, -0.45)));
                return over(c, float3(0.98, 0.96, 0.9), fill(wk - 0.012) * 0.8);
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                if (v > 1.15 || v < -5.0) return c;
                c = over(c, float3(0.04, 0.06, 0.14), fill(abs(v) - 0.64) * 0.85);
                // River tube: dusk blue water lit from the top left, gold glitter drifting along it.
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float spc = pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 36.0);
                float s = a * ringLen();
                float3 wat = mix(float3(0.2, 0.32, 0.6), float3(0.08, 0.12, 0.32), clamp(0.5 - v, 0.0, 1.0));
                float wv = vnoise(rot(p, -uT * TAU / 24.0) / uW * 1.8);
                float wv2 = vnoise(rot(p, uT * TAU / 12.0) / uW * 3.2 + 3.0);
                float gl = pow(clamp(wv * wv2 * 1.7, 0.0, 1.0), 5.0) * 1.6 * smoothstep(0.45, -0.2, v);
                wat *= 0.9 + 0.2 * wv;
                float3 col = wat * (0.5 + 0.65 * dif) + float3(1.0, 0.72, 0.3) * gl + float3(1.0, 0.9, 0.7) * spc * 0.4;
                c = over(c, col, band(p));
                // Riders: red picks, paw prints and notes.
                float id;
                float n = fit(2.6);
                float2 g = cells(p, n, uT / 24.0, id);
                float kind = mod(id, 3.0);
                float d;
                float3 mc;
                if (kind < 0.5) {
                    float2 r = rot(g, 0.3 * sin(uT * TAU / 3.0 + id));
                    d = crTri(r, float2(-0.26, 0.2), float2(0.26, 0.2), float2(0.0, -0.3)) - 0.1;
                    mc = float3(0.88, 0.1, 0.14);
                } else if (kind < 1.5) {
                    float2 m2 = float2(abs(g.x), g.y);
                    d = min(sdEllipse(g - float2(0.0, -0.08), float2(0.16, 0.13)), min(length(m2 - float2(0.17, 0.12)) - 0.07, length(m2 - float2(0.06, 0.2)) - 0.07));
                    mc = float3(0.99, 0.92, 0.75);
                } else {
                    d = min(sdEllipse(rot(g - float2(-0.1, -0.15), -0.4), float2(0.16, 0.11)), sdBox(g - float2(0.04, 0.05), float2(0.03, 0.22)));
                    d = min(d, sdBox(rot(g - float2(0.14, 0.22), 0.5), float2(0.12, 0.03)));
                    mc = float3(1.0, 0.8, 0.35);
                }
                float3 en = normalize(float3(-g * 1.2, 1.0));
                c = over(c, float3(0.02, 0.03, 0.1), fill(d - 0.05) * band(p) * 0.6);
                c = over(c, mc * (0.6 + 0.55 * max(dot(en, normalize(float3(-0.5, 0.6, 0.7))), 0.0)) + 0.25 * smoothstep(0.12, 0.0, length(g + float2(0.08, -0.08))), fill(d) * band(p));
                // A felucca: dark hull, tall white sail lit gold on one side, one lap per 12 s.
                float pos = uT / 12.0 + 0.05;
                float2 q = at(p, pos) / 1.3;
                if (abs(q.x) < 1.2 && q.y < 0.6 && q.y > -2.2) {
                    q.y = -q.y;
                    q.y -= 0.06 * sin(uT * TAU / 1.5);
                    float hull = max(sdEllipse(q - float2(0.0, 0.25), float2(0.8, 0.22)), q.y - 0.25);
                    float sl = crTri(q, float2(-0.55, 0.42), float2(0.4, 0.42), float2(0.3, 1.75));
                    c = over(c, float3(0.0, 0.0, 0.05), 0.3 * exp(-dot(q / float2(1.0, 0.3), q / float2(1.0, 0.3))) * band(p));
                    c = over(c, float3(0.05, 0.04, 0.06), fill(min(hull, sl) - 0.09));
                    c = over(c, mix(float3(0.45, 0.25, 0.14), float3(0.75, 0.48, 0.28), clamp(q.y * 3.0, 0.0, 1.0)), fill(hull));
                    c = over(c, mix(float3(0.98, 0.94, 0.85), float3(1.0, 0.75, 0.4), clamp(q.x + 0.3, 0.0, 1.0) * 0.6) * (0.85 + 0.15 * q.y / 1.7), fill(sl));
                }
                // The sand cat, sitting on the band at the bottom right, nodding to the beat.
                float ga = 0.375 * TAU;
                float2 ctr = float2(sin(ga), -cos(ga)) * (uR - 1.3 * uW);
                const float S = 1.9;
                float2 u = (p - ctr) / (uW * S);
                u.y = -u.y;
                if (length(u - float2(0.3, 0.6)) < 2.2) {
                    c = over(c, float3(0.0), 0.35 * exp(-dot((u - float2(0.25, -0.75)) / float2(1.2, 0.35), (u - float2(0.25, -0.75)) / float2(1.2, 0.35))) * band(p));
                    u = rot(u - float2(0.0, -0.8), 0.06 * sin(uT * TAU / 1.5)) + float2(0.0, -0.8);
                    c = crCat(c, u, normalize(float3(-0.5, 0.6, 0.7)));
                }
                return c;
            }
            """;

    static final String CAIRO_ROCK_CHAT = """
            // Cairo Rock: Cairo at dusk across the Nile. Far pyramids in haze, the lattice tower with its
            // lotus crown, a dome and a minaret, all lit from the low sun between them; the sun's path
            // glitters on the river and a felucca crosses once per 120 s. Papyrus at the bottom.
            float crTri(float2 q, float w, float h) { return max(abs(q.x) * h / w + q.y - h, -q.y) * w / length(float2(w, h)); }
            float3 crShade(float3 alb, float3 n, float3 L, float hz) {
                float dif = max(dot(n, L), 0.0);
                float3 c = alb * (float3(1.6, 1.05, 0.7) * dif + float3(0.32, 0.3, 0.5) * (0.6 + 0.4 * n.y));
                c += float3(1.0, 0.7, 0.4) * pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0) * 0.25;
                return mix(c, float3(0.95, 0.6, 0.45), hz);
            }
            float3 scene(float2 uv) {
                float H = uH(), x = uv.x, hz = H - 0.72;
                float a = uT * TAU / 120.0;
                float2 sp = float2(0.45, hz - 0.06);
                float3 L0 = float3(0.45, 0.0, 0.0);
                // Dusk sky: night blue on top, violet, orange then gold at the horizon.
                float s = clamp(uv.y / hz, 0.0, 1.0);
                float3 c = mix(float3(0.08, 0.12, 0.3), float3(0.38, 0.27, 0.5), smoothstep(0.1, 0.65, s));
                c = mix(c, float3(0.95, 0.52, 0.3), smoothstep(0.6, 0.92, s));
                c = mix(c, float3(1.0, 0.78, 0.4), smoothstep(0.9, 1.0, s));
                float sd = length(uv - sp);
                c += float3(1.0, 0.6, 0.3) * 0.5 * exp(-sd * 6.0);
                float cl = fbm(float2(x * 2.2 + cos(a) * 0.4, uv.y * 10.0 + sin(a) * 0.3));
                c = mix(c, mix(float3(0.55, 0.35, 0.55), float3(1.0, 0.7, 0.45), s), smoothstep(0.55, 0.8, cl) * smoothstep(0.4, 0.85, s) * 0.5);
                c += float3(1.0, 0.95, 0.85) * step(0.996, hash2(floor(uv * 260.0))) * (1.0 - smoothstep(0.0, 0.4, s)) * (0.5 + 0.5 * sin(uT * TAU / 10.0 + hash2(floor(uv * 260.0)) * 40.0));
                c = mix(c, float3(1.0, 0.9, 0.6), fillp(sd - 0.07, 1.5));
                // Far pyramids, faceted: the face towards the sun lit, the other in shadow, deep haze.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float px = 0.08 + fi * 0.13, w = 0.11 - fi * 0.025;
                    float2 q = float2(x - px, hz - uv.y);
                    float d = crTri(q, w, w * 0.95);
                    float3 n = normalize(float3(q.x > 0.0 ? 0.7 : -0.7, 0.4, 0.6));
                    float3 pc = crShade(float3(0.85, 0.65, 0.42), n, normalize(float3(sp.x - px, 0.15, 0.5)), 0.45 + 0.1 * fi);
                    c = mix(c, pc, fillp(d, 1.2));
                }
                // Skyline: houses in two hazy layers.
                float bx = floor(x * 30.0), bh = 0.015 + 0.04 * hash(bx);
                c = mix(c, float3(0.6, 0.38, 0.45), step(hz - bh, uv.y) * step(uv.y, hz) * step(0.3, x) * 0.8);
                float bx2 = floor(x * 18.0 + 0.5), bh2 = 0.01 + 0.03 * hash(bx2 + 9.0);
                c = mix(c, float3(0.38, 0.22, 0.32), step(hz - bh2, uv.y) * step(uv.y, hz) * step(0.5, x));
                // The tower: a tapering lattice shaft (round, lit on the sun side), the lotus crown on top.
                float tx = 0.74, ty = hz - uv.y;
                float tw = mix(0.028, 0.018, clamp(ty / 0.5, 0.0, 1.0));
                if (ty > 0.0 && ty < 0.6 && abs(x - tx) < 0.06) {
                    float u = (x - tx) / tw;
                    float3 n = normalize(float3(u, 0.0, sqrt(max(1.0 - u * u, 0.0))));
                    float lat = step(0.55, abs(sin((u * 1.2 + ty * 60.0) * 3.0)) * abs(sin((u * 1.2 - ty * 60.0) * 3.0)));
                    float3 tc = crShade(float3(0.82, 0.72, 0.62) * (1.0 - 0.35 * lat), n, normalize(float3(-0.9, 0.1, 0.4)), 0.12);
                    c = mix(c, tc, fillp(abs(x - tx) - tw, 1.0) * step(ty, 0.5));
                    float2 lq = float2(x - tx, ty - 0.5);
                    float ld = max(sdEllipse(lq - float2(0.0, 0.03), float2(0.045, 0.035)), -lq.y);
                    ld = min(ld, sdBox(lq - float2(0.0, 0.07), float2(0.004, 0.035)));
                    float pet = 0.004 * abs(sin(atan(lq.y, lq.x) * 6.0));
                    float3 ln = normalize(float3(lq.x / 0.045, 0.3, 0.7));
                    c = mix(c, crShade(float3(0.85, 0.75, 0.62), ln, normalize(float3(-0.9, 0.2, 0.4)), 0.1), fillp(ld + pet, 1.0));
                }
                // A dome and a minaret, the dome lit like a ball from the sun.
                float2 dq = float2(x - 0.88, hz - 0.05 - uv.y);
                if (abs(dq.x) < 0.1 && dq.y > -0.06 && dq.y < 0.3) {
                    float dd = max(length(dq) - 0.065, -dq.y);
                    dd = min(dd, sdBox(dq + float2(0.0, 0.03), float2(0.075, 0.03)));
                    float3 n = normalize(float3(dq / 0.065, sqrt(max(1.0 - dot(dq, dq) / 0.0042, 0.0))));
                    float3 L = normalize(float3(-0.9, 0.2, 0.4));
                    c = mix(c, crShade(float3(0.78, 0.6, 0.48), dq.y > 0.0 ? n : float3(0.0, 0.0, 1.0), L, 0.15), fillp(dd, 1.0));
                    float2 mq = dq - float2(-0.08, 0.0);
                    float md = min(sdBox(mq - float2(0.0, 0.12), float2(0.008, 0.12)), crTri(mq - float2(0.0, 0.24), 0.01, 0.05));
                    md = min(md, sdBox(mq - float2(0.0, 0.18), float2(0.013, 0.004)));
                    float3 mn = normalize(float3(clamp(mq.x / 0.009, -1.0, 1.0), 0.0, 0.6));
                    c = mix(c, crShade(float3(0.8, 0.66, 0.52), mn, L, 0.12), fillp(md, 1.0));
                }
                if (uv.y > hz) {
                    // The Nile: dark water, the sun's gold path broken by ripples, the skyline reflected.
                    float d = uv.y - hz;
                    float3 w = mix(float3(0.34, 0.3, 0.5), float3(0.08, 0.12, 0.28), smoothstep(0.0, 0.45, d));
                    float rp = vnoise(float2(x * 40.0, d * 300.0 / (0.1 + d)) + float2(cos(a), sin(a)) * 3.0);
                    float path = exp(-abs(x - sp.x) * (6.0 + 30.0 * d));
                    w += float3(1.0, 0.7, 0.35) * path * smoothstep(0.45, 0.75, rp) * 1.2;
                    w += float3(0.9, 0.5, 0.35) * 0.25 * exp(-d * 10.0);
                    c = w;
                    // Felucca: lateen sail lit gold, crossing every 120 s.
                    float fx = mix(1.2, -0.2, fract(uT / 120.0));
                    float2 fq = float2(x - fx, hz + 0.3 - uv.y);
                    fq.y -= 0.002 * sin(uT * TAU / 6.0);
                    if (abs(fq.x) < 0.12 && fq.y > -0.03 && fq.y < 0.25) {
                        float hull = max(sdEllipse(fq, float2(0.06, 0.014)), fq.y);
                        float2 sq = fq - float2(0.0, 0.01);
                        float sail = max(max(-sq.y, dot(sq - float2(0.05, 0.0), normalize(float2(1.0, 0.3)))), dot(sq - float2(-0.06, 0.0), normalize(float2(-0.85, 0.53))));
                        c = mix(c, float3(0.04, 0.05, 0.1), fillp(min(hull, sail) - 0.002, 1.0));
                        c = mix(c, float3(0.35, 0.2, 0.15), fillp(hull, 1.0));
                        c = mix(c, mix(float3(0.95, 0.85, 0.7), float3(1.0, 0.65, 0.35), clamp(0.5 - fq.x * 10.0, 0.0, 1.0)), fillp(sail, 1.0));
                        c = mix(c, float3(0.04, 0.05, 0.12), fillp(sdEllipse(fq + float2(0.0, 0.012), float2(0.055, 0.006)), 3.0) * 0.5);
                    }
                }
                // Papyrus at the bottom: stems with spiky fan heads, lit gold on the sun side.
                for (int i = 0; i < 14; i++) {
                    float fi = float(i);
                    float bx3 = fract(fi * 0.381 + 0.05) * 1.1 - 0.05, h = 0.07 + 0.16 * hash(fi) * (0.4 + abs(bx3 - 0.5) * 1.5);
                    float sw = 0.008 * sin(uT * TAU / 15.0 + fi);
                    float2 q = float2(x - bx3, H - uv.y);
                    float2 top = float2(sw + 0.02 * (hash(fi + 2.0) - 0.5), h);
                    float st = sdSeg(q, float2(0.0), top) - 0.003;
                    float2 hq = q - top;
                    float an = atan(hq.x, hq.y);
                    float fan = max(length(hq) - 0.05, abs(an) - 1.5) + 0.03 * smoothstep(0.2, 1.0, abs(sin(an * 6.0)));
                    float3 pc = mix(float3(0.05, 0.1, 0.07), float3(0.65, 0.55, 0.25), clamp((sp.x - bx3) * sign(hq.x + 0.001) * 2.0, 0.0, 1.0) * smoothstep(0.0, 0.05, length(hq)) * 0.7);
                    c = mix(c, mix(pc, float3(0.2, 0.18, 0.3), 0.3 * hash(fi + 5.0)), fillp(min(st, fan), 1.0));
                }
                return c;
            }
            """;

    static final String BLACK_ROSE_RING = """
            // Black Rose: a twisted thorned vine on a black velvet band, dark roses, petals and moons
            // riding round. A deep crimson rose (spiral petals, velvet wrap light, a dew drop) blooms at
            // the bottom right beside the black wolf's head; a petal falls from it every 6 s.
            float3 brN(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 brLit(float3 alb, float3 n, float3 L, float sp, float pw, float wrp) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.0);
                float3 c = alb * (0.3 + 0.75 * dif + wrp * wr) + float3(0.95, 0.95, 1.0) * s;
                return clamp(c + float3(0.75, 0.7, 1.0) * rim * 0.3, 0.0, 1.0);
            }
            float4 brRose(float4 c, float2 u, float3 L) {
                // Three rings of cupped petals from the outside in, then the tight spiral heart.
                float r = length(u), an = atan(u.y, u.x);
                c = over(c, float3(0.06, 0.0, 0.02), fill(r - 1.02 - 0.08 * cos(an * 5.0)));
                for (int i = 0; i < 3; i++) {
                    float fi = float(i), R = 0.95 - fi * 0.24, nP = 5.0 - fi;
                    float lob = cos((an + fi * 0.7) * nP);
                    float d = r - R * (0.82 + 0.18 * lob);
                    float e = clamp(r / R, 0.0, 1.0);
                    // A cupped petal: rim turned up to the light, darker in its hollow.
                    float3 n = normalize(float3(u / max(r, 0.001) * (e - 0.55) * 1.6, 1.0));
                    float3 pc = mix(float3(0.14, 0.0, 0.03), float3(0.45, 0.03, 0.1), smoothstep(0.4, 1.0, e) * (0.6 + 0.4 * lob));
                    c = over(c, float3(0.05, 0.0, 0.02), fill(d + 0.02) * 0.8);
                    c = over(c, brLit(pc, n, L, 0.35, 18.0, 0.35), fill(d + 0.06));
                }
                float sp = abs(fract((an / TAU) + r * 3.2) - 0.5);
                float3 hn = brN(u, float2(0.0), float2(0.3));
                float3 hc = mix(float3(0.12, 0.0, 0.03), float3(0.5, 0.05, 0.12), smoothstep(0.05, 0.3, sp));
                c = over(c, brLit(hc, hn, L, 0.3, 20.0, 0.3), fill(r - 0.3));
                // Dew drop with a sharp highlight.
                float2 dq = u - float2(0.42, 0.45);
                c = over(c, brLit(float3(0.55, 0.15, 0.25), brN(dq, float2(0.0), float2(0.1)), L, 2.0, 80.0, 0.0), fill(length(dq) - 0.1) * 0.9);
                return c;
            }
            float4 brWolf(float4 c, float2 u, float3 L) {
                float2 m = float2(abs(u.x), u.y);
                float head = smin(sdEllipse(u, float2(0.86, 0.72)), sdEllipse(m - float2(0.62, -0.25), float2(0.3, 0.3)), 0.2);
                float2 eq = m - float2(0.48, 0.6);
                float ear = max(max(-eq.y - 0.05, eq.y * 0.36 + abs(eq.x + eq.y * 0.2) - 0.24), eq.y - 0.72) - 0.03;
                float mz = sdEllipse(u - float2(0.0, -0.5), float2(0.34, 0.46));
                float all = min(min(head, ear), mz);
                c = over(c, float3(0.0), fill(all - 0.11));
                float3 n = brN(eq, float2(0.0, 0.25), float2(0.3, 0.55));
                c = over(c, brLit(mix(float3(0.16, 0.16, 0.2), float3(0.45, 0.4, 0.5), fill(ear + 0.12) * step(-0.05, eq.y) * 0.6), n, L, 0.2, 14.0, 0.1), fill(ear));
                n = brN(u, float2(0.0), float2(0.9, 0.78));
                float3 fur = float3(0.16, 0.16, 0.19) * (0.9 + 0.2 * vnoise(u * float2(6.0, 20.0)));
                c = over(c, brLit(fur, n, L, 0.35, 12.0, 0.15), fill(head));
                n = brN(u, float2(0.0, -0.5), float2(0.34, 0.46));
                c = over(c, brLit(float3(0.72, 0.72, 0.76), n, L, 0.3, 16.0, 0.15), fill(mz));
                c = over(c, brLit(float3(0.04, 0.04, 0.05), brN(u, float2(0.0, -0.3), float2(0.15, 0.1)), L, 1.4, 40.0, 0.0), fill(sdEllipse(u - float2(0.0, -0.3), float2(0.15, 0.1))));
                c = over(c, float3(0.05), fill(sdSeg(m, float2(0.0, -0.4), float2(0.0, -0.6)) - 0.025) + 0.0 * fill(sdSeg(m, float2(0.0, -0.6), float2(0.12, -0.66)) - 0.02));
                // Almond eyes, violet irises, a sharp catchlight.
                float2 ey = rot(m - float2(0.36, 0.12), 0.35);
                float eyd = sdEllipse(ey, float2(0.2, 0.11));
                c = over(c, float3(0.86, 0.86, 0.92), fill(eyd));
                c = over(c, float3(0.66, 0.42, 1.0), fill(length(ey) - 0.095));
                c = over(c, float3(0.05), fill(length(ey) - 0.035));
                c = over(c, float3(1.0), fill(length(ey - float2(-0.03, 0.03)) - 0.022));
                return over(c, float3(0.02), fill(abs(eyd) - 0.02));
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                if (v > 1.15 || v < -4.6) return c;
                c = over(c, float3(0.0), fill(abs(v) - 0.64) * 0.85);
                // Black velvet tube, lit from the top left with a soft violet sheen.
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float spc = pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 20.0);
                float3 col = float3(0.08, 0.06, 0.08) * (0.6 + 0.8 * dif) + float3(0.45, 0.3, 0.55) * spc * 0.35;
                // Two vine strands twisting round each other, the front one over, thorns on both.
                float s = a * ringLen(), tw = fit(4.0) / ringLen();
                float ph = s * tw * TAU;
                for (int i = 0; i < 2; i++) {
                    float sg = i == 0 ? 1.0 : -1.0;
                    float y = 0.24 * sin(ph) * sg, z = cos(ph) * sg;
                    float dv = v - y;
                    float th = 0.09 + 0.03 * z;
                    float3 vn = normalize(float3(0.0, dv / th, sqrt(max(1.0 - dv * dv / (th * th), 0.0))));
                    vn.y = -vn.y;
                    float3 vc = mix(float3(0.1, 0.18, 0.1), float3(0.2, 0.32, 0.16), 0.5 + 0.5 * z);
                    vc = vc * (0.45 + 0.8 * max(dot(vn, float3(0.0, 0.6, 0.8)), 0.0)) + 0.2 * pow(max(vn.y, 0.0), 8.0);
                    float tc = fract(s * tw * 4.0 + float(i) * 0.5) - 0.5;
                    float thorn = max(abs(tc) * 3.0 + (dv * sg) * 1.0 - 0.32, -(dv * sg));
                    col = mix(col, vc * (0.8 + 0.2 * z), fill(abs(dv) - th) * step(-0.2, z * sg * sg));
                    col = mix(col, float3(0.5, 0.42, 0.3) * (0.6 + 0.5 * dif), fill(thorn * 0.6) * fill(abs(dv) - 0.32));
                }
                c = over(c, col, band(p));
                // Riders: dark roses, crimson petals, pale moons.
                float id;
                float n = fit(3.2);
                float2 g = cells(p, n, uT / 24.0, id);
                float kind = mod(id, 3.0);
                float d;
                float3 mc;
                if (kind < 0.5) {
                    float an = atan(g.y, g.x);
                    d = length(g) - 0.3 * (0.85 + 0.15 * cos(an * 5.0));
                    mc = mix(float3(0.25, 0.01, 0.05), float3(0.6, 0.05, 0.14), abs(fract(an / TAU + length(g) * 3.0) - 0.5) * 2.0);
                } else if (kind < 1.5) {
                    float2 r = rot(g, 0.6 * sin(uT * TAU / 4.0 + id));
                    d = sdEllipse(r, float2(0.24, 0.14)) - 0.02 * r.x;
                    mc = float3(0.7, 0.06, 0.15);
                } else {
                    d = max(length(g) - 0.26, -(length(g - float2(0.11, 0.07)) - 0.22));
                    mc = float3(0.85, 0.88, 1.0);
                }
                float3 en = normalize(float3(-g * 1.2, 1.0));
                c = over(c, float3(0.0), fill(d - 0.05) * band(p) * 0.7);
                c = over(c, mc * (0.55 + 0.6 * max(dot(en, normalize(float3(-0.5, 0.6, 0.7))), 0.0)) + 0.2 * smoothstep(0.12, 0.0, length(g + float2(0.08, -0.08))), fill(d) * band(p));
                // The wolf at the bottom right, the rose beside it, lower on the band.
                float3 L = normalize(float3(-0.5, 0.6, 0.7));
                float ga = 0.375 * TAU;
                float2 ctr = float2(sin(ga), -cos(ga)) * (uR - 1.3 * uW);
                const float S = 1.9;
                float2 u = (p - ctr) / (uW * S);
                u.y = -u.y;
                if (length(u - float2(0.0, 0.3)) < 1.9) {
                    c = over(c, float3(0.0), 0.4 * exp(-dot((u - float2(0.2, -0.8)) / float2(1.1, 0.35), (u - float2(0.2, -0.8)) / float2(1.1, 0.35))) * band(p));
                    u = rot(u - float2(0.0, -0.8), 0.05 * sin(uT * TAU / 3.0)) + float2(0.0, -0.8);
                    c = brWolf(c, u, L);
                }
                float gb = 0.46 * TAU;
                float2 rc = float2(sin(gb), -cos(gb)) * (uR - 0.7 * uW);
                float2 w = (p - rc) / (uW * 1.6);
                w.y = -w.y;
                if (length(w) < 1.3) {
                    c = over(c, float3(0.0), 0.4 * exp(-dot((w - float2(0.25, -0.4)) / 0.9, (w - float2(0.25, -0.4)) / 0.9)) * band(p));
                    c = brRose(c, rot(w, 0.3 * sin(uT * TAU / 6.0) * 0.2), L);
                }
                // A petal falls from the rose every 6 s, tumbling and fading.
                float fk = fract(uT / 6.0);
                float2 fp = at(p, 0.46 + fk * 4.0 / ringLen()) - float2(0.0, -0.3 + 0.3 * sin(fk * TAU));
                float2 fr = rot(fp, fk * TAU * 1.0);
                float pd = sdEllipse(fr, float2(0.26 * (0.4 + 0.6 * abs(cos(fk * TAU * 2.0))), 0.15));
                c = over(c, mix(float3(0.45, 0.03, 0.1), float3(0.75, 0.1, 0.2), clamp(fr.y * 3.0 + 0.5, 0.0, 1.0)), fill(pd) * smoothstep(0.0, 0.1, fk) * (1.0 - smoothstep(0.6, 1.0, fk)));
                return c;
            }
            """;

    static final String BLACK_ROSE_CHAT = """
            // Black Rose: a full moon behind slow drifting cloud, a rose bush in silhouette along the
            // bottom with deep crimson blooms lit by the moon, petals falling slowly through the night.
            float3 brBloom(float3 c, float2 q, float s, float3 L) {
                // A rose seen from above and the side: layered cupped petals, moonlit rim, spiral heart.
                q /= s;
                float r = length(q), an = atan(q.y, q.x);
                if (r > 1.2) return c;
                c = mix(c, float3(0.02, 0.0, 0.01), fillp((r - 1.06 - 0.04 * cos(an * 5.0)) * s, 1.0));
                for (int i = 0; i < 3; i++) {
                    float fi = float(i), R = 1.0 - fi * 0.27, nP = 5.0 - fi;
                    float lob = cos((an + fi * 0.7) * nP);
                    float d = r - R * (0.9 + 0.1 * lob);
                    float e = clamp(r / R, 0.0, 1.0);
                    float3 n = normalize(float3(q / max(r, 0.001) * (e - 0.55) * 1.6, 1.0));
                    float3 pc = mix(float3(0.12, 0.0, 0.03), float3(0.42, 0.03, 0.1), smoothstep(0.4, 1.0, e) * (0.6 + 0.4 * lob));
                    float dif = max(dot(n, L), 0.0);
                    float3 col = pc * (0.35 + 0.9 * dif) + float3(0.6, 0.6, 0.85) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 16.0) * 0.25;
                    c = mix(c, float3(0.03, 0.0, 0.01), fillp((d + 0.03) * s, 1.0) * 0.8);
                    c = mix(c, col, fillp((d + 0.07) * s, 1.0));
                }
                float sp = abs(fract(an / TAU + r * 3.2) - 0.5);
                return mix(c, mix(float3(0.08, 0.0, 0.02), float3(0.35, 0.03, 0.09), smoothstep(0.05, 0.3, sp)), fillp((r - 0.3) * s, 1.0));
            }
            float3 scene(float2 uv) {
                float H = uH(), x = uv.x;
                float a = uT * TAU / 120.0;
                // Night sky: deep violet-black, a little lighter round the moon.
                float3 c = mix(float3(0.05, 0.04, 0.08), float3(0.1, 0.07, 0.14), uv.y / H);
                float2 mc = float2(0.72, 0.34);
                float md = length(uv - mc);
                c += float3(0.5, 0.5, 0.7) * 0.3 * exp(-md * 4.0) + float3(0.8, 0.8, 1.0) * 0.3 * exp(-(md - 0.15) * 25.0) * step(0.15, md);
                c += float3(0.9, 0.9, 1.0) * step(0.996, hash2(floor(uv * 250.0))) * smoothstep(0.25, 0.5, md) * (0.4 + 0.4 * sin(uT * TAU / 12.0 + hash2(floor(uv * 250.0)) * 50.0));
                // The full moon: a lit ball, limb darkened, soft maria and a few craters.
                if (md < 0.17) {
                    float2 mq = (uv - mc) / 0.15;
                    float3 n = normalize(float3(mq, sqrt(max(1.0 - dot(mq, mq), 0.0))));
                    float mar = fbm(mq * 1.6 + 3.0);
                    float3 alb = mix(float3(0.95, 0.96, 1.0), float3(0.78, 0.79, 0.88), smoothstep(0.5, 0.7, mar));
                    float cr = vnoise(mq * 9.0);
                    alb *= 1.0 - 0.06 * smoothstep(0.7, 0.9, cr);
                    float3 mcol = alb * (0.62 + 0.4 * max(dot(n, normalize(float3(-0.3, -0.25, 0.9))), 0.0)) * (0.85 + 0.15 * n.z);
                    c = mix(c, mcol, fillp(md - 0.15, 1.5));
                }
                // Clouds drifting over the moon, silver-edged where the moon lights them.
                float cy = uv.y - 0.34;
                float cl = fbm(float2(x * 3.0 + cos(a) * 1.2, cy * 9.0 + sin(a) * 0.6)) * 0.7 + 0.3 * vnoise(float2(x * 7.0 - cos(a) * 0.5, cy * 18.0 + sin(a) * 0.5));
                float band = exp(-cy * cy * 25.0);
                float cm = smoothstep(0.42, 0.7, cl) * band;
                float3 cc = mix(float3(0.12, 0.1, 0.18), float3(0.35, 0.33, 0.45), exp(-md * 6.0));
                cc += float3(0.7, 0.72, 0.9) * smoothstep(0.5, 0.58, cl) * (1.0 - smoothstep(0.6, 0.75, cl)) * exp(-md * 7.0) * 0.8;
                c = mix(c, cc, cm * 0.85);
                // Falling petals, tumbling slowly.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float per = i < 2 ? 40.0 : 60.0;
                    float k = fract(uT / per + hash(fi * 3.7));
                    float2 pp = float2(fract(hash(fi) + 0.08 * sin(k * TAU * 2.0 + fi)) * 0.9 + 0.05, -0.05 + k * (H + 0.1));
                    float2 q = rot(uv - pp, k * TAU * 3.0 + fi);
                    float fl = 0.4 + 0.6 * abs(cos(k * TAU * 4.0 + fi));
                    float pd = sdEllipse(q, float2(0.024 * fl, 0.015));
                    c = mix(c, mix(float3(0.35, 0.02, 0.08), float3(0.7, 0.1, 0.2), clamp(q.y * 40.0 + 0.5, 0.0, 1.0)), fillp(pd, 1.0) * 0.9);
                }
                // The rose bush along the bottom: dark leaves (moonlit tops), thorny canes, lit blooms.
                float by = H - 0.3 - 0.12 * pow(abs(x - 0.5) * 2.0, 2.0);
                float fo = fbm(uv * float2(14.0, 18.0) + 2.0);
                float bd = by + 0.08 * (fo - 0.5) - uv.y;
                if (bd < 0.02) {
                    float3 lc = mix(float3(0.02, 0.05, 0.03), float3(0.08, 0.14, 0.1), smoothstep(0.4, 0.75, fbm(uv * 40.0)));
                    lc += float3(0.25, 0.3, 0.45) * smoothstep(-0.03, 0.0, bd) * 0.6 + float3(0.1, 0.14, 0.2) * smoothstep(0.55, 0.75, fbm(uv * 60.0 + 5.0)) * 0.5;
                    c = mix(c, lc * (0.5 + 0.5 * smoothstep(-0.25, 0.0, bd)), fillp(bd, 1.5));
                }
                for (int i = 0; i < 2; i++) {
                    float sg = i == 0 ? 1.0 : -1.0;
                    float2 q = float2((x - 0.5) * sg - 0.33, H - uv.y);
                    float cx = 0.04 * sin(q.y * 9.0);
                    float cane = abs(q.x - cx) - 0.004;
                    float tq = fract(q.y * 28.0) - 0.5;
                    float th = max(abs(tq) * 0.03 + abs(q.x - cx) - 0.012, -0.0);
                    c = mix(c, float3(0.06, 0.1, 0.06), fillp(min(cane, th), 1.0) * step(q.y, 0.55));
                }
                float3 L = normalize(float3(0.4, 0.6, 0.6));
                c = brBloom(c, uv - float2(0.14, H - 0.36), 0.07, L);
                c = brBloom(c, uv - float2(0.86, H - 0.42), 0.075, L);
                c = brBloom(c, uv - float2(0.36, H - 0.2), 0.06, L);
                c = brBloom(c, uv - float2(0.62, H - 0.24), 0.065, L);
                c = brBloom(c, uv - float2(0.05, H - 0.12), 0.055, L);
                c = brBloom(c, uv - float2(0.95, H - 0.1), 0.05, L);
                return c;
            }
            """;

    static final String PHOENIX_RING = """
            // Phoenix: a band of dark coal split by glowing cracks, a heartbeat of light running round it
            // once per 3 s, flame feathers, flames and sparks riding along. The firebird (round, red-gold,
            // flame crest, a fan of fire feathers) sits at the bottom right, embers rising off its crest.
            float3 phN(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 phLit(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.5);
                float3 c = alb * (0.38 + 0.65 * dif + 0.3 * wr) + float3(1.0, 0.95, 0.8) * s;
                return clamp(c + float3(1.0, 0.75, 0.3) * rim * 0.5, 0.0, 1.0);
            }
            float phFlame(float2 q, float h, float w, float t) {
                // A flame tongue standing on q = 0, height h, flickering with t.
                float y = clamp(q.y / h, 0.0, 1.0);
                float x = q.x - 0.15 * w * sin(y * 5.0 + t) * y;
                return max(max(abs(x) - w * (1.0 - y) * sqrt(y + 0.15), -q.y), q.y - h);
            }
            float4 phBird(float4 c, float2 u, float3 L) {
                float t = uT * TAU;
                float2 m = float2(abs(u.x), u.y);
                // Tail: a fan of five fire feathers behind, to the right and down.
                float tail = 1e3;
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float an = 1.0 - fi * 0.3 + 0.06 * sin(t / 1.5 + fi);
                    float2 q = rot(u - float2(0.4, -0.05), -an);
                    tail = min(tail, sdEllipse(q - float2(0.7, 0.0), float2(0.55, 0.12 + 0.02 * sin(t + fi * 2.0))));
                }
                float body = sdEllipse(u - float2(0.0, -0.1), float2(0.72, 0.66));
                float crest = 1e3;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 q = rot(u - float2(-0.2 + fi * 0.24, 0.42), (fi - 1.0) * 0.55 + 0.15);
                    crest = min(crest, phFlame(q, 0.8 - abs(fi - 1.0) * 0.2 + 0.08 * sin(t * 2.0 + fi * 2.1), 0.27, t * 2.0 + fi));
                }
                float beak = max(sdEllipse(u - float2(-0.72, -0.02), float2(0.22, 0.1)), u.x - -0.58);
                beak = min(beak, max(sdEllipse(u - float2(-0.7, -0.02), float2(0.26, 0.11)), -u.x - 0.62 + (u.y + 0.02) * 1.2));
                float all = min(min(tail, body), min(crest, beak));
                // Warm glow round it, then a dark outline.
                c = over(c, float3(1.0, 0.45, 0.1), clamp(0.3 - all * 1.2, 0.0, 0.3));
                c = over(c, float3(0.2, 0.03, 0.02), fill(all - 0.1));
                // Fire feathers: emissive, white-gold at the root to red at the tip, flickering.
                float2 tq = u - float2(0.4, -0.05);
                float tr = length(tq) / 1.25;
                float fl = vnoise(float2(atan(tq.y, tq.x) * 6.0, tr * 5.0 - uT * 4.0));
                float3 fc = mix(float3(1.0, 0.92, 0.5), float3(0.95, 0.22, 0.08), smoothstep(0.15, 0.85, tr + 0.2 * fl));
                c = over(c, fc, fill(tail));
                // The body, lit: red-orange with soft feather rows and gold face.
                float3 n = phN(u, float2(0.0, -0.1), float2(0.72, 0.66));
                float row = smoothstep(0.6, 1.0, abs(sin(u.y * 14.0 + abs(u.x + 0.2) * 3.0)));
                float3 bc = mix(float3(0.95, 0.3, 0.1), float3(1.0, 0.62, 0.18), clamp(0.4 - u.y, 0.0, 1.0) * 0.6) * (1.0 - 0.15 * row * step(u.x, 0.2) * step(-0.4, u.x * 0.0 + u.y));
                float face = sdEllipse(u - float2(-0.3, 0.08), float2(0.34, 0.3));
                bc = mix(bc, float3(1.0, 0.78, 0.35), fill(face * 3.0));
                c = over(c, phLit(bc, n, L, 0.35, 18.0), fill(body));
                // A small wing over the side, gold-tipped feathers.
                float2 wq = rot(u - float2(0.28, -0.22), 0.5);
                float wing = sdEllipse(wq, float2(0.34, 0.18));
                c = over(c, float3(0.4, 0.06, 0.03), fill(wing - 0.04) * 0.4);
                float3 wcol = mix(float3(0.8, 0.16, 0.06), float3(1.0, 0.72, 0.25), smoothstep(0.05, 0.34, wq.x)) * (0.85 + 0.15 * step(0.5, fract(wq.y * 12.0)));
                c = over(c, phLit(wcol, phN(wq, float2(0.0), float2(0.34, 0.18)), L, 0.3, 16.0), fill(wing));
                c = over(c, float3(0.5, 0.08, 0.03), fill(crest - 0.04) * step(0.35, u.y));
                c = over(c, mix(float3(1.0, 0.95, 0.6), float3(1.0, 0.35, 0.08), clamp((u.y - 0.45) * 1.6, 0.0, 1.0)), fill(crest) * smoothstep(0.3, 0.5, u.y));
                c = over(c, phLit(float3(1.0, 0.75, 0.2), phN(u, float2(-0.7, -0.02), float2(0.25, 0.11)), L, 0.9, 40.0), fill(beak));
                c = over(c, float3(0.1, 0.02, 0.02), fill(length(u - float2(-0.36, 0.14)) - 0.085));
                return over(c, float3(1.0), fill(length(u - float2(-0.39, 0.17)) - 0.03));
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                if (v > 1.15 || v < -4.8) return c;
                c = over(c, float3(0.1, 0.02, 0.01), fill(abs(v) - 0.64) * 0.85);
                // Coal tube, lit from the top left, with glowing cracks that brighten as the heartbeat passes.
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float spc = pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 24.0);
                float2 pw = p / uW;
                float n1 = vnoise(pw * 1.4), n2 = vnoise(pw * 3.1 + 7.0);
                float crack = 1.0 - smoothstep(0.0, 0.08, abs(n1 - 0.5) + 0.03 * n2);
                float gp = fract(a - uT / 3.0 + 0.5) - 0.5;
                float beat = exp(-gp * gp * 300.0) + 0.5 * exp(-(gp + 0.05) * (gp + 0.05) * 600.0);
                float pulse = 0.5 + 0.5 * sin(uT * TAU / 1.5 + a * TAU * 2.0);
                float3 coal = float3(0.13, 0.06, 0.05) * (0.45 + 0.9 * dif) * (0.85 + 0.3 * n2) + float3(1.0, 0.8, 0.6) * spc * 0.25;
                float3 glow = mix(float3(0.9, 0.18, 0.04), float3(1.0, 0.85, 0.35), clamp(beat + 0.2 * pulse, 0.0, 1.0));
                coal = mix(coal, glow, crack * (0.45 + 0.25 * pulse + 0.6 * beat));
                // The heartbeat trace: a thin line with a spike, bright where the beat is.
                float ec = fract(a * fit(6.0)) - 0.5;
                float ey = 0.28 * exp(-ec * ec * 900.0) * sin(ec * 90.0) * 2.0;
                float tr = fill((abs(v + ey) - 0.04) * 1.0);
                coal += float3(1.0, 0.6, 0.25) * tr * (0.15 + 0.85 * beat);
                c = over(c, coal + float3(1.0, 0.4, 0.1) * beat * 0.25, band(p));
                // Riders: flame feathers, flames and sparks.
                float id;
                float cn = fit(3.0);
                float2 g = cells(p, cn, uT / 24.0, id);
                float kind = mod(id, 3.0);
                float d;
                float3 mc;
                if (kind < 0.5) {
                    float2 r = rot(g, 1.0);
                    d = sdEllipse(r, float2(0.3, 0.1));
                    mc = mix(float3(1.0, 0.85, 0.4), float3(0.95, 0.3, 0.1), clamp(r.x * 2.0 + 0.5, 0.0, 1.0));
                } else if (kind < 1.5) {
                    d = phFlame(g + float2(0.0, 0.26), 0.55 + 0.08 * sin(uT * TAU * 2.0 + id), 0.2, uT * TAU * 2.0 + id);
                    mc = mix(float3(1.0, 0.92, 0.5), float3(1.0, 0.35, 0.1), clamp(g.y * 1.6 + 0.6, 0.0, 1.0));
                } else {
                    float2 r = abs(rot(g, uT * TAU / 6.0));
                    d = min(max(r.x, r.y) - 0.03, r.x + r.y - 0.22) ;
                    d = min(sdSeg(r, float2(0.0), float2(0.24, 0.0)), sdSeg(r, float2(0.0), float2(0.0, 0.24))) - 0.035;
                    mc = float3(1.0, 0.95, 0.7);
                }
                c = over(c, float3(1.0, 0.5, 0.1), clamp(0.3 - d * 1.5, 0.0, 0.3) * band(p));
                c = over(c, mc, fill(d) * band(p));
                // The firebird at the bottom right, bobbing, embers rising off it.
                float3 L = normalize(float3(-0.5, 0.6, 0.7));
                float ga = 0.375 * TAU;
                float2 ctr = float2(sin(ga), -cos(ga)) * (uR - 1.3 * uW);
                const float S = 2.1;
                float2 u = (p - ctr) / (uW * S);
                u.y = -u.y;
                if (length(u - float2(0.4, 0.4)) < 1.9) {
                    c = over(c, float3(0.0), 0.35 * exp(-dot((u - float2(0.2, -0.8)) / float2(1.1, 0.35), (u - float2(0.2, -0.8)) / float2(1.1, 0.35))) * band(p));
                    for (int i = 0; i < 4; i++) {
                        float fi = float(i);
                        float ek = fract(uT / 2.0 + fi * 0.25);
                        float2 ep = float2(-0.3 + 0.5 * hash(fi) + 0.12 * sin(ek * TAU + fi), 0.6 + ek * 1.3);
                        c = over(c, float3(1.0, 0.7, 0.25), fill((length(u - ep) - 0.045 * (1.0 - ek)) * S) * (1.0 - ek));
                    }
                    u.y -= 0.05 * sin(uT * TAU / 1.5);
                    c = phBird(c, u, L);
                }
                return c;
            }
            """;

    static final String PHOENIX_CHAT = """
            // Phoenix: a bed of embers glowing along the bottom, sparks drifting up, a faint heartbeat
            // line along the top with a pulse running across it. The firebird rests in the embers and once
            // per 120 s rises through the dark with its wings of fire open, then is reborn in the coals.
            float phFl(float2 q, float h, float w, float t) {
                float y = clamp(q.y / h, 0.0, 1.0);
                float x = q.x - 0.2 * w * sin(y * 5.0 + t) * y;
                return max(max(abs(x) - w * (1.0 - y) * sqrt(y + 0.15), -q.y), q.y - h);
            }
            float crTriP(float2 q, float w, float h) { return max(abs(q.x) * h / w - q.y - h, q.y) * w / length(float2(w, h)); }
            float3 phBirdC(float3 c, float2 q, float op, float al) {
                // q in bird units (y up), op = how far the wings are open, al = opacity.
                float t = uT * TAU;
                float2 m = float2(abs(q.x), q.y);
                float fw = 1e3;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float an = mix(-0.9, 0.2 + fi * 0.32, op) + 0.08 * sin(t / 2.0 + fi);
                    float2 r = rot(m - float2(0.25, 0.1), -an);
                    fw = min(fw, sdEllipse(r - float2(0.9 * op + 0.2, 0.0), float2(0.55 * op + 0.25, 0.12 + 0.04 * fi * op)));
                }
                float tail = 1e3;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 r = rot(q - float2(0.0, -0.4), (fi - 1.0) * 0.3 + 0.05 * sin(t / 3.0 + fi));
                    tail = min(tail, phFl(float2(r.x, -r.y), 1.1 - abs(fi - 1.0) * 0.3, 0.2, t + fi));
                }
                float body = sdEllipse(q - float2(0.0, -0.05), float2(0.36, 0.48));
                float head = sdCircle(q - float2(0.0, 0.5), 0.24);
                float crest = 1e3;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 r = rot(q - float2((fi - 1.0) * 0.1, 0.66), (fi - 1.0) * 0.45);
                    crest = min(crest, phFl(r, 0.4 - abs(fi - 1.0) * 0.1 + 0.05 * sin(t * 2.0 + fi * 2.0), 0.12, t * 2.0 + fi));
                }
                float beak = crTriP(q - float2(0.0, 0.42), 0.07, 0.16);
                float fire = min(min(fw, tail), crest);
                float all = min(min(fire, body), min(head, beak));
                c += float3(1.0, 0.4, 0.08) * 0.45 * exp(-max(all, 0.0) * 7.0) * smoothstep(3.0, 2.2, length(q * float2(1.0, 1.3))) * al;
                float fl = vnoise(q * 5.0 - float2(0.0, uT * 3.0));
                float3 fc = mix(float3(1.0, 0.92, 0.55), float3(0.92, 0.2, 0.06), smoothstep(0.2, 1.4, length(q) + 0.3 * fl));
                c = mix(c, fc, clamp(0.5 - fire * 80.0, 0.0, 1.0) * al);
                // Lit body and head: the glow of its own fire as the key light, from below.
                float3 L = normalize(float3(0.0, -0.5, 0.8));
                float2 e = (q - float2(0.0, -0.05)) / float2(0.36, 0.48);
                float3 n = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.05));
                float3 bc = float3(0.95, 0.3, 0.1) * (0.45 + 0.7 * max(dot(n, L), 0.0)) + float3(1.0, 0.8, 0.4) * pow(1.0 - n.z, 2.0) * 0.5;
                c = mix(c, float3(0.25, 0.04, 0.02), clamp(0.5 - (min(body, head) - 0.012) * 80.0, 0.0, 1.0) * al);
                c = mix(c, bc, clamp(0.5 - body * 80.0, 0.0, 1.0) * al);
                float2 h2 = (q - float2(0.0, 0.5)) / 0.24;
                float3 hn = normalize(float3(h2, sqrt(max(1.0 - dot(h2, h2), 0.0)) + 0.05));
                float3 hc = float3(1.0, 0.72, 0.3) * (0.5 + 0.6 * max(dot(hn, normalize(float3(-0.3, 0.4, 0.8))), 0.0));
                c = mix(c, hc, clamp(0.5 - head * 80.0, 0.0, 1.0) * al);
                c = mix(c, float3(1.0, 0.85, 0.3), clamp(0.5 - beak * 80.0, 0.0, 1.0) * al);
                c = mix(c, float3(0.1, 0.02, 0.02), clamp(0.5 - (length(m - float2(0.1, 0.54)) - 0.035) * 80.0, 0.0, 1.0) * al);
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), x = uv.x;
                // Night, warm at the bottom from the coals.
                float3 c = mix(float3(0.06, 0.03, 0.04), float3(0.16, 0.05, 0.03), smoothstep(0.3, 1.0, uv.y / H));
                // The heartbeat line along the top, a pulse running across every 10 s.
                float ly = 0.17, lx = fract(x * 2.0) - 0.5;
                float ecg = 0.03 * exp(-lx * lx * 400.0) * sin(lx * 70.0) - 0.012 * exp(-(lx + 0.12) * (lx + 0.12) * 900.0);
                float pk = fract(uT / 10.0) * 1.4 - 0.2;
                float pb = exp(-(x - pk) * (x - pk) * 60.0) * step(x, pk + 0.02);
                c += float3(1.0, 0.4, 0.15) * fillp(abs(uv.y - ly - ecg) - 0.0015, 1.2) * (0.25 + 0.75 * pb);
                c += float3(1.0, 0.5, 0.2) * 0.25 * pb * exp(-abs(uv.y - ly) * 30.0);
                // The ember bed: dark coal lit from below, glowing cracks breathing slowly.
                float by = H - 0.22 + 0.03 * sin(x * 7.0) + 0.02 * vnoise(float2(x * 20.0, 0.0));
                float a = uT * TAU / 120.0;
                c += float3(1.0, 0.35, 0.08) * 0.35 * exp(-(by - uv.y) * 8.0) * step(uv.y, by);
                if (uv.y > by) {
                    float2 cq = uv * float2(18.0, 18.0);
                    float n1 = vnoise(cq), n2 = vnoise(cq * 2.3 + 5.0);
                    float cr = 1.0 - smoothstep(0.0, 0.07, abs(n1 - 0.5) + 0.03 * n2);
                    float br = 0.6 + 0.4 * sin(uT * TAU / 6.0 + n2 * 6.0);
                    float3 coal = float3(0.12, 0.05, 0.04) * (0.6 + 0.6 * n2) * (1.0 + 0.6 * smoothstep(0.0, 0.03, uv.y - by) * (1.0 - n1));
                    coal = mix(coal, mix(float3(0.9, 0.2, 0.04), float3(1.0, 0.75, 0.3), br * 0.6), cr * br);
                    c = mix(c, coal, fillp(by - uv.y, 1.2));
                }
                // Sparks drifting up out of the coals.
                for (int i = 0; i < 8; i++) {
                    float fi = float(i);
                    float per = i < 4 ? 12.0 : 20.0;
                    float k = fract(uT / per + hash(fi * 2.3));
                    float2 sp = float2(fract(hash(fi) + 0.03 * sin(k * TAU * 2.0 + fi)), H - 0.2 - k * 0.9);
                    float sd = length(uv - sp);
                    c += float3(1.0, 0.6, 0.2) * (exp(-sd * 400.0) + 0.3 * exp(-sd * 90.0)) * (1.0 - k);
                }
                // The firebird: resting in the coals, rising once per 120 s with wings open, reborn.
                float k = fract(uT / 120.0);
                float rise = smoothstep(0.55, 0.85, k);
                float op = smoothstep(0.5, 0.65, k) * (1.0 - smoothstep(0.9, 0.97, k));
                float al = 1.0 - smoothstep(0.82, 0.9, k) * (1.0 - smoothstep(0.95, 1.0, k));
                float2 bp = float2(0.5, mix(H - 0.28, 0.5, rise));
                float sc = 0.17 + 0.05 * op;
                float2 q = (uv - bp) / sc;
                q.y = -q.y;
                q.y -= 0.04 * sin(uT * TAU / 3.0);
                if (length(q * float2(1.0, 1.3)) < 3.0) c = phBirdC(c, q, op, al);
                return c;
            }
            """;

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 42: return LOWRIDER_RING;
            case 43: return CAIRO_ROCK_RING;
            case 44: return BLACK_ROSE_RING;
            case 45: return PHOENIX_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 42: return LOWRIDER_CHAT;
            case 43: return CAIRO_ROCK_CHAT;
            case 44: return BLACK_ROSE_CHAT;
            case 45: return PHOENIX_CHAT;
            default: return null;
        }
    }
}
