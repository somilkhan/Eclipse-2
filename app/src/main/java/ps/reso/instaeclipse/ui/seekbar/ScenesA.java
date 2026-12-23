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
            float3 duckTop(float3 c, float2 q, float s) {
                float body = sdEllipse(q, float2(0.034, 0.022) * s);
                float head = sdCircle(q - float2(0.03 * s, 0.0), 0.014 * s);
                float d = smin(body, head, 0.006 * s);
                c = mix(c, c * 0.75, fillp(d - 0.004 * s, 6.0) * 0.6);
                c = mix(c, float3(1.0, 0.85, 0.35), fillp(d, 1.5));
                c = mix(c, float3(1.0, 0.55, 0.15), fillp(sdEllipse(q - float2(0.045 * s, 0.0), float2(0.008, 0.005) * s), 1.5));
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                // Water with slow light ripples.
                float3 c = mix(float3(0.16, 0.42, 0.44), float3(0.08, 0.27, 0.32), uv.y / H);
                float n = fbm(uv * 6.0 + float2(sin(t * TAU / 60.0), cos(t * TAU / 40.0)) * 0.6);
                c += smoothstep(0.55, 0.8, n) * float3(0.1, 0.14, 0.12);
                // Ripples: rings opening at a few spots, each every 10 s.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 o = float2(0.2 + 0.6 * hash(fi * 3.1), H * (0.2 + 0.6 * hash(fi * 7.3)));
                    float k = fract(t / 10.0 + fi * 0.37);
                    float r = k * 0.25;
                    float ring = abs(length(uv - o) - r) - 0.002;
                    c += fillp(ring, 2.0) * (1.0 - k) * 0.18;
                }
                // Lily pads with a notch, turning a little as they drift.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float2 o = float2(fract(hash(fi * 1.7) + t / 120.0 * (fi < 2.0 ? 1.0 : -1.0)), H * (0.08 + 0.84 * hash(fi * 4.9)));
                    o.x = o.x * 1.3 - 0.15;
                    float rr = 0.07 + 0.05 * hash(fi * 2.3);
                    float2 q = rot(uv - o, fi + sin(t * TAU / 60.0 + fi) * 0.3);
                    float pad = sdCircle(q, rr);
                    float notch = abs(atan(q.y, q.x)) < 0.28 ? 1.0 : 0.0;
                    float3 g = mix(float3(0.22, 0.5, 0.22), float3(0.36, 0.64, 0.3), clamp(q.y / rr * 0.5 + 0.5, 0.0, 1.0));
                    c = mix(c, c * 0.7, fillp(sdCircle(q - float2(0.006, 0.008), rr), 10.0) * 0.5);
                    c = mix(c, g, fillp(pad, 1.5) * (1.0 - notch));
                    c = mix(c, g * 0.8, fillp(abs(atan(q.y, q.x) * length(q) * 0.0 + length(q) - rr * 0.5) - 0.0008, 1.0) * 0.2);
                    if (i == 1) {
                        float a = atan(q.y, q.x);
                        float pet = length(q) - rr * 0.45 * (0.65 + 0.35 * abs(cos(a * 3.0)));
                        c = mix(c, float3(0.98, 0.7, 0.8), fillp(pet, 1.5));
                        c = mix(c, float3(1.0, 0.88, 0.4), fillp(sdCircle(q, rr * 0.12), 1.5));
                    }
                }
                // A mother duck and two ducklings cross every 60 s.
                float k = fract(t / 60.0);
                float2 path = float2(-0.2 + k * 1.4, H * 0.35 + sin(k * TAU) * 0.08);
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 q = uv - path + float2(fi * 0.075, sin(t * 1.3 + fi) * 0.006 + (fi == 1.0 ? 0.02 : (fi == 2.0 ? -0.02 : 0.0)));
                    c = duckTop(c, q, fi == 0.0 ? 1.4 : 0.85);
                }
                return c;
            }
            """;

    // ART-BEGIN
    // Cat: the ring is a ginger tabby chasing its own tail round the photo. The striped body is the
    // band, the head with pointed ears stands on it and the white-tipped tail flicks just ahead of it.
    static final String CAT_RING = """
            float catTri(float2 p, float2 q) {
                p.x = abs(p.x);
                float2 a = p - q * clamp(dot(p, q) / dot(q, q), 0.0, 1.0);
                float2 b = p - q * float2(clamp(p.x / q.x, 0.0, 1.0), 1.0);
                float s = -sign(q.y);
                float2 d = min(float2(dot(a, a), s * (p.x * q.y - p.y * q.x)), float2(dot(b, b), s * (p.y - q.y)));
                return -sqrt(d.x) * sign(d.y);
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float L = ringLen();
                float hd = fract(uT / 12.0);
                // s: strokes behind the head along the ring.
                float s = fract(hd - a) * L;
                float tl = 3.6;
                float tb = L - 1.3 - tl;
                float u = clamp((s - tb) / tl, 0.0, 1.0);
                float wag = sin(uT * TAU / 1.5 - u * 2.0) * u * u * 0.45;
                float yc = mix(-0.25, 0.1, u * u) + wag;
                float hw = mix(0.6, 0.2, smoothstep(0.0, 0.45, u)) - 0.06 * smoothstep(0.8, 1.0, u);
                float body = max(abs(v - yc) - hw, max(0.2 - s, s - (L - 1.3)));
                // Head in profile, ears up (outwards), muzzle forwards.
                float2 q = at(p, hd) + float2(0.0, 0.22);
                float head = sdCircle(q - float2(0.1, -0.55), 1.12);
                float muz = sdEllipse(q - float2(1.0, -0.88), float2(0.46, 0.36));
                head = smin(head, muz, 0.2);
                float earA = catTri(float2(q.x + 0.42, 1.08 - q.y), float2(0.42, 0.9));
                float earB = catTri(float2(q.x - 0.5, 1.04 - q.y), float2(0.4, 0.86));
                float hshape = min(head, min(earA, earB));
                float all = min(body, hshape);
                float4 c = float4(0.0);
                float3 ink = float3(0.2, 0.1, 0.04);
                c = over(c, ink, fill(all - 0.13) * 0.92);
                // Fur: ginger with darker tabby stripes, cream belly on the inner side, white tail tip.
                float st = sin(TAU * s / 1.15 + abs(v - yc) * 2.2);
                float3 fur = mix(float3(0.95, 0.58, 0.22), float3(0.74, 0.35, 0.1), smoothstep(0.2, 0.6, st) * (1.0 - u * 0.3));
                fur = mix(fur, float3(1.0, 0.88, 0.72), smoothstep(-0.15, -0.45, (v - yc) / hw) * (1.0 - u));
                fur = mix(fur, float3(1.0, 0.97, 0.92), smoothstep(0.82, 0.9, u));
                // 3D: the body is a lit furry tube, the head a lit ball, key light top left of the screen.
                float2 Ls = normalize(float2(-0.55, -0.83));
                float eb = clamp((v - yc) / max(hw, 0.05), -1.0, 1.0), nzb = sqrt(1.0 - eb * eb);
                float db = eb * dot(Ls, normalize(p)) * 0.8 + nzb * 0.7;
                fur = fur * (0.5 + 0.62 * max(db, 0.0)) + float3(1.0, 0.94, 0.82) * pow(max(db, 0.0), 10.0) * 0.3;
                c = over(c, fur, fill(body));
                float g = hd * TAU;
                float2 hn = (q - float2(0.1, -0.55)) / 1.12;
                float hz = sqrt(max(1.0 - dot(hn, hn), 0.0));
                float dh = hn.x * dot(Ls, float2(cos(g), sin(g))) + hn.y * dot(Ls, float2(sin(g), -cos(g))) + hz * 0.7;
                float3 hc = mix(float3(0.95, 0.6, 0.24), float3(1.0, 0.72, 0.36), clamp(q.y + 0.6, 0.0, 1.0));
                hc = hc * (0.5 + 0.62 * max(dh, 0.0)) + float3(1.0, 0.94, 0.82) * pow(max(dh, 0.0), 14.0) * 0.35;
                c = over(c, hc, fill(hshape));
                c = over(c, float3(0.98, 0.62, 0.62), fill(catTri(float2(q.x + 0.4, 0.86 - q.y), float2(0.2, 0.48))));
                c = over(c, float3(0.98, 0.62, 0.62), fill(catTri(float2(q.x - 0.5, 0.82 - q.y), float2(0.19, 0.46))));
                // Forehead stripes, cream muzzle, eye, nose.
                c = over(c, float3(0.74, 0.35, 0.1), fill(abs(abs(q.x - 0.05) - 0.18) - 0.07) * fill(-q.y - 0.05) * fill(head));
                c = over(c, float3(1.0, 0.9, 0.76), fill(sdEllipse(q - float2(1.08, -0.98), float2(0.36, 0.26))));
                c = over(c, float3(0.1, 0.06, 0.03), fill(sdEllipse(q - float2(0.55, -0.4), float2(0.14, 0.2))));
                c = over(c, float3(1.0), fill(sdCircle(q - float2(0.5, -0.32), 0.05)));
                c = over(c, float3(0.85, 0.35, 0.4), fill(sdCircle(q - float2(1.42, -0.75), 0.13)));
                return c;
            }
            """;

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
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float3 c = float3(0.34, 0.25, 0.19) * (0.8 + 0.25 * y);
                // Night sky in the window.
                float2 wc = float2(0.5, H * 0.42);
                float win = sdBox(uv - wc, float2(0.38, H * 0.36));
                float3 sky = mix(float3(0.06, 0.1, 0.22), float3(0.18, 0.25, 0.38), y);
                float2 mo = float2(0.7, H * 0.18);
                float md = length(uv - mo);
                sky += float3(0.3, 0.3, 0.24) * exp(-md * 8.0) * 0.6;
                sky = mix(sky, float3(0.96, 0.92, 0.78), fillp(md - 0.06, 2.0));
                sky = mix(sky, float3(0.86, 0.82, 0.68), fillp(sdCircle(uv - mo - float2(0.018, 0.012), 0.014), 2.0) * 0.6);
                float2 g = uv * 18.0;
                float2 gi = floor(g);
                float hs = hash2(gi);
                float tw = 0.6 + 0.4 * sin(t * TAU / 12.0 + hs * 40.0);
                float2 so = float2(hash2(gi + 3.1), hash2(gi + 7.7)) - 0.5;
                sky += step(0.9, hs) * fillp(length(fract(g) - 0.5 - so * 0.6) / 18.0 - 0.002, 1.5) * tw * 0.6 * step(y, 0.55);
                // Far rooftops with chimneys and a few lit windows.
                float bx = floor(uv.x * 7.0);
                float rt = H * (0.62 + 0.06 * hash(bx + 1.3));
                float ch = step(0.6, hash(bx * 3.7)) * step(abs(fract(uv.x * 7.0) - 0.3), 0.08) * 0.025;
                float roof = step(rt - ch, uv.y);
                float2 lw = float2(uv.x * 40.0, uv.y * 30.0);
                float lit = step(0.82, hash2(floor(lw))) * step(abs(fract(lw.x) - 0.5), 0.25) * step(abs(fract(lw.y) - 0.5), 0.2) * step(rt + 0.03, uv.y);
                sky = mix(sky, mix(float3(0.07, 0.08, 0.14), float3(0.95, 0.75, 0.4), lit * 0.6), roof);
                c = mix(c, sky, fillp(win, 1.5));
                // Window frame and cross bars.
                float fr = min(abs(win) - 0.012, max(min(abs(uv.x - 0.5), abs(uv.y - H * 0.4)) - 0.008, win));
                c = mix(c, float3(0.82, 0.76, 0.66), fillp(fr, 1.5) * 0.8);
                // Curtains, swaying a little.
                float sway = sin(t * TAU / 30.0 + uv.y * 4.0) * 0.008;
                float cl = uv.x - (0.16 - 0.05 * y + sway);
                float cr = (0.84 + 0.05 * y + sway) - uv.x;
                float cu = min(cl, cr);
                float fold = 0.8 + 0.2 * sin(uv.x * 70.0 + sin(uv.y * 5.0));
                c = mix(c, float3(0.5, 0.16, 0.14) * fold, fillp(cu, 3.0) * step(uv.y, H * 0.8));
                // Sill.
                float sy = H * 0.8;
                float sill = sdBox(uv - float2(0.5, sy + 0.02), float2(0.46, 0.02));
                c = mix(c, c * 0.6, fillp(sill - 0.01, 12.0) * step(sy, uv.y));
                c = mix(c, mix(float3(0.62, 0.43, 0.27), float3(0.45, 0.3, 0.18), smoothstep(sy, sy + 0.04, uv.y)), fillp(sill, 1.5));
                // Yarn ball rolling to and fro.
                float yx = 0.64 + 0.1 * sin(t * TAU / 40.0);
                float2 yp = uv - float2(yx, sy - 0.045);
                float2 yq = rot(yp, (yx - 0.64) / 0.045);
                float yb = sdCircle(yp, 0.045);
                float wr = abs(sin(yq.x * 110.0 + yq.y * 30.0)) * abs(sin(yq.y * 90.0 - yq.x * 20.0));
                c = mix(c, float3(0.72, 0.18, 0.2) * (0.75 + 0.25 * wr), fillp(yb, 1.5));
                c = mix(c, float3(0.72, 0.18, 0.2), fillp(abs(uv.y - sy + 0.002 + 0.004 * sin(uv.x * 60.0)) - 0.0015, 1.0) * step(yx, uv.x) * step(uv.x, 0.9));
                // Black cat sitting with its back to us, tail over the sill.
                float2 k = uv - float2(0.27, sy);
                float cat = smin(sdEllipse(k - float2(0.0, -0.075), float2(0.07, 0.085)), sdCircle(k - float2(0.0, -0.19), 0.05), 0.02);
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
                c = mix(c, float3(0.05, 0.045, 0.06), fillp(cat, 1.5));
                c = mix(c, float3(0.35, 0.36, 0.42), fillp(abs(cat + 0.003) - 0.0015, 1.0) * step(k.y, -0.12) * step(0.0, k.x) * 0.6);
                return c;
            }
            """;

    // Anime: a manga panel strip. Paper band with a screen-tone that darkens outwards and inked edges,
    // ink speed lines stream round it and three sakura petals ride the rush, tumbling.
    static final String ANIME_RING = """
            float4 animePetal(float4 c, float2 q) {
                float d = sdEllipse(q, float2(0.66, 0.4));
                d = max(d, -sdCircle(q - float2(0.78, 0.0), 0.24));
                c = over(c, float3(0.16, 0.05, 0.09), fill(d - 0.13) * 0.92);
                float3 pk = mix(float3(0.95, 0.45, 0.6), float3(1.0, 0.84, 0.88), clamp(q.x * 0.7 + 0.5, 0.0, 1.0));
                c = over(c, pk, fill(d));
                c = over(c, float3(0.9, 0.4, 0.55), fill(sdSeg(q, float2(-0.5, 0.0), float2(0.1, 0.0)) - 0.05) * 0.7);
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float L = ringLen();
                float4 c = float4(0.0);
                float3 ink = float3(0.08, 0.07, 0.09);
                // Ink border then paper.
                c = over(c, ink, fill(abs(v) - 0.62));
                float b = fill(abs(v) - 0.48);
                float k = floor(L / 0.36);
                float2 g = float2(a * k, (v + 0.5) / 0.36);
                float row = floor(g.y);
                float2 f = float2(fract(g.x + row * 0.5) - 0.5, fract(g.y) - 0.5) * 0.36;
                float dr = 0.1 * smoothstep(-0.1, 0.5, v);
                float3 paper = float3(0.97, 0.95, 0.9);
                paper = mix(paper, ink, fill(length(f) - dr) * 0.75);
                c = over(c, paper, b);
                // Speed lines, three lanes at different speeds.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float P = fi == 0.0 ? 1.5 : (fi == 1.0 ? 2.0 : 3.0);
                    float n = floor(L / (5.0 + fi * 1.5));
                    float ph = fract(a - uT / P) * n;
                    float id = floor(ph);
                    float x = fract(ph);
                    float on = step(0.25, hash(id * 3.7 + fi * 11.0));
                    float l = 0.55 + 0.4 * hash(id * 1.9 + fi * 5.0);
                    float lane = (fi - 1.0) * 0.2 + (hash(id + fi * 2.3) - 0.5) * 0.08;
                    float w = 0.11 * smoothstep(1.0 - l, 1.0 - l * 0.3, x) * smoothstep(1.0, 0.97, x);
                    c = over(c, ink, fill(abs(v - lane) - w) * on * b);
                }
                // Petals riding round, one lap every 6 s.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float pos = uT / 6.0 + fi * 0.137;
                    float2 q = at(p, pos);
                    q.y -= -1.05 + 0.4 * sin(uT * TAU / 3.0 + fi * 2.1);
                    q = rot(q, uT * TAU / 1.5 * (fi == 1.0 ? -1.0 : 1.0) + fi);
                    c = animePetal(c, q / (fi == 0.0 ? 1.9 : 1.55));
                }
                return c;
            }
            """;

    // Anime: a school rooftop at dusk. Warm sky with long lit clouds, a water tank and railing in
    // silhouette, power lines from a pole sagging across the top, sakura petals drifting down.
    static final String ANIME_CHAT = """
            float animePetalC(float2 q, float s) {
                return max(sdEllipse(q, float2(0.012, 0.007) * s), -sdCircle(q - float2(0.014 * s, 0.0), 0.0045 * s));
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.16, 0.24, 0.44), float3(0.93, 0.6, 0.46), smoothstep(0.05, 0.75, y));
                c = mix(c, float3(1.0, 0.8, 0.52), smoothstep(0.62, 0.84, y));
                // Low sun behind the city.
                c += float3(1.0, 0.7, 0.4) * exp(-length((uv - float2(0.3, H * 0.8)) * float2(1.0, 1.6)) * 5.0) * 0.35;
                // Long flat clouds lit from below.
                float off = sin(t * TAU / 120.0) * 0.25;
                float n = fbm(float2(uv.x * 2.2 + off, uv.y * 7.0));
                float band = smoothstep(0.15, 0.3, y) * smoothstep(0.62, 0.45, y);
                float cl = smoothstep(0.55, 0.7, n) * band;
                float3 cc = mix(float3(0.98, 0.72, 0.6), float3(0.5, 0.5, 0.6), smoothstep(0.7, 0.55, vnoise(float2(uv.x * 2.2 + off, uv.y * 7.0 - 0.4) * 1.5)));
                c = mix(c, cc, cl * 0.8);
                float3 sil = float3(0.1, 0.09, 0.16);
                // Distant city.
                float bx = floor(uv.x * 14.0 + 3.0);
                float ct = H * (0.78 + 0.05 * hash(bx));
                c = mix(c, mix(c, float3(0.42, 0.32, 0.4), 0.7), step(ct, uv.y));
                // Roof: parapet, railing, water tank.
                float roof = H * 0.88;
                float rail = min(abs(uv.y - (roof - 0.07)) - 0.004, max(abs(fract(uv.x * 16.0) - 0.5) / 16.0 - 0.003, abs(uv.y - roof + 0.035) - 0.035));
                float tank = sdBox(uv - float2(0.78, roof - 0.17), float2(0.08, 0.055));
                tank = min(tank, sdEllipse(uv - float2(0.78, roof - 0.225), float2(0.08, 0.025)));
                tank = min(tank, max(abs(abs(uv.x - 0.78) - 0.06) - 0.005, abs(uv.y - roof + 0.06) - 0.06));
                float s = min(min(rail, tank), roof - uv.y);
                c = mix(c, sil, fillp(s, 1.5));
                // Pole and wires.
                float pole = min(abs(uv.x - 0.09) - 0.007, max(abs(uv.x - 0.09) - 0.05, abs(uv.y - H * 0.12) - 0.004));
                pole = max(pole, -uv.y + H * 0.08);
                c = mix(c, sil, fillp(pole, 1.5));
                float sw = sin(t * TAU / 20.0) * 0.004;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float x0 = 0.05 + fi * 0.04;
                    float wy = H * 0.12 + (uv.x - x0) * (uv.x - x0) * (0.25 + fi * 0.05) + fi * 0.012 + sw * uv.x;
                    c = mix(c, sil, fillp(abs(uv.y - wy) - 0.0008, 1.2) * step(x0, uv.x) * 0.85);
                }
                // Petals drifting down.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float P = fi < 2.0 ? 30.0 : (fi < 4.0 ? 40.0 : 60.0);
                    float k = fract(t / P + hash(fi * 3.3));
                    float2 o = float2(fract(hash(fi * 7.1) + k * 0.4) * 1.2 - 0.1 + 0.03 * sin(k * TAU * 3.0 + fi), (k * 1.2 - 0.1) * H);
                    float2 q = rot(uv - o, k * TAU * 4.0 + fi);
                    float d = animePetalC(q, 1.0 + hash(fi) * 0.8);
                    c = mix(c, float3(1.0, 0.78, 0.84), fillp(d, 1.5) * 0.9);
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
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.66, 0.74, 0.64), float3(0.42, 0.53, 0.42), y);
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
                    float d = abs(q.y + u * u * wid * 0.3) - wid * max(1.0 - u * u, 0.0);
                    d = max(d, abs(q.x) - len);
                    float3 g = mix(float3(0.16, 0.38, 0.16), float3(0.3, 0.55, 0.24), clamp(0.5 - q.y / wid * 0.5 + u * 0.3, 0.0, 1.0));
                    float vein = abs(fract(q.x * 9.0 - abs(q.y) * 6.0) - 0.5) / 9.0;
                    g = mix(g, g * 1.25, fillp(vein - 0.0015, 2.0) * 0.6 + fillp(abs(q.y + u * u * wid * 0.3) - 0.002, 1.5) * 0.6);
                    c = mix(c, c * 0.75, fillp(d - 0.01, 14.0) * 0.5);
                    c = mix(c, g, fillp(d, 2.0));
                    if (i == 0) { tip = o + rot(float2(2.0 * len, -wid * 0.3), ang); }
                    // Dew drops on each leaf, each glints in turn.
                    float2 dp = float2(len * (fi * 0.37 - 0.35), wid * 0.25);
                    float dd = sdCircle(q - dp, 0.02);
                    float gl = exp(-fract(t / 15.0 - fi / 3.0) * 6.0);
                    c = mix(c, c * 0.7, fillp(dd + 0.004, 2.0) * fillp(-(dd - 0.0), 2.0));
                    c = mix(c, mix(g, float3(0.85, 0.95, 0.85), 0.45), fillp(dd, 1.5));
                    c = mix(c, float3(1.0), fillp(sdCircle(q - dp - float2(-0.005, -0.005), 0.005 + 0.004 * gl), 1.5) * (0.6 + 0.4 * gl));
                }
                // A drop gathers at the top leaf's tip and falls, every 20 s.
                float k = fract(t / 20.0);
                float grow = smoothstep(0.0, 0.7, k);
                float fall = max(k - 0.72, 0.0) * 20.0;
                float2 dp = tip + float2(0.0, 0.01 + 0.012 * grow + fall * fall * 0.25);
                float2 dq = (uv - dp) / float2(1.0, 1.0 + min(fall, 1.0) * 0.6);
                float drop = sdCircle(dq, 0.012 * grow);
                c = mix(c, float3(0.8, 0.9, 0.82), fillp(drop, 1.5) * 0.8);
                // A small snail crosses the bottom leaf in 120 s.
                float sx = 0.2 + 0.6 * fract(t / 120.0);
                float2 sq = uv - float2(sx, H * 0.95 - (sx - 0.1) * 0.18 - 0.03);
                float sb = sdEllipse(sq - float2(0.0, 0.012), float2(0.04, 0.008));
                sb = min(sb, sdSeg(sq, float2(0.035, 0.008), float2(0.05, -0.015)) - 0.003);
                c = mix(c, float3(0.78, 0.72, 0.6), fillp(sb, 1.5));
                float ss = sdCircle(sq - float2(-0.008, -0.008), 0.02);
                c = mix(c, float3(0.6, 0.38, 0.2), fillp(ss, 1.5));
                c = mix(c, float3(0.36, 0.2, 0.1), fillp(abs(ss + 0.01) - 0.0018, 1.2));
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
            float4 ring(float2 p) {
                float v = rv(p);
                float L = ringLen();
                float n = 3.0 * max(2.0, floor(L / 3.75 + 0.5));
                float id;
                float2 q = cells(p, n, uT / 24.0, id);
                float4 c = float4(0.0);
                float3 ink = float3(0.36, 0.18, 0.26);
                // Thread.
                c = over(c, float3(1.0, 0.94, 0.96), fill(abs(v) - 0.07) * 0.9);
                float m = mod(id, 3.0);
                float3 col = m < 0.5 ? float3(1.0, 0.68, 0.78) : (m < 1.5 ? float3(0.6, 0.88, 0.76) : float3(1.0, 0.88, 0.5));
                float r = 0.6;
                float d = sdCircle(q, r);
                float2 hq = q;
                if (id == 0.0) {
                    float ph = fract(uT / 1.5);
                    float beat = 1.0 + 0.14 * exp(-ph * 14.0) + 0.09 * exp(-max(ph - 0.22, 0.0) * 14.0) * step(0.22, ph);
                    float s = 1.3 * beat;
                    d = cuteHeart(float2(q.x, q.y + 0.62 * s) / s) * s;
                    col = float3(0.95, 0.27, 0.38);
                    hq = q / s;
                }
                c = over(c, ink, fill(d - 0.12) * 0.9);
                float lit = clamp(dot(normalize(hq + 0.001), float2(-0.5, 0.8)) * 0.5 + 0.5, 0.0, 1.0);
                float3 bc = mix(col * 0.82, col, smoothstep(0.0, 1.0, -d / r + 0.2));
                c = over(c, bc, fill(d));
                c = over(c, float3(1.0), fill(sdCircle(q - float2(-0.2, 0.22) * (id == 0.0 ? 1.6 : 1.0), 0.14)) * 0.85);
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
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.64, 0.83, 0.96), float3(1.0, 0.86, 0.84), smoothstep(0.1, 1.0, y));
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float sp = fi < 3.0 ? 1.0 : 2.0;
                    float2 o = float2(fract(hash(fi * 2.7) + t / 120.0 * sp) * 1.6 - 0.3, H * (0.06 + 0.9 * hash(fi * 5.3)));
                    float s = 0.07 + 0.05 * hash(fi * 1.9);
                    float2 q = (uv - o) / s;
                    float d = smin(sdCircle(q - float2(-0.7, 0.15), 0.55), sdCircle(q - float2(0.0, -0.2), 0.8), 0.3);
                    d = smin(d, sdCircle(q - float2(0.75, 0.1), 0.6), 0.3);
                    d = max(d, q.y - 0.55);
                    d *= s;
                    c = mix(c, c * 0.93, fillp(d - 0.012, 18.0) * 0.5);
                    float3 cc = mix(float3(1.0, 0.98, 0.98), float3(0.98, 0.84, 0.88), smoothstep(-0.4, 0.55, q.y));
                    c = mix(c, cc, fillp(d, 2.0) * 0.95);
                }
                // Heart balloon rising once a minute.
                float k = fract(t / 60.0);
                float2 bo = float2(0.3 + 0.4 * hash(floor(t / 60.0) + 1.0) + 0.04 * sin(k * TAU * 2.0), H * (1.15 - k * 1.45));
                float2 bq = (uv - bo) / 0.06;
                float hd = cuteHeartC(float2(bq.x, -bq.y + 0.6)) * 0.06;
                float2 s0 = bo + float2(0.0, 0.04);
                float sx = 0.015 * sin(k * TAU * 4.0 + uv.y * 30.0);
                float str = sdSeg(uv, s0, s0 + float2(sx, 0.16)) - 0.0012;
                c = mix(c, float3(0.6, 0.5, 0.55), fillp(str, 1.2) * 0.8);
                c = mix(c, mix(float3(0.92, 0.36, 0.48), float3(1.0, 0.55, 0.62), clamp(-bq.x * 0.4 - bq.y * 0.4 + 0.5, 0.0, 1.0)), fillp(hd, 1.5));
                c = mix(c, float3(1.0), fillp(sdEllipse(rot(bq - float2(-0.35, -0.2), 0.6), float2(0.18, 0.09)) * 0.06, 1.5) * 0.8);
                return c;
            }
            """;

    // Glass: a liquid-glass tube round the photo. Clear body with a bright rim, a light streak on the
    // lit side and a caustic on the far side; a drop of liquid swells the tube as it runs round.
    static final String GLASS_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float L = ringLen();
                float4 c = float4(0.0);
                float dd = (fract(a - uT / 8.0 + 0.5) - 0.5) * L;
                float sw = exp(-dd * dd / 3.0);
                float hw = 0.52 + 0.4 * sw;
                float yc = -0.12 * sw;
                float x = clamp((v - yc) / hw, -1.0, 1.0);
                float tube = abs(v - yc) - hw;
                float inside = fill(tube);
                float2 nr = normalize(p + 0.001);
                float lit = dot(nr, float2(-0.6, -0.8));
                float side = lit > 0.0 ? 1.0 : -1.0;
                float ax = abs(x);
                float fres = ax * ax * ax;
                // Body: clear in the middle, dark slate glass towards the edges, thin outline.
                float3 body = mix(float3(0.8, 0.9, 0.97), float3(0.16, 0.24, 0.32), fres);
                c = over(c, float3(0.05, 0.08, 0.12), fill(abs(tube + 0.03) - 0.06) * (uDark > 0.5 ? 0.35 : 0.7));
                c = over(c, body, inside * (0.28 + 0.6 * fres));
                // Refraction band: the far edge seen through, darker, on the side away from the light.
                c = over(c, float3(0.12, 0.17, 0.24), fill(abs(x + 0.2 * side) * hw - 0.1) * inside * 0.3);
                // Light streak on the lit side, warm caustic on the far side.
                float spec = fill(abs(x - 0.42 * side) * hw - 0.08 - 0.1 * sw) * (0.45 + 0.55 * abs(lit));
                c = over(c, float3(1.0), spec * inside);
                float caus = fill(abs(x + 0.62 * side) * hw - 0.07) * abs(lit);
                c = over(c, float3(1.0, 0.92, 0.7), caus * inside * 0.85);
                // The drop's round glint.
                float2 q = at(p, uT / 8.0);
                float gl = sdCircle(q - float2(-0.3, yc + 0.3 * side), 0.2 + 0.05 * sin(uT * TAU / 2.0));
                c = over(c, float3(1.0), fill(gl) * 0.95 * sw);
                return c;
            }
            """;

    // Glass: slow liquid-glass blobs over soft bands of colour. Where they float they bend what is
    // behind them, with a bright rim and a highlight on the lit side; they merge and part slowly.
    static final String GLASS_CHAT = """
            float3 glassBg(float2 uv) {
                float w = 0.5 + 0.5 * sin(uv.x * 3.2 + uv.y * 1.7 + 1.0);
                float3 c = mix(float3(0.56, 0.68, 0.72), float3(0.86, 0.8, 0.7), w);
                c = mix(c, float3(0.36, 0.46, 0.54), smoothstep(0.4, 1.0, 0.5 + 0.5 * sin(uv.y * 2.3 - uv.x * 1.4)));
                float ln = abs(fract(uv.y * 14.0 + uv.x * 3.0) - 0.5);
                c *= 1.0 - 0.05 * smoothstep(0.08, 0.0, ln);
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float f = 0.0;
                float2 gr = float2(0.0);
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float P = fi == 0.0 ? 120.0 : (fi == 1.0 ? 60.0 : (fi == 2.0 ? 40.0 : 30.0));
                    float2 o = float2(0.5 + 0.38 * sin(t * TAU / P + fi * 1.7), H * (0.5 + 0.42 * sin(t * TAU / (fi == 2.0 ? 60.0 : 120.0) + fi * 2.3)));
                    float r = 0.13 + 0.05 * hash(fi * 3.1);
                    float2 d = uv - o;
                    float e = exp(-dot(d, d) / (r * r));
                    f += e;
                    gr += -2.0 * d / (r * r) * e;
                }
                float inside = smoothstep(0.47, 0.53, f);
                float3 bg = glassBg(uv);
                float3 c = mix(bg, bg * 0.9, smoothstep(0.15, 0.5, f) * (1.0 - inside));
                float g = length(gr) + 0.0001;
                float2 nrm = -gr / g;
                float depth = clamp((f - 0.5) * 1.4, 0.0, 1.0);
                float3 gc = glassBg(uv + nrm * 0.05 * (1.0 - depth * 0.6)) * 1.05 + 0.03;
                float rim = smoothstep(0.75, 0.52, f);
                gc = mix(gc, float3(1.0), rim * 0.35);
                float sp = max(dot(nrm, normalize(float2(-0.6, -0.8))), 0.0);
                gc = mix(gc, float3(1.0), sp * sp * sp * smoothstep(1.0, 0.6, f) * 0.6);
                gc = mix(gc, gc * 0.85, max(dot(nrm, float2(0.6, 0.8)), 0.0) * rim * 0.5);
                return mix(c, gc, inside);
            }
            """;

    // Gaming: the ring is a dark LCD strip of pixel cells. A green pixel snake steps round it cell by
    // cell, one lap every 6 s, eats the red pixel apple on each lap and grows; the level restarts every 24 s.
    static final String GAMING_RING = """
            float4 ring(float2 p) {
                float L = ringLen();
                float n = fit(1.45);
                float id;
                float2 q = cells(p, n, 0.0, id);
                float cw = L / n;
                float4 c = float4(0.0);
                float yc = -0.25;
                float2 bq = float2(q.x, q.y - yc);
                float hb = 0.66;
                float3 ink = float3(0.04, 0.06, 0.05);
                // LCD strip with empty cells.
                bool dk = uDark > 0.5;
                c = over(c, dk ? ink : float3(0.3, 0.36, 0.3), fill(abs(bq.y) - hb - 0.12) * 0.9);
                c = over(c, dk ? ink : float3(0.8, 0.85, 0.76), fill(abs(bq.y) - hb + 0.0));
                float cell = sdBox(bq, float2(cw * 0.5 - 0.14, hb - 0.08));
                c = over(c, dk ? float3(0.15, 0.2, 0.17) : float3(0.7, 0.76, 0.66), fill(cell));
                // Snake.
                float lap = floor(uT / 6.0);
                float h = floor(fract(uT / 6.0) * n);
                float f = floor(n * (0.3 + 0.55 * hash(lap * 7.3 + 1.0)));
                float ate = h >= f ? 1.0 : 0.0;
                float len = 3.0 + 2.0 * lap + 2.0 * ate;
                float d = mod(h - id + n, n);
                if (d < len) {
                    float3 g = d == 0.0 ? float3(0.62, 0.96, 0.35) : mix(float3(0.42, 0.85, 0.28), float3(0.25, 0.62, 0.2), d / len);
                    float blk = sdBox(bq, float2(cw * 0.5 - 0.1, hb - 0.04));
                    c = over(c, ink, fill(blk - 0.1) * 0.9);
                    c = over(c, g, fill(blk));
                    c = over(c, g * 1.25, fill(sdBox(bq - float2(-0.12, 0.12), float2(cw * 0.5 - 0.4, hb - 0.32))) * 0.6);
                    if (d == 0.0) {
                        c = over(c, ink, fill(sdBox(bq - float2(0.18, 0.22), float2(0.13, 0.13))));
                        c = over(c, ink, fill(sdBox(bq - float2(0.18, -0.22), float2(0.13, 0.13))));
                    }
                } else if (ate < 0.5 && id == f) {
                    // Pixel apple: red block with a notch and a green leaf pixel.
                    float ap = sdBox(bq, float2(0.42, 0.42));
                    ap = max(ap, -sdBox(bq - float2(0.0, 0.42), float2(0.12, 0.12)));
                    c = over(c, float3(0.92, 0.22, 0.2), fill(ap));
                    c = over(c, float3(1.0, 0.6, 0.55), fill(sdBox(bq - float2(-0.2, 0.18), float2(0.1, 0.1))));
                    c = over(c, float3(0.4, 0.8, 0.3), fill(sdBox(bq - float2(0.18, 0.62), float2(0.14, 0.1))));
                }
                return c;
            }
            """;

    // Gaming: a pixel-art night level. Blinking pixel stars and a pixel moon over two layers of blocky
    // hills that scroll slowly at different speeds (parallax), pixel clouds drifting across.
    static final String GAMING_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float px = 1.0 / 90.0;
                float2 g = (floor(uv / px) + 0.5) * px;
                float y = g.y / H;
                float3 c = mix(float3(0.06, 0.08, 0.2), float3(0.16, 0.26, 0.4), floor(y * 8.0) / 8.0);
                // Pixel stars, blinking.
                float2 cid = floor(uv / px);
                float hs = hash2(cid);
                float bl = step(0.0, sin(t * TAU / (hs > 0.996 ? 10.0 : 20.0) + hs * 300.0));
                c = mix(c, float3(1.0, 0.95, 0.7), step(0.993, hs) * mix(0.35, 1.0, bl) * step(y, 0.6));
                // Pixel moon with craters.
                float2 mo = float2(0.76, H * 0.14);
                float md = length(g - mo);
                c = mix(c, float3(0.97, 0.93, 0.74), step(md, 0.06));
                c = mix(c, float3(0.82, 0.78, 0.6), step(length(g - mo - float2(-0.02, 0.012)), 0.014) + step(length(g - mo - float2(0.022, -0.018)), 0.01));
                // Pixel clouds drifting.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float2 o = float2(fract(0.3 + fi * 0.55 + t / 120.0) * 1.4 - 0.2, H * (0.25 + fi * 0.13));
                    float2 q = (g - o) / float2(0.13, 0.03);
                    float cl = step(length(q), 1.0) + step(length((q - float2(0.3, -0.9)) * float2(1.6, 1.0)), 1.0);
                    c = mix(c, float3(0.3, 0.38, 0.55), min(cl, 1.0) * 0.6);
                }
                // Far hills (one width per 120 s) and near blocky ground (two widths per 120 s).
                float xs = g.x + t / 120.0;
                float hf = H * (0.72 - 0.05 * sin(xs * TAU * 2.0) - 0.03 * sin(xs * TAU * 5.0 + 1.0));
                hf = floor(hf / px) * px;
                c = mix(c, float3(0.12, 0.28, 0.32), step(hf, g.y));
                float xn = g.x + t / 60.0;
                float bk = floor(xn * 12.0);
                float hn = H * 0.86 - floor(3.0 * (0.5 + 0.5 * sin(bk * 1.7) * sin(bk * 0.6 + 1.0))) * 0.035;
                float gr = step(hn, g.y);
                float3 ground = mix(float3(0.42, 0.75, 0.3), float3(0.36, 0.24, 0.16), step(hn + px * 1.5, g.y));
                float br = step(0.88, fract((g.y - hn) / 0.035)) + step(0.9, fract(xn * 12.0 * 2.0 + step(0.5, fract((g.y - hn) / 0.07)) * 0.5));
                ground = mix(ground, ground * 0.7, min(br, 1.0) * step(hn + px * 1.5, g.y));
                c = mix(c, ground, gr);
                return c;
            }
            """;
    // ART-END
}
