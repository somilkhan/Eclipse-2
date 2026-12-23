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
                // Stars at two depths: whole cells drift past so the loop meets itself.
                float2 g = uv * 26.0 + float2(t / 120.0 * 3.0, 0.0);
                float2 gi = floor(g);
                float h = hash2(gi);
                float2 sp = float2(hash2(gi + 3.1), hash2(gi + 7.7)) * 0.7 + 0.15;
                float sr = 0.04 + 0.06 * hash2(gi + 1.9);
                float tw = 0.7 + 0.3 * sin(t * TAU / 10.0 + h * 40.0);
                c += float3(1.0, 0.95, 0.85) * fillp((length(fract(g) - sp) - sr) / 26.0, 1.2) * step(0.82, h) * tw * 0.8;
                float2 g2 = uv * 55.0 + float2(t / 120.0 * 2.0, 0.0);
                float h2 = hash2(floor(g2) + 11.0);
                c += float3(0.7, 0.8, 1.0) * fillp((length(fract(g2) - 0.5) - 0.06) / 55.0, 1.0) * step(0.85, h2) * 0.35;
                float3 L = normalize(float3(-0.55, 0.83, 0.55));
                // Big ringed planet in the bottom left: a lit sphere with bands, its rings in front and behind,
                // the planet's shadow across the far rings and the rings' shadow on the planet.
                float2 po = float2(0.1, H * 0.9);
                float2 q = uv - po;
                float2 rq = rot(q, -0.3);
                float pr = 0.3;
                float pl = sdCircle(q, pr);
                float re = length(rq / float2(0.55, 0.11));
                float ring = smoothstep(0.66, 0.7, re) * smoothstep(1.02, 0.98, re) * (1.0 - 0.6 * smoothstep(0.84, 0.86, re) * smoothstep(0.89, 0.87, re));
                float rt = 0.75 + 0.25 * sin(re * 70.0);
                float3 rc = mix(float3(0.62, 0.52, 0.38), float3(0.95, 0.86, 0.64), rt);
                float front = rq.y > 0.0 ? 1.0 : 0.0;
                float2 sd = normalize(float2(0.95, 0.25));
                float inSh = step(0.0, dot(q, sd)) * smoothstep(pr * 1.02, pr * 0.9, abs(q.x * sd.y - q.y * sd.x));
                c = mix(c, rc * (1.0 - 0.75 * inSh), ring * (1.0 - front) * 0.9);
                float2 e = q / pr;
                float3 nn = float3(e.x, -e.y, sqrt(max(1.0 - dot(e, e), 0.0)));
                float dif = max(dot(nn, L), 0.0);
                float lat = rq.y / pr;
                float wob = vnoise(float2(rq.x * 9.0 + 2.0 * sin(t * TAU / 120.0), lat * 14.0)) * 0.35;
                float3 pc = mix(float3(0.78, 0.38, 0.18), float3(0.98, 0.72, 0.42), 0.5 + 0.5 * sin(lat * 13.0 + wob * 3.0 + 1.0));
                pc = mix(pc, float3(0.9, 0.82, 0.7), smoothstep(0.6, 0.9, abs(lat)) * 0.5);
                float rs = smoothstep(0.03, 0.0, abs(length((rq + float2(0.0, -0.035)) / float2(0.55, 0.11)) - 0.84) - 0.12);
                float3 pcol = pc * (0.08 + 1.0 * dif) * (1.0 - 0.55 * rs * step(rq.y, 0.0));
                pcol += float3(0.45, 0.6, 1.0) * pow(1.0 - nn.z, 3.0) * 0.35;
                pcol += float3(1.0, 0.95, 0.85) * pow(max(dot(nn, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.25;
                c = mix(c, pcol, fillp(pl, 1.5));
                c = mix(c, rc * mix(0.6, 1.0, clamp(0.5 - rq.x * 1.2, 0.0, 1.0)), ring * front * 0.92);
                // A small grey moon on a slow arc across the top, its night side turned away from the light.
                float ma = t * TAU / 120.0;
                float2 mo = float2(0.5 + 0.38 * cos(ma), H * 0.1 + 0.04 * sin(ma));
                float mr = 0.045;
                float2 me = (uv - mo) / mr;
                float md = length(me) - 1.0;
                float3 mn = float3(me.x, -me.y, sqrt(max(1.0 - dot(me, me), 0.0)));
                float cr = vnoise(me * 2.2 + 7.0) * 0.6 + vnoise(me * 5.0 + 3.0) * 0.4;
                float3 mc = mix(float3(0.55, 0.55, 0.58), float3(0.82, 0.82, 0.85), smoothstep(0.3, 0.7, cr));
                mc *= smoothstep(-0.05, 0.35, dot(mn, L)) * 0.95 + 0.05;
                c = mix(c, mc, fillp(md * mr, 1.5));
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
            float3 koiTop(float3 c, float2 q, float w, float kind, float2 Lq) {
                // q: x forward, y across, about 2 units long. Lq: the key light in this frame.
                q.y -= w * (0.35 - q.x) * (0.35 - q.x) * 0.3;
                float b = smin(sdEllipse(q - float2(0.32, 0.0), float2(0.5, 0.29)), sdEllipse(q - float2(-0.3, 0.0), float2(0.66, 0.21)), 0.2);
                float tail = sdEllipse(q - float2(-1.07, w * 0.2), float2(0.22, 0.3));
                float fins = sdEllipse(rot(float2(q.x - 0.18, abs(q.y) - 0.3), -0.5), float2(0.2, 0.09));
                float s = 0.06;
                c = mix(c, c * 0.55, fillp((min(b, min(tail, fins)) - 0.05) * s, 1.5) * 0.7);
                c = mix(c, float3(0.92, 0.93, 0.88), fillp(min(tail, fins) * s, 1.5) * 0.55);
                float3 base = kind > 1.5 ? float3(0.95, 0.72, 0.25) : float3(0.97, 0.96, 0.92);
                float pat = sin(q.x * 4.2 + 1.0 + kind) + 0.6 * sin(q.y * 6.0 + q.x * 2.0) - 0.15;
                float3 pc = kind > 1.5 ? float3(0.1, 0.09, 0.08) : float3(0.9, 0.27, 0.12);
                float pm = kind > 0.5 && kind < 1.5 ? fillp(sdCircle(q - float2(0.38, 0.0), 0.2) * s, 1.5) : smoothstep(0.0, 0.25, pat) * fillp((b + 0.06) * s, 1.5);
                base = mix(base, pc, pm);
                // the body lit as a rounded back: key light, a wet highlight along the spine, rim light
                float2 e = q / float2(1.0, 0.3);
                float3 n = normalize(float3(e.x * 0.5, e.y, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.1));
                float3 L = normalize(float3(Lq, 0.8));
                float dif = max(dot(n, L), 0.0);
                float3 col = base * (0.45 + 0.7 * dif);
                col += float3(1.0) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.5;
                col += float3(0.7, 0.95, 0.9) * pow(1.0 - n.z, 2.0) * 0.2;
                c = mix(c, col, fillp(b * s, 1.5));
                c = mix(c, float3(0.06), fillp(sdCircle(float2(q.x - 0.62, abs(q.y) - 0.16), 0.05) * s, 1.2));
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float2 Ls = normalize(float2(-0.55, -0.83));
                float3 c = mix(float3(0.12, 0.3, 0.3), float3(0.07, 0.2, 0.22), uv.y / H);
                // Depth: the pond floor darkens towards the middle; dappled light drifts slowly over it.
                c *= 0.85 + 0.15 * smoothstep(0.1, 0.45, abs(uv.x - 0.5) + abs(uv.y / H - 0.5) * 0.4);
                float n = fbm(uv * 4.0 + float2(sin(t * TAU / 120.0), cos(t * TAU / 120.0)) * 0.8);
                c += smoothstep(0.5, 0.8, n) * float3(0.05, 0.07, 0.05);
                float cs = vnoise(uv * 24.0 + float2(sin(t * TAU / 60.0), cos(t * TAU / 60.0)) * 1.5);
                c += smoothstep(0.6, 0.7, cs) * smoothstep(0.8, 0.7, cs) * float3(0.035, 0.05, 0.04) * smoothstep(0.15, 0.4, abs(uv.x - 0.5));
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
                    if (abs(q.x) > 2.6 || abs(q.y) > 2.0) continue;
                    float2 Lq = float2(dot(Ls, dir), dot(Ls, float2(-dir.y, dir.x)));
                    float w = 0.6 * sin(t * TAU / 3.0 + fi);
                    float sh = sdEllipse(q + Lq * 0.6 - float2(-0.3, 0.0), float2(1.25, 0.38)) * 0.06;
                    c = mix(c, c * 0.6, fillp(sh, 8.0) * 0.7);
                    c = koiTop(c, q, w, fi, Lq);
                }
                // Lily pads in two corners, turning very slowly: lifted on the water with a shadow, lit
                // across their surface, veins, a bright rim on the lit side.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 pc = fi < 1.5 ? float2(0.08 + fi * 0.1, 0.12 + fi * 0.09) : float2(0.9, H - 0.16);
                    float pr = fi == 1.0 ? 0.055 : 0.08;
                    float ang = t * TAU / 120.0 * (fi == 1.0 ? -1.0 : 1.0) + fi * 2.0;
                    float2 r = rot(uv - pc, ang);
                    float pad = max(sdCircle(r, pr), -max(abs(r.y) - 0.15 * r.x, -r.x));
                    c = mix(c, c * 0.55, fillp(sdCircle(uv - pc - float2(0.012, 0.016), pr), 7.0) * 0.65);
                    float2 sl = rot(uv - pc, 0.0) / pr;
                    float lit = clamp(0.55 + dot(sl, -Ls) * -0.35, 0.0, 1.0);
                    float3 pcol = mix(float3(0.16, 0.36, 0.16), float3(0.42, 0.66, 0.3), lit);
                    float vein = abs(fract(atan(r.y, r.x) / TAU * 14.0) - 0.5);
                    pcol *= 0.92 + 0.08 * smoothstep(0.0, 0.12, vein);
                    pcol += float3(0.6, 0.8, 0.5) * smoothstep(0.75, 1.0, length(sl)) * clamp(dot(normalize(sl + 0.0001), Ls), 0.0, 1.0) * 0.35;
                    c = mix(c, float3(0.06, 0.14, 0.08), fillp(pad - 0.002, 1.5));
                    c = mix(c, pcol, fillp(pad, 1.5));
                }
                // A pink lotus bud on the corner pad, lit from the top left.
                float2 lo = float2(0.17, 0.2);
                float2 lq = (uv - lo) / 0.026;
                float ld = length(lq) - 1.0;
                float3 lcol = mix(float3(1.0, 0.82, 0.88), float3(0.8, 0.38, 0.52), clamp(0.5 - dot(lq, Ls) * 0.5, 0.0, 1.0));
                float pet = abs(fract(atan(lq.y, lq.x) / TAU * 6.0) - 0.5);
                lcol *= 0.85 + 0.15 * smoothstep(0.05, 0.3, pet);
                c = mix(c, c * 0.6, fillp((length(uv - lo - float2(0.008, 0.01)) - 0.026), 6.0) * 0.6);
                c = mix(c, lcol, fillp(ld * 0.026, 1.5));
                c = mix(c, float3(1.0, 0.92, 0.6), fillp((length(lq) - 0.25) * 0.026, 1.5));
                return c;
            }
            """;

    // Aurora: the ring is a strip of northern night over a snowy pine forest; a green curtain of
    // light hangs from it, its rays leaning in over the photo, and a bright fold travels round.
    static final String AURORA_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), RL = ringLen();
                float4 c = float4(0.0);
                float b = band(p);
                // Key light from the top left of the screen, in the band's frame (x along, y outwards).
                float2 nr = p / max(length(p), 1.0), tg = float2(-nr.y, nr.x), Ls = normalize(float2(-0.55, -0.83));
                float3 L = normalize(float3(dot(Ls, tg), dot(Ls, nr), 0.75));
                c = over(c, float3(0.02, 0.03, 0.07), fill(abs(v) - 0.62) * 0.9);
                c = over(c, mix(float3(0.02, 0.04, 0.12), float3(0.06, 0.12, 0.25), clamp(v + 0.5, 0.0, 1.0)), b);
                // Fixed stars; the aurora passes over them.
                float sid;
                float2 st = cells(p, fit(1.1), 0.0, sid);
                float2 so = float2((hash(sid) - 0.5) * 0.7, -0.28 + (hash(sid * 1.7 + 3.0) - 0.5) * 0.3);
                float tw = 0.55 + 0.45 * sin(uT * TAU / 3.0 + sid * 2.3);
                c = over(c, float3(0.9, 0.95, 1.0), fill(length(st - so) - 0.05) * b * tw * step(0.45, hash(sid * 5.1)));
                // The curtain: a sharp lower edge near the snow, rays fading inwards; violet at the foot,
                // oxygen green in the middle, red-violet at the top. A bright fold travels round.
                float e = 0.1 + 0.14 * sin((a * 3.0 - uT / 12.0) * TAU) + 0.08 * sin((a * 7.0 + uT / 8.0) * TAU);
                float hh = e - v;
                float N1 = fit(1.3), N2 = fit(0.75);
                float ry = 0.5 + 0.3 * sin((a * N1 + 0.25 * sin((a * 5.0 + uT / 6.0) * TAU)) * TAU) + 0.2 * sin((a * N2 - uT / 4.0) * TAU);
                float fold = 0.3 + 0.7 * smoothstep(-0.4, 1.0, sin((a * 2.0 - uT / 6.0) * TAU));
                float cur = smoothstep(-0.1, 0.06, hh) * exp(-max(hh, 0.0) * 0.8) * mix(0.3, 1.0, ry) * fold * 1.2;
                cur *= smoothstep(-2.0, -1.3, v);
                float3 ac = mix(float3(0.5, 0.45, 0.95), float3(0.42, 1.0, 0.6), smoothstep(0.0, 0.22, hh));
                ac = mix(ac, float3(0.3, 0.82, 0.68), smoothstep(0.5, 1.0, hh) * 0.6);
                ac = mix(ac, float3(0.78, 0.38, 0.58), smoothstep(0.95, 1.8, hh) * 0.8);
                float inb = fill(abs(v) - 0.5);
                c = over(c, ac, clamp(cur, 0.0, 1.0) * mix(uDark > 0.5 ? 0.85 : 0.55, 1.0, inb));
                // Snow: a drift along the outer edge with soft relief, its crust lit by the key light and the
                // green of the aurora above it.
                float k1 = fit(4.0), k2 = fit(1.7);
                float ys = -0.06 + 0.06 * sin(a * k1 * TAU) + 0.03 * sin(a * k2 * TAU + 1.3);
                float dy = (0.06 * k1 * cos(a * k1 * TAU) + 0.03 * k2 * cos(a * k2 * TAU + 1.3)) * TAU / RL;
                float dd = v - ys;
                float sn = fill(-dd) * b;
                float cw = exp(-max(dd, 0.0) * 7.0);
                float3 n = normalize(float3(-dy * cw * 2.0, -cw * 0.9 + 0.15, 0.7));
                float dif = max(dot(n, L), 0.0);
                float3 snow = float3(0.7, 0.78, 0.92) * (0.55 + 0.55 * dif) + float3(0.3, 0.95, 0.55) * cw * fold * 0.28;
                snow += float3(1.0) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.35;
                float gl = vnoise(float2(a * RL * 2.5, v * 6.0 + mod(floor(uT * 2.0), 48.0) * 3.7));
                snow += float3(0.9, 1.0, 0.95) * smoothstep(0.86, 0.95, gl) * 0.6;
                c = over(c, float3(0.03, 0.05, 0.1), fill(abs(dd) - 0.04) * b * 0.5);
                c = over(c, clamp(snow, 0.0, 1.0), sn);
                // Pines: small lit cones standing on the snow along the lower arc (about 4:30 to 7:30), each
                // upright on screen, its downhill side sunk in the drift; snow on the tiers, an aurora rim.
                float id, NP = fit(1.8);
                float2 s = cells(p, NP, 0.0, id);
                float g = (id + 0.5) / NP * TAU;
                float has = step(0.4, hash(id * 7.1)) * step(abs(g - PI), 0.8);
                float th = (1.0 + 0.5 * hash(id * 1.3)) * (1.0 - 0.35 * abs(g - PI));
                float2 U = float2(-sin(g), -cos(g)), W = float2(U.y, -U.x);
                float tx = s.x + (hash(id) - 0.5) * 0.35;
                float base = -0.06 + 0.06 * sin((id + 0.5) / NP * k1 * TAU) + 0.03 * sin((id + 0.5) / NP * k2 * TAU + 1.3);
                float ty = base - v + 0.04;
                float2 tp = float2(tx - U.x * th * 0.5, ty);
                float tyu = dot(tp, U), txu = dot(tp, W);
                float hw = (th - tyu) * 0.45;
                float tree = max(abs(txu) - hw - 0.03, max(max(-tyu, -ty - 0.1), tyu - th));
                // its shadow falls on the snow away from the light
                float shd = sdEllipse(float2(tx + L.x * 0.45, v - base - 0.08), float2(0.36, 0.07));
                c = over(c, float3(0.02, 0.04, 0.1), fill(shd - 0.05) * sn * has * 0.45);
                c = over(c, float3(0.01, 0.03, 0.04), fill(tree - 0.07) * has * 0.9);
                float u = clamp(txu / max(hw, 0.02), -1.0, 1.0);
                float3 tn = normalize(float3(u * 0.85, 0.45, sqrt(max(1.0 - u * u, 0.0))));
                float2 lr = float2(L.x, -L.y);
                float3 tL = float3(dot(lr, W), dot(lr, U), L.z);
                float td = max(dot(tn, tL), 0.0);
                float3 pine = float3(0.05, 0.2, 0.15) * (0.35 + 1.3 * td);
                float tier = fract(tyu / th * 3.0);
                float cap = smoothstep(0.78, 0.9, tier) * smoothstep(0.3, 0.9, td) * 0.8;
                pine = mix(pine, float3(0.82, 0.88, 0.98) * (0.55 + 0.6 * td), cap);
                pine += float3(0.3, 0.95, 0.55) * pow(1.0 - tn.z, 2.0) * fold * 0.35 * step(0.0, -u * tL.x + 0.2);
                c = over(c, pine, fill(tree) * has);
                return c;
            }
            """;

    // Aurora: a still night over snowy hills. Curtains of green light fold slowly across the top,
    // the stars are faint, and dark pines stand on the far ridge.
    static final String AURORA_CHAT = """
            float auHill(float x, float y0, float a, float f, float ph) { return y0 + a * sin(x * f + ph) + a * 0.4 * sin(x * f * 2.7 + ph * 1.7); }
            float auSlope(float x, float a, float f, float ph) { return a * f * cos(x * f + ph) + a * 0.4 * f * 2.7 * cos(x * f * 2.7 + ph * 1.7); }
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.02, 0.04, 0.11), float3(0.07, 0.14, 0.23), smoothstep(0.0, 0.8, y));
                // Stars, fixed; a few twinkle.
                float2 g = uv * 30.0;
                float2 gi = floor(g);
                float h = hash2(gi);
                float2 sp = float2(hash2(gi + 3.1), hash2(gi + 7.7)) * 0.7 + 0.15;
                float tw = 0.6 + 0.4 * sin(t * TAU / 10.0 + h * 50.0);
                c += fillp((length(fract(g) - sp) - 0.05) / 30.0, 1.0) * step(0.86, h) * (1.0 - y) * 0.6 * tw;
                // Two curtains: a sharp wavy foot with a violet fringe, green rays, red-violet tops.
                float glow = 0.0;
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float ph = t * TAU / (fi == 0.0 ? 60.0 : 40.0);
                    float y0 = H * (0.2 + fi * 0.09) + 0.05 * sin(uv.x * (3.0 + fi) + sin(ph) * 1.5 + fi * 2.0) + 0.025 * sin(uv.x * 8.0 - ph);
                    float hh = y0 - uv.y;
                    float ry = vnoise(float2(uv.x * 26.0 + sin(ph + uv.x * 3.0) * 2.0, fi * 5.0 + sin(t * TAU / 120.0) * 2.0));
                    float k = smoothstep(-0.006, 0.01, hh) * exp(-max(hh, 0.0) * (7.0 + fi * 3.0)) * (0.45 + 0.75 * ry);
                    k *= 0.6 + 0.4 * sin(uv.x * 2.5 - ph * (fi == 0.0 ? 1.0 : -1.0));
                    float3 ac = mix(float3(0.45, 0.4, 0.9), float3(0.35, 0.95, 0.6), smoothstep(0.0, 0.012, hh));
                    ac = mix(ac, float3(0.78, 0.4, 0.6), smoothstep(0.04, 0.16, hh));
                    c += ac * k * (0.75 - fi * 0.25);
                    glow += (0.6 + 0.4 * sin(uv.x * 2.5 - ph * (fi == 0.0 ? 1.0 : -1.0))) * (0.75 - fi * 0.25);
                }
                float3 green = float3(0.3, 0.95, 0.55);
                float2 Lm = normalize(float2(-0.55, -0.83));
                // Far ridge with pines, lost in haze.
                float r1 = auHill(uv.x, H * 0.8, 0.03, 4.0, 0.6);
                float s1 = auSlope(uv.x, 0.03, 4.0, 0.6);
                float ti = floor(uv.x * 40.0);
                float tx = fract(uv.x * 40.0) - 0.5;
                float th = (0.02 + 0.025 * hash(ti)) * step(0.3, hash(ti * 3.3));
                float tree = (r1 - uv.y) - th * (1.0 - abs(tx) * 2.0);
                float3 haze = float3(0.2, 0.3, 0.38);
                float d1 = clamp(0.5 + dot(normalize(float2(-s1, -1.0)), Lm) * 0.5, 0.0, 1.0);
                float3 snow1 = mix(float3(0.42, 0.52, 0.64), float3(0.68, 0.76, 0.86), d1) + green * glow * 0.12;
                snow1 = mix(snow1, haze, 0.35 + 0.3 * smoothstep(r1 + 0.1, r1, uv.y));
                c = mix(c, mix(float3(0.05, 0.11, 0.14), haze, 0.3), fillp(tree, 1.5) * step(uv.y, r1));
                c = mix(c, snow1, fillp(r1 - uv.y, 1.5));
                // Near hill: slope-lit snow, green bounce from the sky on the crest, blue in the hollows.
                float r2 = auHill(uv.x, H * 0.9, 0.045, 2.6, 2.0);
                float s2 = auSlope(uv.x, 0.045, 2.6, 2.0);
                float dep = uv.y - r2;
                float2 n2 = normalize(float2(-s2, -1.0 + dep * 3.0));
                float dif = clamp(dot(n2, Lm), 0.0, 1.0);
                float3 snow2 = mix(float3(0.45, 0.55, 0.72), float3(0.86, 0.92, 0.98), dif);
                snow2 += green * glow * 0.22 * exp(-dep * 18.0);
                snow2 = mix(snow2, snow2 * float3(0.7, 0.8, 0.95), smoothstep(0.0, 0.25, dep));
                float gl = hash2(floor(uv * 160.0) + floor(t / 3.0 - 40.0 * floor(t / 120.0)));
                snow2 += step(0.997, gl) * 0.5 * exp(-dep * 6.0);
                // Pines on the near hill, shaded round, their shadows on the snow away from the light.
                float pi = floor(uv.x * 9.0);
                float px = fract(uv.x * 9.0) - 0.5 + (hash(pi) - 0.5) * 0.3;
                float has = step(0.4, hash(pi * 5.7));
                float pb = auHill((pi + 0.5) / 9.0, H * 0.9, 0.045, 2.6, 2.0) + 0.006;
                float ph2 = (0.12 + 0.08 * hash(pi * 2.1)) * 9.0;
                float py = (pb - uv.y) * 9.0;
                float hw = (ph2 - py) * 0.34 * (1.0 - 0.4 * fract(py / ph2 * 3.0));
                float pine = max(abs(px) - hw, max(-py, py - ph2)) / 9.0;
                float shd = sdEllipse(float2(px - 0.25, py + 0.02), float2(0.28, 0.06)) / 9.0;
                snow2 = mix(snow2, snow2 * float3(0.6, 0.66, 0.85), fillp(shd, 4.0) * has * 0.7);
                c = mix(c, snow2, fillp(r2 - uv.y, 2.0));
                float u = clamp(px / max(hw, 0.01), -1.0, 1.0);
                float3 pc = mix(float3(0.1, 0.24, 0.2), float3(0.02, 0.07, 0.07), u * 0.5 + 0.5);
                pc += green * glow * 0.12 * smoothstep(0.0, 1.0, py / ph2);
                pc = mix(pc, float3(0.75, 0.82, 0.92), smoothstep(0.75, 0.85, fract(py / ph2 * 3.0)) * step(u, 0.2) * 0.7);
                c = mix(c, float3(0.02, 0.04, 0.05), fillp(pine - 0.0015, 1.5) * has);
                c = mix(c, pc, fillp(pine, 1.5) * has);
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
                // Key light from the top left of the screen, in the band's frame (x along, y outwards).
                float2 nr = p / max(length(p), 1.0), tg = float2(-nr.y, nr.x), Ls = normalize(float2(-0.55, -0.83));
                float3 L = normalize(float3(dot(Ls, tg), dot(Ls, nr), 0.75));
                c = over(c, float3(0.35, 0.08, 0.1), fill(abs(v) - 0.62) * 0.9);
                // ECG paper with a slight curl, lit, with a fibre texture.
                float3 pn = normalize(float3(0.0, v * 0.9, 1.0));
                float pd = max(dot(pn, L), 0.0);
                float fib = vnoise(float2(a * ringLen() * 3.0, v * 5.0));
                float3 paper = float3(0.99, 0.92, 0.9) * (0.74 + 0.3 * pd) * (0.96 + 0.06 * fib);
                c = over(c, paper, b);
                float gid;
                float2 g = cells(p, fit(1.0), 0.0, gid);
                float grid = min(abs(g.x), abs(v)) - 0.035;
                c = over(c, float3(0.93, 0.55, 0.55), fill(grid) * b * (mod(gid, 5.0) < 0.5 ? 0.6 : 0.32));
                // The trace: one PQRST per cell, the pen laps every 3 s; raised glowing ink, freshest at the pen.
                float n = fit(8.0);
                float id;
                float2 s = cells(p, n, 0.0, id);
                float Lc = ringLen() / n;
                float x = s.x / Lc + 0.5;
                float d = abs(v - (0.15 - hbWave(x)));
                d = (x > 0.38 && x < 0.56) ? 1e3 : d;
                float2 sq = float2(s.x, v);
                float2 q0 = hbPt(0.38, 0.0, Lc), q1 = hbPt(0.415, -0.18, Lc), q2 = hbPt(0.45, 1.1, Lc), q3 = hbPt(0.49, -0.36, Lc), q4 = hbPt(0.56, 0.0, Lc);
                d = min(d, min(min(sdSeg(sq, q0, q1), sdSeg(sq, q1, q2)), min(sdSeg(sq, q2, q3), sdSeg(sq, q3, q4))));
                float pos = uT / 3.0;
                float back = fract(pos - a) * ringLen();
                float fresh = mix(0.5, 1.0, exp(-back / (ringLen() * 0.4))) * smoothstep(0.0, 1.5, back);
                float hot = exp(-back / 4.0) * smoothstep(0.0, 1.0, back);
                c = over(c, float3(1.0), fill(d - 0.26) * (1.0 - b) * 0.85 * fresh);
                c = over(c, float3(0.95, 0.2, 0.25), exp(-d * 4.0) * (0.12 + 0.45 * hot) * fresh);
                c = over(c, float3(0.0), fill(d - 0.15) * b * 0.1);
                float tt = clamp(d / 0.16, 0.0, 1.0);
                float3 ink = mix(float3(0.78, 0.06, 0.12), float3(0.42, 0.02, 0.06), tt) + float3(1.0, 0.85, 0.85) * pow(1.0 - tt, 4.0) * (0.25 + 0.5 * hot);
                c = over(c, ink, fill(d - 0.16) * fresh);
                // Pen dot.
                float2 pq = at(p, pos);
                float pf = hbWave(fract(pos * n));
                float pl = length(pq - float2(0.0, 0.15 - pf));
                c = over(c, float3(1.0, 0.35, 0.35), exp(-pl * 2.5) * 0.35);
                c = over(c, mix(float3(1.0, 0.75, 0.75), float3(0.62, 0.04, 0.1), clamp(pl / 0.22, 0.0, 1.0)), fill(pl - 0.22));
                // The heart at 12 o'clock: a glossy pillow, lub-dub when the pen passes.
                float2 hq = at(p, 0.0);
                if (abs(hq.x) > 3.4 || hq.y < -2.1 || hq.y > 1.2) return c;
                float ph = fract(uT / 3.0);
                float sc = 2.3 * (1.0 + 0.14 * exp(-ph * 12.0) + 0.09 * exp(-abs(ph - 0.16) * 18.0));
                hq = (hq - float2(0.0, -1.75)) / sc;
                float hu = hbHeart(hq);
                float hd = hu * sc;
                // soft shadow on the paper, down and right
                float hs = hbHeart(hq - float2(0.09, -0.1)) * sc;
                c = over(c, float3(0.3, 0.05, 0.08), smoothstep(0.35, -0.2, hs) * b * 0.35);
                c = over(c, float3(0.2, 0.02, 0.05), fill(hd - 0.12));
                float2 gr = float2(hbHeart(hq + float2(0.01, 0.0)) - hbHeart(hq - float2(0.01, 0.0)), hbHeart(hq + float2(0.0, 0.01)) - hbHeart(hq - float2(0.0, 0.01)));
                gr = gr / max(length(gr), 1e-4);
                float t1 = clamp(-hu / 0.24, 0.0, 1.0);
                float hg = sqrt(max(1.0 - (1.0 - t1) * (1.0 - t1), 0.0));
                float3 hn = normalize(float3(gr * (1.0 - t1) / max(hg, 0.12) * 0.8 + (hq - float2(0.0, 0.6)) * 0.45, 1.0));
                float3 HL = normalize(float3(-0.55, 0.83, 0.8));
                float dif = max(dot(hn, HL), 0.0);
                float3 red = mix(float3(0.8, 0.08, 0.11), float3(0.95, 0.22, 0.22), clamp(0.5 + hq.y * 0.4, 0.0, 1.0));
                float3 col = red * (0.35 + 0.8 * (dif * 0.8 + 0.2));
                col += float3(1.0, 0.95, 0.92) * pow(max(dot(hn, normalize(HL + float3(0.0, 0.0, 1.0))), 0.0), 40.0) * 0.8;
                float3 rf = float3(0.0, 0.0, -1.0) + 2.0 * hn.z * hn;
                col += float3(1.0, 0.93, 0.93) * fill((sdBox(rf.xy - float2(-0.32, 0.36), float2(0.13, 0.09)) - 0.02) * 6.0) * 0.55;
                col += float3(1.0, 0.5, 0.45) * pow(1.0 - hn.z, 3.0) * 0.35 * clamp(hn.x - hn.y + 0.3, 0.0, 1.0);
                c = over(c, clamp(col, 0.0, 1.0), fill(hd));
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
                // A deep wine-red room: the back wall above, a glossy floor below the horizon.
                float hz = H * 0.78;
                float3 c = mix(float3(0.42, 0.11, 0.18), float3(0.26, 0.06, 0.12), y);
                float n = fbm(uv * 2.0 + float2(sin(t * TAU / 60.0), cos(t * TAU / 60.0)) * 0.25);
                c += (n - 0.5) * float3(0.08, 0.03, 0.04);
                float2 o = float2(0.5, H * 0.86);
                float ph = fract(t / 4.0);
                float pu = exp(-ph * 14.0) + 0.6 * exp(-abs(ph - 0.12) * 20.0);
                // the heart's warm light on the wall behind it, breathing with the beat
                c += float3(0.35, 0.08, 0.1) * exp(-length((uv - o) * float2(1.0, 1.4)) * 3.0) * (0.55 + 0.25 * pu);
                float fl = smoothstep(hz - 0.01, hz + 0.01, uv.y);
                float dz = max(uv.y - hz, 0.001);
                float3 floorc = mix(float3(0.3, 0.07, 0.12), float3(0.2, 0.04, 0.08), smoothstep(hz, H, uv.y));
                // Pulse ripples spreading on the floor, in perspective: one leaves with every third beat.
                float2 fq = float2((uv.x - o.x) / (0.25 + dz * 2.5), (uv.y - o.y - 0.09) / (0.25 + dz * 2.5) * 3.2);
                for (int i = 0; i < 3; i++) {
                    float k = fract(t / 12.0 + float(i) / 3.0);
                    float r = 0.12 + k * 1.6;
                    float rg = abs(length(fq) - r) - 0.01 - k * 0.04;
                    floorc += exp(-max(rg, 0.0) * (40.0 - k * 25.0)) * (1.0 - k) * (1.0 - k) * float3(0.4, 0.12, 0.13);
                }
                c = mix(c, floorc, fl);
                // The heart, modelled as a glossy pillow and lit from the top left, beating lub-dub every 4 s.
                float sc = 0.16 * (1.0 + 0.06 * exp(-ph * 14.0) + 0.04 * exp(-abs(ph - 0.12) * 20.0));
                float2 hq = (float2(uv.x - o.x, o.y - uv.y) + float2(0.0, sc * 0.55)) / sc;
                // its contact shadow on the floor and the soft cast shadow to the right
                float2 sq = float2((uv.x - o.x - 0.04) / 0.16, (uv.y - (o.y + sc * 0.55)) / 0.025);
                c = mix(c, c * 0.45, exp(-dot(sq, sq)) * 0.8);
                float hu = hcHeart(hq);
                float hd = hu * sc;
                float2 gr = float2(hcHeart(hq + float2(0.01, 0.0)) - hcHeart(hq - float2(0.01, 0.0)), hcHeart(hq + float2(0.0, 0.01)) - hcHeart(hq - float2(0.0, 0.01)));
                gr = gr / max(length(gr), 1e-4);
                float t1 = clamp(-hu / 0.24, 0.0, 1.0);
                float hg = sqrt(max(1.0 - (1.0 - t1) * (1.0 - t1), 0.0));
                float3 hn = normalize(float3(gr * (1.0 - t1) / max(hg, 0.12) * 0.8 + (hq - float2(0.0, 0.6)) * 0.45, 1.0));
                float3 L = normalize(float3(-0.55, 0.83, 0.8));
                float dif = max(dot(hn, L), 0.0);
                float3 red = mix(float3(0.72, 0.08, 0.14), float3(0.9, 0.22, 0.26), clamp(0.5 + hq.y * 0.4, 0.0, 1.0));
                float3 hc = red * (0.3 + 0.85 * dif);
                hc += float3(1.0, 0.92, 0.9) * pow(max(dot(hn, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 36.0) * 0.7;
                hc += float3(1.0, 0.45, 0.45) * pow(1.0 - hn.z, 3.0) * 0.4 * clamp(hn.x - hn.y + 0.3, 0.0, 1.0);
                hc *= 1.0 + 0.15 * pu;
                c = mix(c, float3(0.16, 0.02, 0.05), fillp(hd - 0.003, 1.5));
                c = mix(c, hc, fillp(hd, 1.5));
                // A faint ECG trace along the top, drawn by a sweep every 12 s.
                float Lw = 0.5;
                float x = fract(uv.x / Lw);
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
            // Ellipsoid normal at q (radii r), z towards the viewer.
            float3 cmN(float2 q, float2 r) {
                float2 e = q / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                // Night sky band shaded as a glassy tube, lit from the top left of the screen.
                float2 Ls2 = float2(-0.55, -0.83);
                float s = clamp(v / 0.55, -1.0, 1.0);
                float2 dir = p / max(length(p), 1.0);
                float3 tn = normalize(float3(dir * s, sqrt(max(1.0 - s * s, 0.0)) + 0.05));
                float3 Ls = normalize(float3(Ls2, 0.8));
                float tdif = max(dot(tn, Ls), 0.0);
                float tsp = pow(max(dot(tn, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 22.0);
                c = over(c, float3(0.02, 0.025, 0.07), fill(abs(v) - 0.64) * 0.92);
                float3 sky = mix(float3(0.03, 0.04, 0.12), float3(0.1, 0.15, 0.34), clamp(0.55 + 0.45 * s, 0.0, 1.0));
                float neb = 0.5 + 0.5 * sin(a * TAU * 5.0 + 1.7 * sin(a * TAU * 3.0) + v * 2.0 - uT * TAU / 24.0);
                sky += float3(0.14, 0.08, 0.22) * neb * neb * (1.0 - abs(s)) * 0.6;
                sky = sky * (0.55 + 0.75 * tdif) + float3(0.75, 0.85, 1.0) * tsp * 0.35;
                // Two layers of stars: a far fine one and a near one that twinkles.
                float id;
                float2 g1 = cells(p, fit(0.9), 0.0, id);
                float2 o1 = float2((hash(id) - 0.5) * 0.5, (hash(id * 1.7 + 3.0) - 0.5) * 0.7);
                sky += float3(0.8, 0.85, 1.0) * fill(length(g1 - o1) - 0.035) * step(0.5, hash(id * 5.1)) * 0.6;
                float2 g2 = cells(p, fit(2.3), 0.0, id);
                float2 o2 = float2((hash(id * 2.3) - 0.5) * 1.2, (hash(id * 3.1 + 1.0) - 0.5) * 0.5);
                float tw = 0.5 + 0.5 * sin(uT * TAU / 3.0 + hash(id) * 40.0);
                float2 sd = abs(g2 - o2);
                float star = fill(length(sd) - 0.07) + fill(min(sd.x * 0.12 + sd.y, sd.y * 0.12 + sd.x) - 0.025) * tw;
                sky += float3(1.0, 0.95, 0.85) * star * (0.5 + 0.5 * tw);
                c = over(c, clamp(sky, 0.0, 1.0), b);
                // Tails behind the head (one lap every 6 s): wide warm dust curving in, straight blue ion.
                float pos = uT / 6.0;
                float back = fract(pos - a) * ringLen();
                float fade = clamp(1.0 - back / (ringLen() * 0.55), 0.0, 1.0);
                float dv = -0.25 - min(back * 0.03, 0.5);
                float dw = 0.32 + back * 0.022;
                float dust = (1.0 - smoothstep(dw * 0.25, dw, abs(v - dv))) * fade * fade * mix(uDark > 0.5 ? 0.7 : 0.3, 1.0, b);
                c = over(c, float3(1.0, 0.72, 0.32), dust * 0.9);
                float iw = 0.18 + back * 0.008;
                float str = 0.75 + 0.25 * sin(back * 1.7 - uT * TAU);
                float ion = (1.0 - smoothstep(iw * 0.2, iw, abs(v - 0.05 + 0.25 * exp(-back * 0.5)))) * fade * str;
                c = over(c, float3(0.62, 0.84, 1.0), ion * 0.92);
                // Head frame: x forward, y towards the photo, strokes; key light rotated into it.
                float2 q = at(p, pos);
                q.y = -q.y;
                q -= float2(0.0, 0.5);
                if (abs(q.x) > 4.0 || abs(q.y) > 2.4) return c;
                float gg = pos * TAU;
                float2 tg = float2(cos(gg), sin(gg)), nr = float2(sin(gg), -cos(gg));
                float3 L = normalize(float3(dot(Ls2, tg), -dot(Ls2, nr), 0.75));
                // Sparks shed by the head, drifting back and fading.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float f = fract(uT / 1.5 + fi / 5.0);
                    float2 sp = float2(-0.5 - f * 3.2, (hash(fi * 7.3 + mod(floor(uT / 1.5 + fi / 5.0), 16.0)) - 0.5) * 1.1 * f);
                    c = over(c, float3(1.0, 0.9, 0.7), fill(length(q - sp) - 0.07 * (1.0 - f)) * (1.0 - f));
                }
                // Coma: a soft glow round the head, brightest towards the front.
                float r = length(q);
                float edge = clamp((1.1 - v) / 0.45, 0.0, 1.0);
                float3 coma = uDark > 0.5 ? float3(0.78, 0.9, 1.0) : float3(0.4, 0.62, 1.0);
                c = over(c, coma, exp(-r * r * 1.5) * 0.7 * edge);
                // Jets from the sunward side, turning with the nucleus.
                float spin = uT * TAU / 6.0;
                float an = atan(q.y, q.x);
                float jet = exp(-pow((an - 0.35 * sin(spin)) / 0.13, 2.0)) + exp(-pow((an + 0.6 + 0.3 * cos(spin)) / 0.11, 2.0));
                c = over(c, mix(coma, float3(1.0), 0.4), clamp(jet * exp(-r * 1.1) * smoothstep(0.4, 0.6, r), 0.0, 1.0) * 0.75 * edge);
                // Soft contact shadow cast on the band away from the light.
                c = over(c, float3(0.0, 0.0, 0.03), fill(sdEllipse(q - float2(-L.x * 0.35, -0.35 - L.y * 0.2), float2(0.75, 0.32)) - 0.18) * b * 0.4);
                // Nucleus: a lumpy rock of dirty ice, spinning, lit with a sharp glint and a blue rim.
                float2 qq = rot(q, -spin);
                float aq = atan(qq.y, qq.x);
                float nd = sdEllipse(qq, float2(0.55, 0.45)) + 0.035 * sin(aq * 3.0 + 1.0) + 0.025 * sin(aq * 7.0);
                c = over(c, float3(0.03, 0.04, 0.09), fill(nd - 0.11) * 0.9);
                float3 n = cmN(qq, float2(0.55, 0.45));
                n.xy += 0.22 * float2(sin(qq.x * 9.0 + qq.y * 4.0), cos(qq.y * 8.0 - qq.x * 5.0));
                n = normalize(float3(rot(n.xy, spin), n.z));
                float rough = vnoise(qq * 3.2 + 4.0);
                float3 alb = mix(float3(0.36, 0.35, 0.4), float3(0.86, 0.93, 1.0), smoothstep(0.25, 0.55, rough));
                float dif = max(dot(n, L), 0.0);
                float sp2 = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 30.0);
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                float3 col = alb * (0.22 + 0.9 * (dif * 0.8 + 0.2)) + float3(1.0, 1.0, 0.95) * sp2 * 0.8 + float3(0.5, 0.78, 1.0) * rim * 0.55;
                c = over(c, clamp(col, 0.0, 1.0), fill(nd));
                // The coma's inner glow sits over the rock.
                c = over(c, float3(0.9, 0.96, 1.0), exp(-r * r * 4.0) * 0.18);
                return c;
            }
            """;

    // Comet: a clear night above dark hills. A great comet hangs in the top corner with its two
    // tails, the stars twinkle slowly, and every 30 s a meteor streaks past.
    static final String COMET_CHAT = """
            float cmHill(float x, float H, float base, float amp, float f, float ph) {
                return H * base + amp * sin(x * f + ph) + amp * 0.3 * sin(x * f * 3.1 + ph * 2.0);
            }
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.03, 0.045, 0.13), float3(0.08, 0.11, 0.24), y);
                // Horizon haze: a cool glow low in the sky, warm at the very bottom.
                c += float3(0.1, 0.14, 0.26) * smoothstep(0.55, 0.88, y) + float3(0.12, 0.07, 0.05) * smoothstep(0.8, 0.95, y);
                // Faint milky band of dust crossing the sky.
                float mb = abs(uv.y - H * 0.45 + (uv.x - 0.5) * 0.9);
                c += float3(0.08, 0.08, 0.14) * exp(-min(mb * mb * 30.0, 12.0)) * (0.6 + 0.6 * fbm(uv * float2(6.0, 4.0)));
                // Stars, twinkling slowly.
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
                ion *= 0.7 + 0.3 * vnoise(float2(al * 14.0 - t * TAU / 120.0 * 3.0, pe * 40.0));
                float pe2 = pe + al * al * 0.45;
                float s2 = 0.005 + max(al, 0.0) * 0.16;
                float dust = exp(-pe2 * pe2 / (s2 * s2)) * exp(-al * 3.2) * fwd;
                c += float3(0.55, 0.78, 1.0) * ion * 0.6 + float3(1.0, 0.8, 0.5) * dust * 0.45;
                // Coma and a lit nucleus: a small ball, bright on the side facing the sun (down right).
                float r2 = dot(d, d);
                c += float3(0.8, 0.9, 1.0) * (exp(-r2 / 0.0005) * 0.55 + exp(-r2 / 0.004) * 0.12);
                float2 e = d / 0.008;
                e /= max(1.0, length(e));
                float3 nn = float3(e, sqrt(max(1.0 - dot(e, e), 0.0)));
                float lit = max(dot(nn, normalize(float3(0.6, 0.5, 0.6))), 0.0);
                c = mix(c, float3(0.75, 0.88, 1.0) * (0.45 + 0.7 * lit) + pow(lit, 20.0) * 0.4, fillp(length(d) - 0.008, 1.5));
                // A meteor every 30 s, over in about a second.
                float k = fract(t / 30.0) * 30.0;
                float m = clamp(k / 1.1, 0.0, 1.0);
                float2 md = normalize(float2(0.8, 0.45));
                float2 mh = float2(0.12, H * 0.32) + md * m * 0.45;
                float ms = sdSeg(uv, mh, mh - md * 0.12);
                float along = clamp(dot(uv - mh, -md) / 0.12, 0.0, 1.0);
                c += fillp(ms - 0.0015 * (1.0 - along), 1.5) * (1.0 - along) * step(k, 1.1) * sin(m * PI) * 0.9;
                // Hills in three layers, far ones hazy; crests facing the comet catch its cold light.
                float3 haze = float3(0.13, 0.16, 0.28);
                float hf = cmHill(uv.x, H, 0.8, 0.035, 4.0, 2.0);
                c = mix(c, mix(float3(0.07, 0.08, 0.15), haze, 0.55), fillp(hf - uv.y, 1.5));
                c += float3(0.35, 0.45, 0.7) * fillp(abs(uv.y - hf) - 0.0015, 3.0) * 0.18;
                float h1 = cmHill(uv.x, H, 0.86, 0.05, 3.0, 1.0);
                float s1d = 0.15 * cos(uv.x * 3.0 + 1.0) + 0.09 * cos(uv.x * 9.3 + 2.0);
                float rim1 = clamp(s1d * 4.0 + 0.4, 0.0, 1.0) * smoothstep(0.02, 0.0, uv.y - h1);
                float3 hc1 = mix(float3(0.05, 0.06, 0.11), haze, 0.25) + float3(0.35, 0.5, 0.85) * rim1 * 1.1;
                hc1 *= 1.0 - 0.35 * smoothstep(0.0, 0.08, uv.y - h1);
                c = mix(c, hc1, fillp(h1 - uv.y, 1.5));
                float h2 = cmHill(uv.x, H, 0.93, 0.04, 2.2, 3.0);
                float s2d = 0.088 * cos(uv.x * 2.2 + 3.0);
                float rim2 = clamp(s2d * 6.0 + 0.3, 0.0, 1.0) * smoothstep(0.014, 0.0, uv.y - h2);
                float3 hc2 = float3(0.025, 0.03, 0.06) * (1.0 - 0.4 * smoothstep(0.0, 0.1, uv.y - h2)) + float3(0.35, 0.5, 0.85) * rim2 * 1.0;
                // A few dark pines on the near hill.
                float px = fract(uv.x * 11.0) - 0.5;
                float pid = floor(uv.x * 11.0);
                float pt = 0.05 + 0.05 * hash(pid);
                float py = (h2 + 0.006 - uv.y) / pt;
                float pine = step(0.25, hash(pid * 3.3)) * step(0.0, py) * step(py, 1.0) * step(abs(px) / 11.0, 0.022 * (1.0 - py) + 0.002);
                c = mix(c, hc2, max(fillp(h2 - uv.y, 1.5), pine));
                return c;
            }
            """;

    // Thread: the ring is a strip of denim; a steel needle sews round it every 12 s, leaving a
    // running stitch behind it. Each lap it sews in the other colour over the last one (mustard
    // topstitch, then red), so the ring is always stitched and the needle is always working.
    static final String THREAD_RING = """
            // The needle's distance in its own frame q (x towards the point, y across), strokes.
            float thNd(float2 q) { return sdSeg(q, float2(-1.25, 0.0), float2(1.7, 0.0)) - 0.2 * clamp((1.75 - q.x) / 1.4, 0.05, 1.0); }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                // Key light from the top left of the screen, in the band frame (x along, y outwards).
                float2 Ls2 = float2(-0.55, -0.83);
                float g = a * TAU;
                float2 tg = float2(cos(g), sin(g)), no = float2(sin(g), -cos(g));
                float3 Lb = normalize(float3(dot(Ls2, tg), dot(Ls2, no), 0.8));
                c = over(c, float3(0.05, 0.06, 0.1), fill(abs(v) - 0.64) * 0.92);
                // Denim: a padded strip, indigo twill ribs in relief, white weft flecks, worn lighter on top.
                float k = fit(0.45);
                float rib = (a * k + v * 0.45) * TAU;
                float s = clamp(v / 0.55, -1.0, 1.0);
                float3 dn = normalize(float3(0.3 * cos(rib), s + 0.15 * cos(rib), sqrt(max(1.0 - s * s, 0.0)) + 0.1));
                float dd = max(dot(dn, Lb), 0.0);
                float wear = 0.5 + 0.5 * sin(a * TAU * 3.0 + 1.0);
                float3 den = mix(float3(0.13, 0.2, 0.36), float3(0.26, 0.38, 0.58), wear * 0.5 + 0.25);
                den += float3(0.5, 0.55, 0.6) * step(0.86, hash2(floor(float2(a * k * 3.0, v * 6.0)))) * 0.08;
                den = den * (0.5 + 0.75 * dd) + float3(0.8, 0.85, 1.0) * pow(dd, 12.0) * 0.12;
                c = over(c, den, b);
                // Fold lines near the edges of the strip, like a hem.
                c = over(c, float3(0.04, 0.06, 0.12), fill(abs(abs(v) - 0.4) - 0.03) * b * 0.35);
                // Running stitch: raised thread capsules with their own shadow; each lap re-sews the other colour.
                float pos = uT / 12.0;
                float lap = mod(floor(uT / 12.0), 2.0);
                float3 cA = float3(0.92, 0.66, 0.22), cB = float3(0.85, 0.18, 0.16);
                float n = fit(1.3);
                float id;
                float2 st = cells(p, n, 0.0, id);
                float L = ringLen() / n;
                float done = step((id + 0.5) / n, fract(pos));
                float3 cur = lap == 0.0 ? cA : cB;
                float3 old = lap == 0.0 ? cB : cA;
                float hl = L * 0.26, rad = 0.15;
                float2 sd2 = float2(st.x - clamp(st.x, -hl, hl), v);
                float sdist = length(sd2) - rad;
                float2 sh2 = float2(st.x + Lb.x * 0.12, v + Lb.y * 0.12);
                c = over(c, float3(0.02, 0.03, 0.08), fill(length(float2(sh2.x - clamp(sh2.x, -hl, hl), sh2.y)) - rad - 0.06) * 0.55);
                float2 e = sd2 / rad;
                float3 sn = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.05));
                float sdf = max(dot(sn, Lb), 0.0);
                float twist = 0.88 + 0.12 * sin((st.x * 3.0 - v * 4.0) * TAU);
                float3 tc = mix(old, cur, done) * (0.4 + 0.75 * sdf) * twist + pow(max(dot(sn, normalize(Lb + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.35;
                c = over(c, float3(0.06, 0.04, 0.03), fill(sdist - 0.05) * 0.7);
                c = over(c, clamp(tc, 0.0, 1.0), fill(sdist));
                // Needle frame: x forward, y towards the photo; light turned into it.
                float2 q0 = at(p, pos);
                q0.y = -q0.y;
                if (abs(q0.x) > 4.0 || q0.y > 3.2 || q0.y < -1.6) return c;
                float gg = pos * TAU;
                float2 tq = float2(cos(gg), sin(gg)), nq = float2(sin(gg), -cos(gg));
                float3 Ln = normalize(float3(dot(Ls2, tq), -dot(Ls2, nq), 0.8));
                float ph = fract(pos * floor(n / 2.0));
                float dip = 0.5 - 0.5 * cos(ph * TAU);
                float ang = 0.38 + 0.05 * sin(ph * TAU) + 0.06 * dip;
                float2 nc = float2(0.6, 0.85 - 0.25 * dip);
                float2 q = rot(q0 - nc, ang) / 1.5;
                float2 eyeW = rot(float2(-0.85, 0.0) * 1.5, -ang) + nc;
                // The thread from the eye down into the last stitch.
                float th = sdSeg(q0, eyeW, float2(-L * 0.25, 0.0)) - 0.11;
                c = over(c, float3(0.02, 0.03, 0.08), fill(sdSeg(q0 + Ln.xy * 0.15, eyeW, float2(-L * 0.25, 0.0)) - 0.16) * 0.35);
                c = over(c, float3(0.06, 0.04, 0.03), fill(th - 0.05) * 0.6);
                float ta = clamp((q0.y + 0.3) / 1.2, 0.0, 1.0);
                c = over(c, cur * (0.7 + 0.4 * ta), fill(th));
                // Shadow of the needle on the denim, falling away from the light.
                float2 qs = rot(q0 + Ln.xy * (0.25 + 0.3 * (1.0 - dip)) - nc, ang) / 1.5;
                c = over(c, float3(0.0, 0.02, 0.06), fill(thNd(qs) * 1.5 - 0.12) * 0.45 * b);
                // The point goes under the cloth on the down stroke: hide what is below the band's top.
                float under = smoothstep(0.55, 0.8, dip) * step(q0.y, 0.42) * step(-0.75, q0.y) * step(-0.6, q0.x);
                float nd = thNd(q);
                float eye = sdEllipse(q - float2(-0.85, 0.0), float2(0.26, 0.07));
                float body = max(nd, -eye);
                c = over(c, float3(0.06, 0.06, 0.08), fill(nd * 1.5 - 0.12) * (1.0 - under));
                // Polished steel: a lit cylinder across the needle, a sharp specular line and a cool rim.
                float w = 0.2 * clamp((1.75 - q.x) / 1.4, 0.05, 1.0);
                float cy = clamp(q.y / max(w, 0.02), -1.0, 1.0);
                float3 nn = float3(rot(float2(0.0, cy), -ang), sqrt(max(1.0 - cy * cy, 0.0)));
                float ndl = max(dot(nn, Ln), 0.0);
                float spec = pow(max(dot(nn, normalize(Ln + float3(0.0, 0.0, 1.0))), 0.0), 40.0);
                float3 steel = float3(0.42, 0.45, 0.52) * (0.35 + 0.75 * ndl) + float3(1.0) * spec * 0.9 + float3(0.6, 0.7, 0.85) * pow(1.0 - nn.z, 3.0) * 0.3;
                steel += float3(0.25) * (0.5 + 0.5 * sin(q.x * 3.0 - uT * TAU / 2.0)) * 0.15;
                c = over(c, clamp(steel, 0.0, 1.0), fill(body * 1.5) * (1.0 - under));
                return c;
            }
            """;

    // Thread: close-up of denim. A double row of mustard topstitching runs along the top seam,
    // and at the bottom the fabric feeds slowly past a needle that sews a running stitch.
    static final String THREAD_CHAT = """
            // A raised thread dash: shade across it (y), light from the top left, shadow below right.
            float3 thDash(float3 c, float2 d, float2 hw, float3 col, float e) {
                float sd = sdBox(d, hw - float2(hw.y, 0.0)) - hw.y;
                float sh = sdBox(d - float2(0.0015, 0.002), hw - float2(hw.y, 0.0)) - hw.y;
                c = mix(c, c * 0.55, fillp(sh - 0.001, 3.0 * e) * 0.7);
                float u = clamp(d.y / hw.y, -1.0, 1.0);
                float lit = 0.62 - 0.38 * u + 0.12 * sin((d.x - d.y) * 900.0);
                float3 tc = col * lit + pow(clamp(1.0 - abs(u + 0.45) * 2.5, 0.0, 1.0), 2.0) * 0.3;
                return mix(c, tc, fillp(sd, 1.2 * e));
            }
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float y = uv.y / H;
                // Indigo twill in relief: diagonal ribs lit from the top left, worn mottling, weft flecks.
                float3 c = mix(float3(0.21, 0.31, 0.5), float3(0.14, 0.21, 0.37), y);
                float rib = (uv.x + uv.y) * 260.0;
                c *= 1.0 + 0.07 * cos(rib) + 0.03 * sin(rib * 0.5 + uv.x * 40.0);
                float n = fbm(uv * float2(3.0, 1.5));
                c += (n - 0.5) * float3(0.1, 0.11, 0.12);
                c += float3(0.35, 0.38, 0.42) * step(0.93, hash2(floor(uv * float2(180.0, 140.0)))) * 0.06;
                // Soft light falloff from the top left, a cool depth haze into the far corner.
                c *= 0.85 + 0.25 * (1.0 - clamp(length(uv - float2(0.0, 0.0)) / (H * 0.9), 0.0, 1.0));
                c = mix(c, float3(0.3, 0.36, 0.5), smoothstep(0.6, 1.4, length(uv - float2(1.0, H * 0.55))) * 0.25);
                // Top seam: a raised felled fold, lit on its top face, casting a shadow on the panel below.
                float sy = H * 0.05 + 0.01 * sin(uv.x * 2.0);
                float fu = (uv.y - sy) / 0.05;
                float fold = step(0.0, fu) * step(fu, 1.0);
                c = mix(c, c * (1.05 + 0.3 * cos(fu * PI)), fold);
                c = mix(c, c * 0.5, fillp(abs(uv.y - sy) - 0.002, 4.0));
                c = mix(c, c * 0.55, clamp(1.0 - (fu - 1.0) * 4.0, 0.0, 1.0) * step(1.0, fu) * 0.6);
                // Two rows of mustard topstitching along the fold.
                float cw = 1.0 / 45.0;
                for (int i = 0; i < 2; i++) {
                    float yy = sy + 0.015 + float(i) * 0.02;
                    float2 d = float2((fract(uv.x / cw) - 0.5) * cw, uv.y - yy);
                    c = thDash(c, d, float2(cw * 0.32, 0.0034), float3(0.92, 0.66, 0.24), 1.0);
                }
                // A heart sewn into the corner: a pressed ridge and a red running stitch round it.
                float2 hq = (uv - float2(0.16, H * 0.8)) / 0.13;
                hq.y = -hq.y + 0.55;
                float2 ha = float2(abs(hq.x), hq.y);
                float hd = ha.y + ha.x > 1.0 ? length(ha - float2(0.25, 0.75)) - 0.35355
                        : min(length(ha - float2(0.0, 1.0)), length(ha - 0.5 * max(ha.x + ha.y, 0.0))) * sign(ha.x - ha.y);
                hd *= 0.13;
                c = mix(c, c * 1.12, fillp(hd + 0.004, 8.0) * 0.6);
                c = mix(c, c * 0.6, fillp(abs(hd + 0.001) - 0.0015, 3.0) * 0.6);
                float ha2 = atan(hq.x, hq.y - 0.4);
                float2 hdd = float2((fract(ha2 / TAU * 26.0) - 0.5) * 0.024, hd + 0.008);
                c = thDash(c, hdd, float2(0.0075, 0.003), float3(0.85, 0.2, 0.18), 1.0);
                // Bottom seam: the fabric feeds left one stitch a second past a needle that stays put.
                float by = H * 0.9 + 0.012 * sin(uv.x * 3.0 + 0.5);
                float nx = 0.78;
                float cell = 1.0 / 40.0;
                float sx = uv.x + t * cell;
                float2 d2 = float2((fract(sx / cell) - 0.5) * cell, uv.y - by);
                c = mix(c, c * 0.7, fillp(abs(uv.y - by + 0.012) - 0.0015, 4.0) * 0.5);
                float3 c2 = thDash(c, d2, float2(cell * 0.28, 0.0034), float3(0.86, 0.22, 0.2), 1.0);
                c = mix(c, c2, step(uv.x, nx));
                // The needle bobs once per stitch, polished steel lit from the left, its shadow on the cloth.
                float dip = 0.5 - 0.5 * cos(fract(t) * TAU);
                float2 tip = float2(nx, by + 0.012 - dip * 0.03);
                float2 top = tip - float2(0.0, 0.2);
                float wn = 0.008;
                float nd = sdSeg(uv, tip, top) - wn * clamp((uv.y - top.y) / 0.02 + 0.0, 0.0, 1.0) * clamp((tip.y - uv.y) / 0.03, 0.15, 1.0);
                c = mix(c, c * 0.5, fillp(sdSeg(uv, tip + float2(0.012, 0.004), top + float2(0.012, 0.004)) - 0.005, 10.0) * 0.55);
                c = mix(c, float3(0.86, 0.22, 0.2) * 0.9, fillp(sdSeg(uv, float2(nx - 0.004, by), top + float2(-0.002, 0.03)) - 0.0018, 1.2));
                float cx = clamp((uv.x - nx) / wn, -1.0, 1.0);
                float3 steel = float3(0.42, 0.45, 0.52) * (0.45 + 0.6 * clamp(0.6 - cx * 0.7, 0.0, 1.0)) + pow(clamp(1.0 - abs(cx + 0.4) * 3.0, 0.0, 1.0), 2.0) * 0.6;
                c = mix(c, float3(0.06, 0.06, 0.08), fillp(nd - 0.0015, 1.2));
                c = mix(c, steel, fillp(nd, 1.2) * step(uv.y, by + 0.003));
                c = mix(c, float3(0.06, 0.06, 0.08), fillp(sdEllipse(uv - (top + float2(0.0, 0.02)), float2(0.0018, 0.008)), 1.0));
                return c;
            }
            """;

    // Web: the ring is a spider's orb web: silk spokes run in towards the photo, the spiral threads
    // sag between them and dew drops catch a slowly turning light; a little spider walks round.
    static final String WEB_RING = """
            float3 webN(float2 q, float2 r) {
                float2 e = q / r;
                e /= max(1.0, length(e));
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 webLit(float3 alb, float3 n, float3 L, float sp) {
                float dif = max(dot(n, L), 0.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 36.0) * sp;
                return alb * (0.4 + 0.85 * dif) + float3(1.0, 0.97, 0.9) * s + float3(0.75, 0.82, 0.9) * pow(1.0 - n.z, 3.0) * 0.35;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float lw = max(0.05, 0.55 / uW);
                // Key light from the top left of the screen in the band frame (x along, y outwards).
                float2 Ls2 = float2(-0.55, -0.83);
                float g = a * TAU;
                float2 tg = float2(cos(g), sin(g)), no = float2(sin(g), -cos(g));
                float3 Lb = normalize(float3(dot(Ls2, tg), dot(Ls2, no), 0.8));
                float side = dot(no, Ls2);
                // Band: a dark misty tube, lit on the side facing the light.
                float s = clamp(v / 0.55, -1.0, 1.0);
                float3 tn = normalize(float3(0.0, s, sqrt(max(1.0 - s * s, 0.0)) + 0.05));
                float td = max(dot(tn, Lb), 0.0);
                c = over(c, float3(0.05, 0.06, 0.08), fill(abs(v) - 0.62) * 0.88);
                float3 mist = mix(float3(0.1, 0.12, 0.15), float3(0.2, 0.24, 0.28), 0.5 + 0.5 * sin(a * TAU * 4.0 + uT * TAU / 24.0));
                c = over(c, mist * (0.55 + 0.75 * td) + pow(td, 14.0) * 0.12, b);
                // Silk glints where the moving light crosses it.
                float gp = fract(a - uT / 6.0 + 0.5) - 0.5;
                float gl = exp(-gp * gp * 40.0);
                float3 silk = float3(0.93, 0.95, 0.97) * (0.75 + 0.25 * max(side, 0.0)) + gl * 0.3;
                // Spokes run in over the gap and fade before the photo.
                float n = fit(1.9);
                float id;
                float2 st = cells(p, n, 0.0, id);
                float L = ringLen() / n;
                float spoke = min(abs(st.x + L * 0.5), abs(st.x - L * 0.5)) - lw;
                c = over(c, silk, fill(spoke) * smoothstep(-1.9, -0.8, v) * step(v, 0.6) * 0.85);
                // Capture spiral sags between spokes.
                float u = st.x / (L * 0.5);
                float sag = 0.13 * (1.0 - u * u);
                float sp = min(min(abs(v - 0.52 + sag * 0.5), abs(v - 0.1 + sag)), abs(v + 0.33 + sag));
                float sp2 = abs(v + 0.95 + sag * 1.2);
                c = over(c, float3(0.0, 0.0, 0.02), fill(min(sp, sp2) - lw * 2.5) * 0.25 * b);
                c = over(c, silk, fill(sp - lw) * 0.9);
                c = over(c, silk, fill(sp2 - lw) * 0.45);
                // Dew drops: tiny lenses on the middle thread, dark rim, bright caustic, sharp glint.
                float has = step(0.4, hash(id * 3.7));
                float hx = hash(id) - 0.5;
                float2 dq = float2(st.x - hx * L * 0.6, v - 0.1 + 0.13 * (1.0 - pow(abs(hx) * 1.2, 2.0)));
                float dr = 0.2 + 0.09 * hash(id * 9.1);
                float dd = length(dq) - dr;
                c = over(c, float3(0.0, 0.02, 0.05), fill(length(dq - Lb.xy * 0.06) - dr) * has * 0.4);
                float3 dn = webN(dq, float2(dr));
                float3 dew = mix(float3(0.16, 0.24, 0.3), float3(0.62, 0.74, 0.82), clamp(0.5 - dot(dn.xy, Lb.xy), 0.0, 1.0));
                dew += pow(max(dot(dn, normalize(Lb + float3(0.0, 0.0, 1.0))), 0.0), 50.0) * (1.2 + gl);
                dew += float3(0.9, 0.95, 1.0) * pow(1.0 - dn.z, 4.0) * 0.4;
                c = over(c, float3(0.05, 0.07, 0.1), fill(dd - 0.04) * has * 0.7);
                c = over(c, clamp(dew, 0.0, 1.0), fill(dd) * has);
                // The spider walks round once every 12 s, lit like the band.
                float pos = uT / 12.0;
                float2 q = at(p, pos);
                q.y = -q.y;
                q = (q - float2(0.0, 0.3)) / 1.1;
                if (abs(q.x) > 2.2 || abs(q.y) > 2.0) return c;
                float gg = pos * TAU;
                float2 tq = float2(cos(gg), sin(gg)), nq = float2(sin(gg), -cos(gg));
                float3 Ln = normalize(float3(dot(Ls2, tq), -dot(Ls2, nq), 0.8));
                float ph = fract(uT * 2.0);
                float legs = 1e5, knee = 1e5;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float bx = 0.28 - fi * 0.19;
                    float sw = 0.22 * sin(ph * TAU + fi * 1.6);
                    float2 kn = float2(bx + 0.15 + sw - fi * 0.12, 0.55);
                    float2 ft = float2(bx + 0.35 + sw * 1.6 - fi * 0.3, 0.95);
                    float2 aq = float2(q.x, abs(q.y));
                    legs = min(legs, min(sdSeg(aq, float2(bx, 0.0), kn), sdSeg(aq, kn, ft)));
                    knee = min(knee, length(aq - kn));
                }
                legs -= 0.06;
                float ceph = sdCircle(q - float2(0.32, 0.0), 0.27);
                float abd = sdEllipse(q - float2(-0.3, 0.0), float2(0.5, 0.38));
                float body = smin(ceph, abd, 0.08);
                float d = min(legs, body);
                // Soft shadow on the silk and band, away from the light.
                c = over(c, float3(0.0, 0.0, 0.02), fill(sdEllipse(q + Ln.xy * 0.3 - float2(-0.1, 0.0), float2(0.85, 0.5)) - 0.15) * 0.4);
                float3 rim = uDark > 0.5 ? float3(0.6, 0.62, 0.66) : float3(0.03, 0.03, 0.04);
                c = over(c, rim, fill(d - (uDark > 0.5 ? 0.06 : 0.07)));
                // Legs: dark chitin, lighter at the lifted knees.
                c = over(c, mix(float3(0.24, 0.16, 0.12), float3(0.12, 0.08, 0.07), clamp(knee * 3.0, 0.0, 1.0)), fill(legs));
                // Glossy abdomen with a pale leaf pattern down its back, matt head.
                float2 aq2 = q - float2(-0.3, 0.0);
                float3 an = webN(aq2, float2(0.5, 0.38));
                float leaf = fill((abs(aq2.y) - 0.13 * (0.5 + aq2.x) - 0.02 * sin(aq2.x * 30.0)) * 3.0) * step(-0.42, aq2.x);
                float3 alb = mix(float3(0.24, 0.14, 0.09), float3(0.72, 0.55, 0.36), leaf);
                c = over(c, clamp(webLit(alb, an, Ln, 0.8), 0.0, 1.0), fill(abd));
                float3 cn = webN(q - float2(0.32, 0.0), float2(0.27));
                c = over(c, clamp(webLit(float3(0.19, 0.12, 0.09), cn, Ln, 0.3), 0.0, 1.0), fill(max(ceph, -abd)));
                c = over(c, float3(0.02, 0.01, 0.01), fill(min(length(q - float2(0.5, 0.08)), length(q - float2(0.5, -0.08))) - 0.045));
                return c;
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
                // Misty garden morning: low sun top left, soft green depth, drifting mist and bokeh.
                float3 c = mix(float3(0.66, 0.72, 0.68), float3(0.3, 0.4, 0.34), y);
                float2 sun = float2(-0.1, H * 0.06);
                c += float3(1.0, 0.92, 0.75) * exp(-length(uv - sun) * 2.2) * 0.35;
                float n = fbm(uv * float2(1.6, 2.4) + float2(sin(t * TAU / 120.0), cos(t * TAU / 120.0)) * 0.5);
                c = mix(c, float3(0.88, 0.9, 0.87), smoothstep(0.35, 0.85, n) * 0.35);
                float2 bg = uv * 6.0;
                float2 bi = floor(bg);
                float bh = hash2(bi + 11.0);
                float bk = length(fract(bg) - 0.5 - (float2(hash2(bi), hash2(bi + 4.0)) - 0.5) * 0.4);
                c += float3(0.95, 0.97, 0.85) * smoothstep(0.22, 0.17, bk) * step(0.8, bh) * 0.08 * smoothstep(0.25, 0.45, abs(uv.x - 0.5)) * (1.0 - y);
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
                // Silk catches the sun where it runs across the light: back-lit glints that move round.
                float sl = 0.55 + 0.45 * pow(abs(sin(an - 0.6 + t * TAU / 60.0)), 6.0);
                float lines = min(fillp(spoke - 0.0007, 1.0) * step(r, 0.45), 1.0);
                lines = max(lines, fillp(spi - 0.0006, 1.0) * inWeb);
                c = mix(c, float3(0.97, 0.98, 1.0), lines * (0.45 + 0.45 * sl));
                // Dew drops: little lenses with a dark rim, a caustic below right and a sun glint top left.
                float ri = floor(rp / gap + 0.5);
                float si = floor(an / TAU * N * 2.0);
                float hh = hash2(float2(ri, si));
                float dac = (si + 0.5) / (N * 2.0) * TAU;
                float2 dc = hub + float2(cos(dac), sin(dac)) * (ri * gap - 0.004 * sin(dac * 3.0)) * cos(0.5 * TAU / N) / cos(0.25 * TAU / N);
                float drr = 0.0032 + 0.0022 * hash2(float2(si, ri) + 5.0);
                float2 e = (uv - dc) / drr;
                float has = step(0.66, hh) * step(0.05, r) * step(r, 0.42);
                float gl = pow(0.5 + 0.5 * cos(an - t * TAU / 20.0), 8.0);
                float lens = dot(e, float2(0.6, 0.7));
                float3 dew = mix(float3(0.58, 0.68, 0.68), float3(0.98, 1.0, 1.0), clamp(0.5 + lens * 0.6, 0.0, 1.0));
                dew = mix(float3(0.36, 0.46, 0.48), dew, smoothstep(1.05, 0.8, length(e)));
                c = mix(c, c * 0.7, fillp(length(uv - dc - float2(0.0015, 0.002)) - drr, 2.0) * has * 0.35);
                c = mix(c, dew, fillp(length(uv - dc) - drr, 1.0) * has);
                c = mix(c, float3(1.0), fillp(length(e + float2(0.35, 0.4)) * drr - drr * (0.25 + 0.15 * gl), 1.0) * has * (0.7 + 0.3 * gl));
                // The spider on its line, top left: down and back up once a minute; lit from the sun side.
                float k = 0.5 - 0.5 * cos(t * TAU / 60.0);
                float2 sp = float2(0.16, H * (0.04 + 0.12 * k));
                c = mix(c, float3(0.94, 0.95, 0.95), fillp(abs(uv.x - sp.x) - 0.0006, 1.0) * step(uv.y, sp.y) * 0.75);
                float2 q = uv - sp;
                float legs = 1e5;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float2 aq = float2(abs(q.x), q.y);
                    float2 kn = float2(0.012 + fi * 0.002, -0.006 + fi * 0.006);
                    float2 ft = kn + float2(0.006, 0.008 + fi * 0.002);
                    legs = min(legs, min(sdSeg(aq, float2(0.0, fi * 0.003), kn), sdSeg(aq, kn, ft)));
                }
                float2 ab = q - float2(0.0, 0.011);
                float sd = min(min(legs - 0.0012, sdCircle(q, 0.006)), sdEllipse(ab, float2(0.008, 0.01)));
                c = mix(c, float3(0.1, 0.08, 0.07), fillp(sd, 1.2));
                float2 ae = ab / float2(0.008, 0.01);
                float3 ac = mix(float3(0.16, 0.1, 0.07), float3(0.5, 0.34, 0.22), clamp(0.5 - dot(ae, float2(0.6, 0.5)) * 0.6, 0.0, 1.0));
                ac += smoothstep(0.35, 0.1, length(ae + float2(0.35, 0.4))) * 0.5;
                c = mix(c, ac, fillp(sdEllipse(ab, float2(0.008, 0.01)) + 0.001, 1.0));
                // Grass at the bottom: blades lit on the sun side, darker and hazier further back, dew at the tips.
                c = mix(c, float3(0.24, 0.34, 0.26), smoothstep(H * 0.84, H, uv.y) * 0.5);
                for (int i = 0; i < 9; i++) {
                    float fi = float(i);
                    float bx = 0.03 + fi * 0.12 + 0.05 * hash(fi);
                    float tall = H * (0.08 + 0.1 * hash(fi * 2.7));
                    float hg = (H - uv.y) / tall;
                    float lean = (hash(fi * 5.1) - 0.5) * 2.0;
                    float xo = bx + hg * hg * 0.05 * lean + sin(t * TAU / 30.0 + fi) * 0.006 * hg;
                    float wb = 0.011 * (1.0 - hg) + 0.001;
                    float gd = max(abs(uv.x - xo) - wb, max(hg - 1.0, -hg));
                    float sideL = clamp(0.5 - (uv.x - xo) / max(wb, 0.001) * 0.5, 0.0, 1.0);
                    float far = step(0.5, hash(fi * 8.3));
                    float3 gc = mix(float3(0.16, 0.26, 0.16), float3(0.45, 0.6, 0.36), sideL * (1.0 - hg * 0.3));
                    c = mix(c, mix(gc, float3(0.5, 0.58, 0.52), far * 0.45), fillp(gd, 1.5));
                    float2 tip = float2(bx + 0.05 * lean + sin(t * TAU / 30.0 + fi) * 0.006, H - tall + 0.003);
                    c = mix(c, float3(0.95, 0.98, 1.0), fillp(length(uv - tip) - 0.0028, 1.0) * step(0.4, hash(fi * 3.9)));
                }
                return c;
            }
            """;
}
