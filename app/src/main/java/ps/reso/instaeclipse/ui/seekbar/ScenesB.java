package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesB {

    private ScenesB() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 8: return ROCKET_RING;
            case 9: return FISH_RING;
            case 10: return AURORA_RING;
            case 11: return HEART_RING;
            case 12: return COMET_RING;
            case 13: return THREAD_RING;
            case 14: return WEB_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 8: return ROCKET_CHAT;
            case 9: return FISH_CHAT;
            case 10: return AURORA_CHAT;
            case 11: return HEART_CHAT;
            case 12: return COMET_CHAT;
            case 13: return THREAD_CHAT;
            case 14: return WEB_CHAT;
            default: return null;
        }
    }

    // Rocket: the ring is a strip of night sky with a few stars; a little red-and-white rocket
    // flies round it on its orbit, flame flickering, leaving a fading exhaust trail, and passes a
    // small ringed planet.
    static final String ROCKET_RING = """
            float4 rocketShip(float4 c, float2 q, float fl) {
                // q: x forward, y towards the avatar, strokes.
                float body = sdEllipse(q, float2(0.95, 0.36));
                float fin = min(sdSeg(q, float2(-0.35, 0.0), float2(-0.8, 0.52)), sdSeg(q, float2(-0.35, 0.0), float2(-0.8, -0.52))) - 0.13;
                float flame = sdEllipse(q - float2(-1.0 - 0.18 * fl, 0.0), float2(0.38 + 0.26 * fl, 0.18));
                float sil = min(body, fin);
                c = over(c, float3(1.0, 0.5, 0.1), fill(flame));
                c = over(c, float3(1.0, 0.88, 0.45), fill(flame + 0.09));
                c = over(c, float3(0.07, 0.06, 0.1), fill(sil - 0.13));
                c = over(c, float3(0.84, 0.16, 0.14), fill(fin));
                float3 hull = mix(float3(0.74, 0.76, 0.8), float3(1.0), clamp(q.y * 1.2 + 0.55, 0.0, 1.0));
                c = over(c, hull, fill(body));
                c = over(c, float3(0.84, 0.16, 0.14), fill(max(body, 0.5 - q.x)));
                // 3D: a round metal hull, a bright band of reflected light along the top and a dark keel.
                float hy = clamp(q.y / 0.36, -1.0, 1.0);
                float hl = exp(-(hy - 0.45) * (hy - 0.45) * 14.0);
                c.rgb = mix(c.rgb, c.rgb * (0.62 + 0.38 * sqrt(1.0 - hy * hy)) + float3(1.0) * hl * 0.45, fill(body));
                c = over(c, float3(0.07, 0.06, 0.1), fill(sdCircle(q - float2(0.1, 0.0), 0.19)));
                c = over(c, float3(0.35, 0.65, 0.85), fill(sdCircle(q - float2(0.1, 0.0), 0.12)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                c = over(c, float3(0.05, 0.05, 0.09), fill(abs(v) - 0.62) * 0.9);
                float3 sky = mix(float3(0.08, 0.12, 0.32), float3(0.16, 0.24, 0.52), clamp(v + 0.5, 0.0, 1.0));
                c = over(c, sky, b);
                float did;
                float2 ds = cells(p, fit(1.2), 0.0, did);
                c = over(c, float3(0.75, 0.8, 0.95), fill(max(abs(ds.x) - 0.25, abs(v - 0.05) - 0.05)) * 0.55);
                // Fixed stars, gently twinkling, and the dashed orbit.
                float id;
                float2 s = cells(p, fit(1.7), 0.0, id);
                float2 so = float2((hash(id) - 0.5) * 0.9, (hash(id * 1.7 + 3.0) - 0.5) * 0.6);
                float tw = 0.65 + 0.35 * sin(uT * TAU / 3.0 + id * 2.3);
                c = over(c, float3(1.0, 0.95, 0.82), fill(length(s - so) - 0.07) * b * tw * step(0.5, hash(id * 5.1)));
                // A small ringed planet sits on the orbit at about 8 o'clock.
                float2 pq = at(p, 0.66);
                pq.y = -pq.y;
                pq = (pq - float2(0.0, 0.35)) / 1.2;
                float2 rq = rot(pq, 0.35);
                float rg = abs(sdEllipse(rq, float2(1.45, 0.34))) - 0.07;
                float pl = sdCircle(pq, 0.78);
                c = over(c, float3(0.07, 0.06, 0.1), fill(min(pl, rg) - 0.12) * (rq.y > 0.0 ? 1.0 : 0.0));
                c = over(c, float3(0.95, 0.85, 0.6), fill(rg) * (rq.y > 0.0 ? 1.0 : 0.0));
                c = over(c, float3(0.07, 0.06, 0.1), fill(pl - 0.12));
                float3 pc = mix(float3(0.85, 0.42, 0.18), float3(0.98, 0.66, 0.32), clamp(0.5 + pq.y - pq.x * 0.4, 0.0, 1.0));
                pc = mix(pc, float3(0.8, 0.36, 0.16), step(0.5, fract(rq.y * 2.2 + 0.2)) * 0.5);
                c = over(c, pc, fill(pl));
                c = over(c, float3(0.07, 0.06, 0.1), fill(rg - 0.12) * (rq.y < 0.0 ? 1.0 : 0.0) * step(0.0, pl - 0.05));
                c = over(c, float3(0.95, 0.85, 0.6), fill(rg) * (rq.y < 0.0 ? 1.0 : 0.0));
                // The rocket: three laps in 24 s, exhaust trail behind it.
                float pos = uT / 8.0;
                float back = fract(pos - a) * ringLen();
                float tw2 = 0.18 + back * 0.04;
                float trail = fill(abs(v + 0.5) - tw2) * exp(-back / 6.0) * step(1.3, back);
                c = over(c, mix(float3(1.0, 0.7, 0.35), float3(0.85, 0.88, 0.95), clamp(back / 6.0, 0.0, 1.0)), trail * 0.85);
                float2 q = at(p, pos);
                q.y = -q.y;
                q = (q - float2(0.0, 0.5)) / 1.7;
                float fl = 0.5 + 0.5 * sin(uT * TAU * 6.0);
                return rocketShip(c, q, fl);
            }
            """;

    // Rocket: deep space. Stars drift slowly past, a big ringed planet rests in the bottom corner, a
    // small moon crosses the top, and now and then a tiny rocket flies over with its trail.
    static final String ROCKET_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float3 c = mix(float3(0.06, 0.08, 0.18), float3(0.02, 0.03, 0.08), uv.y / H);
                float2 dr = float2(sin(t * TAU / 120.0), cos(t * TAU / 120.0)) * 0.3;
                float n = fbm(uv * 2.2 + dr);
                c += smoothstep(0.45, 0.9, n) * float3(0.07, 0.04, 0.09) * smoothstep(0.2, 0.0, abs(uv.y / H - 0.3 - uv.x * 0.3));
                // Stars: whole cells drift past so the loop meets itself.
                float2 g = uv * 26.0 + float2(t / 120.0 * 3.0, 0.0);
                float2 gi = floor(g);
                float h = hash2(gi);
                float2 sp = float2(hash2(gi + 3.1), hash2(gi + 7.7)) * 0.7 + 0.15;
                float sr = 0.04 + 0.06 * hash2(gi + 1.9);
                float tw = 0.7 + 0.3 * sin(t * TAU / 10.0 + h * 40.0);
                c += float3(1.0, 0.95, 0.85) * fillp((length(fract(g) - sp) - sr) / 26.0, 1.2) * step(0.82, h) * tw * 0.8;
                // Big ringed planet in the bottom left.
                float2 po = float2(0.1, H * 0.9);
                float2 q = uv - po;
                float2 rq = rot(q, -0.3);
                float pr = 0.3;
                float pl = sdCircle(q, pr);
                float rg = abs(sdEllipse(rq, float2(0.55, 0.11))) - 0.018;
                float front = rq.y > 0.0 ? 1.0 : 0.0;
                c = mix(c, float3(0.86, 0.76, 0.56), fillp(rg, 1.5) * (1.0 - front) * 0.8);
                float3 pc = mix(float3(0.78, 0.38, 0.18), float3(0.96, 0.7, 0.4), 0.5 + 0.5 * sin(rq.y * 38.0 + 1.0));
                float lit = clamp(0.6 + dot(normalize(q + 0.0001), float2(0.6, -0.8)) * (length(q) / pr) * 0.6, 0.15, 1.0);
                c = mix(c, pc * lit, fillp(pl, 1.5));
                c = mix(c, float3(0.86, 0.76, 0.56) * mix(0.6, 1.0, front), fillp(rg, 1.5) * front * step(0.0, -rq.y * 0.0 + 1.0) * 0.85);
                // A small grey moon on a slow arc across the top.
                float ma = t * TAU / 120.0;
                float2 mo = float2(0.5 + 0.38 * cos(ma), H * 0.1 + 0.04 * sin(ma));
                float md = sdCircle(uv - mo, 0.045);
                float3 mc = float3(0.72, 0.72, 0.76) * clamp(0.7 + dot(normalize(uv - mo + 0.0001), float2(-0.6, -0.6)) * 0.5, 0.3, 1.0);
                c = mix(c, mc, fillp(md, 1.5));
                // A tiny rocket crosses every 60 s.
                float k = fract(t / 60.0);
                float2 ro = float2(-0.15 + k * 5.0, H * 0.72 - k * 5.0 * 0.25);
                float2 rd = normalize(float2(1.0, -0.25));
                float2 rl = float2(dot(uv - ro, rd), dot(uv - ro, float2(-rd.y, rd.x)));
                float tr = fillp(abs(rl.y) - 0.002 - max(-rl.x, 0.0) * 0.02, 2.0) * step(rl.x, 0.0) * exp(rl.x * 8.0);
                c = mix(c, float3(0.9, 0.85, 0.8), tr * 0.6);
                float rb = sdEllipse(rl, float2(0.022, 0.008));
                c = mix(c, float3(0.95, 0.95, 1.0), fillp(rb, 1.2));
                c = mix(c, float3(0.85, 0.2, 0.15), fillp(max(rb, 0.012 - rl.x), 1.2));
                return c;
            }
            """;

    // Fish: the ring is a strip of green-teal koi pond seen from above, sunlight dancing in it; three
    // koi glide round in a loose line, tails swaying: a kohaku (white with red patches), a tancho
    // (white with a red crown) and a black-and-gold one.
    static final String FISH_RING = """
            float4 koiOne(float4 c, float2 q, float w, float kind) {
                // q: x forward, y across (top view), strokes. w: body sway.
                q.y -= w * (0.35 - q.x) * (0.35 - q.x) * 0.35;
                float head = sdEllipse(q - float2(0.32, 0.0), float2(0.5, 0.29));
                float body = sdEllipse(q - float2(-0.3, 0.0), float2(0.66, 0.21));
                float b = smin(head, body, 0.2);
                float2 tq = q - float2(-0.95, 0.0);
                tq.y -= w * 0.15;
                float tail = sdEllipse(tq - float2(-0.06, 0.0), float2(0.2, 0.3));
                float2 fq = float2(q.x - 0.18, abs(q.y) - 0.3);
                float fins = sdEllipse(rot(fq, -0.5), float2(0.2, 0.09));
                float d = min(min(b, tail), fins);
                c = over(c, float3(0.0, 0.05, 0.06), fill(sdEllipse(q - float2(-0.15, -0.22), float2(0.95, 0.3)) - 0.12) * 0.32);   // shadow on the pond floor
                c = over(c, float3(0.04, 0.1, 0.1), fill(d - 0.12) * 0.85);
                c = over(c, float3(0.97, 0.96, 0.92), fill(min(tail, fins)) * 0.85);
                float3 base = kind > 1.5 ? float3(0.98, 0.74, 0.22) : float3(0.98, 0.97, 0.93);
                c = over(c, base, fill(b));
                // Patches.
                float pat = sin(q.x * 5.5 + 1.0 + kind) + 0.6 * sin(q.y * 6.0 + q.x * 2.0) - 0.15;
                float3 pc = kind > 1.5 ? float3(0.08, 0.07, 0.07) : float3(0.9, 0.26, 0.12);
                float pm = kind > 0.5 && kind < 1.5 ? fill(sdCircle(q - float2(0.38, 0.0), 0.2)) : smoothstep(0.0, 0.25, pat) * fill(b + 0.06);
                c = over(c, pc, pm);
                // Eyes on the sides of the head.
                c = over(c, float3(0.06), fill(sdCircle(float2(q.x - 0.6, abs(q.y) - 0.17), 0.06)));
                // 3D: the body is lit as a rounded back with a wet highlight along the spine.
                float2 e = (q - float2(0.0, 0.0)) / float2(1.0, 0.3);
                float nz = sqrt(max(1.0 - dot(e, e), 0.0));
                float dl = max(dot(normalize(float3(e.x * 0.6, e.y, nz)), normalize(float3(0.35, 0.45, 0.82))), 0.0);
                float m = fill(b);
                c.rgb = mix(c.rgb, c.rgb * (0.55 + 0.6 * dl), m);
                c.rgb += float3(1.0) * pow(dl, 18.0) * 0.55 * m;
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                c = over(c, float3(0.03, 0.12, 0.12), fill(abs(v) - 0.62) * 0.9);
                float3 water = mix(float3(0.07, 0.27, 0.28), float3(0.16, 0.44, 0.4), clamp(0.5 - v, 0.0, 1.0));
                float k1 = fit(1.6), k2 = fit(2.6);
                float cs = sin((a * k1 + uT / 6.0) * TAU + v * 2.5) * sin((a * k2 - uT / 4.0) * TAU - v * 1.5);
                water += smoothstep(0.35, 0.9, cs) * float3(0.14, 0.18, 0.12);
                c = over(c, water, b);
                // Three koi, one lap every 12 s.
                float sp = 3.1 / ringLen();
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float pos = uT / 12.0 - fi * sp;
                    float2 q = at(p, pos);
                    q.y = -q.y;
                    float sc = fi == 0.0 ? 1.4 : 1.25;
                    q = (q - float2(0.0, 0.1 * sin(uT * TAU / 3.0 + fi * 2.0))) / sc;
                    float w = 0.5 * sin(uT * TAU + fi * 1.7);
                    c = koiOne(c, q, w, fi);
                }
                return c;
            }
            """;

    // Fish: a calm koi pond from above. Dappled light moves slowly over green water, lily pads float
    // in two corners and three koi glide slowly round the edges, their shadows on the pond floor.
    static final String FISH_CHAT = """
            float3 koiTop(float3 c, float2 q, float w, float kind) {
                // q: x forward, y across, about 2 units long.
                q.y -= w * (0.35 - q.x) * (0.35 - q.x) * 0.3;
                float b = smin(sdEllipse(q - float2(0.32, 0.0), float2(0.5, 0.29)), sdEllipse(q - float2(-0.3, 0.0), float2(0.66, 0.21)), 0.2);
                float tail = sdEllipse(q - float2(-1.07, w * 0.2), float2(0.22, 0.3));
                float fins = sdEllipse(rot(float2(q.x - 0.18, abs(q.y) - 0.3), -0.5), float2(0.2, 0.09));
                float s = 0.06;
                c = mix(c, float3(0.92, 0.93, 0.88), fillp(min(tail, fins) * s, 1.5) * 0.6);
                float3 base = kind > 1.5 ? float3(0.95, 0.72, 0.25) : float3(0.95, 0.94, 0.9);
                c = mix(c, base, fillp(b * s, 1.5));
                float pat = sin(q.x * 4.2 + 1.0 + kind) + 0.6 * sin(q.y * 6.0 + q.x * 2.0) - 0.15;
                float3 pc = kind > 1.5 ? float3(0.1, 0.09, 0.08) : float3(0.86, 0.28, 0.14);
                float pm = kind > 0.5 && kind < 1.5 ? fillp(sdCircle(q - float2(0.38, 0.0), 0.2) * s, 1.5) : smoothstep(0.0, 0.25, pat) * fillp((b + 0.06) * s, 1.5);
                return mix(c, pc, pm);
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.12, 0.3, 0.3), float3(0.07, 0.2, 0.22), uv.y / H);
                // Dappled light drifting slowly.
                float n = fbm(uv * 4.0 + float2(t / 40.0, -t / 60.0));
                c += smoothstep(0.5, 0.8, n) * float3(0.05, 0.07, 0.05);
                // Koi gliding round the edges, each on its own slow loop, shadow first.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float per = fi == 0.0 ? 60.0 : (fi == 1.0 ? 40.0 : 120.0);
                    float dirn = fi == 1.0 ? -1.0 : 1.0;
                    float th = dirn * t * TAU / per + fi * 2.1;
                    float2 R = float2(0.34 + 0.04 * fi, H * (0.4 - 0.03 * fi));
                    float2 o = float2(0.5, H * 0.5) + R * float2(cos(th), sin(th));
                    float2 dir = normalize(dirn * R * float2(-sin(th), cos(th)));
                    float2 r = uv - o;
                    float2 q = float2(dot(r, dir), dot(r, float2(-dir.y, dir.x))) / 0.06;
                    float w = 0.6 * sin(t * TAU / 3.0 + fi);
                    float sh = sdEllipse(q - float2(-0.35, 0.5), float2(1.2, 0.35)) * 0.06;
                    c = mix(c, c * 0.65, fillp(sh, 8.0) * 0.7);
                    c = koiTop(c, q, w, fi);
                }
                // Lily pads in two corners, turning very slowly.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 pc = fi < 1.5 ? float2(0.08 + fi * 0.1, 0.12 + fi * 0.09) : float2(0.9, H - 0.16);
                    float pr = fi == 1.0 ? 0.055 : 0.08;
                    float2 r = rot(uv - pc, t * TAU / 120.0 * (fi == 1.0 ? -1.0 : 1.0) + fi * 2.0);
                    float pad = max(sdCircle(r, pr), -max(abs(r.y) - 0.15 * r.x, -r.x));
                    c = mix(c, c * 0.6, fillp(sdCircle(r - float2(0.01, 0.012), pr), 6.0) * 0.6);
                    c = mix(c, mix(float3(0.3, 0.5, 0.24), float3(0.4, 0.6, 0.3), clamp(r.y / pr + 0.5, 0.0, 1.0)), fillp(pad, 1.5));
                }
                return c;
            }
            """;

    // Aurora: the ring is a strip of northern night over a snowy pine forest; a green curtain of
    // light hangs from it, its rays leaning in over the photo, and a bright fold travels round.
    static final String AURORA_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                c = over(c, float3(0.03, 0.04, 0.08), fill(abs(v) - 0.62) * 0.9);
                c = over(c, mix(float3(0.03, 0.06, 0.16), float3(0.06, 0.12, 0.24), clamp(v + 0.5, 0.0, 1.0)), b);
                // The curtain: lower edge near the snow, rays rising inwards.
                float e = 0.15 + 0.18 * sin((a * 3.0 - uT / 12.0) * TAU) + 0.1 * sin((a * 7.0 + uT / 8.0) * TAU);
                float hh = e - v;
                float N1 = fit(1.3), N2 = fit(0.75);
                float ry = 0.5 + 0.3 * sin((a * N1 + 0.25 * sin((a * 5.0 + uT / 6.0) * TAU)) * TAU) + 0.2 * sin((a * N2 - uT / 4.0) * TAU);
                float fold = 0.3 + 0.7 * smoothstep(-0.4, 1.0, sin((a * 2.0 - uT / 6.0) * TAU));
                float cur = smoothstep(-0.12, 0.08, hh) * exp(-max(hh, 0.0) * 0.75) * mix(0.35, 1.0, ry) * fold * 1.15;
                cur *= smoothstep(-2.0, -1.4, v);
                float3 ac = mix(float3(0.45, 1.0, 0.62), float3(0.3, 0.8, 0.7), smoothstep(0.2, 0.9, hh));
                ac = mix(ac, float3(0.75, 0.42, 0.58), smoothstep(1.0, 1.9, hh) * 0.7);
                float inb = fill(abs(v) - 0.5);
                c = over(c, ac, clamp(cur, 0.0, 1.0) * mix(uDark > 0.5 ? 0.85 : 0.5, 1.0, inb));
                // Snow and a pine forest standing on the outer edge.
                float id;
                float2 s = cells(p, fit(1.5), 0.0, id);
                float th = 0.55 + 0.4 * hash(id * 1.3);
                float2 tq = float2(s.x + (hash(id) - 0.5) * 0.4, 0.38 - s.y);
                float tree = max(abs(tq.x) - (th - tq.y) * 0.55 - 0.04, max(-tq.y - 0.1, tq.y - th));
                float has = step(0.45, hash(id * 7.1));
                c = over(c, float3(0.9, 0.94, 1.0), fill(abs(v - 0.42) - 0.12) * b);
                c = over(c, float3(0.02, 0.06, 0.06), fill(tree) * has * b);
                return c;
            }
            """;

    // Aurora: a still night over snowy hills. Curtains of green light fold slowly across the top,
    // the stars are faint, and dark pines stand on the far ridge.
    static final String AURORA_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.03, 0.05, 0.13), float3(0.08, 0.16, 0.24), smoothstep(0.0, 0.8, y));
                // Stars.
                float2 g = uv * 30.0;
                float2 gi = floor(g);
                float h = hash2(gi);
                float2 sp = float2(hash2(gi + 3.1), hash2(gi + 7.7)) * 0.7 + 0.15;
                c += fillp((length(fract(g) - sp) - 0.05) / 30.0, 1.0) * step(0.86, h) * (1.0 - y) * 0.6;
                // Two aurora curtains: a wavy lower edge, rays rising from it.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float ph = t * TAU / (fi == 0.0 ? 60.0 : 40.0);
                    float y0 = H * (0.2 + fi * 0.09) + 0.05 * sin(uv.x * (3.0 + fi) + sin(ph) * 1.5 + fi * 2.0) + 0.025 * sin(uv.x * 8.0 - ph);
                    float hh = y0 - uv.y;
                    float ry = vnoise(float2(uv.x * 26.0 + sin(ph + uv.x * 3.0) * 2.0, fi * 5.0 + t * TAU / 120.0));
                    float k = smoothstep(-0.006, 0.01, hh) * exp(-max(hh, 0.0) * (7.0 + fi * 3.0)) * (0.45 + 0.75 * ry);
                    k *= 0.6 + 0.4 * sin(uv.x * 2.5 - ph * (fi == 0.0 ? 1.0 : -1.0));
                    float3 ac = mix(float3(0.35, 0.95, 0.6), float3(0.75, 0.42, 0.6), smoothstep(0.03, 0.16, hh));
                    c += ac * k * (0.75 - fi * 0.25);
                }
                // Far ridge with pines.
                float r1 = H * 0.8 + 0.04 * sin(uv.x * 4.0 + 0.6) + 0.02 * sin(uv.x * 11.0);
                float ti = floor(uv.x * 40.0);
                float tx = fract(uv.x * 40.0) - 0.5;
                float th = (0.02 + 0.025 * hash(ti)) * step(0.3, hash(ti * 3.3));
                float tree = (r1 - uv.y) - th * (1.0 - abs(tx) * 2.0);
                float3 snow1 = mix(float3(0.5, 0.6, 0.7), float3(0.7, 0.78, 0.86), smoothstep(r1, r1 + 0.15, uv.y));
                c = mix(c, float3(0.05, 0.1, 0.14), fillp(tree, 1.5) * step(uv.y, r1));
                c = mix(c, snow1, fillp(r1 - uv.y, 1.5));
                // Near hill of snow catching the green light.
                float r2 = H * 0.9 + 0.05 * sin(uv.x * 2.6 + 2.0);
                float3 snow2 = mix(float3(0.78, 0.88, 0.9), float3(0.62, 0.72, 0.8), smoothstep(r2, H, uv.y));
                c = mix(c, snow2, fillp(r2 - uv.y, 2.0));
                return c;
            }
            """;

    // Heartbeat: the ring is a strip of ECG paper (pink grid); a trace is drawn round it with a
    // pen that laps every 3 s, the R spikes leaning in over the photo, and a heart at the top
    // thumps lub-dub each time the pen passes.
    static final String HEART_RING = """
            float hbDot2(float2 v) { return dot(v, v); }
            float hbHeart(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return sqrt(hbDot2(p - float2(0.25, 0.75))) - 0.35355;
                return sqrt(min(hbDot2(p - float2(0.0, 1.0)), hbDot2(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
            }
            float hbG(float x, float m, float w) { float k = (x - m) / w; return exp(-k * k); }
            float hbWave(float x) {
                return 0.2 * hbG(x, 0.2, 0.05) + 0.28 * hbG(x, 0.72, 0.06);
            }
            float2 hbPt(float x, float h, float L) { return float2((x - 0.5) * L, 0.15 - h); }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                c = over(c, float3(0.35, 0.08, 0.1), fill(abs(v) - 0.62) * 0.9);
                c = over(c, float3(0.99, 0.92, 0.9), b);
                // Paper grid: lines across every stroke, one line along the middle.
                float gid;
                float2 g = cells(p, fit(1.0), 0.0, gid);
                float grid = min(abs(g.x), abs(v)) - 0.04;
                c = over(c, float3(0.93, 0.55, 0.55), fill(grid) * b * 0.35);
                // The trace: one complex per cell, the pen laps every 3 s. P and T are soft bumps,
                // QRS is drawn as straight strokes like a real trace.
                float n = fit(8.0);
                float id;
                float2 s = cells(p, n, 0.0, id);
                float L = ringLen() / n;
                float x = s.x / L + 0.5;
                float f = hbWave(x);
                float d = abs(v - (0.15 - f));
                d = (x > 0.38 && x < 0.56) ? 1e3 : d;
                float2 sq = float2(s.x, v);
                float2 q0 = hbPt(0.38, 0.0, L), q1 = hbPt(0.415, -0.18, L), q2 = hbPt(0.45, 1.1, L), q3 = hbPt(0.49, -0.36, L), q4 = hbPt(0.56, 0.0, L);
                d = min(d, min(min(sdSeg(sq, q0, q1), sdSeg(sq, q1, q2)), min(sdSeg(sq, q2, q3), sdSeg(sq, q3, q4))));
                float pos = uT / 3.0;
                float back = fract(pos - a) * ringLen();
                float fresh = mix(0.5, 1.0, exp(-back / (ringLen() * 0.4))) * smoothstep(0.0, 1.5, back);
                c = over(c, float3(1.0), fill(d - 0.26) * (1.0 - b) * 0.85 * fresh);
                c = over(c, float3(0.62, 0.04, 0.1), fill(d - 0.14) * fresh);
                // Pen dot.
                float2 pq = at(p, pos);
                float px = fract(pos * n) ;
                float pf = hbWave(px);
                c = over(c, float3(0.62, 0.04, 0.1), fill(length(pq - float2(0.0, 0.15 - pf)) - 0.22));
                // The heart at 12 o'clock: lub-dub when the pen passes.
                float ph = fract(uT / 3.0);
                float sc = 2.0 * (1.0 + 0.14 * exp(-ph * 12.0) + 0.09 * exp(-abs(ph - 0.16) * 18.0));
                float2 hq = at(p, 0.0);
                hq = (hq - float2(0.0, -1.3)) / sc;
                float hd = hbHeart(hq) * sc;
                c = over(c, float3(0.3, 0.04, 0.08), fill(hd - 0.14));
                float3 red = mix(float3(0.78, 0.08, 0.16), float3(0.95, 0.25, 0.3), clamp(hq.y * 1.2 - hq.x * 0.5, 0.0, 1.0));
                c = over(c, red, fill(hd));
                c = over(c, float3(1.0, 0.85, 0.85), fill(sdEllipse(hq - float2(-0.3, 0.75), float2(0.14, 0.09)) * sc) * 0.8);
                return c;
            }
            """;

    // Heartbeat: a deep wine-red room of soft pulses. A heart rests at the bottom and beats
    // lub-dub every 4 s, slow rings open from it, and a faint ECG trace runs along the top.
    static final String HEART_CHAT = """
            float hcDot2(float2 v) { return dot(v, v); }
            float hcHeart(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return sqrt(hcDot2(p - float2(0.25, 0.75))) - 0.35355;
                return sqrt(min(hcDot2(p - float2(0.0, 1.0)), hcDot2(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
            }
            float hcG(float x, float m, float w) { float k = (x - m) / w; return exp(-k * k); }
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.5, 0.15, 0.22), float3(0.3, 0.07, 0.13), y);
                float n = fbm(uv * 2.0 + float2(sin(t * TAU / 60.0), cos(t * TAU / 60.0)) * 0.25);
                c += (n - 0.5) * float3(0.08, 0.03, 0.04);
                float2 o = float2(0.5, H * 0.9);
                float ph = fract(t / 4.0);
                // Pulse rings: one leaves with each beat and fades as it opens.
                for (int i = 0; i < 3; i++) {
                    float k = fract(t / 12.0 + float(i) / 3.0);
                    float r = 0.08 + k * 1.3;
                    float rg = abs(length(uv - o) - r) - 0.004 - k * 0.03;
                    c += fillp(rg, 3.0 + k * 30.0) * (1.0 - k) * (1.0 - k) * float3(0.2, 0.08, 0.09);
                }
                // The heart.
                float sc = 0.16 * (1.0 + 0.06 * exp(-ph * 14.0) + 0.04 * exp(-abs(ph - 0.12) * 20.0));
                float2 hq = (float2(uv.x - o.x, o.y - uv.y) + float2(0.0, sc * 0.55)) / sc;
                float hd = hcHeart(hq) * sc;
                c = mix(c, c * 0.6, fillp(hd - 0.012, 30.0) * 0.5);
                float3 red = mix(float3(0.72, 0.12, 0.2), float3(0.9, 0.3, 0.34), clamp(hq.y - 0.3 - hq.x * 0.4, 0.0, 1.0));
                c = mix(c, red, fillp(hd, 1.5));
                c = mix(c, float3(1.0, 0.8, 0.8), fillp(sdEllipse(hq - float2(-0.3, 0.75), float2(0.12, 0.08)) * sc, 1.5) * 0.6);
                // A faint ECG trace along the top, drawn by a sweep every 12 s.
                float L = 0.5;
                float x = fract(uv.x / L);
                float f = 0.012 * hcG(x, 0.2, 0.04) - 0.012 * hcG(x, 0.41, 0.015) + 0.07 * hcG(x, 0.45, 0.018) - 0.02 * hcG(x, 0.49, 0.018) + 0.018 * hcG(x, 0.7, 0.05);
                float yb = H * 0.07 - f;
                float sw = fract(t / 12.0) * 1.2;
                float age = sw - uv.x;
                float vis = step(0.0, age) * exp(-age * 2.5) + step(age, -0.15) * exp(-(age + 1.2) * 2.5);
                c += fillp(abs(uv.y - yb) - 0.0015, 2.0) * vis * float3(0.45, 0.2, 0.2);
                return c;
            }
            """;

    // Comet: the ring is a strip of night sky; a comet laps it every 6 s, its icy head leading a
    // long blue ion tail along the band and a warm dust tail that curves in towards the photo.
    static final String COMET_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                c = over(c, float3(0.03, 0.04, 0.09), fill(abs(v) - 0.62) * 0.9);
                c = over(c, mix(float3(0.05, 0.08, 0.2), float3(0.1, 0.16, 0.32), clamp(v + 0.5, 0.0, 1.0)), b);
                float id;
                float2 s = cells(p, fit(1.4), 0.0, id);
                float2 so = float2((hash(id) - 0.5) * 0.8, (hash(id * 1.7 + 3.0) - 0.5) * 0.6);
                c = over(c, float3(1.0, 0.96, 0.88), fill(length(s - so) - 0.06) * b * step(0.55, hash(id * 5.1)) * 0.8);
                float pos = uT / 6.0;
                float back = fract(pos - a) * ringLen();
                float L = ringLen() * 0.55;
                float fade = clamp(1.0 - back / L, 0.0, 1.0);
                // Dust tail: warm, wide, drifting inwards.
                float dv = -0.25 - min(back * 0.03, 0.45);
                float dw = 0.3 + back * 0.02;
                float dust = (1.0 - smoothstep(dw * 0.3, dw, abs(v - dv))) * fade * fade * mix(uDark > 0.5 ? 0.7 : 0.25, 1.0, b);
                c = over(c, float3(0.98, 0.7, 0.3), dust * 0.95);
                // Ion tail: narrow, straight along the band.
                float iw = 0.2 + back * 0.008;
                float ion = (1.0 - smoothstep(iw * 0.25, iw, abs(v - 0.05 + 0.25 * exp(-back * 0.5)))) * fade;
                c = over(c, float3(0.72, 0.9, 1.0), ion * 0.95);
                // Head.
                float2 q = at(p, pos);
                q.y = -q.y;
                q -= float2(0.0, 0.25);
                float r = length(q);
                c = over(c, float3(0.8, 0.92, 1.0), exp(-r * r * 1.4) * 0.5);
                c = over(c, float3(0.04, 0.05, 0.12), fill(r - 0.8) * 0.8);
                c = over(c, mix(float3(0.62, 0.84, 1.0), float3(1.0), clamp(0.6 + q.x * 0.6 + q.y * 0.3, 0.0, 1.0)), fill(r - 0.68));
                c = over(c, float3(1.0, 1.0, 0.95), fill(length(q - float2(0.16, 0.08)) - 0.3));
                return c;
            }
            """;

    // Comet: a clear night above dark hills. A great comet hangs in the top corner with its two
    // tails, the stars twinkle slowly, and every 30 s a meteor streaks past.
    static final String COMET_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.04, 0.06, 0.16), float3(0.1, 0.13, 0.26), y);
                c += float3(0.14, 0.08, 0.05) * smoothstep(0.7, 1.0, y);
                float2 g = uv * 32.0;
                float2 gi = floor(g);
                float h = hash2(gi);
                float2 sp = float2(hash2(gi + 3.1), hash2(gi + 7.7)) * 0.7 + 0.15;
                float tw = 0.65 + 0.35 * sin(t * TAU / 20.0 + h * 50.0);
                c += float3(1.0, 0.96, 0.88) * fillp((length(fract(g) - sp) - 0.05) / 32.0, 1.0) * step(0.86, h) * tw * (1.0 - y * 0.6) * 0.8;
                // The great comet, top right, tails up and to the left.
                float2 ch = float2(0.8 + 0.008 * sin(t * TAU / 120.0), H * 0.17);
                float2 dir = normalize(float2(-0.75, -0.42));
                float2 d = uv - ch;
                float al = dot(d, dir);
                float pe = dot(d, float2(-dir.y, dir.x));
                float fwd = step(0.0, al);
                float s1 = 0.003 + max(al, 0.0) * 0.07;
                float ion = exp(-pe * pe / (s1 * s1)) * exp(-al * 2.2) * fwd;
                ion *= 0.75 + 0.25 * vnoise(float2(al * 14.0 - t * TAU / 120.0 * 3.0, pe * 40.0));
                float pe2 = pe + al * al * 0.45;
                float s2 = 0.005 + max(al, 0.0) * 0.16;
                float dust = exp(-pe2 * pe2 / (s2 * s2)) * exp(-al * 3.2) * fwd;
                c += float3(0.55, 0.78, 1.0) * ion * 0.55 + float3(1.0, 0.82, 0.55) * dust * 0.42;
                c += float3(0.85, 0.93, 1.0) * exp(-dot(d, d) / 0.0004) * 0.5;
                c = mix(c, float3(1.0), fillp(length(d) - 0.007, 1.5));
                // A meteor every 30 s, over in about a second.
                float k = fract(t / 30.0) * 30.0;
                float m = clamp(k / 1.1, 0.0, 1.0);
                float2 md = normalize(float2(0.8, 0.45));
                float2 mh = float2(0.12, H * 0.32) + md * m * 0.45;
                float ms = sdSeg(uv, mh, mh - md * 0.12);
                float along = clamp(dot(uv - mh, -md) / 0.12, 0.0, 1.0);
                c += fillp(ms - 0.0015 * (1.0 - along), 1.5) * (1.0 - along) * step(k, 1.1) * sin(m * PI) * 0.9;
                // Hills.
                float h1 = H * 0.86 + 0.05 * sin(uv.x * 3.0 + 1.0) + 0.015 * sin(uv.x * 9.0);
                c = mix(c, float3(0.06, 0.07, 0.12), fillp(h1 - uv.y, 1.5));
                float h2 = H * 0.93 + 0.04 * sin(uv.x * 2.2 + 3.0);
                c = mix(c, float3(0.03, 0.04, 0.07), fillp(h2 - uv.y, 1.5));
                return c;
            }
            """;

    // Thread: the ring is a strip of denim; a steel needle sews round it every 12 s, leaving a
    // running stitch behind it. Each lap it sews in the other colour over the last one (mustard
    // topstitch, then red), so the ring is always stitched and the needle is always working.
    static final String THREAD_RING = """
            float4 thNeedle(float4 c, float2 q, float k) {
                // q: x forward (the point), y towards the avatar, strokes.
                float nd = sdSeg(q, float2(-1.25, 0.0), float2(1.7, 0.0)) - 0.2 * clamp((1.75 - q.x) / 1.4, 0.05, 1.0);
                float eye = sdEllipse(q - float2(-0.85, 0.0), float2(0.26, 0.07));
                float n = max(nd, -eye);
                c = over(c, float3(0.08, 0.08, 0.1), fill(nd * k - 0.14));
                float3 steel = mix(float3(0.45, 0.48, 0.54), float3(0.97, 0.98, 1.0), clamp(q.y * 2.5 + 0.55, 0.0, 1.0));
                c = over(c, steel, fill(n * k));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                c = over(c, float3(0.07, 0.09, 0.15), fill(abs(v) - 0.62) * 0.9);
                // Denim: indigo twill with a faint diagonal.
                float k = fit(0.45);
                float tw = sin((a * k + v * 0.45) * TAU);
                float3 den = mix(float3(0.16, 0.25, 0.42), float3(0.24, 0.36, 0.56), clamp(0.5 - v * 0.6, 0.0, 1.0));
                den += tw * 0.025;
                c = over(c, den, b);
                // Running stitch.
                float pos = uT / 12.0;
                float lap = mod(floor(uT / 12.0), 2.0);
                float3 cA = float3(0.92, 0.66, 0.22), cB = float3(0.85, 0.18, 0.16);
                float n = fit(1.3);
                float id;
                float2 s = cells(p, n, 0.0, id);
                float L = ringLen() / n;
                float done = step((id + 0.5) / n, fract(pos));
                float3 cur = lap == 0.0 ? cA : cB;
                float3 old = lap == 0.0 ? cB : cA;
                float st = sdBox(float2(s.x, v), float2(L * 0.26, 0.1)) - 0.06;
                c = over(c, float3(0.05, 0.07, 0.12), fill(st - 0.06) * 0.5);
                c = over(c, mix(old, cur, done), fill(st));
                // Needle and the thread trailing from its eye.
                float2 q0 = at(p, pos);
                q0.y = -q0.y;
                float ph = fract(pos * floor(n / 2.0));
                float ang = -0.12 * sin(ph * TAU) - 0.3;
                float2 nc = float2(0.3, 0.95);
                float2 q = rot(q0 - nc, ang) / 1.5;
                float2 eyeW = rot(float2(-0.85, 0.0) * 1.5, -ang) + nc;
                float th = sdSeg(q0, eyeW, float2(-L * 0.25, 0.0)) - 0.11;
                c = over(c, float3(0.05, 0.07, 0.12), fill(th - 0.05) * 0.6);
                c = over(c, cur, fill(th));
                return thNeedle(c, q, 1.5);
            }
            """;

    // Thread: close-up of denim. A double row of mustard topstitching runs along the top seam,
    // and at the bottom the fabric feeds slowly past a needle that sews a running stitch.
    static final String THREAD_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                // Indigo twill: fine diagonal plus slow mottling from wear.
                float3 c = mix(float3(0.2, 0.3, 0.48), float3(0.14, 0.22, 0.38), y);
                float tw = sin((uv.x + uv.y) * 260.0);
                c += tw * 0.012;
                float n = fbm(uv * float2(3.0, 1.5));
                c += (n - 0.5) * float3(0.08, 0.09, 0.1);
                // Top seam: a fold and two rows of topstitching.
                float sy = H * 0.05 + 0.01 * sin(uv.x * 2.0);
                c = mix(c, c * 0.7, fillp(abs(uv.y - sy) - 0.003, 4.0));
                c = mix(c, c * 1.12, fillp(abs(uv.y - sy - 0.012) - 0.006, 6.0) * step(sy, uv.y));
                for (int i = 0; i < 2; i++) {
                    float yy = sy + 0.03 + float(i) * 0.022;
                    float x = fract(uv.x * 45.0);
                    float d = max(abs(x - 0.5) * (1.0 / 45.0) - 0.006, abs(uv.y - yy) - 0.003);
                    c = mix(c, c * 0.6, fillp(d - 0.0015, 2.0) * 0.6);
                    c = mix(c, float3(0.9, 0.64, 0.24), fillp(d, 1.2));
                }
                // Bottom seam: the fabric feeds left one stitch a second, the needle stays put.
                float by = H * 0.9 + 0.012 * sin(uv.x * 3.0 + 0.5);
                float nx = 0.78;
                float cell = 1.0 / 40.0;
                float sx = uv.x + t * cell;
                float xs = fract(sx / cell);
                float d2 = max(abs(xs - 0.5) * cell - cell * 0.28, abs(uv.y - by) - 0.0032);
                float sewn = step(uv.x, nx);
                c = mix(c, c * 0.6, fillp(d2 - 0.0015, 2.0) * 0.6 * sewn);
                c = mix(c, float3(0.86, 0.22, 0.2), fillp(d2, 1.2) * sewn);
                // The needle bobs once per stitch, its thread rising out of the frame.
                float ph = fract(t);
                float dip = 0.5 - 0.5 * cos(ph * TAU);
                float2 tip = float2(nx, by + 0.012 - dip * 0.03);
                float nd = sdSeg(uv, tip, tip - float2(0.0, 0.18)) - 0.005 - (uv.y < tip.y - 0.03 ? 0.002 : 0.0);
                c = mix(c, c * 0.55, fillp(sdSeg(uv, tip + float2(0.01, 0.0), tip + float2(0.01, -0.16)) - 0.004, 8.0) * 0.5);
                c = mix(c, float3(0.86, 0.22, 0.2), fillp(sdSeg(uv, float2(nx, by), tip - float2(0.0, 0.13)) - 0.0015, 1.2));
                c = mix(c, mix(float3(0.62, 0.65, 0.7), float3(0.95), clamp((uv.x - nx) * 200.0 + 0.5, 0.0, 1.0)), fillp(nd, 1.2));
                return c;
            }
            """;

    // Web: the ring is a spider's orb web: silk spokes run in towards the photo, the spiral threads
    // sag between them and dew drops catch a slowly turning light; a little spider walks round.
    static final String WEB_RING = """
            float4 webSpider(float4 c, float2 q, float ph, float3 rim) {
                // q: x forward, y towards the avatar, strokes.
                float legs = 1e5;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float bx = 0.28 - fi * 0.19;
                    float sw = 0.22 * sin(ph * TAU + fi * 1.6);
                    float2 kn = float2(bx + 0.15 + sw - fi * 0.12, 0.55);
                    float2 ft = float2(bx + 0.35 + sw * 1.6 - fi * 0.3, 0.95);
                    float2 aq = float2(q.x, abs(q.y));
                    legs = min(legs, min(sdSeg(aq, float2(bx, 0.0), kn), sdSeg(aq, kn, ft)));
                }
                legs -= 0.06;
                float body = smin(sdCircle(q - float2(0.32, 0.0), 0.27), sdEllipse(q - float2(-0.3, 0.0), float2(0.5, 0.38)), 0.08);
                float d = min(legs, body);
                c = over(c, rim, fill(d - (uDark > 0.5 ? 0.07 : 0.11)));
                c = over(c, float3(0.13, 0.09, 0.08), fill(d));
                c = over(c, float3(0.42, 0.28, 0.2), fill(sdEllipse(q - float2(-0.38, 0.1), float2(0.2, 0.1))) * 0.8);
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float lw = max(0.05, 0.55 / uW);
                float3 silk = float3(0.93, 0.95, 0.97);
                c = over(c, float3(0.12, 0.14, 0.17), fill(abs(v) - 0.6) * 0.85);
                c = over(c, float3(0.06, 0.07, 0.09), fill(abs(abs(v) - 0.6) - 0.06) * 0.8);
                // Spokes, running in over the gap and fading before the photo.
                float n = fit(1.9);
                float id;
                float2 s = cells(p, n, 0.0, id);
                float L = ringLen() / n;
                float spoke = abs(s.x - L * 0.5 * sign(s.x)) ;
                spoke = min(abs(s.x + L * 0.5), abs(s.x - L * 0.5)) - lw;
                c = over(c, silk, fill(spoke) * smoothstep(-1.9, -0.8, v) * step(v, 0.6) * 0.85);
                // Spiral threads sag inwards between spokes.
                float u = s.x / (L * 0.5);
                float sag = 0.13 * (1.0 - u * u);
                float sp = min(min(abs(v - 0.52 + sag * 0.5), abs(v - 0.1 + sag)), abs(v + 0.33 + sag));
                float sp2 = abs(v + 0.95 + sag * 1.2);
                c = over(c, silk, fill(sp - lw) * 0.9);
                c = over(c, silk, fill(sp2 - lw) * 0.45);
                // Dew drops on the middle thread; a light glints round them every 6 s.
                float gl = exp(-pow(abs(fract(a - uT / 6.0 + 0.5) - 0.5) * 6.0, 2.0));
                float has = step(0.45, hash(id * 3.7));
                float2 dq = float2(s.x - (hash(id) - 0.5) * L * 0.6, v - 0.1 + 0.13 * (1.0 - pow(abs(hash(id) - 0.5) * 1.2, 2.0)));
                float dr = length(dq) - 0.15;
                c = over(c, float3(0.6, 0.72, 0.8), fill(dr) * has);
                c = over(c, float3(1.0), fill(length(dq - float2(-0.04, -0.05)) - 0.06 - 0.04 * gl) * has * (0.5 + 0.5 * gl));
                // The spider walks round once every 12 s.
                float pos = uT / 12.0;
                float2 q = at(p, pos);
                q.y = -q.y;
                q = (q - float2(0.0, 0.25)) / 1.25;
                float3 rim = uDark > 0.5 ? float3(0.7, 0.72, 0.74) : float3(0.05, 0.05, 0.06);
                return webSpider(c, q, fract(uT * 2.0), rim);
            }
            """;

    // Web: a misty morning in the garden. A big orb web fills the top corner, beaded with dew that
    // glints as the light moves; the mist drifts, and a small spider lowers itself on its line and
    // climbs back once a minute. Grass stems stand at the bottom.
    static final String WEB_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.62, 0.68, 0.66), float3(0.34, 0.42, 0.38), y);
                float n = fbm(uv * float2(1.6, 2.4) + float2(sin(t * TAU / 120.0), cos(t * TAU / 120.0)) * 0.5);
                c = mix(c, float3(0.86, 0.88, 0.86), smoothstep(0.35, 0.85, n) * 0.35);
                // The orb web, hub near the top right, swaying a little.
                float2 hub = float2(0.84, H * 0.14) + float2(sin(t * TAU / 20.0), cos(t * TAU / 30.0)) * 0.004;
                float2 d = uv - hub;
                float r = length(d);
                float an = atan(d.y, d.x);
                float N = 18.0;
                float sa = fract(an / TAU * N + 0.5) - 0.5;
                float spoke = abs(sa) * TAU / N * r;
                float rr = r * cos(sa * TAU / N) / max(cos(0.5 * TAU / N), 0.5);
                float gap = 0.026;
                float rp = rr + 0.004 * sin(an * 3.0);
                float spi = abs(fract(rp / gap) - 0.5) * gap;
                float inWeb = step(r, 0.42) * step(0.025, r);
                float lines = min(fillp(spoke - 0.0007, 1.0) * step(r, 0.45), 1.0);
                lines = max(lines, fillp(spi - 0.0006, 1.0) * inWeb);
                c = mix(c, float3(0.96, 0.97, 0.98), lines * 0.75);
                // Dew drops on the spiral, a glint sweeping round every 20 s.
                float ri = floor(rp / gap);
                float si = floor(an / TAU * N * 2.0);
                float hh = hash2(float2(ri, si));
                float2 dc = hub + float2(cos((si + 0.5) / (N * 2.0) * TAU), sin((si + 0.5) / (N * 2.0) * TAU)) * (ri + 0.5) * gap;
                float dd = length(uv - dc) - 0.0035;
                float has = step(0.72, hh) * step(0.05, r) * step(r, 0.42);
                float gl = pow(0.5 + 0.5 * cos(an - t * TAU / 20.0), 8.0);
                c = mix(c, float3(0.75, 0.82, 0.84), fillp(dd, 1.2) * has);
                c = mix(c, float3(1.0), fillp(length(uv - dc + float2(0.001, 0.001)) - 0.0012 - 0.002 * gl, 1.0) * has * (0.6 + 0.4 * gl));
                // The spider on its line, top left: down and back up once a minute.
                float k = 0.5 - 0.5 * cos(t * TAU / 60.0);
                float2 sp = float2(0.16, H * (0.04 + 0.12 * k));
                c = mix(c, float3(0.9, 0.92, 0.92), fillp(abs(uv.x - sp.x) - 0.0006, 1.0) * step(uv.y, sp.y) * 0.7);
                float2 q = uv - sp;
                float legs = 1e5;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float2 aq = float2(abs(q.x), q.y);
                    float2 kn = float2(0.012 + fi * 0.002, -0.006 + fi * 0.006);
                    float2 ft = kn + float2(0.006, 0.008 + fi * 0.002);
                    legs = min(legs, min(sdSeg(aq, float2(0.0, fi * 0.003), kn), sdSeg(aq, kn, ft)));
                }
                float sd = min(min(legs - 0.0012, sdCircle(q, 0.006)), sdEllipse(q - float2(0.0, 0.011), float2(0.008, 0.01)));
                c = mix(c, float3(0.12, 0.1, 0.09), fillp(sd, 1.2));
                // Grass stems at the bottom.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float bx = 0.06 + fi * 0.22 + 0.05 * hash(fi);
                    float tall = H * (0.1 + 0.08 * hash(fi * 2.7));
                    float hg = (H - uv.y) / tall;
                    float xo = bx + hg * hg * 0.05 * (hash(fi * 5.1) - 0.5) * 2.0 + sin(t * TAU / 30.0 + fi) * 0.006 * hg;
                    float gd = max(abs(uv.x - xo) - 0.006 * (1.0 - hg), max(hg - 1.0, -hg));
                    c = mix(c, float3(0.22, 0.32, 0.22), fillp(gd, 1.5));
                }
                return c;
            }
            """;
}
