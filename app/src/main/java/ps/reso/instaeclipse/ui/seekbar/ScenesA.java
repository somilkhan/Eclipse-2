package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesA {

    private ScenesA() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 1: return DUCK_RING;
            case 2: return CAT_RING;
            case 3: return ANIME_RING;
            case 4: return SNAIL_RING;
            case 5: return CUTE_RING;
            case 6: return GLASS_RING;
            case 7: return GAMING_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 1: return DUCK_CHAT;
            case 2: return CAT_CHAT;
            case 3: return ANIME_CHAT;
            case 4: return SNAIL_CHAT;
            case 5: return CUTE_CHAT;
            case 6: return GLASS_CHAT;
            case 7: return GAMING_CHAT;
            default: return null;
        }
    }

    // Duck: the ring is a strip of pond water with ripples running along it; three ducklings
    // paddle round it in a line, bobbing, each pushing a little V of a wake.
    static final String DUCK_RING = """
            // Lit ball: normal of an ellipsoid blob at q (centre c, radii r), z towards the viewer.
            float3 duckN(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 duckLit(float3 alb, float3 n, float3 L, float sp) {
                float dif = max(dot(n, L), 0.0);
                float3 h = normalize(L + float3(0.0, 0.0, 1.0));
                float s = pow(max(dot(n, h), 0.0), 28.0) * sp;
                float rim = pow(1.0 - n.z, 3.0);
                return alb * (0.52 + 0.62 * dif) + float3(1.0, 0.98, 0.9) * s + float3(1.0, 0.85, 0.5) * rim * 0.3;
            }
            float4 duckling(float4 c, float2 q, float3 L) {
                // q: x forward, y up (towards the avatar), strokes. L: key light in this frame.
                float body = sdEllipse(q - float2(-0.05, 0.22), float2(0.78, 0.46));
                float head = sdCircle(q - float2(0.42, 0.88), 0.38);
                float tail = sdEllipse(rot(q - float2(-0.78, 0.42), -0.6), float2(0.2, 0.1));
                float d = smin(smin(body, head, 0.18), tail, 0.1);
                float beak = sdEllipse(q - float2(0.86, 0.8), float2(0.26, 0.11));
                float edge = min(d, beak) - 0.12;
                c = over(c, float3(0.24, 0.14, 0.04), fill(edge) * 0.85);
                float hb = clamp((head - body) * 3.0 + 0.5, 0.0, 1.0);
                float3 n = normalize(mix(duckN(q, float2(0.42, 0.88), float2(0.38)), duckN(q, float2(-0.05, 0.22), float2(0.78, 0.46)), hb));
                float3 yel = mix(float3(1.0, 0.74, 0.12), float3(1.0, 0.9, 0.38), clamp(q.y * 0.6 + 0.3, 0.0, 1.0));
                c = over(c, clamp(duckLit(yel, n, L, 0.55), 0.0, 1.0), fill(d));
                // the wing: a raised feather patch with its own soft shadow
                float wing = sdEllipse(rot(q - float2(-0.2, 0.32), 0.15), float2(0.44, 0.2));
                c = over(c, float3(0.7, 0.42, 0.05), fill(wing - 0.04) * 0.2);
                float3 wn = duckN(q, float2(-0.24, 0.36), float2(0.44, 0.2));
                c = over(c, clamp(duckLit(float3(1.0, 0.74, 0.18), wn, L, 0.3), 0.0, 1.0), fill(wing) * 0.9);
                float3 bn = duckN(q, float2(0.86, 0.8), float2(0.26, 0.11));
                c = over(c, clamp(duckLit(float3(1.0, 0.42, 0.06), bn, L, 0.8), 0.0, 1.0), fill(beak));
                c = over(c, float3(0.06, 0.04, 0.03), fill(sdCircle(q - float2(0.55, 0.98), 0.09)));
                c = over(c, float3(1.0), fill(sdCircle(q - float2(0.58, 1.02), 0.035)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                // Pond water: deep at the inner edge, light at the outer, ripples running round and
                // sun glints that twinkle on the crests.
                float k = fit(2.2);
                float rip = sin((a * k - uT / 3.0) * TAU + v * 2.0);
                float rip2 = sin((a * k * 1.7 + uT / 4.0) * TAU - v * 3.0);
                float3 water = mix(float3(0.08, 0.36, 0.48), float3(0.4, 0.78, 0.86), clamp(v + 0.5, 0.0, 1.0));
                water += smoothstep(0.55, 1.0, rip) * 0.18 + smoothstep(0.7, 1.0, rip * rip2) * 0.12;
                float gl = vnoise(float2(a * ringLen() * 1.3 - uT * 0.8, v * 4.0 + uT * 0.6));
                water += float3(1.0, 0.98, 0.9) * smoothstep(0.78, 0.92, gl) * smoothstep(0.1, -0.4, v) * 0.7;
                c = over(c, water, band(p));
                c = over(c, float3(1.0), fill(abs(v - 0.12 * rip) - 0.06) * band(p) * 0.3);
                // Three ducklings in a line, one lap every 12 s, lit from the top left of the screen.
                float sp = 3.2 / ringLen();
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float pos = uT / 12.0 - fi * sp;
                    float2 q = at(p, pos);
                    if (abs(q.x) > 3.0 || q.y > 1.2 || q.y < -2.6) continue;
                    q.y = -q.y;
                    float g = pos * TAU;
                    float2 tg = float2(cos(g), sin(g)), nr = float2(sin(g), -cos(g)), Ls = normalize(float2(-0.55, -0.83));
                    float3 L = normalize(float3(dot(Ls, tg), -dot(Ls, nr), 0.75));
                    float bob = 0.07 * sin(uT * TAU / 1.5 + fi * 2.0);
                    float sc = fi == 0.0 ? 1.3 : 1.05;
                    q = (q - float2(0.0, bob)) / sc;
                    // Wake: a soft V behind each one, and its shadow on the water.
                    float wk = abs(abs(q.y + 0.05) - (-q.x - 0.6) * 0.35);
                    float wm = step(q.x, -0.7) * smoothstep(-2.6, -0.8, q.x);
                    c = over(c, float3(1.0), fill(wk - 0.06) * wm * band(p) * 0.6);
                    c = over(c, float3(0.0, 0.08, 0.12), fill(sdEllipse(q - float2(-L.x * 0.25, -0.1 - L.y * 0.1), float2(0.85, 0.16)) - 0.1) * band(p) * 0.35);
                    c = duckling(c, q, L);
                }
                return c;
            }
            """;

    // Duck: a pond seen from above. Lily pads drift on slow currents, one carries a lotus, sunlight
    // ripples on the water and a mother duck leads two ducklings across now and then.
    static final String DUCK_CHAT = """
            // Sun from the top left, z towards the viewer (we look straight down on the pond).
            float3 duckLitC(float3 alb, float3 n, float sp) {
                float3 L = normalize(float3(-0.5, -0.6, 0.62));
                float dif = clamp(dot(n, L) * 0.8 + 0.2, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return alb * (0.32 + 0.85 * dif) + float3(1.0, 0.97, 0.9) * s + float3(0.5, 0.75, 0.8) * rim * 0.25;
            }
            float3 duckDome(float2 e) { return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.05)); }
            // A duck from above, heading +x, size s: shadow on the water, round body, head, bill, wing folds.
            float3 duckTop(float3 c, float2 q, float s, float3 yel) {
                q /= s;
                if (abs(q.x) > 0.1 || abs(q.y) > 0.07) return c;
                float body = sdEllipse(q, float2(0.034, 0.022));
                float head = sdCircle(q - float2(0.03, 0.0), 0.013);
                float d = smin(body, head, 0.006);
                c *= 1.0 - 0.45 * clamp(0.5 - (smin(sdEllipse(q - float2(0.008, 0.01), float2(0.036, 0.024)), sdCircle(q - float2(0.038, 0.01), 0.013), 0.006)) * s * uRes.x / 5.0, 0.0, 1.0);
                // a V of ripples behind it
                float wk = abs(abs(q.y) - (-q.x - 0.03) * 0.45) - 0.0016;
                c = mix(c, float3(0.75, 0.9, 0.9), fillp(wk * s, 1.2) * step(q.x, -0.03) * smoothstep(-0.1, -0.035, q.x) * 0.5);
                float3 n = duckDome(clamp(head < body ? (q - float2(0.03, 0.0)) / 0.013 : q / float2(0.034, 0.022), -1.0, 1.0));
                c = mix(c, float3(0.2, 0.12, 0.04), fillp(d * s - 0.0012, 1.2));
                c = mix(c, duckLitC(yel, n, 0.45), fillp(d * s, 1.2));
                float wing = sdEllipse(float2(q.x + 0.006, abs(q.y) - 0.011), float2(0.02, 0.007));
                c = mix(c, duckLitC(yel * 0.85, duckDome(clamp(float2(q.x + 0.006, abs(q.y) - 0.011) / float2(0.02, 0.007), -1.0, 1.0)), 0.3), fillp(wing * s, 1.0) * 0.8);
                float bk = sdEllipse(q - float2(0.045, 0.0), float2(0.008, 0.005));
                c = mix(c, duckLitC(float3(1.0, 0.45, 0.08), duckDome(clamp((q - float2(0.045, 0.0)) / float2(0.008, 0.005), -1.0, 1.0)), 0.6), fillp(bk * s, 1.0));
                c = mix(c, float3(0.05), fillp(sdCircle(float2(q.x - 0.034, abs(q.y) - 0.006), 0.0022) * s, 1.0));
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float a = t * TAU / 120.0;
                float2 lo = float2(cos(a), sin(a));
                // Water: deep teal, a soft sky sheen from the top left and moving sun ripples.
                float3 c = mix(float3(0.2, 0.46, 0.48), float3(0.07, 0.25, 0.3), clamp(uv.y / H * 0.8 + uv.x * 0.2, 0.0, 1.0));
                float n = fbm(uv * 5.0 + lo * 0.6);
                float n2 = vnoise(uv * 13.0 - lo * 1.2);
                c += smoothstep(0.5, 0.85, n) * float3(0.08, 0.12, 0.11);
                c += float3(0.9, 0.95, 0.85) * smoothstep(0.72, 0.86, n2 * n * 1.6) * 0.12;
                // Ripples opening at a few spots, each every 10 s.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 o = float2(0.2 + 0.6 * hash(fi * 3.1), H * (0.2 + 0.6 * hash(fi * 7.3)));
                    float k = fract(t / 10.0 + fi * 0.37);
                    float r = length(uv - o) - k * 0.25;
                    c += (fillp(abs(r) - 0.0015, 2.0) - 0.6 * fillp(abs(r + 0.004) - 0.0015, 2.0)) * (1.0 - k) * 0.16;
                }
                // Lily pads at the sides and the bottom: cupped leaves with a notch and veins, lifting off the
                // water on their shadows; one carries a lotus.
                for (int i = 0; i < 7; i++) {
                    float fi = float(i);
                    float side = mod(fi, 2.0) * 2.0 - 1.0;
                    float2 o = fi < 5.0 ? float2(0.5 + side * (0.44 + 0.06 * hash(fi * 1.3)), H * (0.12 + 0.17 * fi + 0.05 * hash(fi))) : float2(0.25 + 0.45 * (fi - 5.0), H - 0.08);
                    o += 0.012 * float2(sin(a + fi), cos(a * 2.0 + fi));
                    float rr = 0.075 + 0.04 * hash(fi * 2.3);
                    float2 q = rot(uv - o, fi * 1.7 + sin(a + fi) * 0.25);
                    if (length(q) > rr * 1.5) continue;
                    c *= 1.0 - 0.4 * fillp(sdCircle(q - rot(float2(0.012, 0.014), fi * 1.7), rr), 12.0);
                    float an = atan(q.y, q.x);
                    float pad = max(sdCircle(q, rr), (0.32 - abs(an)) * length(q));
                    float e = clamp(length(q) / rr, 0.0, 1.0);
                    float3 nn = normalize(float3(q / rr * (0.15 + 0.7 * e * e * e), 1.0));
                    float3 g = mix(float3(0.2, 0.44, 0.18), float3(0.36, 0.6, 0.26), hash(fi));
                    g *= 0.94 + 0.06 * cos(an * 16.0) * smoothstep(0.15, 0.6, e);
                    c = mix(c, float3(0.08, 0.2, 0.08), fillp(pad - 0.002, 1.5));
                    c = mix(c, duckLitC(g, nn, 0.35), fillp(pad, 1.5));
                    if (i == 1) {
                        float pet = length(q) - rr * 0.5 * (0.6 + 0.4 * abs(cos(an * 3.0 + 0.5)));
                        float pet2 = length(q) - rr * 0.33 * (0.6 + 0.4 * abs(cos(an * 3.0 + 1.55)));
                        float3 pn = normalize(float3(q / rr * 1.4, 1.0));
                        c *= 1.0 - 0.35 * fillp(length(q - float2(0.01, 0.012)) - rr * 0.5, 8.0);
                        c = mix(c, float3(0.5, 0.2, 0.3), fillp(pet - 0.002, 1.2));
                        c = mix(c, duckLitC(float3(0.98, 0.68, 0.78), pn, 0.5), fillp(pet, 1.2));
                        c = mix(c, duckLitC(float3(1.0, 0.8, 0.86), pn, 0.6), fillp(pet2, 1.2));
                        c = mix(c, duckLitC(float3(1.0, 0.85, 0.3), duckDome(q / (rr * 0.1)), 0.6), fillp(length(q) - rr * 0.1, 1.2));
                    }
                }
                // Once a minute a mother duck leads two ducklings across the lower part of the pond.
                float k = fract(t / 60.0);
                float2 path = float2(-0.25 + k * 1.6, H * 0.8 + sin(k * TAU) * 0.04);
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 q = uv - path + float2(fi * 0.12, sin(t * TAU / 2.0 + fi) * 0.003 + (fi == 1.0 ? 0.03 : (fi == 2.0 ? -0.028 : 0.0)));
                    c = duckTop(c, q, fi == 0.0 ? 2.2 : 1.25, fi == 0.0 ? float3(0.86, 0.72, 0.42) : float3(1.0, 0.8, 0.2));
                }
                return c;
            }
            """;

    // ART-BEGIN
    // Cat: the same black cat as the reels seek bar (SeekBarShaders.CAT: same model, same walk cycle,
    // same paper cut-out edge), walking round the inside of the ring with its paws on the band.
    // It stays a rigid model in its own frame on the ring, never bent along the path. The band is the
    // seek bar's paper line, with paw prints pressed into it that fade behind the cat.
    // Shared by the full ring and the small one (ScenesSmallA.CAT). Units: K per stroke, y up from the band.
    static final String CAT_WALK = """
            const float3 FUR = float3(0.085, 0.08, 0.10);
            const float3 PAPER = float3(1.0, 0.94, 0.85);
            float sat1(float x) { return clamp(x, 0.0, 1.0); }
            float c2(float2 p, float2 a, float2 b, float ra, float rb) { float2 pa = p - a, ba = b - a; float h = sat1(dot(pa, ba) / dot(ba, ba)); return length(pa - ba * h) - mix(ra, rb, h); }
            // One leg, as on the seek bar at a walk: planted while it carries weight, lifted and folded while it swings.
            float catLeg(float2 p, float2 hip, float ph, float fr) {
                float sw = sat1((ph - 0.62) / 0.38), e = sw * sw * (3.0 - 2.0 * sw);
                float x = ph < 0.62 ? mix(2.9, -2.9, ph / 0.62) : mix(-2.9, 2.9, e), up = sin(sw * 3.1416) * 1.9;
                float2 f = float2(hip.x + fr * 0.5 + x, 1.0 + up);
                float2 k = mix(hip, f, 0.52) + float2((1.0 - 2.0 * fr) * -0.5 + (fr * 1.6 - 0.3) * sin(sw * 3.1416), 0.2);
                float d = smin(c2(p, hip, k, 2.3, 1.65), c2(p, k, f, 1.6, 1.05), 0.5);
                return smin(d, c2(p, f - float2(0.1, 0.05), f + float2(0.75, -0.1), 0.95, 0.85), 0.4);
            }
            // The tail: a chain of links that swings from the root out (8 swings a loop).
            float catTail(float2 p) {
                float w = sin(uT * TAU / 3.0);
                float2 a = float2(-6.6, 10.4);
                float r = 1e3; float ang = 2.45 + 0.12 * w;
                for (int i = 0; i < 7; i++) {
                    float f = float(i);
                    float2 b = a + 1.95 * float2(cos(ang), sin(ang));
                    r = min(r, c2(p, a, b, 1.12 - 0.03 * f, 1.09 - 0.03 * f));
                    a = b;
                    ang += (f < 2.5 ? -0.36 : 0.30) + 0.17 * sin(uT * TAU / 3.0 - 0.8 * f - 0.6);
                }
                return r;
            }
            // The cat at q (seek bar units: y up, paws on y = 0, facing +x), cyc = steps walked.
            // pu = units per pixel, so the paper edge and the eye stay readable at ring size.
            float4 catDraw(float4 col, float2 q, float cyc, float pu) {
                q.x += 1.2;
                if (q.x < -26.0 || q.x > 17.0 || q.y < -4.0 || q.y > 22.0) return col;
                float bob = 0.32 * sin(cyc * 12.566);
                float2 b = q - float2(0.0, bob);
                float nh = catLeg(q, float2(-4.6, 7.4), fract(cyc), 0.0), nf = catLeg(q, float2(4.4, 7.4), fract(cyc + 0.25), 1.0);
                float fh = catLeg(q, float2(-3.9, 7.4), fract(cyc + 0.5), 0.0), ff = catLeg(q, float2(5.1, 7.4), fract(cyc + 0.75), 1.0);
                float body = c2(b, float2(-4.4, 8.5), float2(4.6, 8.7), 3.75, 3.55);
                body = max(body, b.y - 12.0 - 0.02 * (b.x + 0.5) * (b.x + 0.5));
                float2 hp = rot(b - float2(7.6, 14.0 + 0.25 * sin(cyc * 12.566 + 1.2)), -0.10);
                body = smin(body, c2(b, float2(4.6, 9.2), float2(7.2, 13.0), 3.3, 2.5), 1.6);
                float head = smin(length(hp * float2(0.95, 1.0)) - 3.25, c2(hp, float2(1.0, -0.5), float2(3.6, -0.75), 2.0, 0.85), 1.1);
                float e1 = c2(hp, float2(0.75, 2.0), float2(0.7, 5.4), 1.65, 0.12), e2 = c2(hp, float2(-1.7, 1.9), float2(-2.3, 5.1), 1.6, 0.12);
                head = smin(head, min(e1, e2), 0.25);
                body = smin(body, head, 0.7);
                body = smin(body, catTail(b), 1.1);
                float far = min(fh, ff), near = min(nh, nf);
                float al = min(min(body, far), near);
                float aa = 1.0 / pu;
                float2 g = float2(q.x, q.y + 0.6) * float2(0.10, 0.9);
                col = over(col, float3(0.0), clamp(0.35 * exp(-dot(g, g)), 0.0, 1.0));
                col = over(col, PAPER, clamp(0.5 - (al - max(0.45, 1.1 * pu)) * aa, 0.0, 1.0));   // cut-out paper edge
                float3 fur = FUR + float3(0.05, 0.045, 0.06) * smoothstep(7.0, 16.0, q.y);
                col = over(col, fur, clamp(0.5 - al * aa, 0.0, 1.0));
                float lw = max(0.24, 0.8 * pu), below = smoothstep(8.2, 6.4, q.y);
                float ln = max(smoothstep(lw, lw * 0.4, abs(near - 0.12)) * step(min(body, far), 0.0) * below,
                               smoothstep(lw, lw * 0.4, abs(body - 0.05)) * step(far, 0.0) * step(0.15, near));
                col = over(col, PAPER, ln * 0.85);
                float bl = smoothstep(0.93, 0.95, fract(uT / 4.0 + 0.3)) * smoothstep(0.99, 0.97, fract(uT / 4.0 + 0.3));
                float es = max(1.0, 1.1 * pu / 0.5);                                              // the eye never shrinks under a pixel and a half
                float ey = length((hp - float2(1.75, 0.45)) / (float2(0.50, mix(0.52, 0.10, bl)) * es)) - 1.0;
                col = over(col, PAPER, clamp(0.5 - ey * 0.5 * es * aa, 0.0, 1.0));
                col = over(col, FUR, clamp(0.5 - (length(hp - float2(1.9, 0.42)) - 0.20 * es) * aa, 0.0, 1.0) * step(ey, 0.0));
                float ns = length((hp - float2(4.35, -0.45)) / float2(0.42, 0.34)) - 1.0;
                col = over(col, float3(0.93, 0.62, 0.55), clamp(0.5 - ns * 0.4 * aa, 0.0, 1.0));
                return col;
            }
            // The paper band, with paw prints the cat at turn hd pressed into it (fading over a third of a lap).
            float4 catBand(float2 p, float hd, float gapS, float k) {
                float v = rv(p);
                float4 c = over(float4(0.0), float3(0.0), clamp(0.30 * exp(-max(abs(v) - 0.5, 0.0) * 3.0), 0.0, 1.0) * step(0.5, abs(v)));
                float rough = 0.06 * (vnoise(float2(turns(p) * ringLen() * 1.6, 3.0)) - 0.5);
                c = over(c, uDark > 0.5 ? PAPER * 0.55 : float3(0.36, 0.3, 0.27), fill(abs(v + rough) - 0.62) * 0.9);   // a thin rim so the paper holds on white pages
                c = over(c, PAPER * mix(0.86, 1.0, clamp(0.5 - v, 0.0, 1.0)), fill(abs(v + rough) - 0.46));
                float id;
                float n = fit(gapS);
                float2 g = cells(p, n, 0.0, id);
                float age = fract(hd - (id + 0.5) / n);                                          // turns since the cat passed
                float a = (1.0 - smoothstep(0.02, 0.33, age)) * step(0.012, age);
                float2 q = float2(g.x, g.y + 0.12 + 0.13 * (mod(id, 2.0) * 2.0 - 1.0)) * k;      // left and right paws, on the inner half where it walks
                float pd = length((q + float2(0.3, 0.0)) * float2(1.05, 0.9)) - 0.72;
                float2 qa = float2(q.x, abs(q.y));
                pd = min(pd, length(qa - float2(0.85, 0.36)) - 0.33);
                pd = min(pd, length(qa - float2(0.38, 0.98)) - 0.31);
                return over(c, float3(0.32, 0.27, 0.24), fill(pd / k) * a * 0.6);
            }
            """;

    static final String CAT_RING_BODY = """
            float4 ring(float2 p) {
                // One lap a loop, and a whole number of steps a lap so the paws land the same way each time.
                float hd = fract(uT / 24.0 + 0.5);                                              // starts (and rests) upright at the bottom
                const float K = 5.6;
                float steps = max(4.0, floor(ringLen() * K / 10.5 + 0.5));
                float4 c = catBand(p, hd, 7.2 / K, K);
                float2 a = at(p, hd);
                float2 q = float2(a.x, -(a.y + 0.3)) * K;                                       // inside the ring, paws on the band
                return catDraw(c, q, hd * steps, K / uW);
            }
            """;

    static final String CAT_RING = CAT_WALK + CAT_RING_BODY;

    // Cat: a cosy window at night. Moonlight and a few stars over the rooftops, a black cat sits on the
    // sill looking out and swishes its tail now and then, a red yarn ball rolls to and fro beside it.
    static final String CAT_CHAT = """
            float catEar(float2 p, float2 q) {
                p.x = abs(p.x);
                float2 a = p - q * clamp(dot(p, q) / dot(q, q), 0.0, 1.0);
                float2 b = p - q * float2(clamp(p.x / q.x, 0.0, 1.0), 1.0);
                float s = -sign(q.y);
                float2 d = min(float2(dot(a, a), s * (p.x * q.y - p.y * q.x)), float2(dot(b, b), s * (p.y - q.y)));
                return -sqrt(d.x) * sign(d.y);
            }
            // Two lights: cool moonlight from the window behind (top right, away from us) and a warm lamp
            // bounce from the room in front. n: x right, y down, z towards us.
            float3 catSh(float3 alb, float3 n, float gl) {
                float3 Lm = normalize(float3(0.35, -0.55, -0.75));
                float3 Lr = normalize(float3(-0.3, 0.2, 0.93));
                float m = clamp(dot(n, Lm) + 0.35, 0.0, 1.0);
                float r = clamp(dot(n, Lr), 0.0, 1.0);
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.0) * clamp(dot(n.xy, normalize(Lm.xy)) + 0.4, 0.0, 1.0);
                float3 c = alb * (float3(0.16, 0.16, 0.22) + float3(0.55, 0.62, 0.85) * m * 0.7 + float3(1.0, 0.7, 0.42) * r * 0.55);
                c += float3(0.7, 0.8, 1.0) * rim * 0.55 * gl;
                c += float3(1.0, 0.86, 0.66) * pow(clamp(dot(n, normalize(Lr + float3(0.0, 0.0, 1.0))), 0.0, 1.0), 24.0) * 0.1 * gl;
                return c;
            }
            float3 catBall(float2 e) { return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.03)); }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                // Room wall, warm from a lamp below left.
                float3 c = float3(0.3, 0.22, 0.17) * (0.75 + 0.3 * y) + float3(0.35, 0.2, 0.08) * exp(-length(uv - float2(0.0, H)) * 2.2);
                float2 wc = float2(0.5, H * 0.42);
                float win = sdBox(uv - wc, float2(0.38, H * 0.36));
                if (win < 0.03) {
                    float3 sky = mix(float3(0.05, 0.08, 0.2), float3(0.2, 0.26, 0.4), y);
                    // The moon: a lit ball with soft maria and a halo.
                    float2 mo = float2(0.7, H * 0.18);
                    float2 me = (uv - mo) / 0.06;
                    float md = length(me);
                    sky += float3(0.32, 0.32, 0.28) * exp(-md * 0.5) * 0.5;
                    float3 mn = catBall(clamp(me, -1.0, 1.0));
                    float ml = clamp(dot(mn, normalize(float3(-0.5, -0.3, 0.8))), 0.0, 1.0);
                    float3 mc = mix(float3(0.96, 0.92, 0.8), float3(0.78, 0.74, 0.64), smoothstep(0.45, 0.65, vnoise(me * 1.6 + 3.0)));
                    sky = mix(sky, mc * (0.35 + 0.75 * ml), fillp((md - 1.0) * 0.06, 1.5));
                    float2 g = uv * 18.0;
                    float2 gi = floor(g);
                    float hs = hash2(gi);
                    float tw = 0.6 + 0.4 * sin(t * TAU / 12.0 + hs * 40.0);
                    float2 so = float2(hash2(gi + 3.1), hash2(gi + 7.7)) - 0.5;
                    sky += step(0.9, hs) * fillp(length(fract(g) - 0.5 - so * 0.6) / 18.0 - 0.002, 1.5) * tw * 0.6 * step(y, 0.5) * step(1.2, md);
                    // Rooftops in two layers; the far one sinks into the moonlit haze.
                    float fx = floor(uv.x * 5.0 + 0.5);
                    float ft = H * (0.58 + 0.05 * hash(fx + 9.0));
                    sky = mix(sky, mix(float3(0.13, 0.16, 0.28), float3(0.24, 0.29, 0.42), 0.5), step(ft, uv.y));
                    float bx = floor(uv.x * 7.0);
                    float rt = H * (0.64 + 0.06 * hash(bx + 1.3));
                    float ch = step(0.6, hash(bx * 3.7)) * step(abs(fract(uv.x * 7.0) - 0.3), 0.08) * 0.025;
                    float roof = step(rt - ch, uv.y);
                    float2 lw = float2(uv.x * 40.0, uv.y * 30.0);
                    float lit = step(0.82, hash2(floor(lw))) * step(abs(fract(lw.x) - 0.5), 0.25) * step(abs(fract(lw.y) - 0.5), 0.2) * step(rt + 0.03, uv.y);
                    float3 rf = mix(float3(0.07, 0.08, 0.14), float3(0.16, 0.18, 0.28), smoothstep(rt + 0.02, rt - 0.005, uv.y));
                    sky = mix(sky, mix(rf, float3(0.95, 0.75, 0.4), lit * 0.6), roof);
                    sky = mix(sky, float3(0.3, 0.34, 0.48), 0.25 * exp(-abs(uv.y - rt) * 30.0));
                    c = mix(c, sky, fillp(win, 1.5));
                    // Window frame and cross bars, bevelled: moonlit inner edge, warm outer face.
                    float fr = min(abs(win) - 0.012, max(min(abs(uv.x - 0.5), abs(uv.y - H * 0.4)) - 0.008, win));
                    float fe = clamp(-fr / 0.008, 0.0, 1.0);
                    float3 wood = float3(0.78, 0.72, 0.62) * (0.7 + 0.3 * fe) + float3(0.25, 0.27, 0.35) * (1.0 - fe) * step(win, 0.0);
                    c = mix(c, float3(0.12, 0.09, 0.08), fillp(fr - 0.002, 1.5) * 0.7);
                    c = mix(c, wood, fillp(fr, 1.5) * 0.9);
                }
                // Curtains: deep folds, each a lit cylinder, swaying a little.
                float sway = sin(t * TAU / 30.0 + uv.y * 4.0) * 0.008;
                float cl = uv.x - (0.16 - 0.05 * y + sway);
                float cr = (0.84 + 0.05 * y + sway) - uv.x;
                float cu = min(cl, cr);
                float fx2 = uv.x * 11.0 + sin(uv.y * 5.0) * 0.4;
                float fn = sin(fx2 * TAU);
                float3 cn = normalize(float3(fn * 0.8, 0.0, 0.6 + 0.4 * abs(cos(fx2 * TAU))));
                float3 cc = catSh(float3(0.78, 0.22, 0.2), cn, 0.4) + float3(0.25, 0.3, 0.45) * exp(-abs(cu) * 60.0) * 0.4;
                c = mix(c, cc, fillp(cu, 3.0) * step(uv.y, H * 0.8));
                // Sill: moonlit top face, warm front edge.
                float sy = H * 0.8;
                float sill = sdBox(uv - float2(0.5, sy + 0.02), float2(0.46, 0.02));
                c = mix(c, c * 0.55, fillp(sill - 0.012, 14.0) * step(sy, uv.y));
                float3 top = float3(0.62, 0.48, 0.36) * float3(0.85, 0.9, 1.05) * (0.85 + 0.15 * vnoise(float2(uv.x * 60.0, 2.0)));
                float3 front = float3(0.5, 0.33, 0.2) * (0.9 + 0.2 * smoothstep(sy + 0.04, sy + 0.01, uv.y));
                c = mix(c, mix(top, front, smoothstep(sy + 0.008, sy + 0.012, uv.y)), fillp(sill, 1.5));
                // A radiator under the sill: round fins in the lamp light.
                float rd = sdBox(uv - float2(0.5, sy + 0.17), float2(0.26, 0.09));
                if (rd < 0.01) {
                    float fx = fract(uv.x * 40.0) - 0.5;
                    float3 rn = normalize(float3(fx * 1.6, (uv.y - sy - 0.17) * 4.0, 1.0));
                    float3 rc = catSh(float3(0.82, 0.78, 0.72), rn, 0.6) * (0.75 + 0.25 * smoothstep(0.5, 0.3, abs(fx)));
                    c = mix(c, c * 0.6, fillp(rd - 0.01, 10.0));
                    c = mix(c, rc, fillp(rd, 1.5));
                }
                // Moon shadows on the sill, cast towards us.
                float yx = 0.64 + 0.1 * sin(t * TAU / 40.0);
                float2 k = uv - float2(0.27, sy);
                float shd = min(sdEllipse(k - float2(-0.02, 0.012), float2(0.08, 0.012)), sdEllipse(uv - float2(yx - 0.01, sy + 0.01), float2(0.05, 0.008)));
                c *= 1.0 - 0.4 * fillp(shd, 8.0) * step(sy, uv.y) * step(uv.y, sy + 0.01);
                // Yarn ball rolling to and fro: a lit ball wound with strands.
                float2 yp = uv - float2(yx, sy - 0.045);
                float yb = sdCircle(yp, 0.045);
                if (yb < 0.01) {
                    float2 ye = yp / 0.045;
                    float3 yn = catBall(clamp(ye, -1.0, 1.0));
                    float2 yq = rot(ye, (yx - 0.64) / 0.045);
                    float wr = abs(sin(yq.x * 5.0 + yq.y * 1.4 + yn.z * 3.0)) * abs(sin(yq.y * 4.0 - yq.x * 1.0 - yn.z * 2.0));
                    float3 yc = catSh(float3(0.78, 0.2, 0.22) * (0.75 + 0.3 * wr), yn, 1.0);
                    c = mix(c, float3(0.1, 0.03, 0.04), fillp(yb - 0.002, 1.5));
                    c = mix(c, yc, fillp(yb, 1.5));
                }
                c = mix(c, float3(0.72, 0.18, 0.2) * 0.8, fillp(abs(uv.y - sy + 0.002 + 0.004 * sin(uv.x * 60.0)) - 0.0015, 1.0) * step(yx, uv.x) * step(uv.x, 0.9));
                // Black cat sitting with its back to us, moon rim on its outline, lamp warmth low on its back.
                float body = sdEllipse(k - float2(0.0, -0.075), float2(0.07, 0.085));
                float head = sdCircle(k - float2(0.0, -0.19), 0.05);
                float cat = smin(body, head, 0.02);
                float e1 = catEar(float2(k.x + 0.03, k.y + 0.27), float2(0.022, 0.07));
                float e2 = catEar(float2(k.x - 0.03, k.y + 0.27), float2(0.022, 0.07));
                cat = min(cat, min(e1, e2));
                float sw = smoothstep(0.0, 0.1, fract(t / 20.0)) * smoothstep(0.35, 0.15, fract(t / 20.0));
                float ta = 0.25 + 0.6 * sw * sin(fract(t / 20.0) * TAU * 3.0);
                float2 t1 = float2(0.06, -0.01);
                float2 t2 = t1 + float2(sin(ta) * 0.06, 0.06);
                float2 t3 = t2 + float2(sin(ta * 1.8) * 0.07, 0.05);
                float tail = min(sdSeg(k, t1, t2), sdSeg(k, t2, t3)) - 0.011;
                cat = min(cat, tail);
                if (cat < 0.01) {
                    float2 ce = head < body ? (k - float2(0.0, -0.19)) / 0.05 : (k - float2(0.0, -0.075)) / float2(0.07, 0.085);
                    float3 n = catBall(clamp(ce, -1.0, 1.0));
                    float fur = 0.9 + 0.1 * vnoise(k * float2(300.0, 60.0));
                    float3 kc = catSh(float3(0.09, 0.08, 0.1) * fur, n, 1.0);
                    kc += float3(0.55, 0.65, 0.9) * (1.0 - fillp(cat + 0.0035, 2.0)) * (0.25 + 0.5 * clamp(k.x * 8.0 - k.y * 3.0, 0.0, 1.0));
                    c = mix(c, kc, fillp(cat, 1.5));
                }
                return c;
            }
            """;

    // Anime: a manga panel strip. Paper band with a screen-tone that darkens outwards and inked edges,
    // ink speed lines stream round it and three sakura petals ride the rush, tumbling.
    static final String ANIME_RING = """
            // Shared light: key from the top left of the screen, turned into the frame of a rider at turn a
            // (x along the way it travels, y outwards, z to the viewer).
            float3 animeL(float a) {
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                return normalize(float3(dot(Ls, float2(cos(g), sin(g))), dot(Ls, float2(sin(g), -cos(g))), 0.8));
            }
            float3 animeLit(float3 alb, float3 n, float3 L, float sp, float sh) {
                float w = clamp((dot(n, L) + 0.3) / 1.3, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), sh) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return alb * (0.34 + 0.8 * w) + float3(1.0, 0.98, 0.92) * s + float3(1.0, 0.78, 0.62) * rim * 0.28;
            }
            // A notched sakura petal along +y, about 3.2 x 2 units.
            float animePetal(float2 q) {
                float d = sdEllipse(q - float2(0.0, 0.3), float2(0.95, 1.15));
                d = max(d, dot(float2(abs(q.x), q.y), float2(0.91, -0.41)) - 0.62);
                return max(d, ((q.y - 0.75) - 1.4 * abs(q.x)) * 0.55);
            }
            // A thin curved petal sheet tumbling about its long axis: lit front, glowing translucent back.
            float4 animeSheet(float4 c, float2 q, float s, float fl, float3 L) {
                float cy = cos(fl), sy = sin(fl);
                float2 u = float2(q.x / max(abs(cy), 0.14), q.y) / s;
                float d = animePetal(u) * s * max(abs(cy), 0.14);
                if (d > 0.4) return c;
                c = over(c, float3(0.2, 0.05, 0.1), fill(d - 0.11) * 0.92);
                float3 n = normalize(float3(-0.55 * u.x, 0.18 - 0.1 * u.y, 1.0));
                n = float3(n.x * cy + n.z * sy, n.y, -n.x * sy + n.z * cy);
                float back = step(n.z, 0.0);
                n *= 1.0 - 2.0 * back;
                float h = clamp(u.y * 0.32 + 0.5, 0.0, 1.0);
                float3 pk = mix(float3(0.93, 0.42, 0.58), float3(1.0, 0.86, 0.9), h);
                float3 col = animeLit(pk, n, L, 0.55, 22.0);
                col = mix(col, float3(1.0, 0.8, 0.86) * (0.8 + 0.5 * max(-dot(n, L), 0.0)), back * 0.55);
                col = mix(col, float3(0.85, 0.36, 0.52), fill(abs(u.x) * s - 0.035) * step(u.y, 0.9) * 0.45);
                return over(c, clamp(col, 0.0, 1.0), fill(d));
            }
            float animeStar(float2 p, float r, float rf) {
                const float2 k1 = float2(0.809016994, -0.587785252); const float2 k2 = float2(-0.809016994, -0.587785252);
                p.x = abs(p.x); p -= 2.0 * max(dot(k1, p), 0.0) * k1; p -= 2.0 * max(dot(k2, p), 0.0) * k2;
                p.x = abs(p.x); p.y -= r;
                float2 ba = rf * float2(-k1.y, k1.x) - float2(0.0, 1.0); float h = clamp(dot(p, ba) / dot(ba, ba), 0.0, r);
                return length(p - ba * h) * sign(p.y * ba.x - p.x * ba.y);
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float L = ringLen();
                float4 c = float4(0.0);
                float3 ink = float3(0.08, 0.07, 0.09);
                // Paper band rolled like a strip of manga page: tube normal across it, curled lip at the outer edge.
                float s = clamp(v / 0.52, -1.0, 1.0);
                float2 rd = normalize(p);
                float3 N = normalize(float3(rd * s * 0.85, sqrt(max(1.0 - s * s * 0.72, 0.0))));
                float3 Lw = normalize(float3(-0.55, -0.83, 0.9));
                float dif = clamp(dot(N, Lw), 0.0, 1.0);
                c = over(c, ink, fill(abs(v) - 0.62));
                float b = fill(abs(v) - 0.48);
                float3 paper = float3(0.97, 0.95, 0.9) * (0.62 + 0.42 * dif) + pow(dif, 24.0) * 0.25;
                // Screen tone: dots growing towards the outer edge, shaded with the paper.
                float k = floor(L / 0.36);
                float2 g = float2(a * k, (v + 0.5) / 0.36);
                float2 f = float2(fract(g.x + floor(g.y) * 0.5) - 0.5, fract(g.y) - 0.5) * 0.36;
                paper = mix(paper, ink, fill(length(f) - 0.1 * smoothstep(-0.05, 0.5, v)) * 0.7);
                // Curl: a lit lip at the outer edge with its shadow just inside.
                paper *= 1.0 - 0.35 * fill(abs(v - 0.28) - 0.06) * 0.6;
                paper = mix(paper, float3(1.0, 0.99, 0.96) * (0.7 + 0.4 * dif), fill(abs(v - 0.39) - 0.05));
                c = over(c, paper, b);
                // Hero runs one lap in 12 s; behind it a vermilion brush stroke dries out over half a lap.
                float hp = uT / 12.0;
                float bh = fract(hp - a);
                float br = vnoise(float2(a * L * 0.8, v * 6.0));
                float wd = 0.2 * (1.0 - bh * 1.6) + 0.06 * br;
                float bs = fill(abs(v + 0.1 + 0.06 * sin(a * TAU * 3.0)) - wd) * step(0.012, bh) * smoothstep(0.62, 0.3, bh + 0.25 * br);
                float3 verm = mix(float3(0.88, 0.25, 0.17), float3(0.72, 0.16, 0.13), step(v, -0.12));
                c = over(c, verm * (0.72 + 0.4 * dif) + pow(dif, 30.0) * 0.4, bs * b);
                // Speed lines: tapered ink, three lanes at different speeds.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float P = fi == 0.0 ? 1.5 : (fi == 1.0 ? 2.0 : 3.0);
                    float n = floor(L / (5.0 + fi * 1.5));
                    float ph = fract(a - uT / P) * n;
                    float id = floor(ph);
                    float x = fract(ph);
                    float on = step(0.35, hash(id * 3.7 + fi * 11.0));
                    float l = 0.55 + 0.4 * hash(id * 1.9 + fi * 5.0);
                    float lane = (fi - 1.0) * 0.22 + (hash(id + fi * 2.3) - 0.5) * 0.08;
                    float w = 0.09 * smoothstep(1.0 - l, 1.0 - l * 0.3, x) * smoothstep(1.0, 0.97, x);
                    c = over(c, ink, fill(abs(v - lane) - w) * on * b);
                }
                // Two petals tumble in the rush behind the star.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float pos = hp - (3.4 + 2.6 * fi) / L;
                    float2 q = at(p, pos);
                    if (abs(q.x) > 2.0 || q.y < -2.3 || q.y > 1.2) continue;
                    q.y -= -0.75 + 0.35 * sin(uT * TAU / 3.0 + fi * 2.1);
                    float3 Lp = animeL(pos);
                    q = rot(q, 1.3 + 0.4 * sin(uT * TAU / 6.0 + fi));
                    float2 sq = q + float2(Lp.x, Lp.y) * 0.3;
                    c = over(c, float3(0.15, 0.05, 0.1), fill(animePetal(sq / 0.62) * 0.62 + 0.05) * b * 0.25);
                    c = animeSheet(c, q, fi == 0.0 ? 0.68 : 0.58, uT * TAU / (fi == 0.0 ? 1.5 : 2.0) + fi, Lp);
                }
                // The star: faceted, spinning, a determined little face, lit from the screen's top left.
                float2 q = at(p, hp);
                if (abs(q.x) < 2.2 && q.y > -2.4 && q.y < 1.2) {
                    float3 Ls = animeL(hp);
                    q.y += 0.5 - 0.1 * abs(sin(uT * TAU / 1.5));
                    float R = 1.65;
                    float sp = uT * TAU / 3.0;
                    float2 sq = rot(q, sp);
                    c = over(c, float3(0.12, 0.06, 0.02), fill(animeStar(rot(q + float2(Ls.x, Ls.y) * 0.32 - float2(0.0, 0.1), sp), R, 0.62) * 0.9 + 0.1) * 0.3);
                    float d = animeStar(sq, R, 0.62);
                    c = over(c, ink, fill(d - 0.13));
                    // Facets: each point has two flat halves either side of its ridge.
                    float fa = atan(sq.x, sq.y);
                    float a0 = floor(fa / 1.2566 + 0.5) * 1.2566;
                    float sd = sign(fa - a0 + 1e-4);
                    float2 u = float2(sin(a0), cos(a0));
                    float2 pr = rot(float2(u.y, -u.x) * sd, -sp);
                    float3 n = normalize(float3(pr * 0.62 + rot(u, -sp) * 0.18 * length(sq) / R, 0.78));
                    float3 yl = mix(float3(0.99, 0.8, 0.25), float3(0.93, 0.55, 0.16), clamp(0.5 - dot(q, float2(Ls.x, Ls.y)) * 0.4, 0.0, 1.0));
                    float3 col = animeLit(yl, n, Ls, 0.9, 40.0);
                    c = over(c, clamp(col, 0.0, 1.0), fill(d));
                    // face: eyes with set brows and a firm mouth
                    float2 fq = float2(q.x - 0.08, q.y + 0.02) / 1.7;
                    float ey = sdEllipse(float2(abs(fq.x) - 0.27, fq.y - 0.08), float2(0.09, 0.15));
                    float bw = max(abs(fq.y - 0.3 - 0.3 * (abs(fq.x) - 0.27)) - 0.035, abs(abs(fq.x) - 0.27) - 0.15);
                    float mt = sdSeg(fq, float2(-0.12, -0.3), float2(0.12, -0.26)) - 0.04;
                    c = over(c, ink, fill(min(ey, min(bw, mt))) * fill(d));
                    c = over(c, float3(1.0), fill(sdCircle(float2(abs(fq.x) - 0.24, fq.y - 0.13), 0.035)) * fill(d));
                }
                return c;
            }
            """;

    // Anime: a school rooftop at dusk. Warm sky with long lit clouds, a water tank and railing in
    // silhouette, power lines from a pole sagging across the top, sakura petals drifting down.
    static final String ANIME_CHAT = """
            float animePetalC(float2 q) {
                q.x = abs(q.x);
                float d = sdEllipse(q - float2(0.0, 0.3), float2(0.95, 1.15));
                d = max(d, dot(q, float2(0.91, -0.41)) - 0.62);
                return max(d, ((q.y - 0.75) - 1.4 * q.x) * 0.55);
            }
            // Back-lit round part: x across it (-1..1), the low sun behind and to the left gives a warm rim on
            // the sun side, the dusk sky a cool fill on the front.
            float3 animeCyl(float3 alb, float nx, float up) {
                float nz = sqrt(max(1.0 - nx * nx, 0.0));
                float3 n = normalize(float3(nx, up, nz));
                float3 L = normalize(float3(-0.55, 0.2, -0.8));
                float key = clamp(dot(n, L) + 0.25, 0.0, 1.0);
                float rim = pow(clamp(1.0 - nz, 0.0, 1.0), 2.0) * clamp(0.6 - nx, 0.0, 1.0);
                float3 col = alb * (float3(0.6, 0.55, 0.78) * (0.55 + 0.35 * n.y + 0.3 * nz) + float3(1.0, 0.62, 0.36) * key * 0.9);
                return col + float3(1.0, 0.7, 0.42) * rim * 0.9 + float3(1.0, 0.85, 0.6) * pow(clamp(dot(reflect(float3(0.0, 0.0, -1.0), n), L), 0.0, 1.0), 16.0) * 0.4;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float2 sun = float2(0.3, H * 0.8);
                float3 c = mix(float3(0.16, 0.22, 0.42), float3(0.9, 0.58, 0.48), smoothstep(0.05, 0.72, y));
                c = mix(c, float3(1.0, 0.8, 0.52), smoothstep(0.6, 0.82, y));
                c += float3(1.0, 0.68, 0.38) * exp(-length((uv - sun) * float2(1.0, 1.7)) * 4.5) * 0.4;
                // Long flat clouds, lit from below by the low sun: the underside glows, the tops go violet.
                float off = sin(t * TAU / 120.0) * 0.25;
                float2 cp = float2(uv.x * 2.2 + off, uv.y * 7.0);
                float n = fbm(cp);
                float n2 = vnoise(cp * 1.5 + float2(0.0, 0.5));
                float cl = smoothstep(0.55, 0.72, n) * smoothstep(0.12, 0.28, y) * smoothstep(0.62, 0.44, y);
                float3 cc = mix(float3(0.5, 0.45, 0.62), float3(1.0, 0.74, 0.58), smoothstep(0.35, 0.7, n2 + y * 0.4 - 0.15));
                c = mix(c, cc, cl * 0.85);
                // City in two layers, the far one deep in the haze.
                float3 haze = float3(0.92, 0.66, 0.56);
                float bx = floor(uv.x * 9.0 + 1.0);
                float ft = H * (0.73 + 0.05 * hash(bx));
                c = mix(c, mix(float3(0.45, 0.33, 0.45), haze, 0.55), step(ft, uv.y));
                float bn = floor(uv.x * 14.0 + 3.0);
                float nt = H * (0.78 + 0.05 * hash(bn));
                float2 lw = float2(uv.x * 70.0, uv.y * 55.0);
                float lit = step(0.86, hash2(floor(lw))) * step(abs(fract(lw.x) - 0.5), 0.25) * step(abs(fract(lw.y) - 0.5), 0.2);
                c = mix(c, mix(float3(0.24, 0.18, 0.3), float3(1.0, 0.8, 0.45), lit * step(nt + 0.02, uv.y) * 0.8), step(nt, uv.y));
                c = mix(c, haze, 0.22 * smoothstep(H * 0.95, H * 0.76, uv.y) * step(ft, uv.y));
                // Roof deck: concrete catching the last light, darker towards us.
                float roof = H * 0.88;
                if (uv.y > roof - 0.002) {
                    float dz = uv.y - roof;
                    float3 deck = mix(float3(0.62, 0.48, 0.46), float3(0.24, 0.2, 0.26), smoothstep(0.0, 0.25, dz));
                    deck *= 0.92 + 0.08 * vnoise(float2(uv.x * 40.0, dz * 300.0 / (0.05 + dz)));
                    // Tiles in perspective.
                    float zz = 0.06 / (dz + 0.03);
                    float2 tg = float2((uv.x - 0.5) * zz * 6.0, zz * 3.0);
                    float2 tf = abs(fract(tg) - 0.5);
                    deck *= 1.0 - 0.18 * smoothstep(0.47, 0.5, max(tf.x, tf.y)) * smoothstep(0.0, 0.03, dz);
                    deck += float3(0.5, 0.32, 0.25) * exp(-abs(uv.x - 0.3 - dz * 0.2) * 6.0) * exp(-dz * 8.0) * 0.35;
                    // Long shadows of the railing posts, cast towards us and to the right.
                    float sx = uv.x - dz * 0.6;
                    float ps = step(abs(fract(sx * 16.0) - 0.5), 0.08) * step(dz, 0.2);
                    deck *= 1.0 - 0.35 * ps * smoothstep(0.2, 0.0, dz);
                    // Soft shadow of the tank.
                    deck *= 1.0 - 0.45 * clamp(0.5 - sdEllipse(float2(uv.x - 0.83 - dz * 0.6, dz - 0.08), float2(0.13, 0.09)) * 18.0, 0.0, 1.0);
                    c = deck;
                }
                // Water tank on legs: a lit, back-lit cylinder with a domed top, hoops and a ladder.
                float tx = 0.8, tr = 0.11, tb = roof - 0.1, tt = roof - 0.27;
                float2 tq = uv - float2(tx, 0.0);
                float legs = max(abs(abs(tq.x) - 0.085) - 0.007, max(uv.y - roof, tb - uv.y));
                float brace = max(abs(abs(tq.x * 0.9) - (uv.y - tb) * 0.55) - 0.003, max(uv.y - roof + 0.005, tb - uv.y));
                float3 metal = float3(0.38, 0.34, 0.4);
                c = mix(c, animeCyl(metal * 0.8, sign(tq.x) * 0.6, 0.0), fillp(min(legs, max(brace, abs(tq.x) - 0.085)), 1.2));
                float body = max(abs(tq.x) - tr, max(uv.y - tb, tt - uv.y));
                float dome = sdEllipse(uv - float2(tx, tt), float2(tr, 0.03));
                float tk = min(body, dome);
                if (tk < 0.01) {
                    float nx = clamp(tq.x / tr, -1.0, 1.0);
                    float up = uv.y < tt ? clamp((tt - uv.y) / 0.03, 0.0, 1.0) * 1.6 : 0.0;
                    float3 alb = float3(0.72, 0.66, 0.66) * (0.94 + 0.06 * sin(uv.x * 900.0 / (0.3 + abs(nx))));
                    float hoop = step(abs(fract((uv.y - tt) / 0.04) - 0.5), 0.07) * step(tt, uv.y);
                    alb *= 1.0 - 0.3 * hoop;
                    float3 tc = animeCyl(alb, nx, up);
                    tc = mix(tc, float3(0.12, 0.1, 0.14), fillp(max(abs(tq.x - 0.03) - 0.012, abs(fract((uv.y - tt) / 0.018) - 0.5) * 0.018 - 0.0015), 1.0) * step(tt + 0.01, uv.y));
                    c = mix(c, float3(0.1, 0.08, 0.13), fillp(tk - 0.0025, 1.2));
                    c = mix(c, tc, fillp(tk, 1.2));
                }
                // Railing along the roof edge: round posts and a top rail, back-lit.
                float rt = roof - 0.075;
                float px = fract(uv.x * 16.0) - 0.5;
                float post = max(abs(px) / 16.0 - 0.0035, max(uv.y - roof, rt - uv.y));
                float rail = abs(uv.y - rt) - 0.005;
                float mid = abs(uv.y - rt - 0.035) - 0.0025;
                float rl = min(post, min(rail, mid));
                float3 rc = animeCyl(float3(0.45, 0.42, 0.48), clamp(px / 16.0 / 0.0035, -1.0, 1.0), 0.0);
                rc = mix(rc, animeCyl(float3(0.45, 0.42, 0.48), 0.0, clamp((rt - uv.y) / 0.005, -1.0, 1.0)), step(min(rail, mid), post));
                c = mix(c, float3(0.1, 0.08, 0.13), fillp(rl - 0.0015, 1.2));
                c = mix(c, rc, fillp(rl, 1.2));
                // Pole and sagging wires across the top.
                float3 sil = float3(0.12, 0.1, 0.18);
                float pole = min(abs(uv.x - 0.09) - 0.007, max(abs(uv.x - 0.09) - 0.05, abs(uv.y - H * 0.12) - 0.004));
                pole = max(pole, max(H * 0.08 - uv.y, uv.y - roof));
                c = mix(c, animeCyl(sil * 2.0, clamp((uv.x - 0.09) / 0.007, -1.0, 1.0), 0.0), fillp(pole, 1.5));
                float sw = sin(t * TAU / 20.0) * 0.004;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float x0 = 0.05 + fi * 0.04;
                    float wy = H * 0.12 + (uv.x - x0) * (uv.x - x0) * (0.25 + fi * 0.05) + fi * 0.012 + sw * uv.x;
                    c = mix(c, sil, fillp(abs(uv.y - wy) - 0.0008, 1.2) * step(x0, uv.x) * 0.85);
                }
                // Petals drifting down, tumbling: lit pink front, pale glowing back.
                for (int i = 0; i < 6; i++) {
                    float fi = float(i);
                    float P = fi < 2.0 ? 30.0 : (fi < 4.0 ? 40.0 : 60.0);
                    float k = fract(t / P + hash(fi * 3.3));
                    float2 o = float2(fract(hash(fi * 7.1) + k * 0.4) * 1.2 - 0.1 + 0.03 * sin(k * TAU * 3.0 + fi), (k * 1.2 - 0.1) * H);
                    float s = 0.016 * (1.0 + hash(fi) * 0.8);
                    float2 q = rot(uv - o, k * TAU * 2.0 + fi) / s;
                    if (dot(q, q) > 9.0) continue;
                    float fl = k * TAU * 6.0 + fi;
                    float cy = cos(fl);
                    float2 u = float2(q.x / max(abs(cy), 0.15), q.y);
                    float d = animePetalC(u) * s * max(abs(cy), 0.15);
                    float back = step(cy, 0.0);
                    float sh = 0.75 + 0.35 * clamp(-u.x * sign(cy) * 0.6 + 0.3, 0.0, 1.0);
                    float3 pc = mix(float3(0.95, 0.55, 0.68) * sh, float3(1.0, 0.86, 0.88), back * 0.6);
                    c = mix(c, float3(0.4, 0.15, 0.25), fillp(d - 0.0012, 1.0) * 0.6);
                    c = mix(c, pc, fillp(d, 1.0));
                }
                return c;
            }
            """;

    // Snail: the ring is a leaf with its veins; a snail crawls round once in 24 s, stretching and
    // gathering as it goes, and leaves a silver trail that glistens and fades behind it.
    static final String SNAIL_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float L = ringLen();
                float4 c = float4(0.0);
                float sn = fract(uT / 24.0);
                float3 ink = float3(0.08, 0.14, 0.05);
                // Leaf band with a midrib and side veins.
                c = over(c, ink, fill(abs(v) - 0.62) * 0.9);
                float b = fill(abs(v) - 0.5);
                float k = fit(1.0);
                float vein = abs(fract(a * k + abs(v) * 0.6) - 0.5) * L / k;
                float3 leaf = mix(float3(0.22, 0.48, 0.15), float3(0.45, 0.7, 0.26), clamp(v + 0.5, 0.0, 1.0));
                leaf = mix(leaf, float3(0.66, 0.84, 0.42), max(fill(abs(v) - 0.06), fill(vein - 0.05) * 0.5));
                c = over(c, leaf, b);
                // Silver trail behind the snail, glistening, fading over most of a lap.
                float bh = fract(sn - a);
                float tr = exp(-bh * 3.5) * smoothstep(0.0, 0.01, bh);
                float sh = 0.5 + 0.5 * sin(a * floor(L / 1.5) * TAU + uT * TAU / 2.0);
                c = over(c, float3(0.92, 0.96, 1.0), fill(abs(v) - 0.24) * tr * (0.35 + 0.5 * sh) * b);
                // Snail: foot along the leaf, shell standing in towards the photo.
                float2 q = at(p, sn) / 1.35 + float2(0.0, 0.12);
                float st = 1.0 + 0.1 * sin(uT * TAU / 2.0);
                float foot = sdEllipse((q - float2(0.15, -0.02)) / float2(st, 1.0), float2(1.4, 0.32));
                float neck = sdSeg(q, float2(0.9 * st, -0.1), float2(1.25 * st, -0.55)) - 0.24;
                float e1 = sdSeg(q, float2(1.2 * st, -0.6), float2(1.7 * st, -1.05)) - 0.06;
                float e2 = sdSeg(q, float2(1.1 * st, -0.65), float2(1.32 * st, -1.2)) - 0.06;
                float eyes = min(sdCircle(q - float2(1.7 * st, -1.05), 0.13), sdCircle(q - float2(1.32 * st, -1.2), 0.13));
                float body = min(min(foot, neck), min(min(e1, e2), eyes)) * 1.35;
                float2 sc = q - float2(-0.2, -0.92);
                float shell = sdCircle(sc, 0.86) * 1.35;
                c = over(c, float3(0.15, 0.09, 0.04), fill(min(body, shell) - 0.13) * 0.92);
                c = over(c, mix(float3(0.66, 0.6, 0.5), float3(0.86, 0.8, 0.7), clamp(-q.y * 0.8, 0.0, 1.0)), fill(body));
                float r = length(sc);
                float an = atan(sc.y, sc.x);
                float sp = fract(r * 2.4 - an / TAU);
                float3 sh3 = mix(float3(0.62, 0.34, 0.14), float3(0.9, 0.62, 0.32), clamp(0.6 - dot(sc, float2(0.5, 0.6)), 0.0, 1.0));
                sh3 = mix(sh3, float3(0.32, 0.16, 0.06), smoothstep(0.16, 0.06, abs(sp - 0.5) - 0.26) * step(0.12, r));
                float2 se = sc / 0.86;
                float3 sn3 = normalize(float3(se.x, -se.y, sqrt(max(1.0 - dot(se, se), 0.0)) + 0.05));   // a lit 3D shell
                float sdl = max(dot(sn3, normalize(float3(-0.4, 0.55, 0.75))), 0.0);
                sh3 = sh3 * (0.5 + 0.65 * sdl) + float3(1.0, 0.95, 0.85) * pow(sdl, 20.0) * 0.5;
                c = over(c, sh3, fill(shell));
                c = over(c, float3(1.0, 0.95, 0.85), fill(sdCircle(sc - float2(-0.3, -0.35), 0.13) * 1.35) * 0.7);
                return c;
            }
            """;

    // Snail: big leaves after rain in a soft green mist. Dew drops sit on them and glint in turn, a drop
    // gathers at a leaf tip and falls every 20 s, and a small snail crosses the bottom leaf.
    static final String SNAIL_CHAT = """
            // Soft key light from the top left (x right, y down, z towards us).
            float3 snLit(float3 alb, float3 n, float sp, float sh) {
                float3 L = normalize(float3(-0.5, -0.6, 0.62));
                float w = clamp((dot(n, L) + 0.35) / 1.35, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), sh) * sp;
                return alb * (0.35 + 0.8 * w) + float3(1.0, 1.0, 0.95) * s;
            }
            float3 snBall(float2 e) { return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.04)); }
            // A dew drop: a little lens. It shows the scene flipped and darker, a bright caustic opposite the
            // light, a dark rim and a sharp glint.
            float3 snDrop(float3 c, float3 under, float2 q, float r, float gl) {
                float d = length(q) - r;
                if (d > r) return c;
                c = mix(c, c * 0.72, fillp(length(q - float2(0.25, 0.35) * r) - r * 1.05, 4.0) * 0.6);
                float2 e = q / r;
                float3 n = snBall(clamp(e, -1.0, 1.0));
                float3 dc = mix(under * 1.15 + 0.05, float3(0.85, 0.95, 0.88), 0.25) * (0.75 + 0.35 * smoothstep(-0.2, 0.8, e.y + e.x * 0.5));
                dc = mix(dc, dc * 0.5, smoothstep(0.65, 1.0, length(e)));
                dc += float3(1.0) * pow(max(dot(n, normalize(float3(-0.5, -0.6, 1.3))), 0.0), 60.0) * (0.8 + 0.8 * gl);
                return mix(c, dc, fillp(d, 1.2));
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                // Green mist, lighter towards the top left where the light comes from.
                float3 c = mix(float3(0.7, 0.78, 0.66), float3(0.38, 0.5, 0.4), clamp(y * 0.85 + uv.x * 0.15, 0.0, 1.0));
                c += (fbm(uv * 2.5 + float2(sin(t * TAU / 120.0), cos(t * TAU / 60.0)) * 0.2) - 0.5) * 0.1;
                float2 tip = float2(0.0);
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 o = fi == 0.0 ? float2(-0.05, H * 0.06) : (fi == 1.0 ? float2(1.05, H * 0.5) : float2(0.1, H * 0.95));
                    float ang = (fi == 0.0 ? 0.45 : (fi == 1.0 ? 2.75 : -0.25)) + sin(t * TAU / 30.0 + fi * 2.0) * 0.03;
                    float len = fi == 2.0 ? 0.75 : 0.5;
                    float wid = len * 0.28;
                    float2 q = rot(uv - o, -ang);
                    q.x -= len;
                    float u = q.x / len;
                    float mid = q.y + u * u * wid * 0.3;
                    float hw = wid * max(1.0 - u * u, 0.0);
                    float d = max(abs(mid) - hw, abs(q.x) - len);
                    if (i == 0) { tip = o + rot(float2(2.0 * len, -wid * 0.3), ang); }
                    // soft shadow on the mist behind
                    c = mix(c, c * 0.72, fillp(max(abs(mid - 0.02) - hw, abs(q.x - 0.02) - len) - 0.01, 18.0) * 0.55);
                    if (d > 0.01) continue;
                    // The leaf folds along its midrib: each half is a tilted, slightly curved sheet.
                    float s = clamp(mid / max(hw, 0.001), -1.0, 1.0);
                    float3 nl = normalize(float3(-u * 0.25, sign(s) * 0.35 + s * 0.35, 1.0));
                    float3 n = float3(rot(nl.xy, ang), nl.z);
                    float3 g = mix(float3(0.18, 0.4, 0.16), float3(0.32, 0.58, 0.24), clamp(0.5 - s * 0.3 + u * 0.3, 0.0, 1.0));
                    float vein = abs(fract(q.x * 9.0 - abs(mid) * 6.0) - 0.5) / 9.0;
                    float vm = fillp(vein - 0.0015, 2.0) * 0.6 + fillp(abs(mid) - 0.002, 1.5) * 0.8;
                    float3 lc = snLit(g, n, 0.45, 30.0);
                    // Light through the leaf: a warm yellow-green glow where it faces away, veins showing dark in it.
                    float tr = clamp(-dot(n, normalize(float3(-0.5, -0.6, 0.62))) + 0.5, 0.0, 1.0);
                    lc += float3(0.4, 0.55, 0.1) * tr * 0.3 * (1.0 - vm * 0.6);
                    lc = mix(lc, lc * 1.25 + 0.03, vm * (1.0 - tr));
                    lc *= 0.92 + 0.08 * vnoise(q * 80.0);
                    c = mix(c, float3(0.08, 0.18, 0.07), fillp(d - 0.0025, 2.0) * 0.8);
                    c = mix(c, lc, fillp(d, 2.0));
                    // Dew drops on each leaf, each glints in turn.
                    float gl = exp(-fract(t / 15.0 - fi / 3.0) * 6.0);
                    c = snDrop(c, lc, q - float2(len * (fi * 0.37 - 0.35), wid * 0.25), 0.028, gl);
                    c = snDrop(c, lc, q - float2(len * (0.3 - fi * 0.2), -wid * 0.35), 0.016, exp(-fract(t / 15.0 - fi / 3.0 - 0.5) * 6.0));
                }
                // A drop gathers at the top leaf's tip and falls, every 20 s.
                float k = fract(t / 20.0);
                float grow = smoothstep(0.0, 0.7, k);
                float fall = max(k - 0.72, 0.0) * 20.0;
                float2 dp = tip + float2(0.0, 0.01 + 0.012 * grow + fall * fall * 0.25);
                float2 dq = (uv - dp) / float2(1.0, 1.0 + min(fall, 1.0) * 0.6);
                c = snDrop(c, c, dq, max(0.012 * grow, 0.0005), 0.3);
                // A small snail crosses the bottom leaf in 120 s, leaving a silvery trail.
                float sx = 0.2 + 0.6 * fract(t / 120.0);
                float lineY = H * 0.95 - (uv.x - 0.1) * 0.255 - 0.035;
                c += float3(0.6, 0.65, 0.7) * fillp(abs(uv.y - lineY - 0.012) - 0.003, 1.5) * step(0.2, uv.x) * step(uv.x, sx) * (0.25 + 0.2 * smoothstep(sx - 0.3, sx, uv.x)) * (0.8 + 0.2 * sin(uv.x * 80.0 + t * TAU / 10.0));
                float2 sq = rot(uv - float2(sx, H * 0.95 - (sx - 0.1) * 0.255 - 0.035), 0.255) * 0.45;
                if (length(sq) < 0.06) {
                    float st = 1.0 + 0.06 * sin(t * TAU / 4.0);
                    float sb = sdEllipse((sq - float2(0.004, 0.007)) / float2(st, 1.0), float2(0.03, 0.005));
                    sb = min(sb, sdSeg(sq, float2(0.022 * st, 0.005), float2(0.03 * st, -0.01)) - 0.0035);
                    float stalks = min(sdSeg(sq, float2(0.03 * st, -0.01), float2(0.038 * st, -0.022)), sdSeg(sq, float2(0.028 * st, -0.01), float2(0.031 * st, -0.024))) - 0.0012;
                    sb = min(sb, stalks);
                    float3 bn = snBall(clamp((sq - float2(0.004, 0.003)) / float2(0.03, 0.01), -1.0, 1.0));
                    c = mix(c, float3(0.2, 0.15, 0.1), fillp((sb - 0.001) / 0.45, 1.5));
                    c = mix(c, snLit(float3(0.82, 0.76, 0.64), bn, 0.6, 20.0), fillp(sb / 0.45, 1.5));
                    float2 sc = sq - float2(-0.004, -0.007);
                    float ss = sdCircle(sc, 0.014);
                    float r = length(sc), an = atan(sc.y, sc.x);
                    float sp = abs(fract(r / 0.005 - an / TAU) - 0.5) * 0.005;
                    float3 shc = mix(float3(0.8, 0.5, 0.24), float3(0.4, 0.2, 0.08), smoothstep(0.0012, 0.0004, sp) * step(0.002, r));
                    c = mix(c, float3(0.2, 0.1, 0.04), fillp((ss - 0.001) / 0.45, 1.5));
                    c = mix(c, snLit(shc, snBall(clamp(sc / 0.014, -1.0, 1.0)), 0.9, 40.0), fillp(ss / 0.45, 1.5));
                }
                return c;
            }
            """;

    // Cute: a candy bead bracelet. Glossy pastel beads in pink, mint and lemon turn slowly round the
    // photo, and a red heart bead among them beats with a soft double beat.
    static final String CUTE_RING = """
            float cuteDot2(float2 v) { return dot(v, v); }
            float cuteHeart(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return sqrt(cuteDot2(p - float2(0.25, 0.75))) - 0.35355;
                return sqrt(min(cuteDot2(p - float2(0.0, 1.0)), cuteDot2(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
            }
            // Pillow normal of a rounded shape: d its distance, g its gradient, w how deep the rounding goes.
            // For a circle with w = r this is exactly a sphere. z points at the viewer.
            float3 cutePillow(float d, float2 g, float w) {
                float e = clamp(1.0 + d / w, 0.0, 1.0);
                return normalize(float3(g * e, sqrt(max(1.0 - e * e, 0.0)) + 0.04));
            }
            // Glossy candy: wrap light, sky fill, light passing through to the shadow side, a sharp
            // specular with a window-shaped glint, a warm rim.
            float3 cuteLit(float3 alb, float3 n, float3 L, float ao) {
                float nl = dot(n, L);
                float dif = clamp(nl * 0.65 + 0.35, 0.0, 1.0);
                float3 col = alb * (0.3 + 0.78 * dif) * ao;
                col += alb * float3(0.75, 0.82, 1.0) * 0.12 * clamp(dot(n.xy, L.xy) * 0.5 + 0.6, 0.0, 1.0);
                col += alb * alb * 0.3 * clamp(-dot(n.xy, normalize(L.xy + 0.001)), 0.0, 1.0) * n.z;
                float3 h = normalize(L + float3(0.0, 0.0, 1.0));
                float hs = max(dot(n, h), 0.0);
                col += float3(1.0, 0.99, 0.96) * (pow(hs, 70.0) * 1.1 + pow(hs, 12.0) * 0.12);
                float2 rf = n.xy - L.xy * 0.62;
                col += float3(1.0) * 0.55 * smoothstep(0.12, 0.07, max(abs(rf.x + rf.y) * 0.7, abs(rf.x - rf.y) * 1.6)) * step(0.2, n.z);
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0) * clamp(0.4 - nl, 0.0, 1.0);
                col += float3(1.0, 0.85, 0.92) * rim * 0.45;
                return clamp(col, 0.0, 1.0);
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float n = 3.0 * max(2.0, floor(ringLen() / 3.75 + 0.5));
                float id;
                float2 q = cells(p, n, uT / 24.0, id);
                float cw = ringLen() / n;
                // Key light from the top left of the screen, turned into the ring's frame here.
                float g = a * TAU;
                float2 tg = float2(cos(g), sin(g)), nr = float2(sin(g), -cos(g)), Ls = normalize(float2(-0.55, -0.83));
                float3 L = normalize(float3(dot(Ls, tg), dot(Ls, nr), 0.85));
                float4 c = float4(0.0);
                float3 ink = float3(0.34, 0.16, 0.24);
                // Silk cord: round, lit on one side, with a soft twist.
                float th = clamp(v / 0.1, -1.0, 1.0);
                float tw = 0.5 + 0.5 * sin((q.x * 5.0 + v * 20.0));
                float3 cord = mix(float3(1.0, 0.92, 0.95), float3(0.72, 0.52, 0.62), clamp(th * L.y * -0.8 + abs(th) * 0.6, 0.0, 1.0)) * (0.9 + 0.1 * tw);
                c = over(c, ink, fill(abs(v) - 0.14) * 0.5);
                c = over(c, cord, fill(abs(v) - 0.1));
                float m = mod(id, 3.0);
                float3 col = m < 0.5 ? float3(1.0, 0.68, 0.78) : (m < 1.5 ? float3(0.6, 0.88, 0.76) : float3(1.0, 0.88, 0.5));
                float r = 0.6;
                float d = id == 0.0 ? 1e3 : sdCircle(q, r);
                // Soft contact shadow on the cord and the photo, thrown away from the light.
                c = over(c, float3(0.18, 0.04, 0.1), smoothstep(0.35, -0.25, sdCircle(q + L.xy * 0.3, r)) * 0.4 * (1.0 - fill(d)) * step(0.5, id));
                c = over(c, ink, fill(d - 0.08) * 0.9);
                float3 nn = cutePillow(d, q / max(length(q), 0.001), r);
                // The neighbours shade the sides that face them.
                float ao = 1.0 - 0.3 * smoothstep(0.3, 0.62, abs(q.x) / (cw * 0.5) * 0.62) * (1.0 - nn.z);
                c = over(c, cuteLit(col, nn, L, ao), fill(d));
                // The heart bead, in its own frame so it can be bigger than a cell: a puffy pillow heart
                // with a soft double beat.
                float2 hp = at(p, (0.5 / n) + uT / 24.0);
                if (abs(hp.x) < 2.4 && hp.y > -2.4 && hp.y < 1.3) {
                    float ph = fract(uT / 1.5);
                    float s = 1.55 * (1.0 + 0.12 * exp(-ph * 14.0) + 0.08 * exp(-max(ph - 0.22, 0.0) * 14.0) * step(0.22, ph));
                    float2 hq = float2(hp.x, hp.y + 0.7 * s) / s;
                    float h0 = cuteHeart(hq);
                    float hd = h0 * s;
                    float2 hg = normalize(float2(cuteHeart(hq + float2(0.02, 0.0)) - h0, cuteHeart(hq + float2(0.0, 0.02)) - h0) + 0.0001);
                    c = over(c, float3(0.18, 0.04, 0.1), smoothstep(0.4, -0.3, cuteHeart((hq + L.xy * 0.22 / s)) * s) * 0.45 * (1.0 - fill(hd)));
                    c = over(c, ink, fill(hd - 0.09) * 0.95);
                    c = over(c, cuteLit(float3(0.95, 0.27, 0.38), cutePillow(hd, hg, 0.55 * s), L, 1.0), fill(hd));
                    if (id == 0.0) q = hp;
                }
                // Sparkles: now and then a bead's glint flares into a little four-point star.
                float hs = hash(id * 3.7 + 1.0);
                float fl = fract(uT / 3.0 + hs);
                float pw = smoothstep(0.0, 0.08, fl) * smoothstep(0.3, 0.08, fl) * step(0.6, hs);
                float2 sq = q - (id == 0.0 ? float2(-0.5, 0.2) : L.xy * 0.3);
                float star = min(abs(sq.x) + abs(sq.y) * 6.0, abs(sq.y) + abs(sq.x) * 6.0) - 0.45 * pw;
                c = over(c, float3(1.0, 1.0, 0.94), fill(star) * pw);
                return c;
            }
            """;

    // Cute: a pastel sky from baby blue to peach with puffy clouds drifting slowly, and once a minute
    // a heart balloon floats up through it on its string.
    static final String CUTE_CHAT = """
            float cuteDot2c(float2 v) { return dot(v, v); }
            float cuteHeartC(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return sqrt(cuteDot2c(p - float2(0.25, 0.75))) - 0.35355;
                return sqrt(min(cuteDot2c(p - float2(0.0, 1.0)), cuteDot2c(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
            }
            // A puffy cloud: three round puffs on a flat base, in cloud units.
            float cuteCloud(float2 q) {
                float d = smin(sdCircle(q - float2(-0.7, 0.15), 0.55), sdCircle(q - float2(0.0, -0.2), 0.8), 0.3);
                d = smin(d, sdCircle(q - float2(0.75, 0.1), 0.6), 0.3);
                return max(d, q.y - 0.55);
            }
            // Soft volume: lit on the sun side (the distance taken a step towards the sun tells how much
            // the surface faces it), rounded deeper inside, a warm rim, cool shade underneath.
            float3 cuteCloudLit(float d, float dl, float y, float far) {
                float face = clamp((d - dl) / 0.25, -1.0, 1.0);
                float body = clamp(-d / 0.5, 0.0, 1.0);
                float3 shade = mix(float3(0.84, 0.8, 0.92), float3(0.96, 0.86, 0.9), body);
                float3 lit = float3(1.0, 0.99, 0.97);
                float3 c = mix(shade, lit, clamp(0.55 + 0.45 * face - 0.25 * smoothstep(-0.2, 0.55, y), 0.0, 1.0));
                c += float3(1.0, 0.9, 0.82) * 0.25 * (1.0 - body) * clamp(face, 0.0, 1.0);
                return mix(c, float3(0.86, 0.88, 0.96), far);
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float2 sun = float2(0.08, H * 0.04);
                float2 Ld = normalize(float2(0.6, 0.8));
                float3 c = mix(float3(0.62, 0.81, 0.96), float3(1.0, 0.86, 0.84), smoothstep(0.05, 1.0, y));
                c += float3(1.0, 0.92, 0.75) * 0.35 * exp(-length(uv - sun) * 3.0);
                // Clouds: three high ones, two that peek in from the sides; the far ones paler and slower.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float sp = fi < 3.0 ? 1.0 : 2.0;
                    float hy = fi < 3.0 ? 0.03 + 0.18 * hash(fi * 5.3) : 0.42 + 0.2 * fi - 0.6;
                    float2 o = fi < 3.0 ? float2(fract(hash(fi * 2.7) + t / 120.0 * sp) * 1.6 - 0.3, H * hy)
                        : float2(fi < 3.5 ? -0.03 : 1.03, H * hy) + float2(0.03, 0.01) * sin(t * TAU / 60.0 + fi);
                    float s = fi < 3.0 ? 0.06 + 0.04 * hash(fi * 1.9) : 0.11;
                    float2 q = (uv - o) / s;
                    if (abs(q.x) > 2.2 || abs(q.y) > 2.0) continue;
                    float d = cuteCloud(q);
                    float dl = cuteCloud(q + Ld * 0.25);
                    float far = fi < 3.0 ? 0.35 * (1.0 - (s - 0.06) / 0.04) : 0.0;
                    // soft shadow under it, away from the sun
                    c = mix(c, c * float3(0.88, 0.86, 0.95), smoothstep(0.6, -0.4, cuteCloud(q - Ld * 0.35 - float2(0.0, 0.15))) * 0.4);
                    c = mix(c, cuteCloudLit(d, dl, q.y, far), fillp(d * s, 1.5));
                }
                // A cloud bank along the bottom: two rows of puffs, the back one hazier, drifting slowly.
                for (int j = 0; j < 2; j++) {
                    float fj = float(j);
                    float w = fj < 0.5 ? 5.0 : 7.0;
                    float xx = (uv.x + t / 120.0 * (fj + 1.0)) * w;
                    float2 cq = float2((fract(xx) - 0.5) / w, uv.y - H * (fj < 0.5 ? 0.93 : 0.97));
                    float pr = 0.1 + 0.025 * sin(mod(floor(xx), w) * 2.3 + fj);
                    float d = min(sdCircle(cq, pr), -cq.y);
                    float dl = min(sdCircle(cq + Ld * 0.03, pr), -cq.y - 0.024);
                    float face = clamp((d - dl) / 0.03, -1.0, 1.0);
                    float3 bc = mix(float3(0.9, 0.86, 0.93), float3(1.0, 0.98, 0.97), clamp(0.5 + 0.5 * face - 3.0 * max(cq.y, 0.0), 0.0, 1.0));
                    bc = mix(bc, float3(0.93, 0.88, 0.94), fj < 0.5 ? 0.45 : 0.0);
                    c = mix(c, c * 0.93, smoothstep(0.03, -0.02, d) * 0.5);
                    c = mix(c, bc, fillp(d, 1.5));
                }
                // Once a minute a glossy heart balloon rises on its string.
                float k = fract(t / 60.0);
                float2 bo = float2(0.3 + 0.4 * hash(floor(t / 60.0) + 1.0) + 0.04 * sin(k * TAU * 2.0), H * (1.15 - k * 1.45));
                if (abs(uv.x - bo.x) < 0.12 && uv.y > bo.y - 0.12 && uv.y < bo.y + 0.24) {
                    float2 bq = (uv - bo) / 0.065;
                    float2 hp = float2(bq.x, -bq.y + 0.6);
                    float h0 = cuteHeartC(hp);
                    float hd = h0 * 0.065;
                    float2 g = normalize(float2(cuteHeartC(hp + float2(0.02, 0.0)) - h0, -(cuteHeartC(hp + float2(0.0, 0.02)) - h0)) + 0.0001);
                    float e = clamp(1.0 + h0 / 0.6, 0.0, 1.0);
                    float3 n = normalize(float3(g * e, sqrt(max(1.0 - e * e, 0.0)) + 0.05));
                    float3 L = normalize(float3(-0.55, -0.6, 0.6));
                    float dif = clamp(dot(n, L) * 0.6 + 0.4, 0.0, 1.0);
                    float3 bc = float3(0.93, 0.3, 0.42) * (0.35 + 0.8 * dif);
                    bc += float3(1.0, 0.6, 0.65) * 0.3 * clamp(-dot(n.xy, L.xy), 0.0, 1.0) * n.z;
                    float hs = max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0);
                    bc += float3(1.0) * (pow(hs, 60.0) * 1.2 + pow(hs, 10.0) * 0.1);
                    bc += float3(1.0, 0.8, 0.85) * pow(1.0 - n.z, 3.0) * 0.3;
                    float2 s0 = bo + float2(0.0, 0.045);
                    float sx = 0.015 * sin(k * TAU * 4.0 + uv.y * 30.0);
                    float str = sdSeg(uv, s0, s0 + float2(sx, 0.17)) - 0.0012;
                    c = mix(c, float3(0.6, 0.5, 0.55), fillp(str, 1.2) * 0.8);
                    c = mix(c, float3(0.75, 0.2, 0.32), fillp(sdCircle(uv - s0 + float2(0.0, 0.006), 0.006), 1.5));
                    c = mix(c, c * 0.9, fillp(hd - 0.004, 4.0) * 0.3);
                    c = mix(c, clamp(bc, 0.0, 1.0), fillp(hd, 1.5));
                }
                return c;
            }
            """;

    // Glass: a liquid-glass tube round the photo. Clear body with a bright rim, a light streak on the
    // lit side and a caustic on the far side; a drop of liquid swells the tube as it runs round.
    static final String GLASS_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                if (v < -2.2 || v > 1.2) return float4(0.0);
                // Key light from the top left of the screen, turned into the ring's frame.
                float g = a * TAU;
                float2 tg = float2(cos(g), sin(g)), nr = float2(sin(g), -cos(g)), Ls = normalize(float2(-0.55, -0.83));
                float3 L = normalize(float3(dot(Ls, tg), dot(Ls, nr), 0.8));
                float2 Lh = normalize(L.xy + 0.0001);
                // The drop runs one lap in 6 s, stretched along its way and wobbling; it merges with the
                // tube by surface tension (a smooth union), so the tube swells as it passes.
                float2 q = at(p, uT / 6.0);
                float wob = 0.06 * sin(uT * TAU);
                float2 dq = (q - float2(0.0, -0.28)) / float2(1.2 + wob, 1.0 - wob);
                float rd = 1.28, k = 0.6;
                float dd = length(dq) - rd, dt = abs(v) - 0.46;
                float h = clamp(0.5 + 0.5 * (dd - dt) / k, 0.0, 1.0);
                float d = mix(dd, dt, h) - k * h * (1.0 - h);
                float2 gg = normalize(mix(normalize(dq + 0.0001), float2(0.0, v < 0.0 ? -1.0 : 1.0), h) + 0.0001);
                float w = mix(rd + 0.12, 0.46, h);
                float e = clamp(1.0 + d / w, 0.0, 1.0);
                float3 n = normalize(float3(gg * e, sqrt(max(1.0 - e * e, 0.0)) + 0.03));
                float4 c = float4(0.0);
                bool dk = uDark > 0.5;
                // Soft shadow under the glass, thrown away from the light, and the caustic: light focused
                // through the drop lands as a warm spot on its far side.
                float sd = min(abs(v + L.y * 0.3) - 0.46, length(dq + Lh * 0.3) - rd);
                float cov = fill(d);
                c = over(c, float3(0.04, 0.07, 0.12), smoothstep(0.4, -0.3, sd) * (dk ? 0.3 : 0.2) * (1.0 - cov));
                float cs = length(dq + Lh * 0.42);
                float caus = exp(-cs * cs * 7.0) * (1.0 - 0.4 * h);
                c = over(c, float3(1.0, 0.92, 0.7), caus * 0.75);
                // Thin dark outline so the glass holds on white photos.
                c = over(c, float3(0.08, 0.12, 0.18), fill(abs(d + 0.04) - 0.05) * (dk ? 0.45 : 0.8));
                // Glass: Fresnel rim reflecting a bright sky on the lit side and dark slate below, clear in
                // the middle, a refracted dark band from the far edge, a sharp key highlight with a window
                // glint, a little dispersion at the rim.
                float fr = pow(1.0 - n.z, 2.5);
                float3 r = float3(2.0 * n.z * n.xy, 2.0 * n.z * n.z - 1.0);
                float up = dot(normalize(r.xy + 0.0001), Lh) * length(r.xy);
                float3 env = mix(float3(0.12, 0.18, 0.27), float3(0.85, 0.93, 1.0), smoothstep(-0.5, 0.6, up));
                float3 body = dk ? float3(0.8, 0.9, 1.0) : float3(0.62, 0.76, 0.88);
                float refr = smoothstep(0.22, 0.0, abs(e - 0.72)) * clamp(-dot(gg, Lh) + 0.2, 0.0, 1.0);
                float3 col = mix(body, env, clamp(fr * 1.6, 0.0, 1.0));
                col = mix(col, float3(0.16, 0.24, 0.32), refr * 0.6);
                float3 hv = normalize(L + float3(0.0, 0.0, 1.0));
                float hs = max(dot(n, hv), 0.0);
                float sp = pow(hs, 90.0) * 1.6 + pow(hs, 14.0) * 0.18;
                float2 wr = rot(n.xy - L.xy * 0.55, 0.6);
                float win = smoothstep(0.06, 0.03, max(abs(wr.x) * 0.55, abs(wr.y) * 1.4)) * step(0.3, n.z);
                float rim = smoothstep(0.75, 1.0, e) * fr;
                float side = dot(gg, Lh);
                col += float3(-0.08, 0.02, 0.14) * rim * clamp(-side, 0.0, 1.0) * 2.0 + float3(0.16, 0.06, -0.06) * rim * clamp(side, 0.0, 1.0) * 2.0;
                col += caus * float3(1.0, 0.9, 0.65) * 0.5;
                col = clamp(col + sp + win * 0.9, 0.0, 1.0);
                float al = clamp((dk ? 0.3 : 0.34) + 0.7 * fr + refr * 0.35 + sp + win, 0.0, 1.0);
                c = over(c, col, al * cov);
                // Tiny bubbles drifting inside the tube.
                float id;
                float2 bq = cells(p, fit(5.0), uT / 24.0, id);
                float2 bc = float2((hash(id * 1.7) - 0.5) * 2.0, (hash(id * 2.9) - 0.5) * 0.4);
                float bd = sdCircle(bq - bc, 0.08 + 0.05 * hash(id * 4.1));
                c = over(c, float3(0.92, 0.97, 1.0), fill(abs(bd) - 0.025) * 0.8 * (1.0 - h) * step(0.35, hash(id * 6.3)));
                c = over(c, float3(1.0), fill(sdCircle(bq - bc + Lh * 0.05, 0.03)) * 0.9 * (1.0 - h) * step(0.35, hash(id * 6.3)));
                return c;
            }
            """;

    // Glass: slow liquid-glass blobs over soft bands of colour. Where they float they bend what is
    // behind them, with a bright rim and a highlight on the lit side; they merge and part slowly.
    static final String GLASS_CHAT = """
            float3 glassBg(float2 uv) {
                float w = 0.5 + 0.5 * sin(uv.x * 3.2 + uv.y * 1.7 + 1.0);
                float3 c = mix(float3(0.56, 0.68, 0.74), float3(0.88, 0.8, 0.7), w);
                c = mix(c, float3(0.36, 0.46, 0.56), smoothstep(0.4, 1.0, 0.5 + 0.5 * sin(uv.y * 2.3 - uv.x * 1.4)));
                float ln = abs(fract(uv.y * 14.0 + uv.x * 3.0) - 0.5);
                c *= 1.0 - 0.06 * smoothstep(0.08, 0.0, ln);
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                // Glass blobs: a soft metaball field. They keep to the edges and the bottom, drift on slow
                // loops (60-120 s) and merge and part where their paths meet; the middle stays clear.
                float f = 0.0, fs = 0.0, fc = 0.0;
                float2 gr = float2(0.0);
                float2 Ld = normalize(float2(-0.6, -0.8));
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float sd = mod(fi, 2.0) < 0.5 ? -1.0 : 1.0;
                    float2 o = float2(0.5 + sd * (0.47 + 0.05 * sin(t * TAU / 60.0 + fi)), H * (0.5 + 0.44 * sin(t * TAU / 120.0 * (1.0 + mod(fi, 2.0)) + fi * 2.1)));
                    if (i == 4) o = float2(0.5 + 0.3 * sin(t * TAU / 60.0), H + 0.02);
                    float r = i == 4 ? 0.22 : 0.13 + 0.06 * hash(fi * 3.1);
                    float2 d = uv - o;
                    float e = exp(-dot(d, d) / (r * r));
                    f += e;
                    gr += -2.0 * d / (r * r) * e;
                    // the same field nudged towards and away from the light: shadow and caustic below
                    float2 d2 = d - Ld * 0.035;
                    fs += exp(-dot(d2, d2) / (r * r));
                    float2 d3 = d + Ld * 0.02;
                    fc += exp(-dot(d3, d3) / (r * r * 0.5));
                }
                float3 bg = glassBg(uv);
                float inside = smoothstep(0.47, 0.53, f);
                // Soft shadow and the warm caustic on the colour bands under each blob.
                float3 c = bg * (1.0 - 0.16 * smoothstep(0.2, 0.6, fs) * (1.0 - inside));
                c += float3(1.0, 0.92, 0.7) * 0.18 * smoothstep(0.5, 1.2, fc) * (1.0 - inside);
                if (inside <= 0.0) return c;
                // Lens: the rim is steep, the middle flat; the normal comes from the field's slope.
                float g = length(gr) + 0.0001;
                float2 dir = -gr / g;
                float rim = 1.0 - clamp((f - 0.5) / 0.38, 0.0, 1.0);
                rim = rim * rim * (3.0 - 2.0 * rim);
                float3 n = normalize(float3(dir * rim, sqrt(max(1.0 - rim * rim, 0.0)) + 0.05));
                // Refraction (magnified, bent inwards) with a little dispersion at the rim.
                float2 off = -n.xy * 0.07;
                float3 gc = float3(glassBg(uv + off * 1.08).r, glassBg(uv + off).g, glassBg(uv + off * 0.92).b);
                gc = gc * 1.04 + 0.03;
                float fr = pow(1.0 - n.z, 3.0);
                float3 rf = float3(2.0 * n.z * n.xy, 2.0 * n.z * n.z - 1.0);
                float up = dot(rf.xy, Ld);
                float3 env = mix(float3(0.25, 0.32, 0.42), float3(0.96, 0.98, 1.0), smoothstep(-0.4, 0.5, up));
                gc = mix(gc, env, clamp(fr * 1.2, 0.0, 0.65));
                float3 L = normalize(float3(Ld, 0.9));
                float hs = max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0);
                gc += pow(hs, 80.0) * 1.2 + pow(hs, 12.0) * 0.08;
                float2 wr = rot(n.xy - Ld * 0.5, 0.65);
                gc += 0.6 * smoothstep(0.05, 0.025, max(abs(wr.x) * 0.5, abs(wr.y) * 1.5)) * step(0.3, n.z);
                // Dark slate edge on the side away from the light, a thin outline.
                gc = mix(gc, float3(0.16, 0.24, 0.32), clamp(-dot(dir, Ld), 0.0, 1.0) * smoothstep(0.55, 0.9, rim) * 0.45);
                gc = mix(gc, float3(0.12, 0.18, 0.26), smoothstep(0.56, 0.5, f) * 0.5);
                return mix(c, clamp(gc, 0.0, 1.0), inside);
            }
            """;

    // Gaming: the ring is a dark LCD strip of pixel cells. A green pixel snake steps round it cell by
    // cell, one lap every 6 s, eats the red pixel apple on each lap and grows; the level restarts every 24 s.
    static final String GAMING_RING = """
            // Lit ball: normal of a round part at q (centre c, radii r), z towards the viewer.
            float3 arcN(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 arcLit(float3 alb, float3 n, float3 L, float sp) {
                float dif = clamp(dot(n, L) * 0.7 + 0.3, 0.0, 1.0);
                float3 h = normalize(L + float3(0.0, 0.0, 1.0));
                float s = pow(max(dot(n, h), 0.0), 40.0) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0) * clamp(0.3 - dot(n.xy, L.xy), 0.0, 1.0);
                return clamp(alb * (0.32 + 0.85 * dif) + alb * float3(0.6, 0.75, 1.0) * 0.12 * (0.5 + 0.5 * n.y) + s + float3(1.0, 0.7, 0.8) * rim * 0.5, 0.0, 1.0);
            }
            const float AS = 1.45;
            float fh(float d) { return fill(d * AS); }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                if (v < -2.3 || v > 1.2) return float4(0.0);
                float g = a * TAU;
                float2 tg = float2(cos(g), sin(g)), nr = float2(sin(g), -cos(g)), Ls = normalize(float2(-0.55, -0.83));
                float lt = dot(Ls, nr);
                float4 c = float4(0.0);
                float3 ink = float3(0.05, 0.03, 0.05);
                // LCD band in a plastic bezel: bevel lit on the side towards the light, a faint pixel grid,
                // a glass cover with a reflection streak.
                float hb = 0.58;
                c = over(c, ink, fill(abs(v) - hb - 0.14) * 0.92);
                float bev = fill(abs(v) - hb - 0.06) * (1.0 - fill(abs(v) - hb + 0.08));
                c = over(c, mix(float3(0.16, 0.18, 0.2), float3(0.62, 0.66, 0.7), clamp(0.5 - sign(v) * lt * 0.8, 0.0, 1.0)), bev);
                float n = fit(1.6), id;
                float2 q = cells(p, n, 0.0, id);
                float3 lcd = mix(float3(0.11, 0.16, 0.13), float3(0.17, 0.23, 0.19), clamp(0.5 - v, 0.0, 1.0));
                float2 pg = abs(fract(float2(q.x, v) / 0.28) - 0.5);
                lcd *= 1.0 - 0.18 * smoothstep(0.38, 0.5, max(pg.x, pg.y));
                c = over(c, lcd, fill(abs(v) - hb + 0.08));
                // Dots: raised lit pixels, eaten as the hero passes, back each lap; every sixth one a gold
                // power dot that pulses.
                float hp = fract(uT / 6.0);
                float ahead = step(hp, (id + 0.5) / n);
                float big = step(abs(mod(id, 6.0) - 3.0), 0.1);
                float ds = 0.16 + big * (0.1 + 0.03 * sin(uT * TAU / 0.5));
                float dd = sdBox(float2(q.x, v), float2(ds)) - 0.05;
                float3 dcol = mix(float3(1.0, 0.93, 0.8), float3(0.98, 0.76, 0.28), big);
                c = over(c, float3(0.0), fill(sdBox(float2(q.x, v) + float2(0.07, -0.07 * sign(lt + 0.001)), float2(ds)) - 0.05) * 0.5 * ahead);
                float dl = clamp((-q.x * 0.6 - v * lt) / ds, -1.0, 1.0);
                c = over(c, dcol * (0.85 + 0.2 * dl), fill(dd) * ahead);
                c = over(c, float3(1.0), fill(sdBox(float2(q.x, v) - float2(-0.6, 0.6 * sign(lt)) * ds, float2(ds * 0.25)) ) * ahead * 0.8);
                // Glass cover reflection.
                c = over(c, float3(0.85, 0.95, 1.0), fill(abs(v + 0.22 * lt) - 0.06) * fill(abs(v) - hb) * 0.18);
                // The hero: one lap in 6 s, chomping once per dot.
                // It stands upright on the band (head outwards), body sunk towards the photo so the
                // antenna stays inside the ring's room.
                float2 h = (at(p, hp) + float2(0.0, 0.95)) / AS;
                if (abs(h.x) < 2.4) {
                    float3 L = normalize(float3(dot(Ls, tg), dot(Ls, nr), 0.8));
                    float jw = 0.08 + 0.42 * abs(sin(uT * PI * n / 6.0));
                    float lag = 0.12 * sin(uT * TAU / 1.5);
                    float R = 0.82;
                    h.y -= 0.04 * abs(sin(uT * PI * n / 6.0));
                    // soft contact shadow on the screen
                    c = over(c, float3(0.0), smoothstep(0.5, -0.3, sdEllipse(h - float2(-L.x * 0.3, -0.55), float2(0.95, 0.35))) * 0.45);
                    float body = sdCircle(h, R);
                    float cap = sdEllipse(rot(h - float2(-0.3, 0.66), 0.45), float2(0.46, 0.24));
                    float2 at0 = float2(-0.48, 0.86), at1 = float2(-0.9 - lag, 1.3);
                    float stalk = sdSeg(h, at0, at1) - 0.06;
                    float ball = sdCircle(h - at1, 0.17);
                    float e1 = sdCircle(h - float2(0.3, 0.62), 0.24), e0 = sdCircle(h - float2(0.08, 0.7), 0.22);
                    float all = min(min(min(body, cap), min(stalk, ball)), min(e0, e1));
                    c = over(c, ink, fh(all - 0.1) * 0.95);
                    c = over(c, arcLit(float3(0.93, 0.42, 0.33), arcN(h, at1, float2(0.17)), L, 0.8), fh(ball));
                    c = over(c, arcLit(float3(0.3, 0.7, 0.62), float3(normalize(h - at0) * 0.0, 1.0) * 0.4 + float3(-0.4, 0.4, 0.6), L, 0.2), fh(stalk));
                    c = over(c, arcLit(mix(float3(0.62, 0.12, 0.3), float3(1.0, 0.4, 0.48), clamp(h.x * 0.5 + h.y * 0.3 + 0.55, 0.0, 1.0)), arcN(h, float2(0.0), float2(R)), L, 0.9), fh(body));
                    // the mouth: the jaw opens forward, showing the dark inside
                    float2 mq = h - float2(-0.1, -0.05);
                    float wd = max(dot(mq, float2(-sin(jw), cos(jw))), -dot(mq, float2(sin(jw), cos(jw))));
                    float mo = max(wd, body + 0.08);
                    c = over(c, float3(0.4, 0.05, 0.2) * (0.6 + 0.4 * clamp(-mq.y * 2.0 + 0.5, 0.0, 1.0)), fh(mo));
                    c = over(c, float3(0.95, 0.5, 0.58), fh(max(mo, abs(mq.y + 0.02) - 0.05 - mq.x * 0.06)) * 0.7);
                    c = over(c, ink, fh(abs(mo) - 0.035) * step(0.0, mq.x - 0.02) * 0.8);
                    c = over(c, float3(1.0, 0.5, 0.62), fh(sdEllipse(h - float2(0.36, 0.08), float2(0.17, 0.1))) * 0.6);
                    c = over(c, arcLit(mix(float3(0.16, 0.56, 0.52), float3(0.5, 0.84, 0.7), clamp(h.y - 0.5, 0.0, 1.0) * 2.0), arcN(h, float2(-0.3, 0.66), float2(0.46, 0.26)), L, 0.5), fh(cap));
                    c = over(c, ink, fh(e0 - 0.05));
                    c = over(c, arcLit(float3(0.85), arcN(h, float2(0.08, 0.7), float2(0.22)), L, 0.6), fh(e0));
                    c = over(c, ink, fh(e1 - 0.06));
                    c = over(c, arcLit(float3(1.0), arcN(h, float2(0.3, 0.62), float2(0.24)), L, 0.6), fh(e1));
                    c = over(c, float3(0.08, 0.07, 0.12), fh(sdCircle(h - float2(0.38, 0.62), 0.11)));
                    c = over(c, float3(1.0), fh(sdCircle(h - float2(0.34, 0.67), 0.04)));
                    // square sparks from the last bite
                    float ph = fract(uT * n / 6.0);
                    for (int i = 0; i < 4; i++) {
                        float fi = float(i), an = 0.6 + (hash(fi + 2.0) - 0.5) * 2.4;
                        float2 sq = h - float2(0.9 - ph * 0.8, 0.0) - float2(cos(an), sin(an)) * ph * (0.6 + 0.5 * hash(fi));
                        sq = abs(rot(sq, ph * 5.0 + fi));
                        float sd = max(sq.x, sq.y) - 0.1 * (1.0 - ph);
                        c = over(c, hash(fi + 8.0) > 0.5 ? float3(0.98, 0.76, 0.28) : float3(1.0, 0.93, 0.8), fh(sd) * (1.0 - ph));
                    }
                }
                return c;
            }
            """;

    // Gaming: a pixel-art night level. Blinking pixel stars and a pixel moon over two layers of blocky
    // hills that scroll slowly at different speeds (parallax), pixel clouds drifting across.
    static final String GAMING_CHAT = """
            // One voxel block face at local cell coords f (0..1, y down): the moon is up-left, so the top
            // and left bevels catch the light and the right and bottom ones fall into shade.
            float3 arcBlock(float3 col, float2 f, float bev) {
                float3 c = col;
                c = mix(c, col * 1.35 + 0.05, step(f.y, bev) * step(bev, f.x * 1.0 + 0.001));
                c = mix(c, col * 1.15 + 0.03, step(f.x, bev) * step(bev, f.y));
                c = mix(c, col * 0.62, step(1.0 - bev, f.x) * step(bev, f.y));
                c = mix(c, col * 0.5, step(1.0 - bev, f.y));
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float px = 1.0 / 90.0;
                float2 g = (floor(uv / px) + 0.5) * px;
                float y = g.y / H;
                float3 sky = mix(float3(0.06, 0.08, 0.2), float3(0.2, 0.28, 0.44), y);
                float3 c = sky;
                // Pixel stars, blinking, only up high.
                float2 cid = floor(uv / px);
                float hs = hash2(cid);
                float bl = step(0.0, sin(t * TAU / (hs > 0.996 ? 10.0 : 20.0) + hs * 300.0));
                c = mix(c, float3(1.0, 0.95, 0.7), step(0.993, hs) * mix(0.3, 1.0, bl) * step(y, 0.45));
                // The moon: a lit ball in pixels, a soft halo, craters shaded on their rims.
                float2 mo = float2(0.74, H * 0.12);
                float2 mq = (g - mo) / 0.07;
                float mr = length(mq);
                c += float3(0.5, 0.55, 0.75) * 0.25 * exp(-max(mr - 1.0, 0.0) * 1.2);
                float3 mn = float3(mq, sqrt(max(1.0 - mr * mr, 0.0)));
                float md = clamp(dot(mn, normalize(float3(-0.5, -0.4, 0.75))), 0.0, 1.0);
                float3 moon = float3(0.98, 0.94, 0.76) * floor((0.3 + 0.75 * md) * 5.0) / 5.0;
                float cr = min(length(mq - float2(-0.3, 0.2)) - 0.22, length(mq - float2(0.35, -0.3)) - 0.16);
                moon *= 1.0 - 0.18 * step(cr, 0.0);
                c = mix(c, moon, step(mr, 1.0));
                float2 Lm = normalize(float2(-0.5, -0.4));
                // Pixel clouds lit from the moon side, drifting.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float2 o = float2(fract(0.3 + fi * 0.55 + t / 120.0) * 1.4 - 0.2, H * (0.22 + fi * 0.08));
                    float2 q = (g - o) / float2(0.13, 0.03);
                    float cl = min(length(q) - 1.0, length((q - float2(0.3, -0.9)) * float2(1.6, 1.0)) - 1.0);
                    float lit = step(0.0, -(min(length(q - float2(-0.1, -0.35)) - 1.0, length((q - float2(0.2, -1.25)) * float2(1.6, 1.0)) - 1.0)));
                    c = mix(c, mix(float3(0.24, 0.3, 0.46), float3(0.42, 0.5, 0.68), lit), step(cl, 0.0) * 0.7);
                }
                // Far voxel hills, half lost in haze, scrolling once per 120 s.
                float xs = g.x + t / 120.0;
                float bf = mod(floor(xs * 22.0), 22.0);
                float hf = H * 0.8 - floor(4.0 * (0.5 + 0.5 * sin(bf * 0.9) * sin(bf * 0.37 + 2.0))) * px * 4.0;
                float2 ff = float2(fract(xs * 22.0), fract((g.y - hf) / (px * 4.0)));
                float3 far = arcBlock(float3(0.14, 0.26, 0.32), ff, 0.2);
                c = mix(c, mix(far, sky, 0.45), step(hf, g.y));
                // Near voxel ground, two block widths per 120 s: grass-topped blocks over earth blocks,
                // bevelled and lit from the moon; a higher block throws its shadow down to the right.
                float bw = 1.0 / 14.0, bh = 1.0 / 14.0;
                float xn = g.x + t / 60.0;
                float bk = mod(floor(xn / bw), 28.0);
                float hn = H * 0.9 - floor(2.6 * (0.5 + 0.5 * sin(bk * 1.7) * sin(bk * 0.6 + 1.0))) * bh;
                float hl = H * 0.9 - floor(2.6 * (0.5 + 0.5 * sin(mod(bk - 1.0, 28.0) * 1.7) * sin(mod(bk - 1.0, 28.0) * 0.6 + 1.0))) * bh;
                // edge towers: detail at the sides, the middle stays open
                float tw = g.x < 0.07 ? H * 0.66 : (g.x > 0.93 ? H * 0.72 : 9.0);
                float top = min(hn, tw);
                float2 bf2 = float2(fract(xn / bw), fract((g.y - hn) / bh));
                if (tw < 9.0) bf2 = float2(fract(g.x / 0.07), fract((g.y - tw) / 0.07));
                float bhh = tw < 9.0 ? 0.07 : bh;
                float row = floor((g.y - top) / bhh);
                float3 bcol = row < 0.5 ? float3(0.36, 0.7, 0.3) : float3(0.42, 0.28, 0.2) * (0.9 + 0.2 * hash(bk + row * 7.0));
                float3 ground = arcBlock(bcol, bf2, 0.16);
                float sh = step(hl, hn - 0.5 * px) * step(g.y - hn, (hn - hl) * (1.0 - bf2.x)) * step(9.0, tw);
                ground *= 1.0 - 0.4 * sh;
                // depth haze, lighter towards the bottom of the screen
                ground = mix(ground, sky, 0.12);
                c = mix(c, ground, step(top, g.y));
                // Once a minute the hero hops across the ground, lit from the moon.
                float k = fract(t / 60.0);
                float hx = k * 1.5 - 0.25;
                float hop = abs(sin(k * PI * 14.0));
                float hb = mod(floor((hx + t / 60.0) / bw), 28.0);
                float gy = H * 0.9 - floor(2.6 * (0.5 + 0.5 * sin(hb * 1.7) * sin(hb * 0.6 + 1.0))) * bh;
                float2 hq = (uv - float2(hx, gy - 0.036 - 0.06 * hop)) / 0.034;
                if (length(hq) < 2.5) {
                    float2 a1 = float2(-1.0, -1.2 - 0.1 * hop);
                    float body = length(hq) - 1.0;
                    float cap = sdEllipse(rot(hq - float2(-0.35, -0.82), -0.45), float2(0.55, 0.3));
                    float ant = min(sdSeg(hq, float2(-0.5, -1.0), a1) - 0.08, length(hq - a1) - 0.2);
                    float eye = length(hq - float2(0.35, -0.75)) - 0.3;
                    float all = min(min(body, cap), min(ant, eye));
                    c = mix(c, float3(0.03, 0.02, 0.05), fillp((all - 0.12) * 0.034, 1.2));
                    float3 n = float3(hq, sqrt(max(1.0 - dot(hq, hq), 0.0)));
                    float dif = clamp(dot(n, normalize(float3(Lm, 0.8))) * 0.7 + 0.35, 0.0, 1.0);
                    float sp = pow(max(dot(n, normalize(float3(Lm, 1.8))), 0.0), 30.0);
                    c = mix(c, float3(0.93, 0.42, 0.33), fillp(ant * 0.034, 1.0));
                    c = mix(c, float3(0.98, 0.34, 0.44) * (0.25 + dif) + sp, fillp(body * 0.034, 1.0));
                    c = mix(c, mix(float3(0.16, 0.56, 0.52), float3(0.5, 0.84, 0.7), clamp(-hq.x - hq.y - 0.8, 0.0, 1.0)), fillp(cap * 0.034, 1.0));
                    c = mix(c, float3(1.0), fillp(eye * 0.034, 1.0));
                    c = mix(c, float3(0.05), fillp((length(hq - float2(0.45, -0.75)) - 0.13) * 0.034, 1.0));
                }
                return c;
            }
            """;
    // ART-END
}
