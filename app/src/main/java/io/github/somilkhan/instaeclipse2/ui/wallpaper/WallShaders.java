package io.github.somilkhan.instaeclipse2.ui.wallpaper;

/**
 * Live chat wallpapers: small procedural AGSL programs (RuntimeShader, Android 13+) drawn full
 * screen behind a DM chat.
 *
 * Every program has the same uniforms: {@code uRes} (canvas size in pixels), {@code uTime}
 * (seconds, the caller keeps it below an hour), {@code uTilt} (phone tilt -1..1 for a few % of
 * parallax) and {@code uDark} (1 dark mode, 0 light mode). Sizes are relative to the canvas
 * height so a half resolution canvas looks the same. Each program is {@link #LIB} + its own body
 * and stays small: Android 13 refuses programs that unroll too large.
 *
 * {@link #palette} and {@link #luma} were measured from renders of the programs and give the
 * gradient shown on older Android and while loading, and the brightness used for the scrim.
 */
public final class WallShaders {

    private WallShaders() {}

    /** Stable ids, saved in the prefs: only ever append. */
    public static final String[] KEYS = {
            "aurora", "liquid", "starfield", "rain", "waves", "bokeh", "nebula", "lava",
            "coderain", "snow", "fireflies", "geodrift", "silk", "caustics", "sunset", "sakura",
            "ink", "topo", "dunes", "meteors", "bubbles", "embers", "horizon", "northern",
    };

    public static final String[] EN_NAMES = {
            "Aurora", "Liquid gradient", "Starfield", "Rain on glass", "Waves", "Bokeh", "Nebula", "Lava lamp",
            "Code rain", "Snow", "Fireflies", "Geometric drift", "Silk", "Caustics", "Sunset clouds", "Sakura",
            "Ink in water", "Topographic", "Dunes", "Meteor shower", "Bubbles", "Embers", "Retro horizon", "Northern lights",
    };

    static final String LIB = """
        uniform float2 uRes;
        uniform float uTime;
        uniform float2 uTilt;
        uniform float uDark;
        float h21(float2 p) { float3 q = fract(float3(p.xyx) * 0.1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
        float2 h22(float2 p) { float3 q = fract(float3(p.xyx) * float3(0.1031, 0.1030, 0.0973)); q += dot(q, q.yzx + 33.33); return fract((q.xx + q.yz) * q.zy); }
        float vn(float2 p) {
            float2 i = floor(p); float2 f = fract(p); float2 u = f * f * (3.0 - 2.0 * f);
            return mix(mix(h21(i), h21(i + float2(1.0, 0.0)), u.x), mix(h21(i + float2(0.0, 1.0)), h21(i + float2(1.0, 1.0)), u.x), u.y);
        }
        float fbm(float2 p) {
            float s = 0.0; float a = 0.5;
            for (float i = 0.0; i < 4.0; i += 1.0) { s += a * vn(p); p = float2(1.6 * p.x - 1.2 * p.y, 1.2 * p.x + 1.6 * p.y) + 7.3; a *= 0.5; }
            return s / 0.9375;
        }
        float3 LD(float3 l, float3 d) { return mix(l, d, uDark); }
        // Up is +y, the centre is 0, the height runs -0.5..0.5.
        float2 uvOf(float2 p) { return float2(p.x - 0.5 * uRes.x, 0.5 * uRes.y - p.y) / uRes.y; }
        half4 outc(float3 c, float2 p) { c += (h21(p) - 0.5) / 255.0; return half4(half3(clamp(c, 0.0, 1.0)), 1.0); }
        """;

    // Soft curtains of light over a night sky; a pale dawn with mint veils in light mode.
    static final String AURORA = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime; float y = uv.y + 0.5;
            float3 col = mix(LD(float3(0.97, 0.93, 0.88), float3(0.03, 0.06, 0.08)), LD(float3(0.80, 0.87, 0.94), float3(0.015, 0.03, 0.06)), y);
            float2 sq = uv * 70.0 + uTilt * 0.5; float2 sid = floor(sq);
            float2 sf = fract(sq) - 0.5 - (h22(sid) - 0.5) * 0.6;
            col += uDark * step(0.88, h21(sid)) * smoothstep(0.14, 0.0, length(sf)) * 0.3 * y;
            for (float k = 0.0; k < 3.0; k += 1.0) {
                float x = uv.x * (1.0 + 0.3 * k) + uTilt.x * 0.02 * (3.0 - k) + k * 4.7;
                float base = -0.06 + 0.11 * k + 0.16 * (vn(float2(x * 1.3 + t * 0.02, k * 3.1)) - 0.5);
                float h = uv.y - base;
                float rays = 0.5 + 0.5 * vn(float2(x * 18.0 + t * 0.04, k * 7.3 + 1.0));
                float body = vn(float2(x * 2.4 - t * 0.03, k * 5.1 + 2.0));
                float a = smoothstep(-0.015, 0.02, h) * exp(-max(h, 0.0) * (6.0 + 2.0 * k)) * rays * (0.3 + 0.7 * body);
                float3 cc = mix(LD(float3(0.62, 0.88, 0.80), float3(0.14, 0.52, 0.40)), LD(float3(0.74, 0.82, 0.93), float3(0.08, 0.24, 0.38)), clamp(h * 5.0, 0.0, 1.0));
                col = mix(col, cc, a * 0.75);
            }
            return outc(col, p);
        }
        """;

    // Three colours slowly folding through each other, like paint in oil.
    static final String LIQUID = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) * 1.1 + uTilt * 0.02; float t = uTime;
            float2 w = float2(fbm(uv + float2(0.0, t * 0.018)), fbm(uv + float2(5.2, 1.3) - float2(t * 0.015, 0.0)));
            float v = fbm(uv * 0.9 + 1.7 * w + t * 0.008);
            float3 c1 = LD(float3(0.98, 0.86, 0.78), float3(0.06, 0.16, 0.18));
            float3 c2 = LD(float3(0.80, 0.87, 0.95), float3(0.045, 0.06, 0.12));
            float3 c3 = LD(float3(0.97, 0.94, 0.88), float3(0.27, 0.15, 0.10));
            float3 col = mix(c1, c2, smoothstep(0.30, 0.70, v));
            col = mix(col, c3, smoothstep(0.50, 0.85, w.x) * 0.8);
            col *= 0.96 + 0.06 * smoothstep(0.3, 0.7, w.y);
            return outc(col, p);
        }
        """;

    // A deep sky with three layers of quiet stars and a faint band of the galaxy.
    static final String STARFIELD = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.90, 0.88, 0.90), float3(0.03, 0.04, 0.07)), LD(float3(0.66, 0.74, 0.86), float3(0.01, 0.015, 0.035)), uv.y + 0.5);
            float band = exp(-pow(abs(uv.x * 0.8 + uv.y * 0.9 - 0.05), 2.0) * 18.0);
            float haze = fbm(uv * 3.0 + float2(t * 0.003, 0.0)) * band;
            col = mix(col, LD(float3(0.95, 0.92, 0.94), float3(0.10, 0.11, 0.15)), haze * 0.8);
            for (float k = 0.0; k < 3.0; k += 1.0) {
                float s = 22.0 + 20.0 * k;
                float2 q = uv * s + uTilt * (0.012 * (3.0 - k)) * s + float2(t * 0.004 * s / (k + 1.0), 0.0);
                float2 id = floor(q); float2 h = h22(id + k * 31.0);
                float2 f = fract(q) - 0.5 - (h - 0.5) * 0.7;
                float r = (0.04 + 0.05 * h.x) * (1.0 + 0.3 * (2.0 - k));
                float tw = 0.7 + 0.3 * sin(t * (0.6 + h.y) + h.x * 6.28);
                float b = step(h21(id + 7.0 + k), 0.2) * exp(-dot(f, f) / (r * r)) * tw * (1.0 - 0.25 * k);
                float3 sc = mix(float3(1.0, 0.92, 0.82), float3(0.82, 0.90, 1.0), h.y);
                col = mix(col, LD(float3(1.0), sc), b * mix(0.9, 0.75, uDark));
            }
            return outc(col, p);
        }
        """;

    // Fogged glass with drops that bend the blurred city (a grey green garden by day) behind it.
    static final String RAIN = """
        float3 behind(float2 uv) {
            float3 c = mix(LD(float3(0.62, 0.68, 0.66), float3(0.04, 0.05, 0.08)), LD(float3(0.86, 0.88, 0.90), float3(0.08, 0.08, 0.12)), uv.y + 0.5);
            float n = vn(uv * 4.0 + 3.0);
            float m = vn(uv * 7.0 - 5.0);
            c = mix(c, LD(float3(0.50, 0.58, 0.50), float3(0.42, 0.24, 0.10)), smoothstep(0.55, 0.85, n) * 0.6);
            c = mix(c, LD(float3(0.94, 0.90, 0.84), float3(0.10, 0.20, 0.30)), smoothstep(0.6, 0.9, m) * 0.5);
            return c;
        }
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float2 nrm = float2(0.0); float drop = 0.0; float clear = 0.0;
            // still drops that come and go
            float2 q = uv * 26.0; float2 id = floor(q); float2 h = h22(id);
            float r = 0.10 + 0.18 * h21(id + 1.7);
            float2 d = fract(q) - 0.5 - (h - 0.5) * (1.0 - 2.0 * r);
            float life = fract(t * 0.04 + h.x * 7.0);
            float on = step(0.5, h.y) * smoothstep(0.0, 0.15, life) * smoothstep(1.0, 0.7, life);
            float dl = length(d) / r;
            float m = smoothstep(1.0, 0.8, dl) * on;
            nrm += d / r * m; drop = max(drop, m);
            // sliding drops with a wet trail
            float2 g = float2(uv.x * 5.0, uv.y * 1.6);
            float cx = floor(g.x); float hc = h21(float2(cx, 3.0));
            g.y += hc * 3.0 + t * 0.02;
            float2 cid = float2(cx, floor(g.y)); float2 st = fract(g) - float2(0.5, 0.0);
            float3 n3 = float3(h21(cid), h21(cid + 5.3), h21(cid + 9.1));
            float x = (n3.x - 0.5) * 0.5 + 0.06 * sin(g.y * 9.0 + n3.z * 6.0);
            float ph = fract(t * (0.04 + 0.05 * n3.z) + n3.y);
            float yy = 1.0 - smoothstep(0.0, 1.0, ph) * 0.9 - 0.05;
            float act = step(0.45, n3.y);
            float2 dd = (st - float2(x, yy)) * float2(5.0 / 1.6, 1.0) * 6.0;
            float md = smoothstep(1.0, 0.75, length(dd)) * act;
            nrm += dd * md; drop = max(drop, md);
            float tr = smoothstep(0.08, 0.02, abs(st.x - x)) * step(yy, st.y) * smoothstep(1.0, yy, st.y) * act;
            clear = max(clear, tr);
            float bead = smoothstep(0.35, 0.15, length(float2((st.x - x) * 18.0, fract(st.y * 14.0) - 0.5))) * tr * step(0.5, h21(cid + floor(st.y * 14.0)));
            nrm += float2(0.0, 0.3) * bead; drop = max(drop, bead * 0.8);
            float3 bg = behind(uv + uTilt * 0.02 - nrm * 0.05);
            float3 fog = mix(bg, LD(float3(0.90, 0.92, 0.93), float3(0.10, 0.11, 0.13)), 0.45 * (1.0 - max(clear * 0.7, drop * 0.55)));
            float3 col = fog;
            float2 nn = nrm / (length(nrm) + 0.0001); float edge = clamp(length(nrm), 0.0, 1.0);
            col += drop * smoothstep(0.2, 1.0, dot(nn, float2(0.2, -1.0))) * edge * mix(0.10, 0.08, uDark);
            col -= drop * smoothstep(0.4, 1.0, dot(nn, float2(-0.3, 1.0))) * edge * mix(0.07, 0.03, uDark);
            return outc(col, p);
        }
        """;

    // Layered swells of the sea, the far ones paler in the haze.
    static final String WAVES = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.97, 0.93, 0.88), float3(0.06, 0.09, 0.13)), LD(float3(0.86, 0.91, 0.95), float3(0.03, 0.05, 0.09)), smoothstep(0.1, 0.5, uv.y));
            for (float k = 0.0; k < 6.0; k += 1.0) {
                float x = uv.x + uTilt.x * 0.006 * k;
                float yk = 0.22 - k * 0.13 + uTilt.y * 0.004 * k;
                float c = yk + 0.022 * sin(x * 3.1 + t * 0.15 + k * 1.7) + 0.012 * sin(x * 7.3 - t * 0.22 + k * 2.9) + 0.006 * sin(x * 13.0 + t * 0.3 + k);
                float dpt = c - uv.y;
                float f = k / 5.0;
                float3 lc = mix(LD(float3(0.78, 0.89, 0.90), float3(0.09, 0.17, 0.22)), LD(float3(0.48, 0.68, 0.78), float3(0.02, 0.07, 0.11)), f);
                lc = mix(lc, LD(float3(0.96, 0.97, 0.95), lc * 1.6 + 0.02), exp(-dpt * 60.0) * 0.5);
                lc *= 1.0 - 0.10 * smoothstep(0.0, 0.12, dpt);
                col = mix(col, lc, smoothstep(-0.0015, 0.0015, dpt));
            }
            return outc(col, p);
        }
        """;

    // Out of focus city lights: soft discs drifting over a warm dark.
    static final String BOKEH = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.96, 0.90, 0.86), float3(0.06, 0.04, 0.035)), LD(float3(0.98, 0.96, 0.92), float3(0.025, 0.025, 0.035)), uv.y + 0.5);
            for (float k = 0.0; k < 3.0; k += 1.0) {
                float s = 3.0 + 2.5 * k;
                float2 q = uv * s + uTilt * (0.02 * (3.0 - k)) * s + float2(t * 0.012, t * 0.02) * (1.0 + 0.4 * k) + k * 13.0;
                float2 id = floor(q); float2 h = h22(id);
                float r = 0.18 + 0.22 * h.x;
                float2 f = fract(q) - 0.5 - (h - 0.5) * (1.0 - 2.0 * r);
                float d = length(f);
                float disc = smoothstep(r, r * 0.9, d) * (0.85 + 0.15 * smoothstep(r * 0.5, r, d));
                float on = step(0.45, h21(id + 4.0)) * (0.6 + 0.4 * sin(t * 0.25 + h.y * 6.28));
                float3 dc = mix(LD(float3(1.0, 0.80, 0.70), float3(0.55, 0.32, 0.12)), LD(float3(1.0, 1.0, 0.97), float3(0.42, 0.30, 0.20)), h.y);
                col = mix(col, dc, disc * on * mix(0.45, 0.35, uDark) * (0.6 + 0.2 * k));
            }
            return outc(col, p);
        }
        """;

    // Slow clouds of gas and dust: teal and rust over deep space, sand and sky by day.
    static final String NEBULA = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.015; float t = uTime;
            float2 q = uv * 1.8;
            float w = fbm(q * 0.7 + float2(t * 0.006, -t * 0.004));
            float n = fbm(q + w * 1.6 - float2(0.0, t * 0.005));
            float3 col = LD(float3(0.94, 0.93, 0.91), float3(0.015, 0.02, 0.04));
            col = mix(col, LD(float3(0.76, 0.85, 0.91), float3(0.06, 0.22, 0.25)), smoothstep(0.3, 0.75, n));
            col = mix(col, LD(float3(0.95, 0.83, 0.75), float3(0.30, 0.12, 0.07)), smoothstep(0.5, 0.95, n * w * 1.7) * 0.85);
            float dust = smoothstep(0.55, 0.75, vn(q * 3.0 + w * 2.0));
            col *= 1.0 - dust * mix(0.06, 0.25, uDark);
            float2 sq = uvOf(p) * 80.0 + uTilt * 0.6; float2 id = floor(sq);
            float2 f = fract(sq) - 0.5 - (h22(id) - 0.5) * 0.6;
            col += uDark * step(0.92, h21(id)) * smoothstep(0.13, 0.0, length(f)) * 0.35;
            return outc(col, p);
        }
        """;

    // Wax blobs rising and sinking in warm glass.
    static final String LAVA = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime; float A = uRes.x / uRes.y;
            float fld = 0.0;
            for (float i = 0.0; i < 7.0; i += 1.0) {
                float hx = h21(float2(i, 1.3)); float hy = h21(float2(i, 7.9));
                float2 c = float2((hx - 0.5) * A * 0.75 + 0.03 * sin(t * 0.17 + i), sin(t * (0.035 + 0.03 * hy) + i * 1.9) * 0.43);
                float r = 0.035 + 0.035 * hy;
                float2 d = uv - c - uTilt * 0.01; d.y *= 0.85;
                fld += r * r / (dot(d, d) + 0.0001);
            }
            fld += 0.004 / ((uv.y + 0.53) * (uv.y + 0.53) + 0.001);
            fld += 0.002 / ((0.54 - uv.y) * (0.54 - uv.y) + 0.001);
            float3 bg = mix(LD(float3(0.98, 0.91, 0.84), float3(0.13, 0.04, 0.04)), LD(float3(0.98, 0.95, 0.90), float3(0.07, 0.025, 0.035)), uv.y + 0.5);
            bg = mix(bg, LD(float3(0.99, 0.86, 0.78), float3(0.16, 0.06, 0.04)), (1.0 - exp(-fld * 0.6)) * 0.7);
            float wax = smoothstep(0.92, 1.08, fld);
            float3 wc = mix(LD(float3(0.96, 0.66, 0.56), float3(0.30, 0.09, 0.05)), LD(float3(0.98, 0.76, 0.64), float3(0.40, 0.15, 0.07)), smoothstep(1.0, 3.0, min(fld, 3.0)) * 0.6);
            float3 col = mix(bg, wc, wax);
            col *= 1.0 - 0.10 * pow(abs(uv.x) / (0.5 * A), 2.0);
            return outc(col, p);
        }
        """;

    // Falling columns of our own blocky glyphs, quiet green on near black (grey green on paper).
    static final String CODERAIN = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.01; float t = uTime;
            float2 q = float2(uv.x * 30.0 / 0.62, -uv.y * 30.0);
            float cx = floor(q.x); float hc = h21(float2(cx, 2.0));
            float cy = floor(q.y); float2 f = fract(q);
            float L = 24.0 + 22.0 * hc;
            float head = fract(t * (1.2 + 1.8 * h21(float2(cx, 5.0))) / L + hc) * L;
            float dist = mod(head - cy - q.y * 0.0, L);
            float trail = exp(-dist / (6.0 + 8.0 * hc)) * step(0.0, dist);
            float2 cell = float2(cx, cy);
            float gl = floor(t * (0.15 + 0.6 * h21(cell + 3.0)) + h21(cell) * 9.0);
            float gx = floor((f.x - 0.12) / 0.76 * 3.0); float gy = floor((f.y - 0.12) / 0.76 * 5.0);
            float inside = step(0.0, gx) * step(gx, 2.0) * step(0.0, gy) * step(gy, 4.0);
            float mx = min(gx, 2.0 - gx) + step(0.5, h21(cell + gl * 1.7 + 11.0)) * (gx - min(gx, 2.0 - gx));
            float bit = step(0.42, h21(float2(mx * 7.0 + cx * 3.0 + gl * 13.0, gy * 11.0 + cy * 5.0)));
            float2 sub = fract(float2((f.x - 0.12) / 0.76 * 3.0, (f.y - 0.12) / 0.76 * 5.0)) - 0.5;
            float dot2 = smoothstep(0.5, 0.3, max(abs(sub.x), abs(sub.y)));
            float g = inside * bit * dot2;
            float3 col = mix(LD(float3(0.93, 0.95, 0.92), float3(0.015, 0.035, 0.03)), LD(float3(0.90, 0.93, 0.91), float3(0.01, 0.02, 0.025)), uv.y + 0.5);
            float3 gc = mix(LD(float3(0.52, 0.66, 0.58), float3(0.10, 0.34, 0.22)), LD(float3(0.34, 0.48, 0.40), float3(0.55, 0.80, 0.66)), smoothstep(1.5, 0.0, dist));
            col = mix(col, gc, g * (0.05 + 0.95 * trail) * mix(0.75, 0.85, uDark));
            return outc(col, p);
        }
        """;

    // Snow falling in three depths, the near flakes big and soft.
    static final String SNOW = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.86, 0.89, 0.92), float3(0.07, 0.09, 0.13)), LD(float3(0.70, 0.77, 0.85), float3(0.025, 0.035, 0.065)), uv.y + 0.5);
            for (float k = 0.0; k < 3.0; k += 1.0) {
                float s = 22.0 - 6.5 * k;
                float2 q = uv * s + uTilt * (0.01 * (k + 1.0)) * s;
                q.y += t * (0.025 + 0.02 * k) * s;
                q.x += sin(q.y * 0.6 + t * 0.4 + k * 2.0) * 0.25;
                float2 id = floor(q); float2 h = h22(id + k * 17.0);
                float r = (0.07 + 0.07 * h.x) * (1.0 + 0.25 * k);
                float2 f = fract(q) - 0.5 - (h - 0.5) * (1.0 - 2.0 * r);
                float flake = smoothstep(r, r * (0.4 - 0.15 * k), length(f)) * step(0.4, h.y);
                col = mix(col, LD(float3(1.0), float3(0.82, 0.86, 0.92)), flake * (0.45 + 0.2 * k));
            }
            return outc(col, p);
        }
        """;

    // Fireflies blinking over dark grass at dusk; golden pollen in a pale meadow by day.
    static final String FIREFLIES = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.88, 0.91, 0.84), float3(0.03, 0.06, 0.05)), LD(float3(0.96, 0.95, 0.90), float3(0.02, 0.03, 0.05)), uv.y + 0.5);
            float mist = fbm(uv * float2(2.0, 5.0) + float2(t * 0.01, 0.0));
            col = mix(col, LD(float3(0.98, 0.97, 0.93), float3(0.06, 0.10, 0.09)), mist * 0.4 * smoothstep(0.2, -0.4, uv.y));
            float hill = -0.30 + 0.05 * vn(float2(uv.x * 3.0 + 2.0, 1.0)) + 0.02 * vn(float2(uv.x * 9.0, 4.0));
            col = mix(col, LD(float3(0.86, 0.89, 0.80), float3(0.01, 0.025, 0.02)), smoothstep(hill + 0.004, hill - 0.004, uv.y) * mix(0.6, 1.0, uDark));
            for (float k = 0.0; k < 2.0; k += 1.0) {
                float s = 5.0 + 4.0 * k;
                float2 q = uv * s + uTilt * (0.02 * (2.0 - k)) * s + k * 9.0;
                float2 id = floor(q); float2 h = h22(id);
                float2 c = 0.28 * float2(sin(t * (0.15 + 0.2 * h.x) + h.y * 6.28), cos(t * (0.12 + 0.2 * h.y) + h.x * 6.28));
                float2 f = fract(q) - 0.5 - c;
                float blink = smoothstep(0.2, 1.0, sin(t * (0.35 + 0.3 * h.x) + h.y * 20.0));
                float g = (exp(-dot(f, f) * 700.0) * 0.8 + exp(-dot(f, f) * 90.0) * 0.3) * blink * step(0.35, h21(id + 3.0));
                col = mix(col, LD(float3(0.95, 0.80, 0.50), float3(0.85, 0.82, 0.45)), clamp(g, 0.0, 1.0) * (0.6 + 0.3 * k));
            }
            return outc(col, p);
        }
        """;

    // Faceted triangles like a low relief, catching a slowly turning light.
    static final String GEODRIFT = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.015; float t = uTime;
            float2 q = uv * 7.0 + float2(t * 0.02, t * 0.012);
            float2 s = float2(q.x + q.y * 0.57735, q.y * 1.1547);
            float2 id = floor(s); float2 f = fract(s);
            float up = step(1.0, f.x + f.y);
            float2 tid = id * 2.0 + up;
            float a = vn(tid * 0.23 + t * 0.03) * 6.28 + h21(tid) * 0.8;
            float3 n = normalize(float3(cos(a) * 0.45, sin(a) * 0.45, 1.0));
            float la = t * 0.05;
            float3 L = normalize(float3(cos(la), sin(la), 1.6));
            float lit = dot(n, L);
            float edge = smoothstep(0.0, 0.03, min(min(f.x, f.y), abs(1.0 - f.x - f.y)));
            float3 c0 = LD(float3(0.91, 0.915, 0.925), float3(0.05, 0.065, 0.085));
            float3 c1 = LD(float3(0.98, 0.97, 0.95), float3(0.12, 0.15, 0.19));
            float3 col = mix(c0, c1, smoothstep(0.75, 1.0, lit));
            col = mix(col, LD(float3(0.94, 0.89, 0.83), float3(0.07, 0.12, 0.13)), smoothstep(0.55, 0.85, vn(uv * 2.0 + t * 0.01)) * 0.6);
            col *= 0.985 + 0.015 * edge;
            return outc(col, p);
        }
        """;

    // Draped satin: broad folds with a soft sheen.
    static final String SILK = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.02; float t = uTime;
            float2 q = uv * 3.4;
            float ph = q.x * 2.6 + q.y * 1.1 + 1.9 * sin(q.y * 1.3 + t * 0.09) + 0.8 * sin(q.y * 2.9 - q.x * 1.1 - t * 0.07);
            float s1 = 0.5 + 0.5 * sin(ph);
            float s2 = 0.5 + 0.5 * sin(ph * 0.5 + q.y * 0.7 + t * 0.05);
            float sheen = s1 * s1 * s1;
            float3 base = LD(float3(0.87, 0.81, 0.79), float3(0.045, 0.055, 0.06));
            float3 mid = LD(float3(0.94, 0.90, 0.88), float3(0.10, 0.11, 0.115));
            float3 hi = LD(float3(1.0, 0.98, 0.96), float3(0.21, 0.20, 0.18));
            float3 col = mix(base, mid, smoothstep(0.1, 0.9, s2));
            col = mix(col, hi, sheen * (0.5 + 0.5 * s2));
            return outc(col, p);
        }
        """;;

    // Sunlight rippling on the floor of a pool.
    static final String CAUSTICS = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.02; float t = uTime * 0.25;
            float2 q = mod(uv * 6.2831 * 1.4, 6.2831) - 250.0;
            float2 i = q; float c = 1.0;
            for (float n = 0.0; n < 4.0; n += 1.0) {
                float tt = t * (1.0 - 3.5 / (n + 1.0));
                i = q + float2(cos(tt - i.x) + sin(tt + i.y), sin(tt - i.y) + cos(tt + i.x));
                c += 1.0 / length(float2(q.x / (sin(i.x + tt) / 0.005), q.y / (cos(i.y + tt) / 0.005)));
            }
            c /= 4.0;
            c = 1.17 - pow(c, 1.4);
            float v = pow(abs(c), 8.0);
            float3 col = mix(LD(float3(0.62, 0.82, 0.85), float3(0.015, 0.075, 0.10)), LD(float3(0.76, 0.90, 0.92), float3(0.03, 0.11, 0.14)), uv.y + 0.5);
            col = mix(col, LD(float3(0.97, 0.99, 0.97), float3(0.14, 0.30, 0.32)), clamp(v, 0.0, 1.0) * 0.7);
            return outc(col, p);
        }
        """;

    // Long clouds lit from below by a low sun (dusk in dark mode, a warm morning in light).
    static final String SUNSET = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime; float y = uv.y + 0.5;
            float3 col = mix(LD(float3(0.99, 0.86, 0.76), float3(0.20, 0.10, 0.09)), LD(float3(0.74, 0.82, 0.92), float3(0.03, 0.045, 0.09)), smoothstep(0.0, 0.85, y));
            float2 q = (uv + uTilt * 0.015) * float2(1.4, 3.6) + float2(t * 0.008, 0.0);
            float n = fbm(q);
            float n2 = fbm(q + float2(0.0, -0.25));
            float dens = smoothstep(0.36, 0.66, n) * smoothstep(-0.45, -0.1, uv.y) * smoothstep(0.5, 0.2, uv.y);
            float lit = clamp((n - n2) * 4.0 + 0.5, 0.0, 1.0);
            float3 shade = LD(float3(0.86, 0.80, 0.86), float3(0.07, 0.06, 0.10));
            float3 glow = LD(float3(1.0, 0.92, 0.86), float3(0.38, 0.18, 0.12));
            float3 cc = mix(shade, glow, lit * smoothstep(0.5, -0.4, uv.y));
            col = mix(col, cc, dens * 0.9);
            return outc(col, p);
        }
        """;

    // Cherry blossom petals tumbling down.
    static final String SAKURA = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.96, 0.90, 0.90), float3(0.06, 0.05, 0.06)), LD(float3(0.99, 0.97, 0.95), float3(0.03, 0.03, 0.05)), uv.y + 0.5);
            for (float k = 0.0; k < 2.0; k += 1.0) {
                float s = 7.0 - 2.5 * k;
                float2 q = uv * s + uTilt * (0.015 * (k + 1.0)) * s + float2(t * 0.03, t * 0.05) * s * (0.6 + 0.4 * k) + k * 7.0;
                q.x += sin(q.y * 0.8 + t * 0.3) * 0.2;
                float2 id = floor(q); float2 h = h22(id + k * 21.0);
                float2 f = fract(q) - 0.5 - (h - 0.5) * 0.4;
                float a = t * (0.2 + 0.4 * h.x) + h.y * 6.28;
                float2 lp = float2(cos(a) * f.x + sin(a) * f.y, -sin(a) * f.x + cos(a) * f.y);
                float flip = 0.35 + 0.65 * abs(sin(t * (0.3 + 0.4 * h.y) + h.x * 6.28));
                float2 e = lp / float2(0.20, 0.12 * flip);
                float d = length(e) - 1.0;
                d = max(d, -(length((lp - float2(0.21, 0.0)) / float2(0.06, 0.05 * flip)) - 1.0));
                float m = smoothstep(0.12, -0.12, d) * step(0.45, h21(id + 5.0));
                float3 pc = mix(LD(float3(0.96, 0.74, 0.77), float3(0.42, 0.26, 0.29)), LD(float3(0.99, 0.90, 0.90), float3(0.56, 0.40, 0.42)), clamp(0.5 + lp.x * 3.0, 0.0, 1.0));
                col = mix(col, pc, m * (0.6 + 0.3 * k));
            }
            return outc(col, p);
        }
        """;

    // Ink spreading in still water.
    static final String INK = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.015; float t = uTime;
            float2 q = uv * 1.6;
            float w = fbm(q + float2(0.0, t * 0.012));
            float n = fbm(q * 1.3 + float2(w * 2.2, -w * 1.4) + float2(t * 0.007, -t * 0.01));
            float core = smoothstep(0.38, 0.78, n);
            float wisp = exp(-abs(n - 0.42) * 22.0) * 0.6;
            float3 col = mix(LD(float3(0.96, 0.95, 0.93), float3(0.025, 0.025, 0.035)), LD(float3(0.94, 0.94, 0.93), float3(0.035, 0.04, 0.05)), uv.y + 0.5);
            float3 ink = LD(float3(0.25, 0.30, 0.44), float3(0.32, 0.35, 0.40));
            col = mix(col, ink, clamp(core * 0.55 + wisp * 0.35, 0.0, 1.0) * mix(1.0, 0.85, uDark));
            return outc(col, p);
        }
        """;

    // Contour lines of a slowly changing landscape, every fifth line drawn a little stronger.
    static final String TOPO = """
        float hgt(float2 q) { return vn(q) * 0.6 + vn(q * 2.1 + 3.0) * 0.3 + vn(q * 4.3 + 7.0) * 0.1; }
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.015; float t = uTime;
            float2 q = uv * 2.4 + float2(t * 0.006, t * 0.004);
            float e = 0.004;
            float h = hgt(q); float hx = hgt(q + float2(e, 0.0)); float hy = hgt(q + float2(0.0, e));
            float g = length(float2(hx - h, hy - h)) / e;
            float N = 14.0;
            float v = h * N;
            float lw = g * N * 0.0035;
            float d = abs(fract(v + 0.5) - 0.5);
            float line = smoothstep(lw * 1.5, lw * 0.5, d);
            float major = step(abs(mod(floor(v + 0.5), 5.0)), 0.5);
            float3 col = mix(LD(float3(0.95, 0.94, 0.90), float3(0.045, 0.06, 0.06)), LD(float3(0.92, 0.93, 0.90), float3(0.06, 0.08, 0.08)), h);
            float3 lc = LD(float3(0.74, 0.70, 0.62), float3(0.20, 0.27, 0.26));
            col = mix(col, lc, line * (0.55 + 0.45 * major));
            return outc(col, p);
        }
        """;

    // Desert dunes in layers, a lit and a shaded side to each ridge.
    static final String DUNES = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.98, 0.91, 0.82), float3(0.07, 0.08, 0.12)), LD(float3(0.85, 0.89, 0.93), float3(0.02, 0.03, 0.06)), smoothstep(0.0, 0.5, uv.y));
            for (float k = 0.0; k < 5.0; k += 1.0) {
                float x = uv.x + uTilt.x * 0.006 * k + k * 1.3 + t * 0.002 * (k + 1.0);
                float f = 2.2 + 0.7 * k;
                float ph = x * f + k * 2.0;
                float yk = 0.12 - k * 0.15;
                float r = yk + 0.05 * sin(ph) + 0.02 * sin(ph * 2.3 + 1.0);
                float slope = 0.05 * f * cos(ph) + 0.046 * f * cos(ph * 2.3 + 1.0);
                float dpt = r - uv.y;
                float sun = smoothstep(-0.05, 0.05, slope + (dpt - 0.04) * 1.5);
                float fk = k / 4.0;
                float3 lit = mix(LD(float3(0.97, 0.88, 0.77), float3(0.13, 0.13, 0.17)), LD(float3(0.93, 0.80, 0.66), float3(0.10, 0.10, 0.13)), fk);
                float3 shd = mix(LD(float3(0.90, 0.80, 0.72), float3(0.07, 0.07, 0.10)), LD(float3(0.84, 0.70, 0.60), float3(0.045, 0.045, 0.07)), fk);
                float3 lc = mix(shd, lit, sun);
                lc *= 1.0 - 0.012 * sin((uv.y * 140.0 + sin(uv.x * 9.0 + k) * 3.0)) * smoothstep(0.0, 0.05, dpt);
                col = mix(col, lc, smoothstep(-0.0015, 0.0015, dpt));
            }
            return outc(col, p);
        }
        """;

    // A sky of quiet stars with the odd meteor drawing a thin line.
    static final String METEORS = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.96, 0.90, 0.88), float3(0.05, 0.06, 0.10)), LD(float3(0.68, 0.75, 0.88), float3(0.015, 0.02, 0.045)), uv.y + 0.5);
            float2 sq = uv * 45.0 + uTilt * 0.6; float2 id = floor(sq); float2 h = h22(id);
            float2 f = fract(sq) - 0.5 - (h - 0.5) * 0.6;
            col = mix(col, LD(float3(1.0), float3(0.85, 0.88, 0.95)), step(0.86, h21(id + 2.0)) * smoothstep(0.17, 0.0, length(f)) * (0.6 + 0.3 * sin(t * h.x + h.y * 6.0)) * 0.8);
            float a = -0.55;
            float2 r = float2(cos(a) * uv.x - sin(a) * uv.y, sin(a) * uv.x + cos(a) * uv.y) + uTilt * 0.01;
            float2 g = r * float2(1.6, 14.0);
            float2 cid = floor(g); float2 cf = fract(g) - 0.5;
            float ph = fract(t * 0.06 + h21(cid + 1.0) * 17.0);
            float on = step(0.6, h21(cid + 9.0)) * step(ph, 0.15);
            float x = -0.4 + ph / 0.15 * 0.8;
            float along = x - cf.x;
            float streak = smoothstep(0.0, 0.01, along) * exp(-along * 7.0) * smoothstep(0.06, 0.0, abs(cf.y)) * smoothstep(0.15, 0.05, ph);
            col = mix(col, LD(float3(1.0), float3(0.80, 0.84, 0.90)), clamp(streak * on, 0.0, 1.0) * 0.8);
            return outc(col, p);
        }
        """;

    // Bubbles rising through clear water under faint rays of light.
    static final String BUBBLES = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.70, 0.86, 0.88), float3(0.01, 0.04, 0.06)), LD(float3(0.90, 0.96, 0.96), float3(0.03, 0.10, 0.13)), uv.y + 0.5);
            float ray = vn(float2(uv.x * 5.0 + uv.y * 1.6 + t * 0.03, 0.5)) * smoothstep(-0.4, 0.5, uv.y);
            col = mix(col, LD(float3(1.0), float3(0.08, 0.18, 0.20)), smoothstep(0.5, 0.9, ray) * 0.35);
            for (float k = 0.0; k < 2.0; k += 1.0) {
                float s = 9.0 - 3.5 * k;
                float2 q = uv * s + uTilt * (0.02 * (k + 1.0)) * s + k * 5.0;
                q.y -= t * (0.05 + 0.04 * k) * s;
                q.x += sin(q.y * 1.3 + t * 0.6 + k) * 0.12;
                float2 id = floor(q); float2 h = h22(id + k * 3.0);
                float rr = 0.12 + 0.18 * h.x;
                float2 f = fract(q) - 0.5 - (h - 0.5) * (1.0 - 2.0 * rr);
                float d = length(f) / rr;
                float on = step(0.5, h.y);
                float rim = smoothstep(0.7, 0.95, d) * smoothstep(1.0, 0.95, d);
                float fill = smoothstep(1.0, 0.95, d) * 0.12;
                float spot = smoothstep(0.3, 0.0, length(f / rr - float2(-0.4, 0.4)));
                float b = clamp(rim * 0.6 + fill + spot * 0.7, 0.0, 1.0) * on;
                col = mix(col, LD(float3(1.0), float3(0.45, 0.62, 0.66)), b * (0.5 + 0.3 * k));
            }
            return outc(col, p);
        }
        """;

    // Sparks rising from a fire below; warm dust in the sun in light mode.
    static final String EMBERS = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.98, 0.88, 0.80), float3(0.15, 0.055, 0.03)), LD(float3(0.98, 0.96, 0.93), float3(0.025, 0.022, 0.025)), smoothstep(-0.5, 0.3, uv.y));
            float heat = fbm(float2(uv.x * 3.0, uv.y * 2.0 - t * 0.05));
            col = mix(col, LD(float3(0.99, 0.84, 0.72), float3(0.22, 0.08, 0.035)), heat * smoothstep(0.0, -0.5, uv.y) * 0.5);
            for (float k = 0.0; k < 3.0; k += 1.0) {
                float s = 14.0 - 3.0 * k;
                float2 q = uv * s + uTilt * (0.012 * (k + 1.0)) * s + k * 11.0;
                q.y -= t * (0.05 + 0.03 * k) * s;
                q.x += sin(q.y * 0.9 + t * 0.7 + k * 2.0) * 0.3;
                float2 id = floor(q); float2 h = h22(id + k * 7.0);
                float2 f = fract(q) - 0.5 - (h - 0.5) * 0.6;
                float fl = 0.6 + 0.4 * sin(t * (2.0 + 3.0 * h.x) + h.y * 30.0);
                float life = smoothstep(0.5, -0.4, uv.y + h.x * 0.3);
                float e = exp(-dot(f, f) * (900.0 - 250.0 * k)) * step(0.55, h.y) * fl * life;
                col = mix(col, LD(float3(0.90, 0.62, 0.42), float3(0.95, 0.50, 0.18)), clamp(e, 0.0, 1.0) * 0.8);
            }
            return outc(col, p);
        }
        """;

    // A banded sun setting behind a grid that runs to the horizon, in muted dusty tones.
    static final String HORIZON = """
        half4 main(float2 p) {
            float2 uv = uvOf(p) + uTilt * 0.01; float t = uTime;
            float hz = -0.08;
            float3 col = mix(LD(float3(0.98, 0.86, 0.80), float3(0.16, 0.07, 0.09)), LD(float3(0.84, 0.84, 0.92), float3(0.03, 0.03, 0.06)), smoothstep(hz, 0.5, uv.y));
            float2 sc = float2(0.0, hz + 0.13);
            float sd = length(uv - sc);
            float bands = step(0.0, sin((uv.y - hz) * 120.0 + 1.0) + 1.6 * smoothstep(hz, sc.y, uv.y) - 0.3);
            float sun = smoothstep(0.17, 0.168, sd) * bands * step(hz, uv.y);
            col = mix(col, mix(LD(float3(0.98, 0.74, 0.66), float3(0.36, 0.15, 0.15)), LD(float3(0.99, 0.87, 0.74), float3(0.42, 0.26, 0.17)), smoothstep(hz, sc.y + 0.17, uv.y)), sun * 0.85);
            float below = step(uv.y, hz);
            float z = 0.18 / max(hz - uv.y, 0.002);
            float gx = uv.x * z * 8.0; float gz = z * 3.0 + t * 0.3;
            float wx = 0.02 * z; float wz = 0.0075 * z * z / 0.18;
            float lx = smoothstep(wx * 1.5, wx * 0.5, 0.5 - abs(fract(gx) - 0.5));
            float lz = smoothstep(wz * 1.5, wz * 0.5, 0.5 - abs(fract(gz) - 0.5)) * step(wz, 0.3);
            float grid = max(lx, lz) * exp(-z * 0.12);
            float3 ground = mix(LD(float3(0.92, 0.88, 0.90), float3(0.05, 0.035, 0.06)), LD(float3(0.96, 0.92, 0.90), float3(0.10, 0.05, 0.08)), exp(-z * 0.15));
            ground = mix(ground, LD(float3(0.86, 0.68, 0.70), float3(0.40, 0.18, 0.22)), grid * 0.6);
            col = mix(col, ground, below);
            return outc(col, p);
        }
        """;

    // A veil of northern lights over snowy mountains.
    static final String NORTHERN = """
        half4 main(float2 p) {
            float2 uv = uvOf(p); float t = uTime;
            float3 col = mix(LD(float3(0.94, 0.92, 0.90), float3(0.03, 0.05, 0.08)), LD(float3(0.78, 0.85, 0.93), float3(0.01, 0.02, 0.05)), smoothstep(-0.2, 0.5, uv.y));
            float x = uv.x * 1.2 + uTilt.x * 0.03;
            float base = 0.02 + 0.14 * (vn(float2(x * 1.5 + t * 0.02, 3.0)) - 0.5) + 0.25 * uv.x * uv.x;
            float h = uv.y - base;
            float rays = 0.5 + 0.5 * vn(float2(x * 20.0 + t * 0.04, 1.0));
            float a = smoothstep(-0.02, 0.02, h) * exp(-max(h, 0.0) * 5.0) * rays * (0.4 + 0.6 * vn(float2(x * 2.5 - t * 0.03, 5.0)));
            col = mix(col, mix(LD(float3(0.66, 0.88, 0.80), float3(0.13, 0.48, 0.36)), LD(float3(0.76, 0.84, 0.94), float3(0.06, 0.20, 0.32)), clamp(h * 4.0, 0.0, 1.0)), a * 0.7);
            for (float k = 0.0; k < 2.0; k += 1.0) {
                float mx = uv.x + uTilt.x * 0.01 * (k + 1.0) + k * 3.7;
                float m = -0.12 - 0.13 * k + 0.16 * (vn(float2(mx * 2.2, k)) * 0.65 + vn(float2(mx * 5.0, k + 4.0)) * 0.25 + vn(float2(mx * 12.0, k + 8.0)) * 0.1);
                float d = m - uv.y;
                float snow = smoothstep(0.0, -0.06, uv.y - m + 0.08) * (0.5 + 0.5 * vn(float2(mx * 30.0, uv.y * 40.0)));
                float3 mc = mix(LD(float3(0.80, 0.84, 0.90), float3(0.04, 0.05, 0.08)), LD(float3(0.66, 0.72, 0.80), float3(0.015, 0.02, 0.035)), k);
                mc = mix(mc, LD(float3(0.97, 0.97, 0.98), float3(0.12, 0.14, 0.18)), snow * (1.0 - 0.5 * k) * smoothstep(0.08, 0.0, d));
                col = mix(col, mc, smoothstep(-0.0015, 0.0015, d));
            }
            return outc(col, p);
        }
        """;

    private static final String[] SRC = {
            AURORA, LIQUID, STARFIELD, RAIN, WAVES, BOKEH, NEBULA, LAVA,
            CODERAIN, SNOW, FIREFLIES, GEODRIFT, SILK, CAUSTICS, SUNSET, SAKURA,
            INK, TOPO, DUNES, METEORS, BUBBLES, EMBERS, HORIZON, NORTHERN,
    };

    // @gen-begin (measured from renders: top, middle, bottom colour and the average brightness)
    private static final int[] PAL_DARK = {
            0xFF091821, 0xFF0C2225, 0xFF070E14, 0xFF222022, 0xFF1A1F24, 0xFF151F26,
            0xFF090B11, 0xFF0B0D15, 0xFF090C13, 0xFF1D1E25, 0xFF18191F, 0xFF28211E,
            0xFF0D1520, 0xFF122530, 0xFF0A1823, 0xFF100C0B, 0xFF120D0B, 0xFF170F0B,
            0xFF08161C, 0xFF061015, 0xFF071218, 0xFF290E0A, 0xFF270D0A, 0xFF34110B,
            0xFF050B0A, 0xFF050D0B, 0xFF060E0B, 0xFF0E1119, 0xFF11151E, 0xFF151A23,
            0xFF060A0D, 0xFF080D0E, 0xFF050A08, 0xFF131A1F, 0xFF13181F, 0xFF13181F,
            0xFF1E1F1E, 0xFF1F201F, 0xFF1C1E1D, 0xFF091E26, 0xFF081C23, 0xFF071920,
            0xFF100F18, 0xFF1D1318, 0xFF2E1817, 0xFF0F0C11, 0xFF110E12, 0xFF141013,
            0xFF16191D, 0xFF0F1014, 0xFF0C0D10, 0xFF0F1414, 0xFF0F1414, 0xFF0E1313,
            0xFF090B14, 0xFF1D1D27, 0xFF181820, 0xFF06070E, 0xFF090B13, 0xFF0C0E18,
            0xFF091A21, 0xFF07151B, 0xFF061016, 0xFF070606, 0xFF120907, 0xFF260F08,
            0xFF130D12, 0xFF381C1C, 0xFF1C0E16, 0xFF050B14, 0xFF09161A, 0xFF040509,
    };
    private static final int[] PAL_LIGHT = {
            0xFFCCDEEB, 0xFFD5E3E4, 0xFFF0EBE3, 0xFFEBE4DF, 0xFFEAE2DD, 0xFFE8DED8,
            0xFFBFCBE1, 0xFFD2D6E4, 0xFFDDDCE5, 0xFFD9DEDD, 0xFFCDD5D5, 0xFFBEC8C3,
            0xFFE0E9EB, 0xFFAECCD3, 0xFF8DB6C7, 0xFFFAF1E6, 0xFFF8ECE2, 0xFFF7E7DC,
            0xFFD6DEE1, 0xFFDCE1E1, 0xFFE2E6E6, 0xFFF1D2C0, 0xFFF1D5C3, 0xFFF0C8B3,
            0xFFE1EAE4, 0xFFE3EBE4, 0xFFE6EDE5, 0xFFBBCBDD, 0xFFC8D5E2, 0xFFD6DFE8,
            0xFFF1F0E3, 0xFFEBEDDE, 0xFFE3E8D5, 0xFFEEEBE6, 0xFFEEEEED, 0xFFEEEDEC,
            0xFFEFE5E0, 0xFFF0E7E2, 0xFFEEE4DE, 0xFFC0E4E9, 0xFFB6DEE4, 0xFFABD8DE,
            0xFFCBD1E4, 0xFFD9D6DB, 0xFFF4DAC7, 0xFFFBF3EF, 0xFFF9EDEB, 0xFFF6E7E7,
            0xFFC9CCD1, 0xFFDDDDDE, 0xFFE4E4E2, 0xFFECECE3, 0xFFEDECE3, 0xFFEEEDE3,
            0xFFE3E4E5, 0xFFF4DCC1, 0xFFEACCAE, 0xFFB9C6E0, 0xFFD1D2E0, 0xFFE9DFE0,
            0xFFDFF1F2, 0xFFCDE9EB, 0xFFBDE0E4, 0xFFFAF5ED, 0xFFFAEEE2, 0xFFFAE1CC,
            0xFFDFD8E2, 0xFFF5D7CA, 0xFFF2E6E3, 0xFFCCDBEC, 0xFFD6DFE3, 0xFFA9B8CC,
    };
    private static final float[] LUMA_DARK = {
            0.08f, 0.12f, 0.05f, 0.12f, 0.10f, 0.06f, 0.07f, 0.08f,
            0.04f, 0.08f, 0.04f, 0.09f, 0.12f, 0.09f, 0.09f, 0.06f,
            0.07f, 0.07f, 0.09f, 0.04f, 0.07f, 0.05f, 0.09f, 0.05f,
    };
    private static final float[] LUMA_LIGHT = {
            0.89f, 0.89f, 0.83f, 0.82f, 0.79f, 0.93f, 0.88f, 0.84f,
            0.91f, 0.83f, 0.92f, 0.93f, 0.91f, 0.84f, 0.84f, 0.94f,
            0.85f, 0.92f, 0.86f, 0.83f, 0.89f, 0.93f, 0.88f, 0.81f,
    };
    // @gen-end

    public static int count() { return KEYS.length; }

    public static String source(int i) { return LIB + SRC[i]; }

    public static int indexOf(String key) {
        if (key == null) return -1;
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return i;
        return -1;
    }

    /** Three ARGB colours top to bottom: a soft gradient for Android below 13 and while loading. */
    public static int[] palette(int i, boolean dark) {
        int[] a = dark ? PAL_DARK : PAL_LIGHT;
        if (i < 0 || 3 * i + 2 >= a.length) return dark ? new int[]{0xFF101318, 0xFF0C0F14, 0xFF080A0E} : new int[]{0xFFF4F2EE, 0xFFF0EEEA, 0xFFECEAE6};
        return new int[]{a[3 * i], a[3 * i + 1], a[3 * i + 2]};
    }

    /** Rough average brightness 0..1 of the look, for the readability scrim. */
    public static float luma(int i, boolean dark) {
        float[] a = dark ? LUMA_DARK : LUMA_LIGHT;
        if (i < 0 || i >= a.length) return dark ? 0.06f : 0.94f;
        return a[i];
    }
}
