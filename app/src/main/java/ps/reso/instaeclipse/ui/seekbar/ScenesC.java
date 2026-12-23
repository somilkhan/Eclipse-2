package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Character rings and chat scenes, see {@link SceneShaders}. */
final class ScenesC {

    private ScenesC() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 15: return OOZE_RING;
            case 16: return KATANA_RING;
            case 17: return CHASE_RING;
            case 18: return STRETCH_RING;
            case 19: return CHARGE_RING;
            case 28: return NINJA_RING;
            case 29: return SEA_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 15: return OOZE_CHAT;
            case 16: return KATANA_CHAT;
            case 17: return CHASE_CHAT;
            case 18: return STRETCH_CHAT;
            case 19: return CHARGE_CHAT;
            case 28: return NINJA_CHAT;
            case 29: return SEA_CHAT;
            default: return null;
        }
    }

    // Black ooze: the ring is a band of glossy black goo with cool oily highlights and a faint violet
    // sheen. Drops swell under it, stretch towards the photo and fall off, and a little goo blob with
    // white eyes and a grin oozes round the band.
    static final String OOZE_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                float4 c = float4(0.0);
                float wob = 0.07 * sin((a * fit(5.0) - uT / 4.0) * TAU);
                float d = abs(v - wob) - 0.5;
                // Drips: in some cells a drop swells, stretches inward and falls off.
                float id;
                float2 q = cells(p, fit(4.0), uT / 24.0, id);
                float on = step(0.4, hash(id * 4.13 + 0.3));
                float per = hash(id * 2.71) < 0.5 ? 3.0 : 4.0;
                float ph = fract(uT / per + hash(id * 1.37 + 2.0));
                float grow = ph < 0.7 ? smoothstep(0.0, 0.7, ph) : 1.0 - smoothstep(0.7, 0.86, ph);
                float by = -0.45 - 1.2 * grow;
                float br = 0.24 + 0.16 * grow;
                float drip = smin(sdSeg(q, float2(0.0, -0.3), float2(0.0, by)) - (0.2 - 0.09 * grow), sdCircle(q - float2(0.0, by), br), 0.25);
                d = on > 0.5 ? smin(d, drip, 0.3) : d;
                float fall = clamp((ph - 0.72) / 0.28, 0.0, 1.0);
                float drop = sdCircle(q - float2(0.0, -1.65 - fall * 0.4), 0.36 * (1.0 - fall * 0.6));
                drop = (on > 0.5 && ph > 0.72) ? drop : 9.0;
                // The blob: one lap every 12 s, squashing as it goes.
                float2 b = at(p, uT / 12.0);
                b.y = -b.y;
                float sq = 0.08 * sin(uT * TAU / 1.5);
                float blob = sdEllipse(b - float2(0.0, 0.75 + sq), float2(1.45 - sq, 1.15 + sq));
                d = smin(d, blob, 0.35);
                float dd = min(d, drop);
                // Outline: dark on light screens, a cool grey rim on dark ones so the black reads.
                float3 rim = uDark > 0.5 ? float3(0.42, 0.42, 0.5) : float3(0.0);
                c = over(c, rim, fill(dd - 0.13) * (uDark > 0.5 ? 0.7 : 0.6));
                float3 g = mix(float3(0.02, 0.02, 0.03), float3(0.11, 0.1, 0.14), clamp(v * 0.6 + 0.6, 0.0, 1.0));
                // A faint violet sheen sliding slowly along the goo.
                float sh = smoothstep(0.55, 1.0, sin((a * fit(9.0) - uT / 6.0) * TAU + v * 1.5));
                g += sh * float3(0.1, 0.06, 0.16) * fill(d + 0.1);
                c = over(c, g, fill(dd));
                // Gloss: a cool light line along the band and a spot on each drop.
                c = over(c, float3(0.82, 0.86, 0.96), fill(abs(v - wob - 0.2) - 0.06) * fill(d + 0.15) * 0.75);
                c = over(c, float3(0.82, 0.86, 0.96), fill(sdCircle(q - float2(0.1, by + br * 0.4), br * 0.3)) * on * 0.8);
                c = over(c, float3(0.82, 0.86, 0.96), fill(sdCircle(q - float2(0.08, -1.55 - fall * 0.4), 0.1 * (1.0 - fall * 0.6))) * step(drop, 8.0) * 0.8);
                // Eyes and a little white grin.
                float blink = step(0.04, abs(fract(uT / 4.0) - 0.5));
                for (int i = 0; i < 2; i++) {
                    float2 e = b - float2(-0.4 + 0.8 * float(i) + 0.1, 0.62 + sq);
                    c = over(c, float3(1.0), fill(sdEllipse(e, float2(0.27, 0.31 * blink + 0.03))));
                    c = over(c, float3(0.02), fill(sdCircle(e - float2(0.08, 0.06), 0.14)) * blink);
                }
                float2 m = b - float2(0.1, 1.16 + sq);
                float grin = max(abs(length(m + float2(0.0, 0.5)) - 0.62) - 0.07, -0.18 - m.y);
                c = over(c, float3(1.0), fill(grin));
                return c;
            }
            """;

    // Black ooze: a slow lava lamp of black ink in a dim room. Glossy blobs rise and sink along the
    // sides, an ink pool sways at the bottom and the ceiling drips now and then.
    static final String OOZE_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.22, 0.21, 0.25), float3(0.13, 0.12, 0.15), uv.y / H);
                c += (fbm(uv * 3.0 + float2(0.0, t / 60.0)) - 0.5) * 0.04;
                // The lamp's soft light from behind.
                c += float3(0.06, 0.05, 0.08) * exp(-length((uv - float2(0.5, H * 0.5)) * float2(1.0, 0.5)) * 3.0);
                float d = (H - 0.1 - 0.025 * sin(uv.x * 7.0 + t * TAU / 30.0)) - uv.y;
                d = smin(d, uv.y - 0.05 - 0.015 * sin(uv.x * 9.0 - t * TAU / 40.0), 0.04);
                for (int i = 0; i < 6; i++) {
                    float fi = float(i);
                    float m = fi - 3.0 * floor(fi / 3.0);
                    float per = 120.0 / (2.0 + m);
                    float ph = fract(t / per + hash(fi * 3.7));
                    float side = fi < 3.0 ? 0.1 : 0.9;
                    float2 o = float2(side + 0.05 * sin(ph * TAU * 2.0 + fi), H * (0.5 + 0.5 * cos(ph * TAU)) + (0.5 - hash(fi)) * 0.1);
                    float r = 0.06 + 0.05 * hash(fi * 9.1);
                    d = smin(d, sdEllipse(uv - o, float2(r * 0.9, r * 1.1)), 0.09);
                }
                // A drip from the ceiling every 30 s.
                float k = fract(t / 30.0);
                float dx = 0.25 + 0.5 * hash(floor(t / 30.0) + 1.0);
                float dl = smoothstep(0.0, 0.5, k) * 0.12;
                float fy = 0.08 + dl + smoothstep(0.5, 1.0, k) * (H - 0.15);
                d = smin(d, sdSeg(uv, float2(dx, 0.05), float2(dx, 0.08 + dl)) - 0.012, 0.03);
                d = min(d, sdCircle(uv - float2(dx, fy), 0.018 * (1.0 - smoothstep(0.85, 1.0, k))));
                // Ink: near black, a faint violet sheen inside the edge and a cool gloss line.
                float3 g = mix(float3(0.09, 0.07, 0.12), float3(0.02, 0.02, 0.03), clamp(-d * 25.0, 0.0, 1.0));
                c = mix(c, c * 0.7, fillp(d - 0.012, 14.0) * 0.6);
                c = mix(c, g, fillp(d, 2.0));
                c = mix(c, float3(0.7, 0.74, 0.84), fillp(abs(d + 0.012) - 0.003, 3.0) * fillp(d, 2.0) * 0.35);
                return c;
            }
            """;

    // Katana: the ring is the sword itself, a curved steel blade with a wavy temper line, an oval
    // guard and a wrapped hilt. Every 6 s it slashes a quarter turn and a glint runs down the steel.
    static final String KATANA_RING = """
            float4 ring(float2 p) {
                float v = rv(p), L = ringLen();
                float k = uT / 6.0, u = fract(k);
                float e = 1.0 - pow(1.0 - smoothstep(0.0, 0.14, u), 3.0);
                float ang = (floor(k) + e) * 0.25;
                float s = fract(turns(p) - ang) * L;
                float x = s > L - 5.6 ? s - L : s;
                float tip = L - 6.6;
                // Blade: spine inside, edge outside, the point curving up to the spine.
                float tp = sqrt(clamp((tip - x) / 1.6, 0.0, 1.0));
                float edge = -0.34 + 0.68 * tp;
                float blade = max(max(-0.34 - v, v - edge), max(0.55 - x, x - tip));
                float habaki = sdBox(float2(x - 0.38, v), float2(0.22, 0.42));
                float tsuba = sdEllipse(float2(x - 0.02, v), float2(0.2, 1.05));
                float grip = sdBox(float2(x + 2.55, v), float2(2.4, 0.46)) - 0.04;
                float cap = sdBox(float2(x + 5.05, v), float2(0.14, 0.5)) - 0.04;
                float all = min(min(blade, habaki), min(min(tsuba, grip), cap));
                float4 c = float4(0.0);
                c = over(c, float3(0.06, 0.06, 0.08), fill(all - 0.14) * 0.9);
                // Steel: darker towards the spine, the misty temper line, a bright edge.
                float ham = -0.02 + 0.09 * sin(x * 2.3) + 0.04 * sin(x * 5.1);
                float3 st = mix(float3(0.42, 0.46, 0.52), float3(0.7, 0.74, 0.79), clamp(v + 0.5, 0.0, 1.0));
                st = mix(st, float3(0.93, 0.94, 0.95), smoothstep(-0.05, 0.08, v - ham));
                c = over(c, st, fill(blade));
                c = over(c, float3(0.3, 0.33, 0.38), fill(abs(v + 0.12) - 0.03) * fill(blade) * 0.5);
                // Glint after each slash.
                float gp = (u - 0.12) / 0.2 * (tip + 1.0);
                float gx = (x - gp) / 0.7;
                float gl = (u > 0.12 && u < 0.35) ? exp(-gx * gx) : 0.0;
                c = over(c, float3(1.0), fill(blade) * gl * 0.9);
                // Brass collar, black iron guard with a brass rim, hilt wrap over pale ray skin.
                c = over(c, float3(0.85, 0.66, 0.28), fill(habaki));
                c = over(c, float3(0.62, 0.46, 0.18), fill(tsuba));
                c = over(c, float3(0.12, 0.11, 0.12), fill(tsuba + 0.12));
                float dm = abs(fract(x / 0.85) - 0.5) * 0.85 + abs(v) * 0.6 - 0.2;
                float3 hc = mix(float3(0.13, 0.12, 0.2), float3(0.93, 0.9, 0.82), fill(dm));
                c = over(c, hc, fill(grip));
                c = over(c, float3(0.62, 0.46, 0.18), fill(cap));
                // Swoosh while it swings.
                float sw = sin(e * PI) * step(x, tip) * smoothstep(tip - 9.0, tip, x);
                c = over(c, float3(1.0), fill(abs(v - 0.85) - 0.06) * sw * 0.7);
                return c;
            }
            """;

    // Katana: moonlit bamboo grove. Stalks sway at the sides, leaves drift down, and once a
    // minute a thin silver slash flashes across the sky.
    static final String KATANA_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.08, 0.12, 0.2), float3(0.16, 0.22, 0.3), uv.y / H);
                float2 mo = float2(0.72, 0.2);
                float md = length(uv - mo);
                c += float3(0.18, 0.18, 0.15) * exp(-md * 7.0) * 0.5;
                c = mix(c, float3(0.92, 0.9, 0.8), fillp(md - 0.1, 2.0));
                                // Mist low down.
                c = mix(c, float3(0.3, 0.36, 0.42), smoothstep(H * 0.6, H, uv.y) * fbm(float2(uv.x * 3.0 + t / 60.0, uv.y * 5.0)) * 0.5);
                // Bamboo stalks at the edges with nodes.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float bx = fi < 3.0 ? 0.02 + fi * 0.07 : 0.88 + (fi - 3.0) * 0.09;
                    float w = 0.018 + 0.008 * hash(fi);
                    bx += 0.012 * sin(t * TAU / 20.0 + fi) * (1.0 - uv.y / H);
                    float far = fi == 1.0 || fi == 4.0 ? 1.0 : 0.0;
                    float3 col = far > 0.5 ? float3(0.12, 0.2, 0.2) : float3(0.05, 0.1, 0.09);
                    float d = abs(uv.x - bx) - w;
                    c = mix(c, col, fillp(d, 1.5));
                    c = mix(c, col + float3(0.1, 0.14, 0.1), fillp(abs(uv.x - bx - w * 0.6) - w * 0.25, 2.0) * fillp(d, 1.5) * 0.6);
                    float ny = fract(uv.y / 0.28 + hash(fi * 5.0));
                    c = mix(c, col * 0.5, fillp(abs(ny - 0.5) * 0.28 - 0.003, 1.0) * fillp(d - 0.004, 1.0));
                }
                // Falling leaves.
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float per = fi < 2.0 ? 40.0 : 60.0;
                    float ph = fract(t / per + hash(fi * 7.7));
                    float2 o = float2(0.15 + 0.7 * hash(fi * 3.3) + 0.06 * sin(ph * TAU * 3.0), -0.05 + ph * (H + 0.1));
                    float2 q = rot(uv - o, sin(ph * TAU * 3.0) * 0.8 + fi);
                    c = mix(c, float3(0.22, 0.34, 0.24), fillp(sdEllipse(q, float2(0.03, 0.007)), 1.5));
                }
                // The slash, once a minute.
                float k = fract(t / 60.0);
                float2 q = rot(uv - mo, -0.5);
                float sl = smoothstep(0.0, 0.01, k) * (1.0 - smoothstep(0.02, 0.07, k));
                float len = smoothstep(0.0, 0.02, k) * 0.45;
                c = mix(c, float3(0.95, 0.97, 1.0), fillp(abs(q.y) - 0.0015 * (1.0 - abs(q.x) / max(len, 0.01)), 1.0) * step(abs(q.x), len) * sl);
                return c;
            }
            """;

    // Reaper: a strip of moonlit mist. A small hooded reaper in a dark cloak floats round it with
    // his little scythe, chasing a golden hourglass whose sand runs out with the loop (it flips at
    // the end); the gap between them opens and closes.
    static final String CHASE_RING = """
            float4 rpGlass(float4 c, float2 q, float f) {
                // q: x along the ring, y towards the photo, strokes. Sand in the upper bulb f, 0..1.
                float ay = abs(q.y - 0.75);
                float gl = abs(q.x) - (0.08 + 0.5 * smoothstep(0.0, 0.55, ay));
                gl = max(gl, ay - 0.62);
                float caps = min(sdBox(q - float2(0.0, 0.08), float2(0.58, 0.09)), sdBox(q - float2(0.0, 1.42), float2(0.58, 0.09))) - 0.03;
                float posts = sdBox(float2(abs(q.x) - 0.5, q.y - 0.75), float2(0.05, 0.62));
                float fr = min(caps, posts);
                c = over(c, float3(0.1, 0.06, 0.02), fill(min(gl, fr) - 0.13) * 0.9);
                c = over(c, float3(0.86, 0.92, 0.98), fill(gl) * 0.9);
                // Upper bulb sits on the photo side (y > 0.75); sand settles at the neck.
                float top = max(gl, max(q.y - 0.72, (0.72 - 0.55 * f) - q.y));
                float bot = max(gl, max((1.37 - 0.55 * (1.0 - f)) - q.y, q.y - 1.37));
                float stream = max(abs(q.x) - 0.04, abs(q.y - 1.0) - 0.3) + step(f, 0.01) * 9.0;
                float3 sand = float3(0.98, 0.78, 0.3);
                c = over(c, sand, fill(min(min(top, bot), stream)));
                c = over(c, float3(0.95, 0.7, 0.2), fill(fr));
                c = over(c, float3(1.0, 0.92, 0.6), fill(max(fr, abs(q.y - 0.75) - 0.5)) * fill(abs(q.x + 0.5) - 0.02) * 0.8);
                return c;
            }
            float4 rpReaper(float4 c, float2 q, float t) {
                // q: x forward, y towards the photo, strokes. He flies head first, cloak trailing.
                float wave = 0.1 * sin(q.x * 5.0 - t * TAU * 2.0) * clamp(-q.x, 0.0, 1.5);
                float hood = sdCircle(q - float2(0.5, 0.0), 0.52);
                float2 tq = q - float2(0.0, wave);
                float tail = max(abs(tq.y) - (0.48 + 0.12 * tq.x), max(tq.x - 0.5, -tq.x - 1.35));
                float notch = tq.x < -0.95 ? 0.3 * smoothstep(-0.95, -1.4, tq.x) - abs(tq.y + 0.05) : -9.0;
                tail = max(tail, notch);
                hood = smin(hood, sdSeg(q, float2(0.35, 0.0), float2(-0.05, -0.62)) - 0.12, 0.25);
                float body = smin(hood, tail, 0.2);
                float stick = sdSeg(q, float2(-0.5, 0.55), float2(0.75, -0.75)) - 0.07;
                float2 bq = q - float2(0.75, -0.75);
                float blade = max(sdCircle(bq - float2(-0.35, 0.0), 0.62), -sdCircle(bq - float2(-0.42, 0.22), 0.6));
                blade = max(blade, bq.y - 0.05);
                float tool = min(stick, blade);
                c = over(c, float3(0.03, 0.03, 0.05), fill(min(body, tool) - 0.13) * 0.9);
                c = over(c, float3(0.6, 0.42, 0.24), fill(stick));
                c = over(c, float3(0.86, 0.89, 0.94), fill(blade));
                c = over(c, mix(float3(0.14, 0.13, 0.2), float3(0.3, 0.28, 0.4), clamp(q.x * 0.6 + 0.6, 0.0, 1.0)), fill(body));
                // Face: a dark opening at the front of the hood with two round white eyes.
                float face = sdEllipse(q - float2(0.72, 0.04), float2(0.24, 0.28));
                c = over(c, float3(0.02, 0.02, 0.03), fill(face));
                float blink = step(0.05, abs(fract(t / 3.0) - 0.4));
                c = over(c, float3(1.0), fill(sdEllipse(q - float2(0.8, -0.07), float2(0.08 * blink + 0.01, 0.08))));
                c = over(c, float3(1.0), fill(sdEllipse(q - float2(0.8, 0.15), float2(0.08 * blink + 0.01, 0.08))));
                // A little hand on the handle.
                c = over(c, float3(0.26, 0.24, 0.34), fill(sdCircle(q - float2(0.12, -0.12), 0.15)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                float4 c = float4(0.0);
                // Moonlit mist: drifting soft bands of fog over a slate night.
                float m = sin((a * fit(6.0) - uT / 12.0) * TAU + v * 1.2) * 0.5 + sin((a * fit(3.5) + uT / 8.0) * TAU) * 0.5;
                float3 mist = mix(float3(0.2, 0.24, 0.33), float3(0.28, 0.33, 0.43), clamp(v + 0.5, 0.0, 1.0));
                mist = mix(mist, float3(0.6, 0.65, 0.72), smoothstep(0.0, 1.0, m) * 0.6);
                c = over(c, float3(0.06, 0.07, 0.1), fill(abs(v) - 0.62) * 0.9);
                c = over(c, mist, band(p));
                // A trail of golden grains the hourglass leaves along the middle.
                float k = fit(0.9);
                float gx = (fract(a * k) - 0.5) * L / k;
                c = over(c, float3(0.98, 0.82, 0.4), fill(length(float2(gx, v + 0.05)) - 0.08) * 0.7);
                // One lap every 6 s; the reaper closes in and drops back every 3 s.
                float pos = uT / 6.0;
                float gap = (3.6 + 1.1 * sin(uT * TAU / 3.0)) / L;
                float2 qg = at(p, pos);
                qg.y = -qg.y;
                float k24 = uT / 24.0;
                float flip = smoothstep(0.92, 1.0, k24);
                float f = 1.0 - smoothstep(0.0, 0.9, k24);
                float2 gq = qg / 1.15 - float2(0.0, 0.75 - 0.05 * sin(uT * TAU / 1.5));
                gq = rot(gq, flip * 3.14159265);
                gq.y = gq.y + 0.75;
                c = rpGlass(c, gq, f);
                float2 qr = at(p, pos - gap);
                qr.y = -qr.y;
                c = rpReaper(c, qr / 1.25 - float2(0.0, 0.25 + 0.1 * sin(uT * TAU / 1.5)), uT);
                return c;
            }
            """;

    // Reaper: a calm moonlit field at twilight. Mist lies over dark rolling hills, a big soft
    // hourglass stands in the grass with its sand trickling down over two minutes (it turns over at
    // the end), and once a loop the little reaper floats across under the moon.
    static final String CHASE_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float y = uv.y / H;
                float3 c = mix(float3(0.11, 0.15, 0.24), float3(0.3, 0.33, 0.42), smoothstep(0.0, 0.75, y));
                // Moon and its halo, top right.
                float2 mo = float2(0.76, 0.24);
                float md = length(uv - mo);
                c += float3(0.1, 0.11, 0.12) * exp(-md * 7.0);
                c = mix(c, float3(0.93, 0.92, 0.84), fillp(md - 0.06, 1.5));
                // Hills: two dark layers with a mist band drifting between them.
                float h1 = H * 0.72 + 0.04 * sin(uv.x * 4.0 + 1.0) + 0.02 * sin(uv.x * 9.0);
                float h2 = H * 0.8 + 0.03 * sin(uv.x * 3.0 + 3.5) + 0.015 * sin(uv.x * 11.0 + 1.0);
                c = mix(c, float3(0.16, 0.19, 0.25), fillp(h1 - uv.y, 2.0));
                float fog = fbm(float2(uv.x * 3.0 + t / 60.0, uv.y * 6.0)) ;
                c = mix(c, float3(0.42, 0.45, 0.52), smoothstep(0.1, 0.0, abs(uv.y - H * 0.76)) * (0.3 + 0.4 * fog));
                c = mix(c, float3(0.1, 0.13, 0.17), fillp(h2 - uv.y, 2.0));
                // The hourglass on the far hill, soft and low contrast.
                float2 hc = float2(0.2, H * 0.72 - 0.08);
                float k = fract(t / 120.0);
                float flip = smoothstep(0.95, 1.0, k);
                float f = 1.0 - smoothstep(0.0, 0.93, k);
                float2 q = rot(uv - hc, flip * 3.14159265);
                float ay = abs(q.y);
                float gl = max(abs(q.x) - (0.008 + 0.06 * smoothstep(0.0, 0.08, ay)), ay - 0.1);
                float caps = sdBox(float2(q.x, ay - 0.11), float2(0.08, 0.012)) - 0.004;
                float posts = sdBox(float2(abs(q.x) - 0.072, q.y), float2(0.006, 0.11));
                float3 gold = float3(0.78, 0.6, 0.3);
                c = mix(c, c * 0.7 + float3(0.06, 0.06, 0.07), fillp(gl, 1.5) * 0.8);
                float top = max(gl, max(q.y, -q.y - 0.09 * f));
                float bot = max(gl, (0.1 - 0.09 * (1.0 - f)) - q.y);
                float stream = max(abs(q.x) - 0.002, q.y > 0.0 ? q.y - 0.1 : -q.y) + step(f, 0.01) * 9.0;
                c = mix(c, float3(0.93, 0.78, 0.48), fillp(min(min(top, bot), stream), 2.0) * 0.8);
                c = mix(c, gold, fillp(min(caps, posts), 2.0) * 0.8);
                // The little reaper floats across once a loop, high under the moon.
                float s = fract(t / 120.0 + 0.35);
                float2 ro = float2(-0.15 + s * 4.0, 0.36 + 0.015 * sin(t * TAU / 4.0));
                float2 r = uv - ro;
                float hood = sdCircle(r - float2(0.012, 0.0), 0.022);
                float wv = 0.006 * sin(r.x * 120.0 - t * TAU) * clamp(-r.x * 30.0, 0.0, 1.0);
                float tail = max(abs(r.y - wv) - (0.02 + 0.3 * r.x), max(r.x - 0.012, -r.x - 0.06));
                float rp = smin(hood, tail, 0.008);
                float sc = sdSeg(r, float2(-0.02, 0.02), float2(0.03, -0.035)) - 0.002;
                float bl = max(max(sdCircle(r - float2(0.015, -0.035), 0.025), -sdCircle(r - float2(0.012, -0.027), 0.024)), r.y + 0.03);
                c = mix(c, float3(0.07, 0.07, 0.1), fillp(min(rp, sc), 1.2));
                c = mix(c, float3(0.75, 0.78, 0.84), fillp(bl, 1.2));
                c = mix(c, float3(0.9), fillp(min(sdCircle(r - float2(0.024, -0.006), 0.0035), sdCircle(r - float2(0.024, 0.006), 0.0035)), 1.0));
                return c;
            }
            """;

    // Stretch: the ring is a coral rubber band. Every 3 s an unseen finger hooks it at a new spot,
    // pulls it in towards the photo and lets go: it boings, the wobble spreading round and dying out.
    static final String STRETCH_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                float k = uT / 3.0, id = floor(k), t = fract(k) * 3.0;
                float ca = fract(id * 0.375 + 0.05);
                float x = (fract(a - ca + 0.5) - 0.5) * L;
                float pull = smoothstep(0.0, 0.7, t);
                float age = max(t - 0.75, 0.0);
                float ax = abs(x);
                // Hooked: a soft-tipped V. Let go: it springs back, overshoots and two bumps run off round the ring.
                float hook = exp(-(sqrt(x * x + 0.5) - 0.7) / 3.5);
                float tr = ax - age * 9.0;
                float D = t < 0.75 ? -1.45 * pull * hook
                        : -1.45 * exp(-age * 1.8) * cos(age * 13.0) * exp(-x * x / 12.0)
                          + 0.7 * exp(-age * 1.0) * exp(-tr * tr / 2.5) * sin(age * 6.0 + 1.0);
                D = D > 0.0 ? D * 0.5 : D;
                float w = 2.2;
                float slope = clamp(t < 0.75 ? D * sign(x) / 3.5 : D * (-2.0 * x / 12.0), -1.2, 1.2);
                float hw = 0.48 * (1.0 - 0.22 * abs(D));
                float d = (abs(v - D) - hw) / sqrt(1.0 + slope * slope);
                float r = (v - D) / hw;
                float4 c = float4(0.0);
                c = over(c, float3(0.28, 0.07, 0.05), fill(d - 0.13) * 0.9);
                float3 rub = mix(float3(0.7, 0.22, 0.17), float3(0.93, 0.42, 0.32), clamp(r * 0.5 + 0.6, 0.0, 1.0));
                c = over(c, rub, fill(d));
                // Soft matte sheen and the faint rubber grain.
                c = over(c, float3(1.0, 0.8, 0.72), fill(abs(r - 0.35) * hw - 0.07) * fill(d + 0.1) * (0.35 + 0.25 * abs(D)));
                c = over(c, float3(0.6, 0.18, 0.13), step(0.92, hash2(floor(p))) * fill(d + 0.1) * 0.25);
                // The peg that hooks it, there only while it pulls.
                float pg = sdCircle(float2(x, v - D + hw + 0.5), 0.52);
                float pa = smoothstep(0.0, 0.1, t) * (1.0 - smoothstep(0.72, 0.8, t));
                c = over(c, float3(0.2, 0.12, 0.06), fill(pg - 0.12) * pa * 0.9);
                c = over(c, mix(float3(0.78, 0.6, 0.38), float3(0.92, 0.78, 0.55), clamp(-pg * 3.0, 0.0, 1.0)), fill(pg) * pa);
                return c;
            }
            """;

    // Stretch: an elastic grid of soft coral lines on cream, slowly breathing; every 30 s something
    // drops onto it somewhere near an edge and the grid boings out in rings.
    static final String STRETCH_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.98, 0.9, 0.84), float3(0.96, 0.84, 0.78), uv.y / H);
                float2 w = uv;
                w += 0.012 * float2(sin(uv.y * 4.0 + t * TAU / 30.0), sin(uv.x * 5.0 + t * TAU / 40.0));
                // The boing: a damped ring wave from a spot near the edge.
                float k = fract(t / 30.0), n = floor(t / 30.0);
                float2 o = float2(hash(n + 3.0) < 0.5 ? 0.08 : 0.92, H * (0.15 + 0.7 * hash(n * 1.7 + 1.0)));
                float2 dv = uv - o;
                float r = length(dv);
                float age = k * 30.0;
                float wave = sin(r * 40.0 - age * 6.0) * exp(-age * 0.35) * exp(-r * 4.0) * step(r, age * 0.15 + 0.02);
                w += normalize(dv + 0.0001) * wave * 0.012;
                float2 gq = abs(fract(w / 0.1) - 0.5) * 0.1;
                float gl = min(gq.x, gq.y);
                float mid = 1.0 - 0.6 * exp(-pow(abs(uv.x - 0.5) * 3.0, 4.0));
                c = mix(c, float3(0.93, 0.55, 0.45), fillp(gl - 0.0012, 1.5) * 0.55 * mid);
                // Knots where the lines cross.
                c = mix(c, float3(0.86, 0.42, 0.34), fillp(length(gq) - 0.004, 1.5) * 0.6 * mid);
                return c;
            }
            """;

    // Charge: the ring is a battery of segments in a dark casing. They light up one by one round
    // the ring, a lightning bolt riding the charge front with a flickering spark; full, it flashes.
    static final String CHARGE_RING = """
            float chgTri(float2 p, float2 a, float2 b, float2 cc) {
                float2 e0 = b - a, e1 = cc - b, e2 = a - cc;
                float2 v0 = p - a, v1 = p - b, v2 = p - cc;
                float2 q0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 q1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 q2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float s = sign(e0.x * e2.y - e0.y * e2.x);
                float2 d = min(min(float2(dot(q0, q0), s * (v0.x * e0.y - v0.y * e0.x)),
                                   float2(dot(q1, q1), s * (v1.x * e1.y - v1.y * e1.x))),
                                   float2(dot(q2, q2), s * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * sign(d.y);
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                float u = fract(uT / 6.0);
                float lvl = clamp(u / 0.75, 0.0, 1.0);
                float full = step(0.75, u);
                float n = fit(2.0), id;
                float2 q = cells(p, n, 0.0, id);
                float4 c = float4(0.0);
                c = over(c, float3(0.07, 0.07, 0.08), fill(abs(v) - 0.66));
                c = over(c, float3(0.2, 0.21, 0.23), band(p));
                float seg = sdBox(q, float2(L / n * 0.5 - 0.22, 0.27)) - 0.06;
                float lit = step((id + 1.0) / n, lvl + 0.001);
                float front = step(id / n, lvl) * (1.0 - lit);
                float blink = step(0.5, fract(uT * 4.0));
                float fl = full * (1.0 - smoothstep(0.75, 0.9, u));
                float3 on = mix(float3(1.0, 0.78, 0.16), float3(1.0, 0.95, 0.7), fl);
                float3 sc = mix(float3(0.32, 0.33, 0.35), on, max(lit, front * blink * 0.7));
                c = over(c, sc, fill(seg));
                c = over(c, float3(1.0, 0.95, 0.75), fill(abs(q.y - 0.12) - 0.05) * fill(seg) * lit * 0.5);
                // The bolt at the charge front, standing inward over the gap.
                float2 b = at(p, lvl * (1.0 - full));
                b.y = -b.y;
                float sh = 0.06 * (hash(floor(uT * 12.0)) - 0.5);
                b -= float2(sh, 0.2 + 0.05 * sin(uT * TAU * 2.0));
                b /= 1.35 + 0.3 * fl;
                float bolt = min(chgTri(b, float2(0.35, 1.65), float2(-0.45, 0.6), float2(0.2, 0.62)),
                                 chgTri(b, float2(-0.2, 0.78), float2(0.45, 0.8), float2(-0.35, -0.3)));
                c = over(c, float3(0.07, 0.07, 0.08), fill(bolt - 0.14));
                c = over(c, float3(1.0, 0.86, 0.25), fill(bolt));
                c = over(c, float3(1.0, 0.97, 0.8), fill(bolt + 0.08) * step(0.0, b.x * 0.5 - b.y * 0.2 + 0.25));
                // A spark arcing along the casing just ahead of the front.
                float2 f = at(p, lvl);
                float i0 = floor(f.x * 2.5), fr = fract(f.x * 2.5), fk = floor(uT * 12.0);
                float j = mix(hash(i0 + fk * 7.1), hash(i0 + 1.0 + fk * 7.1), fr) - 0.5;
                float arc = fill(abs(-f.y - j * 0.8) - 0.05) * step(0.4, f.x) * step(f.x, 2.4) * (1.0 - full);
                c = over(c, float3(1.0, 0.96, 0.8), arc);
                return c;
            }
            """;

    // Charge: a dark green circuit board. Copper traces run along the edges and a few pulses of
    // current flow along them; the middle stays quiet.
    static final String CHARGE_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.05, 0.2, 0.15), float3(0.03, 0.14, 0.11), uv.y / H);
                c += (vnoise(uv * 40.0) - 0.5) * 0.015;
                float edge = max(max(smoothstep(0.3, 0.02, uv.x), smoothstep(0.7, 0.98, uv.x)), max(smoothstep(0.35, 0.0, uv.y), smoothstep(H - 0.45, H, uv.y)));
                float m = mix(0.08, 1.0, edge);
                // Traces on a grid: each cell runs across, down, or turns, chosen by a hash.
                float gs = 0.06;
                float2 g = uv / gs, gi = floor(g), gf = fract(g) - 0.5;
                float h = hash2(gi);
                float d = h < 0.4 ? abs(gf.y) : (h < 0.7 ? abs(gf.x) : min(max(abs(gf.y), -gf.x), max(abs(gf.x), -gf.y)));
                float on = step(0.25, hash2(gi + 17.0));
                float tr = fillp(d * gs - 0.003, 1.2) * on;
                float3 cu = float3(0.72, 0.6, 0.32);
                c = mix(c, cu * 0.7, tr * 0.55 * m);
                // Pads at some cell corners.
                float pad = length(fract(g + 0.5) - 0.5) * gs - 0.007;
                float ph = step(0.82, hash2(floor(g + 0.5) + 5.0));
                c = mix(c, cu, fillp(pad, 1.2) * ph * m * 0.8);
                c = mix(c, c * 0.3, fillp(pad + 0.0035, 1.2) * ph * m);
                // Current: bright pulses running along the rows and columns.
                float row = h < 0.4 ? g.x : g.y;
                float sp = h < 0.4 ? 1.0 : -1.0;
                float per = 10.0 + 10.0 * floor(hash(gi.y * 3.1 + gi.x * 0.0) * 3.0);
                float pulse = fract((row * 0.08) * sp - t / per + hash(h < 0.4 ? gi.y : gi.x));
                float pl = smoothstep(0.9, 1.0, pulse) * step(pulse, 0.995);
                c = mix(c, float3(1.0, 0.92, 0.6), tr * pl * m * 0.8);
                // A chip at the bottom.
                float chip = sdBox(uv - float2(0.72, H - 0.16), float2(0.12, 0.06)) - 0.008;
                c = mix(c, float3(0.06, 0.07, 0.07), fillp(chip, 1.5));
                float pins = step(0.5, fract(uv.x / 0.02)) * step(abs(uv.y - (H - 0.16)) - 0.06, 0.014) * step(abs(uv.x - 0.72), 0.11);
                c = mix(c, float3(0.7, 0.7, 0.68), pins * (1.0 - fillp(chip, 1.5)));
                return c;
            }
            """;

    // Ninja: a dark indigo band wrapped like cloth. A little ninja (masked head, red headband tails
    // flying) dashes round, a spinning shuriken ahead of it and puffs of smoke behind.
    static final String NINJA_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                float4 c = float4(0.0);
                c = over(c, float3(0.04, 0.04, 0.07), fill(abs(v) - 0.64));
                float wr = fract(a * fit(1.2) + v * 0.35);
                float3 cloth = mix(float3(0.13, 0.15, 0.25), float3(0.2, 0.23, 0.35), smoothstep(0.1, 0.5, wr) * (1.0 - smoothstep(0.55, 0.95, wr)));
                c = over(c, cloth, band(p));
                                float pos = uT / 6.0;
                // Smoke puffs left behind.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float k = fract(uT / 1.5 + fi / 3.0);
                    float2 s = at(p, pos - (1.8 + k * 3.6) / L);
                    s.y = -s.y;
                    float r = 0.35 + 0.5 * k;
                    float pd = min(sdCircle(s - float2(0.0, 0.45), r), sdCircle(s - float2(0.35 * r, 0.45 + 0.5 * r), r * 0.7));
                    c = over(c, mix(float3(0.85, 0.85, 0.88), float3(0.55, 0.56, 0.62), k), fill(pd) * (1.0 - k) * 0.85);
                }
                // The ninja.
                float2 q = at(p, pos);
                q.y = -q.y;
                q.y -= 0.1 * abs(sin(uT * TAU * 2.0));
                q /= 1.6;
                float fl = sin(uT * TAU * 3.0 - q.x * 3.0);
                float t1 = sdSeg(q, float2(-0.45, 0.95), float2(-1.25, 1.1 + 0.15 * fl)) - 0.08;
                float t2 = sdSeg(q, float2(-0.45, 0.88), float2(-1.1, 0.7 + 0.15 * fl)) - 0.07;
                float head = sdCircle(q - float2(0.0, 0.75), 0.62);
                c = over(c, float3(0.03, 0.03, 0.05), fill(min(head, min(t1, t2)) - 0.13) * 0.95);
                c = over(c, float3(0.78, 0.16, 0.13), fill(min(t1, t2)));
                c = over(c, float3(0.13, 0.14, 0.22), fill(head));
                c = over(c, float3(0.78, 0.16, 0.13), fill(max(head, abs(q.y - 1.1) - 0.08)));
                float slit = max(head + 0.06, max(abs(q.y - 0.78) - 0.13, -q.x - 0.05));
                c = over(c, float3(0.96, 0.8, 0.64), fill(slit));
                c = over(c, float3(0.05), fill(sdEllipse(q - float2(0.35, 0.79), float2(0.07, 0.09))));
                c = over(c, float3(0.05), fill(sdEllipse(q - float2(0.08, 0.79), float2(0.06, 0.09))));
                // The shuriken, ahead and spinning.
                float2 sq = at(p, pos + 3.2 / L);
                sq.y = -sq.y;
                sq = rot(sq - float2(0.0, 0.6), uT * TAU * 2.0) / 1.35;
                float an = atan(sq.y, sq.x);
                float bl = pow(abs(cos(2.0 * an)), 6.0);
                float star = length(sq) - (0.24 + 0.5 * bl);
                c = over(c, float3(0.04, 0.04, 0.06), fill(star - 0.12));
                float3 steel = mix(float3(0.5, 0.53, 0.58), float3(0.85, 0.87, 0.9), step(0.0, sin(4.0 * an)));
                c = over(c, steel, fill(star));
                c = over(c, float3(0.04, 0.04, 0.06), fill(length(sq) - 0.09));
                return c;
            }
            """;

    // Ninja: night over tiled rooftops with upturned eaves, a big pale moon and drifting cloud;
    // paper windows glow warm, and once a minute a shadow leaps across the roofs.
    static final String NINJA_CHAT = """
            float njRoof(float x, float w, float y0, float sd) {
                float id = floor(x / w);
                float xn = (fract(x / w) - 0.5) * 2.0;
                float top = y0 - 0.06 * hash(id + sd);
                float ax = max(abs(xn) - 0.12, 0.0) / 0.78;
                float roof = top + 0.065 * sqrt(min(ax, 1.0)) - 0.025 * smoothstep(0.75, 1.0, ax) * ax;
                return ax > 1.0 ? top + 0.08 : roof;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.06, 0.08, 0.16), float3(0.26, 0.3, 0.4), smoothstep(0.2, H - 0.3, uv.y));
                float2 mo = float2(0.28, 0.24);
                float md = length(uv - mo);
                c = mix(c, float3(0.93, 0.9, 0.8), fillp(md - 0.11, 2.0));
                float cl = fbm(float2(uv.x * 2.5 - t / 120.0 * 2.5, uv.y * 7.0));
                c = mix(c, float3(0.2, 0.24, 0.34), smoothstep(0.5, 0.8, cl) * smoothstep(0.4, 0.2, abs(uv.y - 0.3)) * 0.7);
                // Far roofs, then near roofs with a wall below.
                float f = njRoof(uv.x + 0.13, 0.33, H - 0.46, 1.0);
                c = mix(c, float3(0.1, 0.12, 0.2), fillp(f - uv.y, 1.5));
                float n = njRoof(uv.x, 0.42, H - 0.3, 7.0);
                float ny = uv.y - n;
                c = mix(c, float3(0.04, 0.05, 0.09), fillp(-ny, 1.5));
                float xn = fract(uv.x / 0.42) - 0.5;
                float top = H - 0.3 - 0.06 * hash(floor(uv.x / 0.42) + 7.0);
                float win = sdBox(float2(xn * 0.42, uv.y - (top + 0.15)), float2(0.035, 0.028));
                float lit = step(0.4, hash(floor(uv.x / 0.42) + 3.0));
                c = mix(c, float3(0.85, 0.62, 0.35), fillp(win, 1.5) * lit * 0.6);
                c = mix(c, float3(0.04, 0.05, 0.09), fillp(abs(xn * 0.42) - 0.002, 1.0) * fillp(win, 1.5) * lit);
                // The shadow leaping across once a minute.
                float k = fract(t / 60.0);
                float sx = -0.1 + k * 12.0;
                float hop = abs(sin(sx * 7.0));
                float2 so = float2(sx, njRoof(sx, 0.42, H - 0.3, 7.0) - 0.03 - hop * 0.07);
                float2 sq = (uv - so) / 2.0;
                float fig = min(sdCircle(sq - float2(0.0, -0.022), 0.011), sdEllipse(sq, float2(0.016, 0.012)));
                fig = min(fig, sdSeg(sq, float2(-0.005, 0.005), float2(-0.02, 0.018 - hop * 0.01)) - 0.004);
                c = mix(c, float3(0.02, 0.02, 0.04), fillp(fig, 1.2) * step(sx, 1.1));
                return c;
            }
            """;

    // Sea: the ring is a strip of sea with a cream crest rolling round its outer edge and kelp
    // swaying inside it; a little coral octopus swims round with its arms trailing.
    static final String SEA_RING = """
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                float4 c = float4(0.0);
                float k = fit(2.0);
                float ph = fract(a * k - uT / 4.0);
                float crest = 0.38 - 0.3 * (1.0 - ph) * smoothstep(0.0, 0.12, ph);
                c = over(c, float3(0.03, 0.12, 0.16), fill(abs(v) - 0.64));
                float3 sea = mix(float3(0.05, 0.38, 0.46), float3(0.2, 0.62, 0.66), clamp(v + 0.5, 0.0, 1.0));
                c = over(c, sea, band(p));
                c = over(c, float3(0.97, 0.93, 0.82), fill(crest - v) * band(p));
                c = over(c, float3(0.6, 0.85, 0.85), fill(abs(v - crest + 0.22) - 0.04) * band(p) * 0.6);
                // Kelp in some cells, swaying.
                float id;
                float2 q = cells(p, fit(5.0), 0.0, id);
                float on = step(0.45, hash(id * 3.3));
                float sw = (0.2 * sin(uT * TAU / 4.0 + id) + 0.12 * sin(q.y * 5.0 + uT * TAU / 2.0)) * (-q.y - 0.3);
                float kelp = abs(q.x - sw) - 0.12 * clamp(-q.y * 0.6 + 0.6, 0.2, 1.0);
                kelp = max(kelp, max(q.y + 0.3, -q.y - 1.3 - 0.3 * hash(id)));
                c = over(c, float3(0.03, 0.12, 0.1), fill(kelp - 0.1) * on * 0.9);
                c = over(c, float3(0.25, 0.55, 0.35), fill(kelp) * on);
                // The octopus.
                float2 o = at(p, uT / 12.0);
                o.y = -o.y;
                o.y -= 0.12 * sin(uT * TAU / 1.5);
                o /= 1.6;
                float dA = 9.0;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float y0 = 0.25 + 0.22 * fi;
                    float wv = 0.13 * sin(o.x * 4.0 + uT * TAU / 1.5 + fi * 1.7);
                    float tp = clamp((o.x + 1.6) / 1.6, 0.0, 1.0);
                    float arm = max(abs(o.y - y0 - wv * (1.0 - tp)) - 0.04 - 0.08 * tp, max(-o.x - 1.6, o.x - 0.1));
                    dA = min(dA, arm);
                }
                float head = sdEllipse(rot(o - float2(0.25, 0.75), -0.35), float2(0.68, 0.55));
                float d = smin(head, dA, 0.12);
                c = over(c, float3(0.22, 0.06, 0.05), fill(d - 0.13) * 0.95);
                float2 he = rot(o - float2(0.25, 0.75), -0.35) / float2(0.68, 0.55);
                float3 hn = normalize(float3(he, sqrt(max(1.0 - dot(he, he), 0.0)) + 0.1));      // the mantle lit as a soft ball
                float hdl = max(dot(hn, normalize(float3(-0.35, 0.6, 0.72))), 0.0) * step(head, dA + 0.05) + step(dA + 0.05, head) * 0.6;
                float3 oc = mix(float3(0.9, 0.36, 0.3), float3(1.0, 0.55, 0.45), clamp(o.y - 0.4, 0.0, 1.0));
                oc = oc * (0.55 + 0.6 * hdl) + float3(1.0, 0.92, 0.88) * pow(hdl, 16.0) * 0.5;
                c = over(c, oc, fill(d));
                c = over(c, float3(1.0, 0.75, 0.65), fill(sdCircle(o - float2(0.05, 1.05), 0.1)) * 0.8);
                c = over(c, float3(1.0), fill(sdCircle(o - float2(0.58, 0.72), 0.17)));
                c = over(c, float3(0.06, 0.05, 0.08), fill(sdCircle(o - float2(0.63, 0.7), 0.09)));
                return c;
            }
            """;

    // Sea: a reef from the side. Light rays wave down from the surface, kelp sways at the edges,
    // coral grows along the sandy bottom and bubbles rise; the octopus drifts past once in a while.
    static final String SEA_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.2, 0.58, 0.64), float3(0.04, 0.24, 0.34), smoothstep(0.0, H, uv.y));
                // Light rays from the surface.
                float ray = sin((uv.x + uv.y * 0.35) * 14.0 + sin(t * TAU / 40.0) * 1.5) * sin((uv.x - uv.y * 0.2) * 9.0 - t * TAU / 60.0);
                c += float3(0.1, 0.14, 0.12) * smoothstep(0.2, 1.0, ray) * smoothstep(H * 0.7, 0.0, uv.y);
                // Sand.
                float sd = H - 0.13 - 0.03 * sin(uv.x * 5.0 + 1.0);
                c = mix(c, float3(0.86, 0.76, 0.56), fillp(sd - uv.y, 2.0));
                // Coral fans and lumps along the bottom.
                float n = vnoise(uv * 18.0);
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float2 o = float2(0.12 + 0.26 * fi + 0.06 * hash(fi), H - 0.14);
                    float r = 0.07 + 0.04 * hash(fi * 3.1);
                    float2 cq = uv - o;
                    float ang = atan(cq.x, -cq.y);
                    float fing = pow(abs(cos(ang * 3.5 + fi)), 0.6);
                    float d = length(cq * float2(1.0, 0.8)) - r * (0.45 + 0.55 * fing) + (n - 0.5) * 0.02;
                    d = max(d, uv.y - o.y - 0.02);
                    float3 cc = fi == 1.0 || fi == 3.0 ? float3(0.98, 0.52, 0.42) : float3(0.98, 0.7, 0.5);
                    c = mix(c, cc * 0.75, fillp(d, 2.0));
                    c = mix(c, cc, fillp(d + 0.008, 2.0));
                }
                // Kelp at both sides.
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float kx = fi < 2.0 ? 0.03 + fi * 0.07 : 0.9 + (fi - 2.0) * 0.07;
                    float sw = sin(uv.y * 6.0 + t * TAU / 20.0 + fi * 2.0) * 0.02 * (H - uv.y);
                    float d = abs(uv.x - kx - sw) - 0.012;
                    d = max(d, (H * (0.35 + 0.2 * hash(fi))) - uv.y);
                    c = mix(c, float3(0.15, 0.42, 0.3), fillp(d, 1.5) * 0.9);
                }
                // Bubbles rising by the kelp.
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float per = fi < 2.0 ? 20.0 : 30.0;
                    float k = fract(t / per + hash(fi * 5.1));
                    float2 o = float2((fi < 2.0 ? 0.08 : 0.9) + 0.015 * sin(k * 30.0) + fi * 0.01, (H - 0.2) * (1.0 - k));
                    float d = abs(length(uv - o) - 0.008) - 0.0015;
                    c = mix(c, float3(0.85, 0.97, 1.0), fillp(d, 1.0) * 0.7);
                }
                // The octopus drifts across once every 120 s.
                float k = fract(t / 120.0);
                float2 o = float2(1.15 - k * 1.3, H * 0.55 + 0.04 * sin(t * TAU / 10.0));
                float2 q = uv - o;
                float head = sdEllipse(q - float2(0.0, -0.015), float2(0.03, 0.026));
                float arms = max(max(abs(q.x) - 0.026 + q.y * 0.3, abs(q.y - 0.02) - 0.022), (abs(sin(q.x * 190.0 + sin(q.y * 120.0 + t * 2.0))) - 0.5) * 0.006);
                c = mix(c, float3(0.95, 0.5, 0.42), fillp(min(head, arms), 1.5) * 0.85);
                return c;
            }
            """;
}
