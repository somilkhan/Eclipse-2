package io.github.somilkhan.instaeclipse2.ui.seekbar;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesE {

    private ScenesE() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 30: return EMINEM_RING;
            case 31: return NF_RING;
            case 32: return LOGIC_RING;
            case 33: return CORDAE_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 30: return EMINEM_CHAT;
            case 31: return NF_CHAT;
            case 32: return LOGIC_CHAT;
            case 33: return CORDAE_CHAT;
            default: return null;
        }
    }

    // ART-BEGIN
    // Eminem: the ring is a strip of notebook paper (blue rules, red margin) with handwriting
    // filling in. A handheld mic travels round it and the rules shake into a sound wave around it.
    static final String EMINEM_RING = """
            float4 emMic(float4 c, float2 q) {
                // q: x forward, y towards the avatar, strokes. Mic held at an angle, head forward.
                float2 m = rot(q, -0.5);
                float head = sdCircle(m - float2(0.55, 0.0), 0.5);
                float handle = sdSeg(m, float2(0.2, 0.0), float2(-1.25, 0.0)) - (0.2 + 0.07 * clamp(m.x + 0.6, 0.0, 1.0));
                float sil = min(head, handle);
                c = over(c, float3(0.06, 0.06, 0.07), fill(sil - 0.14));
                c = over(c, float3(0.14, 0.14, 0.16), fill(handle));
                c = over(c, float3(0.42, 0.42, 0.46), fill(max(handle, abs(m.y + 0.06) - 0.05)) * 0.6);
                float3 grille = mix(float3(0.5, 0.52, 0.56), float3(0.92, 0.93, 0.95), clamp(0.5 - m.y * 0.9 + (m.x - 0.55) * 0.4, 0.0, 1.0));
                float mesh = step(0.6, fract((m.x + m.y) * 4.0)) * step(0.6, fract((m.x - m.y) * 4.0));
                c = over(c, grille - mesh * 0.18, fill(head));
                c = over(c, float3(0.3, 0.31, 0.34), fill(max(head, abs(m.x - 0.18) - 0.06)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float L = ringLen();
                float pos = uT / 8.0;
                // How far along the ring from the mic, in strokes (- behind, + ahead).
                float dm = (fract(a - pos + 0.5) - 0.5) * L;
                // Sound wave: the rules shake near the mic.
                float amp = exp(-dm * dm / 18.0) * 0.16 * (0.6 + 0.4 * sin(uT * TAU * 2.0));
                float wv = amp * sin(dm * 2.4 - uT * TAU * 2.0);
                c = over(c, float3(0.08, 0.08, 0.1), fill(abs(v) - 0.62) * 0.9);
                float3 paper = mix(float3(0.95, 0.93, 0.86), float3(0.99, 0.98, 0.94), clamp(v + 0.5, 0.0, 1.0));
                c = over(c, paper, b);
                float rl = min(abs(v - wv - 0.22), abs(v - wv + 0.08)) - 0.055;
                c = over(c, float3(0.42, 0.62, 0.86), fill(rl) * b);
                c = over(c, float3(0.86, 0.22, 0.22), fill(abs(v + 0.33) - 0.06) * b);
                // Handwriting: short pencil strokes between the rules, written up to the mic.
                float id;
                float2 s = cells(p, fit(0.55), 0.0, id);
                float wr = hash(id * 1.3);
                float done = step(0.6, -dm) * smoothstep(L * 0.5, L * 0.2, -dm);
                float w1 = abs(s.y - 0.04 - 0.06 * sin(s.x * 9.0 + id)) - 0.035;
                w1 = max(w1, abs(s.x) - 0.22 - 0.06 * wr);
                c = over(c, float3(0.2, 0.2, 0.26), fill(w1) * b * step(0.25, wr) * clamp(done, 0.0, 1.0) * 0.8);
                // The mic, with little sound arcs ahead of it.
                float2 q = at(p, pos);
                q.y = -q.y;
                q = (q - float2(0.0, 0.45)) / 1.7;
                float ar = length(q - float2(0.9, 0.5));
                float arc = min(abs(ar - 0.95), abs(ar - 1.4)) - 0.06;
                float ok = step(0.0, q.x - 0.9) * step(abs(atan(q.y - 0.5, q.x - 0.9)), 0.7);
                float pulse = 0.5 + 0.5 * sin(uT * TAU * 2.0);
                c = over(c, float3(0.06, 0.06, 0.07), fill(arc - 0.08) * ok * pulse * 0.7);
                c = over(c, float3(0.98, 0.97, 0.92), fill(arc) * ok * pulse);
                c = emMic(c, q);
                return c;
            }
            """;

    // Eminem: a dim late-night desk. Warm lamp light from the top, a notebook page on the desk,
    // a few loose pages drifting down slowly in the dark.
    static final String EMINEM_CHAT = """
            float3 emPage(float3 c, float2 q, float sh) {
                float d = sdBox(q, float2(0.11, 0.14));
                c = mix(c, c * 0.55, fillp(sdBox(q - float2(0.008, 0.01), float2(0.11, 0.14)), 14.0) * sh);
                float3 pc = float3(0.86, 0.84, 0.77) * (0.75 + 0.25 * sh);
                float pin = fillp(d, 1.5);
                c = mix(c, pc, pin);
                float rule = fillp(abs(fract(q.y / 0.022) - 0.5) * 0.022 - 0.0012, 1.0) * step(q.y, 0.13) * step(-0.1, q.y);
                c = mix(c, float3(0.45, 0.6, 0.8) * (0.7 + 0.3 * sh), rule * pin * 0.6);
                c = mix(c, float3(0.75, 0.3, 0.28), fillp(abs(q.x + 0.075) - 0.001, 1.0) * pin * 0.6);
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                // Dark room wall, warm lamp cone from the top left.
                float3 c = mix(float3(0.09, 0.08, 0.08), float3(0.05, 0.05, 0.06), uv.y / H);
                float2 lp = uv - float2(0.25, -0.1);
                float cone = smoothstep(0.55, 0.0, abs(lp.x - lp.y * 0.18) / (0.15 + lp.y * 0.35));
                float br = 0.85 + 0.15 * sin(t * TAU / 30.0);
                c += float3(0.2, 0.15, 0.09) * cone * smoothstep(H, 0.0, uv.y) * br;
                // Desk at the bottom with wood grain.
                float dy = H - 0.42;
                float desk = step(dy, uv.y);
                float grain = vnoise(float2(uv.x * 3.0, uv.y * 40.0));
                float3 wood = mix(float3(0.17, 0.11, 0.07), float3(0.24, 0.16, 0.1), grain) * (0.8 + 0.4 * cone);
                c = mix(c, wood, desk);
                c = mix(c, float3(0.3, 0.21, 0.13), fillp(abs(uv.y - dy) - 0.002, 1.5));
                // Notebook on the desk, page with rules and margin.
                float2 nq = rot(uv - float2(0.62, dy + 0.2), 0.12);
                c = emPage(c, nq * float2(0.75, 1.6), 1.0);
                // Pencil next to it.
                float2 pq = rot(uv - float2(0.22, dy + 0.24), -0.4);
                c = mix(c, float3(0.85, 0.65, 0.2), fillp(sdBox(pq, float2(0.09, 0.006)), 1.5));
                c = mix(c, float3(0.15, 0.13, 0.12), fillp(sdBox(pq - float2(0.1, 0.0), float2(0.012, 0.004)), 1.5));
                // Loose pages drifting down, slow, through the dark sides.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float per = i == 0 ? 60.0 : (i == 1 ? 40.0 : 120.0);
                    float k = fract(t / per + hash(fi * 3.3));
                    float x = i == 1 ? 0.88 : (i == 0 ? 0.1 : 0.5);
                    float2 o = float2(x + 0.05 * sin(k * TAU * 2.0 + fi), -0.2 + k * (dy + 0.1));
                    float2 q = rot(uv - o, 0.4 * sin(k * TAU * 2.0 + fi * 2.0));
                    float s = i == 2 ? 0.55 : 0.75;
                    c = emPage(c, q / s, 0.35 + 0.4 * cone);
                }
                return c;
            }
            """;

    // NF: the ring is a piano keyboard (whole octaves) in black and ivory. A run of keys presses
    // down travelling round, and a small rain cloud drifts by and drips on the keys.
    static final String NF_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float L = ringLen();
                float oct = max(1.0, floor(L / (1.3 * 7.0) + 0.5));
                float n = oct * 7.0;
                float id;
                float2 s = cells(p, n, 0.0, id);
                float kw = L / n;
                float note = id - floor(id / 7.0) * 7.0;
                // Run of pressed keys: a phrase travels round once every 6 s.
                float pos = uT / 6.0;
                float dk = fract(id / n - pos + 0.5) - 0.5;
                float pr = smoothstep(-0.09, -0.03, dk) * smoothstep(0.03, 0.0, dk);
                c = over(c, float3(0.03, 0.03, 0.035), fill(abs(v) - 0.64));
                float3 ivory = mix(float3(0.78, 0.77, 0.74), float3(0.96, 0.95, 0.92), clamp(v + 0.5, 0.0, 1.0));
                ivory *= 1.0 - pr * 0.42;
                float wk = max(abs(s.x) - kw * 0.5 + 0.06, abs(v) - 0.5);
                c = over(c, ivory, fill(wk));
                // Black keys on the outer side, after C D F G A (notes 0 1 3 4 5).
                float side = s.x > 0.0 ? 1.0 : -1.0;
                float nb = side > 0.0 ? note : note - 1.0;
                nb = nb < 0.0 ? 6.0 : nb;
                float hasB = (nb == 2.0 || nb == 6.0) ? 0.0 : 1.0;
                float idb = id + 0.5 * side;
                float dkb = fract(idb / n - pos + 0.5) - 0.5;
                float prb = smoothstep(-0.09, -0.03, dkb) * smoothstep(0.03, 0.0, dkb);
                float bx = s.x - kw * 0.5 * side;
                float bk = sdBox(float2(bx, v - 0.12), float2(kw * 0.3, 0.4));
                float3 ebony = mix(float3(0.06, 0.06, 0.07), float3(0.26, 0.26, 0.28), clamp(v - 0.1, 0.0, 1.0) * 0.6 + prb * 0.5);
                c = over(c, float3(0.02), fill(bk - 0.08) * hasB);
                c = over(c, ebony, fill(bk) * hasB);
                // A small rain cloud drifts round in the gap, one lap in 24 s, rain falls onto the keys.
                float2 q = at(p, uT / 24.0 + 0.3);
                q.y = -q.y;
                q = (q - float2(0.0, 1.05)) / 1.5;
                float cl = smin(smin(sdCircle(q - float2(-0.45, 0.0), 0.42), sdCircle(q - float2(0.15, 0.18), 0.55), 0.2), sdCircle(q - float2(0.7, 0.0), 0.38), 0.2);
                cl = max(cl, -q.y - 0.3);
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float k = fract(uT / 1.0 + fi * 0.37);
                    float2 dq = q - float2(-0.5 + fi * 0.55, -0.3 - k * 0.55);
                    float dr = sdSeg(dq, float2(0.0, 0.0), float2(0.0, 0.3)) - 0.07;
                    c = over(c, float3(0.04, 0.05, 0.06), fill(dr - 0.06) * (1.0 - k * 0.5));
                    c = over(c, float3(0.74, 0.8, 0.88), fill(dr) * (1.0 - k * 0.5));
                }
                c = over(c, float3(0.04, 0.04, 0.05), fill(cl - 0.14));
                c = over(c, mix(float3(0.48, 0.49, 0.52), float3(0.78, 0.79, 0.82), clamp(q.y * 0.9 + 0.2, 0.0, 1.0)), fill(cl));
                return c;
            }
            """;

    // NF: a calm rainy night in monochrome. A grand piano stands at the bottom under one soft light,
    // thin rain falls slowly and a puddle on the floor catches the light.
    static final String NF_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float3 c = mix(float3(0.13, 0.135, 0.15), float3(0.06, 0.06, 0.07), uv.y / H);
                // Soft overhead light on the piano.
                float2 lq = uv - float2(0.62, H - 0.4);
                float glow = exp(-dot(lq * float2(1.4, 1.0), lq * float2(1.4, 1.0)) * 9.0);
                c += float3(0.12) * glow;
                // Rain: thin slanted streaks in a few slow layers.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float sc = 26.0 + fi * 14.0;
                    float2 r = float2(uv.x + uv.y * 0.12, uv.y) * sc;
                    float col = floor(r.x);
                    float sp = (4.0 + fi * 2.0) * (1.0 + 0.0 * hash(col));
                    float y = fract(r.y / (sc * 0.08) * 0.08 - t * sp / 12.0 * 3.0 / sc * 4.0 + hash(col * 1.7 + fi));
                    float streak = smoothstep(0.0, 0.05, y) * smoothstep(0.22, 0.05, y);
                    float on = step(0.72, hash(col * 3.1 + fi * 9.0));
                    float th = 1.0 - smoothstep(0.0, 0.06, abs(fract(r.x) - 0.5));
                    float edge = 0.4 + 0.6 * smoothstep(0.15, 0.45, abs(uv.x - 0.5));
                    c += float3(0.08) * streak * on * th * edge * (0.6 - fi * 0.15);
                }
                // Floor and a puddle.
                float fy = H - 0.18;
                c = mix(c, float3(0.05, 0.05, 0.055), step(fy, uv.y));
                float pud = sdEllipse(uv - float2(0.4, fy + 0.09), float2(0.3, 0.035));
                float shim = 0.5 + 0.5 * sin(uv.x * 60.0 + t * TAU / 20.0 + vnoise(uv * 30.0) * 3.0);
                c = mix(c, float3(0.12, 0.12, 0.13) + shim * 0.04 * glow, fillp(pud, 3.0));
                // Grand piano silhouette, lid propped open, from the side.
                float2 q = uv - float2(0.62, fy);
                float body = sdBox(q - float2(0.0, -0.13), float2(0.25, 0.04));
                float tail = sdCircle(q - float2(0.18, -0.13), 0.08);
                body = min(body, max(tail, -(q.y + 0.13) - 0.04));
                float legs = min(sdBox(q - float2(-0.21, -0.05), float2(0.012, 0.05)), sdBox(q - float2(0.2, -0.05), float2(0.012, 0.05)));
                float lid = sdSeg(q, float2(-0.2, -0.18), float2(0.22, -0.36)) - 0.006;
                float prop = sdSeg(q, float2(0.12, -0.17), float2(0.1, -0.31)) - 0.003;
                float keys = sdBox(q - float2(-0.27, -0.12), float2(0.03, 0.012));
                float bench = min(sdBox(q - float2(-0.4, -0.06), float2(0.06, 0.01)), sdBox(q - float2(-0.4, -0.03), float2(0.05, 0.03)) + 0.0);
                bench = min(bench, sdBox(q - float2(-0.4, -0.03), float2(0.045, 0.03)));
                float pia = min(min(min(body, legs), min(lid, prop)), min(keys, bench));
                c = mix(c, float3(0.015, 0.015, 0.02), fillp(pia, 1.5));
                c = mix(c, float3(0.2, 0.2, 0.22), fillp(abs(lid) - 0.0015, 1.0) * fillp(lid - 0.003, 1.0) * glow * 2.0);
                return c;
            }
            """;

    // Logic: the ring is a strip of deep space with fixed stars. A ringed planet and its moon sit
    // on it, and a slim rocket orbits past them leaving a fading trail.
    static final String LOGIC_RING = """
            float4 lgRocket(float4 c, float2 q, float fl) {
                // q: x forward, y towards the avatar, strokes.
                float body = sdEllipse(q, float2(0.85, 0.26));
                float nose = sdEllipse(q - float2(0.45, 0.0), float2(0.42, 0.2));
                float fin = sdSeg(q, float2(-0.4, 0.0), float2(-0.75, 0.0)) - 0.12;
                fin = min(fin, sdBox(q - float2(-0.6, 0.0), float2(0.15, 0.42)));
                float flame = sdEllipse(q - float2(-1.0 - 0.15 * fl, 0.0), float2(0.3 + 0.25 * fl, 0.13));
                c = over(c, float3(0.62, 0.84, 1.0), fill(flame));
                c = over(c, float3(1.0), fill(flame + 0.07));
                c = over(c, float3(0.04, 0.04, 0.1), fill(min(body, fin) - 0.13));
                c = over(c, float3(0.36, 0.38, 0.62), fill(fin));
                c = over(c, mix(float3(0.7, 0.72, 0.8), float3(0.98), clamp(q.y * 1.5 + 0.5, 0.0, 1.0)), fill(body));
                c = over(c, float3(0.36, 0.38, 0.62), fill(max(body, -nose + 0.0) * 0.0 + max(body, 0.55 - q.x)));
                c = over(c, float3(0.04, 0.04, 0.1), fill(sdCircle(q - float2(0.05, 0.0), 0.12)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float L = ringLen();
                c = over(c, float3(0.03, 0.03, 0.08), fill(abs(v) - 0.62) * 0.9);
                // Space: indigo with a faint violet dust lane down the middle.
                float lane = exp(-v * v * 9.0) * (0.6 + 0.4 * sin(a * TAU * fit(6.0)));
                float3 sp = mix(float3(0.07, 0.07, 0.2), float3(0.2, 0.17, 0.4), lane * 0.6);
                c = over(c, sp, b);
                float id;
                float2 s = cells(p, fit(0.9), 0.0, id);
                float2 so = float2((hash(id) - 0.5) * 0.5, (hash(id * 1.9 + 2.0) - 0.5) * 0.7);
                float tw = 0.6 + 0.4 * sin(uT * TAU / 4.0 + id * 1.7);
                float big = step(0.8, hash(id * 3.7));
                c = over(c, float3(0.95, 0.93, 1.0), fill(length(s - so) - 0.05 - big * 0.04) * b * tw);
                // Ringed planet at about 4 o'clock, lilac with cream bands, tilted ring.
                float2 pq = at(p, 0.38);
                pq.y = -pq.y;
                pq = (pq - float2(0.0, 0.5)) / 1.25;
                float2 rq = rot(pq, -0.5);
                float rg = abs(sdEllipse(rq, float2(1.5, 0.3))) - 0.08;
                float pl = sdCircle(pq, 0.72);
                float back = step(0.0, rq.y);
                c = over(c, float3(0.03, 0.03, 0.08), fill(min(pl, rg) - 0.12) * back);
                c = over(c, float3(0.9, 0.86, 0.76), fill(rg) * back);
                c = over(c, float3(0.03, 0.03, 0.08), fill(pl - 0.12));
                float3 pc = mix(float3(0.42, 0.38, 0.72), float3(0.7, 0.64, 0.9), clamp(0.5 - pq.y * 0.6 - pq.x * 0.3, 0.0, 1.0));
                pc = mix(pc, float3(0.86, 0.8, 0.9), step(0.6, fract(rq.y * 2.6 + 0.3)) * 0.4);
                c = over(c, pc, fill(pl));
                c = over(c, float3(0.03, 0.03, 0.08), fill(rg - 0.12) * (1.0 - back) * step(0.0, pl - 0.04));
                c = over(c, float3(0.9, 0.86, 0.76), fill(rg) * (1.0 - back));
                // Moon at about 11 o'clock, grey with craters.
                float2 mq = at(p, 0.88);
                mq.y = -mq.y;
                mq = (mq - float2(0.0, 0.35)) / 1.5;
                float mo = sdCircle(mq, 0.6);
                c = over(c, float3(0.03, 0.03, 0.08), fill(mo - 0.12));
                float3 mc = mix(float3(0.6, 0.6, 0.66), float3(0.88, 0.88, 0.9), clamp(0.5 - mq.x * 0.6 + mq.y * 0.4, 0.0, 1.0));
                float cr = min(sdCircle(mq - float2(0.22, 0.05), 0.17), sdCircle(mq - float2(-0.2, -0.3), 0.07));
                mc = mix(mc, mc * 0.78, fill(cr));
                c = over(c, mc, fill(mo));
                // Rocket: one lap in 6 s, trail behind it on the band.
                float pos = uT / 6.0;
                float dm = (fract(a - pos + 0.5) - 0.5) * L;
                float tr = step(dm, -2.2) * smoothstep(-L * 0.3, -2.2, dm);
                c = over(c, float3(0.75, 0.88, 1.0), fill(abs(v + 0.1) - 0.1) * tr * 0.85 * b);
                float2 q = at(p, pos);
                q.y = -q.y;
                c = lgRocket(c, (q - float2(0.0, 0.2)) / 1.9, 0.5 + 0.5 * sin(uT * TAU * 4.0));
                return c;
            }
            """;

    // Logic: calm deep space. A big ringed planet low on one side, a moon high on the other,
    // still stars and a small rocket that crosses slowly once a minute.
    static final String LOGIC_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float3 c = mix(float3(0.05, 0.05, 0.14), float3(0.03, 0.03, 0.08), uv.y / H);
                // Faint violet nebula along a diagonal.
                float neb = fbm(uv * 2.5 + float2(t / 120.0 * 0.0, 0.0));
                float dl = abs(uv.y - H * 0.5 - (uv.x - 0.5) * 0.9);
                c += float3(0.08, 0.06, 0.14) * smoothstep(0.45, 0.0, dl) * neb;
                // Stars in a grid, one per cell, slow twinkle.
                float2 g = uv * 18.0;
                float2 gi = floor(g);
                float2 so = float2(hash2(gi), hash2(gi + 7.0)) * 0.8 + 0.1;
                float h = hash2(gi + 3.0);
                float tw = 0.6 + 0.4 * sin(t * TAU / 12.0 + h * 40.0);
                c += float3(0.85, 0.85, 1.0) * fillp((length(g - gi - so) - 0.04 - 0.05 * step(0.9, h)) / 18.0, 1.2) * step(0.55, h) * tw * 0.7;
                // Big ringed planet, lower left.
                float2 pq = uv - float2(0.18, H * 0.8);
                float2 rq = rot(pq, -0.35);
                float rg = abs(sdEllipse(rq, float2(0.42, 0.075))) - 0.012;
                float pl = sdCircle(pq, 0.2);
                float back = step(0.0, rq.y * -1.0);
                c = mix(c, float3(0.6, 0.56, 0.5), fillp(rg, 1.5) * back * 0.9);
                float3 pc = mix(float3(0.28, 0.24, 0.52), float3(0.56, 0.5, 0.8), clamp(0.5 - pq.y * 3.0 + pq.x * 2.0, 0.0, 1.0));
                pc = mix(pc, float3(0.66, 0.6, 0.82), step(0.55, fract(rq.y * 22.0)) * 0.3);
                pc *= 0.5 + 0.5 * smoothstep(-0.25, 0.1, pq.x - pq.y);
                c = mix(c, pc, fillp(pl, 1.5));
                c = mix(c, float3(0.6, 0.56, 0.5) * (1.0 - 0.0), fillp(rg, 1.5) * (1.0 - back) * 0.9);
                // Moon, upper right.
                float2 mq = uv - float2(0.84, H * 0.14);
                float3 mc = mix(float3(0.45, 0.45, 0.52), float3(0.78, 0.78, 0.82), clamp(0.6 - mq.x * 7.0 - mq.y * 5.0, 0.0, 1.0));
                mc = mix(mc, mc * 0.9, fillp(sdCircle(mq - float2(-0.015, -0.02), 0.014), 1.5));
                c = mix(c, mc, fillp(sdCircle(mq, 0.065), 1.5));
                // Rocket crossing high, once a minute, slow, with a fading trail.
                float k = fract(t / 60.0);
                float2 o = float2(-0.15 + k * 1.3, H * 0.3 - k * 0.12);
                float2 dir = normalize(float2(1.3, -0.12));
                float2 q = float2(dot(uv - o, dir), dot(uv - o, float2(-dir.y, dir.x)));
                float body = sdEllipse(q, float2(0.03, 0.009));
                float fin = sdBox(q - float2(-0.022, 0.0), float2(0.006, 0.014));
                float tr = fillp(abs(q.y) - 0.0015, 1.0) * step(q.x, -0.035) * smoothstep(-0.35, -0.04, q.x);
                c = mix(c, float3(0.55, 0.65, 0.85), tr * 0.5);
                c = mix(c, float3(0.7, 0.85, 1.0), fillp(sdEllipse(q - float2(-0.04, 0.0), float2(0.012, 0.004)), 1.5));
                c = mix(c, float3(0.36, 0.38, 0.62), fillp(fin, 1.2));
                c = mix(c, float3(0.92, 0.92, 0.96), fillp(body, 1.2));
                return c;
            }
            """;

    // Cordae: the ring is warm sunshine, rays turning slowly round it. A white paper plane loops
    // round, swooping in and out, and leaves a dotted trail behind it.
    static final String CORDAE_RING = """
            float4 cdPlane(float4 c, float2 q) {
                // q: x forward, y towards the avatar, strokes. A paper dart seen from above.
                float2 a = float2(0.85, 0.0), b = float2(-0.75, 0.6), d = float2(-0.75, -0.6);
                float e1 = dot(q - a, normalize(float2(-(b - a).y, (b - a).x)));
                float e2 = dot(q - d, normalize(float2(-(a - d).y, (a - d).x)));
                float e3 = -0.75 - q.x;
                float tri = max(max(-e1, -e2), e3);
                tri = max(tri, -(abs(q.y) - (q.x + 0.75) * 0.0) * 0.0 - 9.0);
                float notch = sdEllipse(q - float2(-0.78, 0.0), float2(0.22, 0.16));
                tri = max(tri, -notch);
                c = over(c, float3(0.32, 0.2, 0.1), fill(tri - 0.13));
                float3 w = q.y > 0.0 ? float3(1.0, 0.99, 0.96) : float3(0.84, 0.84, 0.86);
                c = over(c, w, fill(tri));
                c = over(c, float3(0.6, 0.58, 0.58), fill(abs(q.y) - 0.03) * fill(tri + 0.05) * step(q.x, 0.7));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float b = band(p);
                float L = ringLen();
                c = over(c, float3(0.4, 0.2, 0.06), fill(abs(v) - 0.62) * 0.9);
                // Sunshine: gold to orange across the band, wide rays turning slowly.
                float3 sun = mix(float3(0.98, 0.58, 0.16), float3(1.0, 0.84, 0.36), clamp(v + 0.5, 0.0, 1.0));
                float ry = sin((a * fit(2.4) - uT / 12.0) * TAU);
                sun = mix(sun, float3(1.0, 0.93, 0.62), smoothstep(0.3, 0.9, ry) * 0.45);
                c = over(c, sun, b);
                // The plane: one lap in 8 s, swooping in and out twice a lap.
                float pos = uT / 8.0;
                float dm = (fract(a - pos + 0.5) - 0.5) * L;
                // Its path height at a point dm strokes behind it.
                float ph = 0.45 * sin((a * 2.0) * TAU) - 0.5;
                float slope = 0.45 * cos(pos * 2.0 * TAU) * 2.0 * TAU / L;
                // Dotted trail: dots fixed on the ring, visible over the stretch behind the plane.
                float id;
                float2 s = cells(p, fit(0.7), 0.0, id);
                float tr = step(dm, -1.2) * smoothstep(-L * 0.4, -1.2, dm);
                float dot1 = length(float2(s.x, v - ph)) - 0.14;
                c = over(c, float3(0.45, 0.24, 0.08), fill(dot1 - 0.08) * tr * 0.8);
                c = over(c, float3(1.0), fill(dot1) * tr);
                float2 q = at(p, pos);
                q.y = q.y - (0.45 * sin(pos * 2.0 * TAU) - 0.5);
                q.y = -q.y;
                q = rot(q, atan(-slope, 1.0));
                c = cdPlane(c, q / 1.75);
                return c;
            }
            """;

    // Cordae: a warm morning sky. The sun sits low in a corner with slow turning rays, soft clouds
    // rest at the bottom and a paper plane glides across now and then with a dotted trail.
    static final String CORDAE_CHAT = """
            float3 scene(float2 uv) {
                float H = uH();
                float t = uT;
                float3 c = mix(float3(0.99, 0.84, 0.62), float3(0.6, 0.76, 0.9), smoothstep(0.0, H * 0.8, uv.y));
                // Sun high on the right, soft halo and broad slow rays.
                float2 sq = uv - float2(0.84, 0.16);
                float r = length(sq);
                float ang = atan(sq.y, sq.x);
                float rays = 0.5 + 0.5 * sin(ang * 12.0 + t * TAU / 120.0);
                c += float3(0.3, 0.2, 0.06) * exp(-r * 4.0) * (0.6 + 0.4 * rays);
                c = mix(c, float3(1.0, 0.9, 0.6), fillp(r - 0.09, 2.0));
                c = mix(c, float3(1.0, 0.95, 0.78), fillp(r - 0.07, 2.0));
                // Soft clouds at the bottom and a few at the top, drifting slowly.
                float cb = fbm(float2(uv.x * 3.0 + t / 120.0 * 3.0, uv.y * 5.0));
                float bot = smoothstep(H - 0.5, H - 0.05, uv.y + cb * 0.25);
                c = mix(c, float3(1.0, 0.94, 0.88), bot * 0.85);
                float ct = fbm(float2(uv.x * 2.0 - t / 120.0 * 2.0, uv.y * 4.0 + 3.0));
                float top = smoothstep(0.35, 0.0, uv.y + (0.5 - ct) * 0.3) * smoothstep(0.45, 0.7, ct);
                c = mix(c, float3(0.98, 0.97, 0.96), top * 0.7);
                // The paper plane glides across every 40 s on a gentle wave, dotted trail behind.
                float k = fract(t / 40.0);
                float x0 = -0.2 + k * 1.4;
                float yb = H * 0.3;
                float wy = yb + 0.05 * sin(uv.x * 5.0);
                float behind = step(uv.x, x0 - 0.1) * smoothstep(x0 - 0.7, x0 - 0.05, uv.x);
                float dd = length(float2(fract(uv.x / 0.03) - 0.5, (uv.y - wy) / 0.03)) * 0.03 - 0.0055;
                c = mix(c, float3(1.0), fillp(dd, 1.5) * behind * 0.95);
                float py = yb + 0.05 * sin(x0 * 5.0);
                float sl = atan(0.25 * cos(x0 * 5.0), 1.0);
                float2 q = rot(uv - float2(x0, py), -sl) / 1.7;
                float2 A = float2(0.05, 0.0);
                float up = max(max(-q.y, q.x - 0.05), q.y - (0.05 - q.x) * 0.3);
                float lo = max(max(q.y - 0.0, q.x - 0.05), -q.y - (0.05 - q.x) * 0.16);
                up = max(up, -0.04 - q.x);
                lo = max(lo, -0.03 - q.x);
                c = mix(c, float3(0.98, 0.98, 0.97), fillp(up, 1.2));
                c = mix(c, float3(0.8, 0.8, 0.84), fillp(lo, 1.2));
                return c;
            }
            """;
}
