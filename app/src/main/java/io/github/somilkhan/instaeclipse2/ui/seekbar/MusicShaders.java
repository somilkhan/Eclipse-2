package io.github.somilkhan.instaeclipse2.ui.seekbar;

/**
 * The music pack: eight artists as our own stylised 3D chibi caricatures (fan art, drawn from their
 * well known look only), each riding a ribbon in its own mood. The like plays a small scene
 * ({@code uScene} = 1, {@code uHold} = 0..1 through the like) the same way the countries do.
 * No logos, album covers, lyrics or brand marks anywhere.
 *
 * One program per artist: {@link SeekBarShaders#LIB} + {@link CountryShaders#LIB} + {@link #MLIB} +
 * the artist (its {@code //@studio} replaced by {@link SeekBarShaders#STUDIO}) + {@link CountryShaders#MAIN}.
 * Keep ONE model() call per program: Android 13 refuses larger programs.
 */
final class MusicShaders {

    private MusicShaders() {}

    /** A chibi body standing on y = 0, facing +x (the near side is +z), and its face. */
    static final String MLIB = """
        float3 C = float3(0.2, 11.6, 0.0);                    // the head's centre
        float swing() { return sin(uScene > 0.5 ? uHold * 18.0 : uStep * 0.9) * uPlay; }
        float legs(float3 p, float sw) {
            float s = sw * (p.z > 0.0 ? 1.0 : -1.0);
            float3 q = float3(p.x, p.y, abs(p.z));
            float3 ft = float3(1.2 * s, 0.75 + max(0.0, s) * 0.9, 1.0);
            float b = cap(q, float3(0.0, 4.2, 0.95), ft, 0.95, 0.78);
            return min(b, ell(q - ft - float3(0.5, -0.2, 0.0), float3(1.25, 0.6, 0.78)));
        }
        float torso(float3 p) { return ell(p - float3(0.0, 6.4, 0.0), float3(2.3, 2.9, 2.25)); }
        float arm(float3 p, float3 sh, float3 hd) { return min(cap(p, sh, hd, 0.74, 0.6), length(p - hd) - 0.7); }
        float head(float3 p) { return ell(p - C, float3(3.1, 3.25, 3.05)); }
        float person(float3 p, float sw, float3 hn, float3 hf) {
            float b = smin(legs(p, sw), torso(p), 0.6);
            b = smin(b, min(arm(p, float3(0.0, 8.0, 1.9), hn), arm(p, float3(0.0, 8.0, -1.9), hf)), 0.35);
            b = smin(b, cap(p, float3(0.0, 8.6, 0.0), float3(0.1, 9.4, 0.0), 0.9, 0.9), 0.4);   // the neck
            return min(b, head(p));
        }
        // Which part a surface point is on: 0 head, 1 legs, 2 shoes, 3 body or arms, 4 hands.
        float part(float3 p, float sw, float3 hn, float3 hf) {
            if (head(p) < 0.12 || p.y > 9.0 && length(p.xz) < 1.1) return 0.0;
            if (min(length(p - hn), length(p - hf)) < 0.8) return 4.0;
            if (p.y < 1.6 && legs(p, sw) < 0.12) return 2.0;
            if (p.y < 4.2 && legs(p, sw) < 0.14) return 1.0;
            return 3.0;
        }
        // The face on the head: big eyes, brows, a mouth. smile 0..1, browc the brow colour.
        float3 face(float3 p, float3 skin, float smile, float3 browc) {
            float3 e = p - C;
            if (e.x < 1.4) return skin;
            float2 f = float2(e.y, abs(e.z));
            float bl = mix(1.0, 0.12, uBlink);
            float2 eo = (f - float2(0.2, 1.15)) / float2(0.7 * bl, 0.5);
            if (dot(eo, eo) < 1.0) {
                float2 hl = (f - float2(0.42, 1.02)) / float2(0.2, 0.16);
                return dot(hl, hl) < 1.0 && bl > 0.5 ? float3(1.0) : float3(0.07, 0.06, 0.07);
            }
            if (abs(f.y - 1.15) < 0.55 && abs(e.y - 1.15 + 0.12 * (f.y - 1.15)) < 0.13) return browc;
            float my = -1.25 - smile * 0.35 * (1.0 - sq(e.z / 0.75));
            if (abs(e.z) < 0.75 && abs(e.y - my) < 0.1 + 0.1 * smile * (1.0 - abs(e.z) / 0.75)) return float3(0.36, 0.12, 0.12);
            if (abs(e.z) < 0.28 && abs(e.y + 0.45) < 0.28 && e.x > 2.85) return skin * 0.9;          // the nose
            float2 ch = (f - float2(-0.6, 1.7)) / float2(0.5, 0.45);
            return dot(ch, ch) < 1.0 ? mix(skin, float3(0.95, 0.55, 0.5), 0.25) : skin;
        }
        float4 hoodie(float3 p, float3 c) {                  // a soft cotton look with a pocket seam
            float3 q = c * (0.92 + 0.08 * noise(p.xy * 3.0 + p.z));
            if (p.x > 1.6 && abs(p.y - 5.2) < 0.08 && abs(p.z) < 1.4) q *= 0.7;
            return float4(q, 0.12);
        }
        float4 limbs(float k, float3 skin, float3 pants, float3 shoe) {   // hands, legs and shoes; a < 0 for the body
            if (k > 3.5) return float4(skin, 0.25);
            if (k > 1.5 && k < 2.5) return float4(shoe, 0.4);
            if (k > 0.5 && k < 1.5) return float4(pants, 0.15);
            return float4(-1.0);
        }
        float3 shade(float3 c, float3 p, float n) { return c * (1.0 - n + n * noise(p.xy * 7.0 + p.z * 3.0)); }
        float beardD(float3 p) { return ell(p - C - float3(0.9, -1.55, 0.0), float3(2.3, 1.85, 2.55)); }
        // A short beard along the jaw, leaving the mouth; lo = how high it reaches on the cheeks.
        bool beard(float3 p, float lo) {
            float3 e = p - C;
            return e.x > -0.6 && e.y < lo + 0.12 * abs(e.z) - 0.35 * max(e.x - 2.0, 0.0);
        }
        // The face with a beard over its lower half and the mouth drawn on top.
        float4 bearded(float3 p, float3 skin, float smile, float3 brow, float3 bc, float lo) {
            float3 e = p - C;
            if (beard(p, lo)) {
                if (e.x > 1.5 && abs(e.z) < 0.62 && abs(e.y + 1.3 + 0.25 * smile * (1.0 - sq(e.z / 0.62))) < 0.11) return float4(0.30, 0.10, 0.10, 0.3);
                return float4(shade(bc, p, 0.4), 0.15);
            }
            return float4(face(p, skin, smile, brow), 0.2);
        }
        float4 page(float2 p, float2 c, float a, float s) {   // a little notebook page, ruled, turned by a
            float2 q = rot(p - c, a) / s;
            float d = box2(q, float2(1.0, 1.3), 0.08) * s;
            float3 pc = float3(0.98, 0.97, 0.92);
            if (abs(fract(q.y * 1.6) - 0.5) < 0.08 && abs(q.x) < 0.9) pc = float3(0.55, 0.68, 0.92);
            if (abs(q.x + 0.62) < 0.05) pc = float3(0.90, 0.35, 0.35);
            return ink(pc * (0.85 + 0.15 * q.y), cov(d));
        }
        """;

    // ---- 1. Eminem: bleached buzz cut, grey hoodie, a mic; the like drops the mic -----------------

    static final String EMINEM = """
        float3 ribbon(float x, float v) {                     // a ruled notebook page
            float3 c = float3(0.98, 0.97, 0.93);
            if (abs(fract(v * 3.0) - 0.5) < 0.06) c = float3(0.50, 0.65, 0.92);
            if (abs(fract(x / 24.0) - 0.1) < 0.012) c = float3(0.92, 0.32, 0.34);
            return c;
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float mic(float3 p) {                                  // in the near hand, held up to the mouth
            float3 b = gN + float3(0.7, 1.7, -0.7);
            return min(cap(p, gN, b, 0.32, 0.38), length(p - b - float3(0.15, 0.45, -0.1)) - 0.62);
        }
        float hood(float3 p) { return ell(p - float3(-1.5, 9.0, 0.0), float3(1.5, 1.4, 2.3)); }
        float hair(float3 p) {                                  // a close buzz cut sitting on the head
            float3 e = p - C;
            return max(ell(e - float3(-0.1, 0.2, 0.0), float3(3.16, 3.2, 3.1)), 1.5 - e.y - 0.3 * e.x);
        }
        bool hasMic() { return uScene < 0.5 || uHold < 0.34; }
        float map(float3 p, float id) {
            float b = smin(person(p, gSw, gN, gF), hood(p), 0.5);
            b = min(b, hair(p));
            return hasMic() ? min(b, mic(p)) : b;
        }
        float4 mat(float3 p, float id) {
            if (hasMic() && mic(p) < 0.12) {
                float3 b = gN + float3(0.7, 1.7, -0.7);
                if (length(p - b - float3(0.15, 0.45, -0.1)) < 0.75) {
                    float g = step(0.5, fract((p.x + p.y) * 4.0)) * step(0.5, fract((p.x - p.y) * 4.0));
                    return float4(mix(float3(0.55, 0.57, 0.60), float3(0.78, 0.80, 0.83), g), 1.0);   // the grille
                }
                return float4(0.10, 0.10, 0.11, 0.9);
            }
            float3 skin = float3(0.96, 0.78, 0.66);
            if (hair(p) < 0.1 && head(p) > 0.02) return float4(float3(0.99, 0.93, 0.66) * (0.88 + 0.12 * noise(p.xz * 9.0)), 0.3);
            float k = part(p, gSw, gN, gF);
            if (k < 0.5) return float4(face(p, skin, 0.25, float3(0.80, 0.70, 0.52)), 0.25);
            if (k > 3.5) return float4(skin, 0.25);
            if (k > 1.5 && k < 2.5) return float4(0.96, 0.96, 0.95, 0.4);                      // white sneakers
            if (k > 0.5 && k < 1.5) return float4(0.16, 0.20, 0.30, 0.15);                     // dark jeans
            float3 q = float3(p.xy, abs(p.z));
            if (p.x > 1.7 && q.z > 0.35 && q.z < 0.55 && p.y > 6.6 && p.y < 8.6) return float4(0.95, 0.95, 0.95, 0.2);  // drawstrings
            return hoodie(p, float3(0.44, 0.45, 0.47));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing();
            float rap = uTouch * sin(uT * 9.0);
            gN = float3(2.4, 7.6 + 0.3 * rap, 1.5);                                 // the mic hand near the mouth
            gF = float3(1.2 + 0.8 * uTouch, 5.6 + 2.2 * uTouch + 0.8 * rap, -2.4);    // the other hand keeps the beat
            if (uScene > 0.5) {
                float ou = span(k, 0.18, 0.32);
                gN = mix(gN, float3(3.6, 8.2, 2.2), ou);                             // arm out to the side for the drop
                gF = mix(gF, float3(0.5, 5.4, -2.3), ou);
            }
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);
            return over(model(q - float2(0.0, 8.0), R, float3(0.0, 8.0, 0.0), 10.5, 0.0, float3(0.45, 0.42, 0.40)), ground(p, 0.0, 4.0));
        }
        //@scene
        float4 front(float2 p, float k) {
            float4 col = float4(0.0);
            if (uScene < 0.5) return col;
            float f = span(k, 0.34, 0.52);                                            // the mic falls
            if (k > 0.33 && k < 0.56) {
                float2 m = float2(4.4, mix(10.5, 0.9, f * f));
                float2 q = rot(p - m, -0.4 - 2.6 * f);
                float d = min(seg2(q, float2(0.0, -1.4), float2(0.0, 0.4), 0.38), length(q - float2(0.0, 0.9)) - 0.7);
                col = over(ink(length(q - float2(0.0, 0.9)) < 0.75 ? float3(0.72, 0.74, 0.77) : float3(0.12, 0.12, 0.13), cov(d)), col);
            }
            float w = span(k, 0.5, 0.85);                                             // the shockwave on the ground
            if (w > 0.0 && w < 1.0) {
                float2 g = (p - float2(4.4, 0.4)) / float2(1.0, 0.28);
                float r = abs(length(g) - 2.0 - 16.0 * w) - 0.5 - 1.2 * w;
                col = over(ink(float3(1.0, 0.95, 0.85), cov(r * 0.5) * (1.0 - w) * 0.9), col);
                float r2 = abs(length(g) - 1.0 - 9.0 * w) - 0.3;
                col = over(ink(float3(1.0), cov(r2 * 0.5) * (1.0 - w) * 0.6), col);
            }
            for (int i = 0; i < 5; i++) {                                              // notebook pages fly up
                float fi = float(i), t = span(k, 0.5 + fi * 0.03, 1.0);
                if (t <= 0.0) continue;
                float side = mod(fi, 2.0) * 2.0 - 1.0;
                float2 c = float2(4.4 + side * (3.0 + 2.2 * fi) * easeOut(t), 1.0 + (6.0 + 3.0 * fi) * easeOut(t) - 6.0 * t * t);
                float4 pg = page(p, c, side * (1.0 + fi) * t * 4.0, 1.1 + 0.15 * fi);
                col = over(pg * (1.0 - span(t, 0.75, 1.0)), col);
            }
            return col;
        }
        float4 back(float2 p, float k) { return float4(0.0); }
        """;

    // ---- 2. NF: dark swept-up hair, a beard, all black; piano keys and a rain cloud --------------

    static final String NF = """
        float3 ribbon(float x, float v) {                     // piano keys
            float w = fract(x / 2.2), o = mod(floor(x / 2.2), 7.0);
            float3 c = float3(0.95, 0.94, 0.91) * (0.9 + 0.1 * v);
            if (w < 0.05) c = float3(0.35);
            if (v < 0.6 && (w > 0.7 && o != 2.0 && o != 6.0 || w < 0.3 && o != 0.0 && o != 3.0)) c = float3(0.07) + 0.12 * (1.0 - v / 0.6);
            return c;
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float hair(float3 p) {
            float3 e = p - C;
            float h = max(ell(e - float3(-0.25, 0.55, 0.0), float3(3.2, 3.0, 3.15)), 1.15 - e.y - 0.25 * e.x);
            return smin(h, ell(e - float3(0.9, 2.75, 0.0), float3(2.1, 1.05, 2.2)), 0.6);             // swept up at the front
        }
        float hood(float3 p) { return ell(p - float3(-1.5, 9.0, 0.0), float3(1.5, 1.4, 2.3)); }
        float map(float3 p, float id) {
            float b = smin(person(p, gSw, gN, gF), hood(p), 0.5);
            b = min(b, smin(head(p), beardD(p), 0.3));
            return min(b, hair(p));
        }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.93, 0.80, 0.72);
            if (hair(p) < 0.1 && head(p) > 0.02) return float4(shade(float3(0.11, 0.10, 0.10), p, 0.3), 0.35);
            float k = part(p, gSw, gN, gF);
            if (k < 0.5 || beardD(p) < 0.1 && p.y > 8.6) {
                return bearded(p, skin, 0.0, float3(0.12, 0.11, 0.10), float3(0.16, 0.14, 0.13), -0.95);
            }
            float4 l = limbs(k, skin, float3(0.09, 0.09, 0.10), float3(0.10, 0.10, 0.11));
            if (l.a >= 0.0) return l;
            return hoodie(p, float3(0.13, 0.13, 0.14));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing() * 0.8;
            gN = mix(float3(1.9, 5.6, 1.4), float3(2.7, 8.3, 0.6), uTouch);       // hands in the pocket, one to the chest when held
            gF = float3(1.9, 5.6, -1.4);
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12 + 0.12 * uTouch, uLean * 0.5);
            return over(model(q - float2(0.0, 8.0), R, float3(0.0, 8.0, 0.0), 10.5, 0.0, float3(0.30, 0.32, 0.36)), ground(p, 0.0, 4.0));
        }
        //@scene
        float cloud(float2 p) {
            float d = length((p - float2(0.0, 0.0)) / float2(1.0, 0.8)) - 3.0;
            d = smin(d, length(p - float2(-3.6, -0.8)) - 2.2, 1.0);
            d = smin(d, length(p - float2(3.8, -0.6)) - 2.5, 1.0);
            d = smin(d, length(p - float2(1.6, 1.6)) - 2.2, 1.0);
            return min(d, box2(p - float2(0.0, -1.8), float2(6.0, 1.0), 1.0));
        }
        float4 back(float2 p, float k) {
            float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));
            float4 col = float4(0.0);
            float2 kp = p - float2(0.0, 0.0);                               // a keyboard rising behind, keys pressed in turn
            float rise = easeOut(span(k, 0.0, 0.35));
            if (abs(kp.x) < 15.0 && kp.y < 5.0 * rise && kp.y > 0.0) {
                float w = fract((kp.x + 15.0) / 2.0), n = floor((kp.x + 15.0) / 2.0), o = mod(n, 7.0);
                float press = exp(-sq((k * 22.0 - n) * 0.8)) * step(0.3, k);
                float3 c = float3(0.94) * (1.0 - 0.25 * press);
                if (w < 0.07) c = float3(0.30);
                if (kp.y > 2.0 * rise && (w > 0.7 && o != 2.0 && o != 6.0 || w < 0.3 && o != 0.0 && o != 3.0)) c = float3(0.06);
                col = ink(c, a);
            }
            float2 cp = p - float2(mix(-4.0, 2.0, k), mix(28.0, 24.0, easeOut(span(k, 0.0, 0.4))));
            float cd = cloud(cp);
            float3 cc = mix(float3(0.42, 0.44, 0.48), float3(0.22, 0.23, 0.26), sat(0.5 - cp.y / 6.0));
            col = over(ink(cc * (0.92 + 0.08 * fbm(cp * 0.6)), cov(cd) * a), col);
            if (p.y < 22.0 && p.y > 1.0 && abs(p.x - cp.x) < 7.0) {     // rain from the cloud
                float rx = fract((p.x + p.y * 0.18) * 0.7), ry = fract(p.y * 0.12 + uT * 2.2 + h1(floor((p.x + p.y * 0.18) * 0.7)));
                float dr = step(abs(rx - 0.5), 0.05) * step(ry, 0.25);
                col = over(ink(float3(0.75, 0.82, 0.95), dr * a * span(k, 0.15, 0.3) * 0.7), col);
            }
            return col;
        }
        float4 front(float2 p, float k) { return float4(0.0); }
        """;

    // ---- 3. Logic: a cap, glasses, a beard; space, a rocket and planets ---------------------------

    static final String LOGIC = """
        float3 ribbon(float x, float v) {                     // a starfield, deep blue into violet
            float3 c = mix(float3(0.05, 0.07, 0.22), float3(0.28, 0.10, 0.42), sat(0.5 + 0.5 * sin(x * 0.08)));
            float2 g = floor(float2(x * 1.4, v * 5.0)), f = fract(float2(x * 1.4, v * 5.0)) - 0.5;
            float h = h2(g);
            if (h > 0.82) c += float3(1.0, 0.95, 0.85) * smoothstep(0.22, 0.0, length(f * float2(1.0, 1.4))) * (0.6 + 0.4 * sin(uT * 3.0 + h * 40.0));
            return c;
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float capD(float3 p) {
            float3 e = p - C;
            float d = max(ell(e - float3(-0.1, 0.75, 0.0), float3(3.3, 3.0, 3.25)), 0.85 - e.y);
            return min(d, box3(e - float3(3.1, 0.95, 0.0), float3(1.6, 0.14, 2.0), 0.12));       // the brim
        }
        float map(float3 p, float id) {
            float b = person(p, gSw, gN, gF);
            b = min(b, smin(head(p), beardD(p), 0.3));
            return min(b, capD(p));
        }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.90, 0.72, 0.58);
            float3 e = p - C;
            if (capD(p) < 0.1 && head(p) > 0.03) {
                if (e.y > 3.65) return float4(0.30, 0.30, 0.32, 0.5);                                 // the button
                return float4(shade(float3(0.10, 0.10, 0.12), p, 0.15), 0.25);
            }
            float k = part(p, gSw, gN, gF);
            if (k < 0.5 || beardD(p) < 0.1 && p.y > 8.6) {
                if (beard(p, -0.95)) return bearded(p, skin, 0.3, float3(0.25, 0.18, 0.12), float3(0.27, 0.19, 0.13), -0.95);
                if (e.x > 1.5) {                                                                      // thick black glasses
                    float2 f = float2(e.y - 0.2, abs(e.z) - 1.15);
                    float rr = length(f / float2(0.85, 1.0));
                    if (abs(rr - 0.95) < 0.17) return float4(0.05, 0.05, 0.06, 1.0);
                    if (abs(e.z) < 0.25 && abs(e.y - 0.35) < 0.1) return float4(0.05, 0.05, 0.06, 1.0);
                    if (rr < 0.95) return float4(mix(face(p, skin, 0.3, float3(0.25, 0.18, 0.12)), float3(0.85, 0.92, 1.0), 0.12), 1.0);
                }
                return float4(face(p, skin, 0.3, float3(0.25, 0.18, 0.12)), 0.2);
            }
            float4 l = limbs(k, skin, float3(0.12, 0.12, 0.14), float3(0.94, 0.94, 0.93));
            if (l.a >= 0.0) return l;
            float3 q = float3(p.xy, abs(p.z));
            if (p.x > 1.4 && q.z < 0.9 && p.y > 4.0) return float4(0.93, 0.92, 0.90, 0.1);           // a white tee under the jacket
            return float4(shade(float3(0.14, 0.18, 0.34), p, 0.1), 0.2);
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing();
            float up = max(uTouch, uScene * span(k, 0.1, 0.3));
            gN = mix(float3(1.2, 5.4, 2.3), float3(2.6, 14.2, 1.6), up);        // points at the sky
            gF = float3(1.0, 5.4, -2.3);
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);
            return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.30, 0.32, 0.55)), ground(p, 0.0, 4.0));
        }
        //@scene
        float4 planet(float2 p, float2 c, float r, float3 a, float3 b, float ring) {
            float2 q = p - c;
            float4 col = float4(0.0);
            float2 rq = rot(q, 0.35) / float2(1.0, 0.28);
            float rd = abs(length(rq) - r * 1.65) - r * 0.25;
            if (ring > 0.5 && rq.y > 0.0) col = over(ink(float3(0.95, 0.82, 0.60), cov(rd * 0.28) * 0.9), col);
            float d = length(q) - r;
            float3 pc = mix(a, b, 0.5 + 0.5 * sin(rot(q, 0.35).y * 2.2 + fbm(q * 0.5) * 2.0));
            pc *= 0.55 + 0.6 * sat(dot(normalize(float3(q / r, sqrt(sat(1.0 - dot(q, q) / (r * r))))), normalize(float3(-0.6, 0.6, 0.5))));
            col = over(col, ink(pc, cov(d)));
            if (ring > 0.5 && rq.y <= 0.0) col = over(ink(float3(0.95, 0.82, 0.60), cov(rd * 0.28) * 0.9), col);
            return col;
        }
        float4 back(float2 p, float k) {
            float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));
            float4 col = float4(0.0);
            float2 g = floor(p * 0.8), f = fract(p * 0.8) - 0.5;                    // stars
            float h = h2(g + 7.0);
            if (h > 0.93 && p.y > 4.0 && abs(p.x) < 15.0 && p.y < 28.0) col = light(float3(1.0, 0.95, 0.8) * smoothstep(0.25, 0.0, length(f)) * a * (0.5 + 0.5 * sin(uT * 4.0 + h * 50.0)));
            float r1 = easeOut(span(k, 0.05, 0.4));
            col = over(planet(p, float2(-9.5, 6.0 + 13.0 * r1), 3.6, float3(0.92, 0.62, 0.35), float3(0.70, 0.36, 0.22), 1.0) * a, col);
            float r2 = easeOut(span(k, 0.15, 0.5));
            col = over(planet(p, float2(10.0, 8.0 + 15.0 * r2), 2.0, float3(0.45, 0.70, 0.95), float3(0.25, 0.40, 0.80), 0.0) * a, col);
            return col;
        }
        float4 front(float2 p, float k) {                     // a little rocket takes off past him
            if (uScene < 0.5) return float4(0.0);
            float t = span(k, 0.3, 0.95);
            if (t <= 0.0 || t >= 1.0) return float4(0.0);
            float2 c = float2(6.5 + 4.0 * t, -2.0 + 34.0 * t * t);
            float2 q = rot(p - c, 0.15);
            float4 col = float4(0.0);
            float fl = length((q - float2(0.0, -3.4)) / float2(0.7, 2.0 + 0.4 * sin(uT * 40.0))) - 1.0;
            col = over(light(float3(1.6, 0.8, 0.25) * smoothstep(0.6, -0.4, fl)), col);
            float body = max(length(q / float2(1.0, 2.6)) - 1.0, -q.y - 1.6) * 1.0;
            float fin = max(tri2(float2(abs(q.x) - 0.9, q.y + 1.6), 0.7, 1.3), -abs(q.x) + 0.6);
            float3 bc = float3(0.93, 0.93, 0.95) * (0.75 + 0.35 * sat(0.6 - q.x));
            if (q.y > 1.4) bc = float3(0.90, 0.20, 0.25);
            col = over(ink(float3(0.85, 0.20, 0.25), cov(fin)), col);
            col = over(ink(bc, cov(body)), col);
            col = over(ink(float3(0.35, 0.65, 0.95), cov(length(q - float2(0.0, 0.6)) - 0.45)), col);
            return col;
        }
        """;

    // ---- 4. Cordae: twists, a warm smile; sunshine and a paper plane -----------------------------

    static final String CORDAE = """
        float3 ribbon(float x, float v) {                     // sunshine, with slow rays
            float3 c = mix(float3(1.0, 0.82, 0.30), float3(0.98, 0.55, 0.20), v);
            float r = sat(sin((x - v * 4.0) * 0.5 - uT * 1.5) * 2.0);
            return mix(c, float3(1.0, 0.95, 0.70), 0.35 * r);
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float hair(float3 p) {                                 // short twists all round, the face left open
            float3 e = p - C;
            float a = atan(e.z, e.x), h = ell(e - float3(-0.3, 0.55, 0.0), float3(3.6, 3.55, 3.55));
            h -= 0.32 * sat(sin(a * 9.0) * sin(e.y * 3.0 + a * 2.0) + 0.3);
            h = max(h, -max(1.1 - e.x, e.y - 1.55));
            return max(h, -1.6 - e.y + 0.6 * max(-e.x, 0.0));
        }
        float map(float3 p, float id) {
            return min(person(p, gSw, gN, gF), hair(p));
        }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.56, 0.37, 0.25);
            float3 e = p - C;
            if (hair(p) < 0.1 && head(p) > 0.03) return float4(mix(float3(0.09, 0.06, 0.05), float3(0.32, 0.20, 0.12), sat(noise(p.xy * 4.0 + p.z) * 1.4 - 0.4)), 0.35);
            float k = part(p, gSw, gN, gF);
            if (k < 0.5) {
                if (e.x > 1.5 && abs(e.z) < 0.7 && e.y < -0.9 && e.y > -1.75 + 0.9 * sq(e.z / 0.7)) return float4(e.y > -1.25 ? float3(0.97, 0.96, 0.93) : float3(0.45, 0.14, 0.14), 0.5);
                return float4(face(p, skin, 0.0, float3(0.10, 0.07, 0.06)), 0.25);
            }
            float4 l = limbs(k, skin, float3(0.40, 0.29, 0.20), float3(0.95, 0.95, 0.93));
            if (l.a >= 0.0) return l;
            return hoodie(p, float3(0.94, 0.80, 0.42));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing();
            float wave = max(uTouch, uScene * span(k, 0.05, 0.2) * (1.0 - span(k, 0.8, 1.0)));
            gN = mix(float3(0.8, 5.3, 2.4), float3(1.4, 13.0, 3.4) + float3(0.0, 0.0, 0.9 * sin(uT * 10.0)), wave);   // waves hello
            gF = float3(0.8, 5.3, -2.4);
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);
            return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.60, 0.45, 0.30)), ground(p, 0.0, 4.0));
        }
        //@scene
        float4 back(float2 p, float k) {                       // the sun comes up behind him
            float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));
            float2 c = float2(-7.0, mix(2.0, 16.0, easeOut(span(k, 0.0, 0.45))));
            float2 q = p - c;
            float r = length(q), an = atan(q.y, q.x) + uT * 0.4;
            float4 col = ink(float3(1.0, 0.80, 0.35), a * 0.55 * smoothstep(17.0, 7.0, r) * smoothstep(0.55, 0.85, abs(sin(an * 6.0))));
            col = over(ink(mix(float3(1.0, 0.93, 0.55), float3(1.0, 0.70, 0.25), sat(r / 6.0)), cov(r - 6.0) * a), col);
            return col;
        }
        float4 front(float2 p, float k) {                      // a paper plane loops round him
            if (uScene < 0.5) return float4(0.0);
            float t = span(k, 0.15, 1.0);
            if (t <= 0.0 || t >= 1.0) return float4(0.0);
            float th = -1.2 + t * 7.0;
            float2 c = float2(11.0 * cos(th), 11.0 + 6.0 * sin(th));
            float2 v = float2(-11.0 * sin(th), 6.0 * cos(th));
            float2 q = rot(p - c, -atan(v.y, v.x)) / 1.7;
            float4 col = float4(0.0);
            for (int i = 1; i < 5; i++) {                                           // a dotted trail
                float th2 = th - float(i) * 0.22;
                float2 tc = float2(11.0 * cos(th2), 11.0 + 6.0 * sin(th2));
                col = over(ink(float3(1.0), cov(length(p - tc) - 0.22) * 0.6 * (1.0 - float(i) / 5.0)), col);
            }
            float d = max(max(dot(q, normalize(float2(-0.35, 1.0))), dot(q, normalize(float2(-0.35, -1.0)))), -q.x - 2.6);
            d = max(d, q.x - 1.8) * 1.7;
            float3 pc = q.y > 0.0 ? float3(0.98, 0.98, 0.96) : float3(0.80, 0.84, 0.90);
            if (abs(q.y) < 0.08) pc = float3(0.65, 0.70, 0.78);
            col = over(ink(pc, cov(d)), col);
            return col;
        }
        """;

    // ---- 5. Snoop Dogg: long braids, round shades, laid back; a lowrider, palm trees, a sunset ---

    static final String SNOOP = """
        float3 ribbon(float x, float v) {                     // a sunset sky in soft bands
            float3 c = mix(float3(0.98, 0.78, 0.35), float3(0.95, 0.42, 0.38), sat(v * 1.6));
            c = mix(c, float3(0.50, 0.25, 0.55), sat(v * 2.0 - 1.0));
            return c * (0.94 + 0.06 * step(0.5, fract(v * 6.0)));
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float braids(float3 p) {
            float3 e = p - C, q = float3(e.x, e.y, abs(e.z));
            float top = ell(e - float3(-0.2, 0.45, 0.0), float3(3.25, 3.15, 3.2));
            top = max(top, 1.25 - e.y - 0.22 * e.x);
            float sw = 0.25 * sin(uT * 1.5);
            float b = cap(q, float3(-0.6, 0.0, 2.6), float3(-0.9 + sw, -5.2, 2.75), 0.55, 0.38);
            b = min(b, cap(q, float3(-1.9, 0.0, 2.0), float3(-2.1 + sw, -5.6, 2.1), 0.55, 0.38));
            b = min(b, cap(e, float3(-2.6, 0.2, 0.0), float3(-2.9 + sw, -5.8, 0.0), 0.6, 0.4));
            return min(top, b);
        }
        float map(float3 p, float id) {
            return min(person(p, gSw, gN, gF), braids(p));
        }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.50, 0.33, 0.23);
            float3 e = p - C;
            if (braids(p) < 0.1 && head(p) > 0.03) {
                float r = step(0.5, fract(e.y * 2.6 + (e.z > 0.0 ? 0.0 : 0.5) + e.x * 0.6));        // the plait
                return float4(mix(float3(0.07, 0.05, 0.05), float3(0.16, 0.11, 0.09), r), 0.4);
            }
            float k = part(p, gSw, gN, gF);
            if (k < 0.5) {
                if (e.x > 1.5) {                                                                      // round dark shades
                    float rr = length(float2(e.y - 0.25, abs(e.z) - 1.15));
                    if (rr < 0.92) {
                        float g = smoothstep(0.25, 0.0, length(float2(e.y - 0.55, abs(e.z) - 0.9)) - 0.05);
                        return float4(mix(float3(0.06, 0.06, 0.08), float3(0.9), g), 1.0);
                    }
                    if (rr < 1.05 || abs(e.z) < 0.3 && abs(e.y - 0.45) < 0.08) return float4(0.85, 0.72, 0.40, 1.0);
                }
                return float4(face(p, skin, 0.45, float3(0.10, 0.07, 0.06)), 0.25);
            }
            float4 l = limbs(k, skin, float3(0.25, 0.32, 0.50), float3(0.96, 0.96, 0.95));
            if (l.a >= 0.0) return l;
            return hoodie(p, float3(0.45, 0.66, 0.92));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing() * 0.7;
            float sway = sin(uT * 1.6);
            gN = float3(1.0, 5.6 + 0.4 * sway + 1.5 * uTouch, 2.4);
            gF = float3(1.0 + 1.6 * uTouch, 5.6 - 0.4 * sway + 3.5 * uTouch, -2.4);
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.10, uLean * 0.5 + 0.06 * sway - 0.06 - 0.08 * uTouch);   // leaning back, swaying
            return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.70, 0.45, 0.40)), ground(p, 0.0, 4.0));
        }
        //@scene
        float palm(float2 p, float bend) {
            float d = seg2(p, float2(0.0, 0.0), float2(bend, 11.0), 0.45);
            float2 t = p - float2(bend, 11.0);
            for (int i = 0; i < 5; i++) {
                float a = -0.4 + float(i) * 0.95 + 0.1 * sin(uT * 2.0 + float(i));
                float2 dir = float2(cos(a), sin(a) * 0.7 + 0.1);
                float2 q = t - dir * 3.0;
                d = min(d, length(q / float2(3.2, 0.6)) * 0.6 - 0.35);
                d = min(d, seg2(t, float2(0.0), dir * 5.2 - float2(0.0, 1.2), 0.32));
            }
            return d;
        }
        float car(float2 p, float tilt) {
            p = rot(p, tilt);
            float d = box2(p - float2(0.0, 1.9), float2(7.5, 1.0), 0.6);
            d = min(d, box2(p - float2(-0.8, 3.4), float2(3.6, 1.1), 0.9));
            return d;
        }
        float4 back(float2 p, float k) {
            float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));
            float4 col = float4(0.0);
            float2 s = p - float2(0.0, 9.0);                                        // the sun going down
            float sd = length(s) - 9.0;
            if (sd < 0.0 && fract(s.y * 0.45) < 0.22 + 0.2 * sat(-s.y / 9.0) && s.y < 2.0) sd = 1.0;
            col = over(ink(mix(float3(1.0, 0.85, 0.35), float3(0.98, 0.35, 0.45), sat(0.5 - s.y / 14.0)), cov(sd) * a * 0.9), col);
            float3 pc = float3(0.20, 0.10, 0.22);
            float pa = easeOut(span(k, 0.0, 0.35));
            col = over(ink(pc, cov(palm(p - float2(-12.0 - 4.0 * (1.0 - pa), 0.0), 1.5)) * a), col);
            col = over(ink(pc, cov(palm((p - float2(12.0 + 4.0 * (1.0 - pa), 0.0)) * float2(-1.0, 1.0) / 0.8, 1.0) * 0.8) * a), col);
            float cx = mix(26.0, -26.0, span(k, 0.15, 0.95));                       // the lowrider rolls past, bouncing
            float hop = max(sin(uT * 9.0), 0.0) * 1.4;
            float2 cp = p - float2(cx, 0.4 + hop * 0.5);
            float tilt = -0.12 * hop;
            float cd = car(cp, tilt);
            float3 cc = mix(float3(0.55, 0.22, 0.70), float3(0.32, 0.10, 0.45), sat(rot(cp, tilt).y / 4.0));
            if (abs(rot(cp, tilt).y - 3.4) < 0.7 && abs(rot(cp, tilt).x + 0.8) < 3.0) cc = float3(0.75, 0.88, 0.98);     // windows
            col = over(ink(cc, cov(cd) * a), col);
            for (int i = 0; i < 2; i++) {
                float2 w = p - float2(cx + (float(i) * 10.0 - 5.0), 0.9);
                float wd = length(w) - 1.4;
                float3 wc = length(w) < 0.8 ? float3(0.92, 0.90, 0.85) : float3(0.08);
                col = over(ink(wc, cov(wd) * a), col);
            }
            return col;
        }
        float4 front(float2 p, float k) { return float4(0.0); }
        """;

    // ---- 6. Cairokee: the singer with his guitar, the band behind; Cairo and the Nile at dusk ----

    static final String CAIROKEE = """
        float3 ribbon(float x, float v) {                     // the Nile at dusk, gold on the water
            float3 c = mix(float3(0.18, 0.28, 0.52), float3(0.08, 0.12, 0.30), v);
            float s = noise(float2(x * 0.9 - uT * 1.2, v * 9.0));
            return c + float3(1.0, 0.70, 0.30) * smoothstep(0.62, 0.8, s) * (1.0 - v) * 0.9;
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float hair(float3 p) {                                 // dark curls
            float3 e = p - C;
            float h = ell(e - float3(-0.3, 0.6, 0.0), float3(3.3, 3.25, 3.25)) - 0.18 * noise(e.xy * 2.5 + e.z * 2.0);
            return max(h, 1.3 - e.y - 0.3 * e.x);
        }
        float guitar(float3 p) {                               // held across him, the neck up to the far side
            float3 b = p - float3(2.25, 5.6, 0.7);
            float body = max(min(length(b.yz / float2(1.45, 1.55)) - 1.0, length((b.yz - float2(1.3, -1.0)) / float2(1.0, 1.05)) - 1.0), abs(b.x) - 0.38);
            return min(body, cap(p, float3(2.3, 6.6, -0.5), float3(2.4, 9.0, -4.0), 0.28, 0.24));
        }
        float map(float3 p, float id) {
            float b = person(p, gSw, gN, gF);
            b = min(b, smin(head(p), beardD(p), 0.3));
            return min(min(b, hair(p)), guitar(p));
        }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.82, 0.62, 0.48);
            float3 e = p - C;
            if (guitar(p) < 0.1) {
                float3 b = p - float3(2.25, 5.6, 0.7);
                if (p.y > 6.9) return float4(0.22, 0.13, 0.08, 0.4);                                  // the neck
                if (b.x > 0.3 && length(b.yz - float2(0.55, -0.5)) < 0.42) return float4(0.04, 0.03, 0.03, 0.2);   // sound hole
                if (b.x < 0.3) return float4(0.35, 0.20, 0.10, 0.5);
                return float4(mix(float3(0.92, 0.62, 0.28), float3(0.55, 0.28, 0.12), sat(length(b.yz) / 2.0)), 0.7);
            }
            if (hair(p) < 0.1 && head(p) > 0.03) return float4(shade(float3(0.10, 0.08, 0.07), p, 0.5), 0.3);
            float k = part(p, gSw, gN, gF);
            if (k < 0.5 || beardD(p) < 0.1 && p.y > 8.6) return bearded(p, skin, 0.4, float3(0.10, 0.08, 0.07), float3(0.20, 0.15, 0.12), -1.3);
            float4 l = limbs(k, skin, float3(0.20, 0.26, 0.38), float3(0.25, 0.18, 0.14));
            if (l.a >= 0.0) return l;
            return hoodie(p, float3(0.16, 0.16, 0.18));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing() * 0.7;
            float strum = sin(uT * (uTouch > 0.5 || uScene > 0.5 ? 16.0 : 6.0));
            gN = float3(2.8, 5.9 + 0.5 * strum, 1.4);
            gF = float3(2.6, 8.4, -3.2);
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.95 - (1.0 - uYaw) * 0.6, 0.12, uLean * 0.5 + 0.04 * strum * uTouch);
            return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.75, 0.45, 0.35)), ground(p, 0.0, 4.0));
        }
        //@scene
        float skyline(float2 p) {
            float d = tri2(p - float2(-13.0, 0.0), 5.0, 5.0);                       // the pyramids far off
            d = min(d, tri2(p - float2(-7.5, 0.0), 3.2, 3.2));
            float2 t = p - float2(8.5, 0.0);                                        // the tower, a lattice up to a lotus top
            d = min(d, max(box2(t - float2(0.0, 7.0), float2(0.55 + 0.04 * (14.0 - t.y) * 0.3, 7.0), 0.0), 0.0));
            d = min(d, box2(t - float2(0.0, 14.6), float2(1.2, 0.8), 0.5));
            d = min(d, tri2(t - float2(0.0, 15.3), 0.9, 2.5));
            float2 m = p - float2(14.0, 0.0);                                       // a minaret and a dome
            d = min(d, box2(m - float2(0.0, 5.0), float2(0.35, 5.0), 0.0));
            d = min(d, tri2(m - float2(0.0, 10.0), 0.4, 1.5));
            d = min(d, max(length(p - float2(11.5, 2.5)) - 2.4, -p.y + 2.5));
            d = min(d, box2(p - float2(11.5, 1.2), float2(2.4, 1.3), 0.0));
            return d;
        }
        float mate(float2 p, float kind) {                     // a band mate in silhouette: one on bass, one at the drums
            float d = length(p - float2(0.0, 7.6)) - 1.2;
            d = min(d, box2(p - float2(0.0, 4.4), float2(1.2, 2.0), 0.8));
            d = min(d, seg2(p, float2(-0.5, 2.0), float2(-0.6, 0.0), 0.45));
            d = min(d, seg2(p, float2(0.5, 2.0), float2(0.6, 0.0), 0.45));
            if (kind > 0.5) {
                d = min(d, length((p - float2(0.0, 2.2)) / float2(1.0, 0.8)) - 2.0);   // the drum in front
                d = min(d, seg2(p, float2(1.2, 5.6), float2(2.8, 4.0 + 0.8 * abs(sin(uT * 10.0))), 0.18));
            } else {
                d = min(d, seg2(p, float2(-1.4, 3.6), float2(2.8, 7.4), 0.3));
                d = min(d, length((p - float2(-0.6, 3.8)) / float2(1.4, 1.0)) - 1.0);
            }
            return d;
        }
        float4 back(float2 p, float k) {
            float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));
            float4 col = float4(0.0);
            float rise = easeOut(span(k, 0.0, 0.4));
            float2 s = p - float2(-2.0, 3.5 + 3.0 * rise);                          // the sun low over the river
            col = over(ink(float3(1.0, 0.62, 0.30), cov(length(s) - 4.0) * a * 0.9), col);
            col = over(ink(float3(1.0, 0.55, 0.35), a * 0.35 * exp(-dot(s, s) / 60.0)), col);
            float sk = skyline(float2(p.x, p.y - 1.0 + 6.0 * (1.0 - rise)));
            col = over(ink(float3(0.28, 0.16, 0.30), cov(sk) * a), col);
            float ma = span(k, 0.25, 0.45);
            col = over(ink(float3(0.16, 0.10, 0.20), cov(mate(p - float2(-6.0, 0.4), 0.0)) * a * ma), col);
            col = over(ink(float3(0.16, 0.10, 0.20), cov(mate(p - float2(6.0, 0.4), 1.0)) * a * ma), col);
            if (p.y < 1.2 && abs(p.x) < 16.0) {                                    // the Nile with the sun on it
                float3 w = mix(float3(0.20, 0.25, 0.48), float3(0.12, 0.14, 0.32), sat(-p.y / 2.0));
                float g = smoothstep(0.55, 0.8, noise(float2(p.x * 0.8 - uT, p.y * 4.0))) * exp(-sq((p.x + 2.0) / 5.0));
                col = over(ink(w + float3(1.0, 0.65, 0.3) * g, a * smoothstep(-2.5, -1.0, p.y) * smoothstep(16.0, 12.0, abs(p.x))), col);
            }
            return col;
        }
        float4 front(float2 p, float k) { return float4(0.0); }
        """;

    // ---- 7. Josh A: a black hood, a dark fringe, a black rose; the moon -----------------------------

    static final String JOSHA = """
        float3 ribbon(float x, float v) {                     // black, a thorned vine and dark roses
            float3 c = float3(0.07, 0.06, 0.07) + 0.05 * (1.0 - v);
            float y = 0.5 + 0.28 * sin(x * 0.45);
            if (abs(v - y) < 0.05) c = float3(0.12, 0.20, 0.12);
            float2 r = float2(fract(x / 7.0) - 0.5, (v - 0.5) / 0.55);
            if (length(r * float2(7.0, 1.6)) < 0.9) c = mix(float3(0.45, 0.04, 0.10), float3(0.22, 0.02, 0.05), step(0.5, fract(atan(r.y, r.x) * 1.6)));
            return c;
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float hood(float3 p) {                                 // the hood up, open at the face
            float3 e = p - C;
            float h = ell(e - float3(-0.35, 0.25, 0.0), float3(3.65, 3.75, 3.6));
            h = max(h, -ell(e - float3(2.9, -0.4, 0.0), float3(2.0, 2.8, 2.5)));
            return min(h, ell(p - float3(-0.6, 8.6, 0.0), float3(2.3, 1.2, 2.6)));
        }
        float fringe(float3 p) { return ell(p - C - float3(2.2, 1.55, 0.6), float3(1.1, 0.75, 2.0)); }
        float rose(float3 p) {
            float3 top = gN + float3(0.5, 2.4, -0.2);
            return min(cap(p, gN, top, 0.12, 0.12), length(p - top - float3(0.0, 0.5, 0.0)) - 0.75 - 0.12 * sin(atan(p.z - top.z, p.x - top.x) * 5.0 + (p.y - top.y) * 6.0));
        }
        float map(float3 p, float id) {
            float b = min(person(p, gSw, gN, gF), hood(p));
            return min(min(b, fringe(p)), rose(p));
        }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.95, 0.85, 0.80);
            if (rose(p) < 0.1) {
                if (p.y > gN.y + 2.5) return float4(mix(float3(0.10, 0.01, 0.03), float3(0.35, 0.03, 0.08), noise(p.xy * 6.0)), 0.8);
                return float4(0.10, 0.18, 0.10, 0.3);
            }
            if (fringe(p) < 0.1 && head(p) > 0.02) return float4(shade(float3(0.06, 0.06, 0.07), p, 0.4), 0.5);
            if (hood(p) < 0.1 && head(p) > 0.03) return hoodie(p, float3(0.09, 0.09, 0.10));
            float k = part(p, gSw, gN, gF);
            if (k < 0.5) return float4(face(p, skin, 0.0, float3(0.08, 0.08, 0.09)), 0.2);
            float4 l = limbs(k, skin, float3(0.08, 0.08, 0.09), float3(0.06, 0.06, 0.07));
            if (l.a >= 0.0) return l;
            return hoodie(p, float3(0.09, 0.09, 0.10));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing() * 0.7;
            float lift = max(uTouch, uScene * span(k, 0.1, 0.3));
            gN = mix(float3(1.4, 5.6, 2.2), float3(3.0, 6.6, 1.8), lift);           // holds the rose out
            gF = float3(0.9, 5.4, -2.4);
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.14 + 0.1 * lift, uLean * 0.5);
            return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.30, 0.28, 0.40)), ground(p, 0.0, 4.0));
        }
        //@scene
        float4 back(float2 p, float k) {                       // the full moon rises behind, clouds drifting over
            float a = smoothstep(0.0, 0.25, k) * (1.0 - span(k, 0.88, 1.0));
            float2 m = p - float2(-3.0, mix(6.0, 17.0, easeOut(span(k, 0.0, 0.5))));
            float r = length(m);
            float4 col = ink(float3(0.85, 0.88, 1.0), a * 0.3 * exp(-sq(max(r - 7.0, 0.0) / 4.0)));
            float3 mc = float3(0.93, 0.93, 0.88) * (0.85 + 0.15 * fbm(m * 0.45 + 3.0)) - 0.10 * smoothstep(0.4, 0.85, noise(m * 0.5));
            col = over(ink(mc, cov(r - 7.0) * a), col);
            float cl = fbm(float2(p.x * 0.18 - uT * 0.3, p.y * 0.5)) - 0.55 + 0.4 * exp(-sq((p.y - 14.0) / 2.5));
            col = over(ink(float3(0.25, 0.25, 0.32), sat(cl * 2.0) * a * 0.45 * smoothstep(18.0, 10.0, abs(p.x))), col);
            return col;
        }
        float4 front(float2 p, float k) {                      // dark petals fall
            if (uScene < 0.5) return float4(0.0);
            float4 col = float4(0.0);
            for (int i = 0; i < 5; i++) {
                float fi = float(i), t = span(k, 0.25 + 0.08 * fi, 0.95);
                if (t <= 0.0 || t >= 1.0) continue;
                float2 c = float2(-10.0 + 5.0 * fi + 2.0 * sin(t * 6.0 + fi), 24.0 - 24.0 * t);
                float2 q = rot(p - c, t * 5.0 + fi);
                float d = (length(q / float2(0.9, 0.55)) - 1.0) * 0.55;
                col = over(ink(mix(float3(0.40, 0.03, 0.09), float3(0.15, 0.01, 0.04), sat(q.x + 0.5)), cov(d) * (1.0 - span(t, 0.8, 1.0))), col);
            }
            return col;
        }
        """;

    // ---- 8. Lil Revive: red-tipped hair, black and red; a phoenix and a heartbeat line ------------

    static final String REVIVE = """
        float ecg(float x) {                                   // one heartbeat every 12 units
            float f = mod(x, 12.0) - 6.0;
            return 1.6 * exp(-sq(f / 0.35)) - 0.9 * exp(-sq((f - 0.6) / 0.3)) + 0.4 * exp(-sq((f + 2.5) / 0.8));
        }
        float3 ribbon(float x, float v) {                     // dark, with a glowing heartbeat running through
            float3 c = mix(float3(0.16, 0.06, 0.06), float3(0.07, 0.04, 0.05), v);
            float y = 0.5 - ecg(x - uT * 4.0) * 0.18;
            return c + float3(1.0, 0.40, 0.15) * (smoothstep(0.08, 0.0, abs(v - y)) + 0.3 * exp(-abs(v - y) * 8.0));
        }
        //@char
        float3 gN = float3(0.0), gF = float3(0.0);
        float gSw = 0.0;
        float hair(float3 p) {                                 // short twists, the tips dyed fire red
            float3 e = p - C;
            float a = atan(e.z, e.x), h = ell(e - float3(-0.25, 0.5, 0.0), float3(3.3, 3.25, 3.25));
            h -= 0.35 * sat(sin(a * 7.0) * sin(e.x * 2.6) + 0.2) * smoothstep(1.0, 3.0, e.y);
            return max(h, 1.25 - e.y - 0.25 * e.x);
        }
        float map(float3 p, float id) { return min(person(p, gSw, gN, gF), hair(p)); }
        float4 mat(float3 p, float id) {
            float3 skin = float3(0.74, 0.53, 0.40);
            float3 e = p - C;
            if (hair(p) < 0.1 && head(p) > 0.03) return float4(mix(float3(0.08, 0.06, 0.06), float3(0.95, 0.30, 0.10), smoothstep(2.6, 3.6, e.y)), 0.35);
            float k = part(p, gSw, gN, gF);
            if (k < 0.5) return float4(face(p, skin, 0.35, float3(0.08, 0.06, 0.06)), 0.25);
            float4 l = limbs(k, skin, float3(0.10, 0.10, 0.11), float3(0.92, 0.20, 0.12));
            if (l.a >= 0.0) return l;
            float3 q = float3(p.xy, abs(p.z));
            if (q.z > 1.95 && p.y < 7.4 && p.y > 4.6 && abs(p.x) < 0.5) return float4(0.85, 0.18, 0.10, 0.3);         // red side stripes
            if (p.x > 1.7 && abs(p.y - 7.2 - ecg(p.z * 6.0 + 6.0) * 0.4) < 0.12 && q.z < 1.6) return float4(1.0, 0.45, 0.20, 0.6);   // a heartbeat across the chest
            return hoodie(p, float3(0.10, 0.10, 0.11));
        }
        //@studio
        float4 hero(float2 p, float k) {
            gSw = swing();
            float h = max(uTouch, uScene * span(k, 0.05, 0.2));
            gN = mix(float3(1.0, 5.4, 2.4), float3(2.5, 7.8, 0.9), h);              // a hand over the heart
            gF = mix(float3(1.0, 5.4, -2.4), float3(1.4, 11.5, -3.6), uScene * span(k, 0.35, 0.5));
            float2 q = p / uPop - float2(0.0, 0.1);
            float3x3 R = pose(-0.85 - (1.0 - uYaw) * 0.7, 0.12, uLean * 0.5);
            return over(model(q - float2(0.0, 8.5), R, float3(0.0, 8.5, 0.0), 11.0, 0.0, float3(0.80, 0.35, 0.25)), ground(p, 0.0, 4.0));
        }
        //@scene
        float4 back(float2 p, float k) {                       // a phoenix opens its wings of fire behind him
            float a = smoothstep(0.0, 0.2, k) * (1.0 - span(k, 0.88, 1.0));
            float open = easeOut(span(k, 0.1, 0.5));
            float4 col = float4(0.0);
            float2 q = float2(abs(p.x), p.y - 10.0);
            for (int i = 0; i < 4; i++) {                                           // long feathers fanning out
                float an = mix(0.15, 0.25 + 0.30 * float(i), open), len = 13.0 - 1.8 * float(i);
                float2 dir = float2(cos(an), sin(an));
                float2 f = q - float2(1.5, 0.0);
                float along = dot(f, dir), side = dot(f, float2(-dir.y, dir.x));
                float d = length(float2(max(abs(along - len * 0.5) - len * 0.5, 0.0), side)) - 1.3 * (1.0 - sat(along / len) * 0.7);
                float fl = noise(float2(along * 0.6 - uT * 5.0, side * 1.5 + float(i)));
                float3 fc = mix(float3(1.0, 0.85, 0.30), float3(0.95, 0.25, 0.08), sat(along / len + 0.3 * fl));
                col = over(ink(fc, cov(d - 0.6 * fl) * a * open), col);
            }
            return col;
        }
        float4 front(float2 p, float k) {                      // a heartbeat line runs across in front
            if (uScene < 0.5) return float4(0.0);
            float t = span(k, 0.0, 0.7);
            float x0 = mix(-18.0, 18.0, t);
            if (p.x > x0 || p.x < -18.0) return float4(0.0);
            float y = 2.0 + ecg(p.x + 6.0) * 2.4;
            float d = abs(p.y - y) - 0.22;
            float fade = exp(-(x0 - p.x) * 0.12) * (1.0 - span(k, 0.85, 1.0));
            return over(ink(float3(1.0, 0.95, 0.85), cov(d) * fade), light(float3(1.6, 0.5, 0.2) * exp(-max(d, 0.0) * 1.5) * fade * 0.8));
        }
        """;

    private static final String[] ALL = {EMINEM, NF, LOGIC, CORDAE, SNOOP, CAIROKEE, JOSHA, REVIVE};

    /**
     * Artist {@code i}'s scene without the artist: the ribbon, the backdrop and the like scene, for
     * {@link VibeShaders} to put its own character in. The artist sits between //@char and //@scene.
     */
    static String scene(int i) {
        String s = ALL[i];
        return s.substring(0, s.indexOf("//@char")) + s.substring(s.indexOf("//@scene"));
    }

    /** The bar program for artist {@code i} (0 = the first in the pack). */
    static String source(int i) {
        return SeekBarShaders.LIB + CountryShaders.LIB + MLIB + ALL[i].replace("//@studio", SeekBarShaders.STUDIO) + CountryShaders.MAIN;
    }
}
