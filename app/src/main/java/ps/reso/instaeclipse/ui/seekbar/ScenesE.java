package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Music vibes 38-41: rings and chat scenes, see {@link SceneShaders}. */
final class ScenesE {

    private ScenesE() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 38: return MIC_RING;
            case 39: return KEYS_RING;
            case 40: return ORBIT_RING;
            case 41: return PLANE_RING;
            default: return null;
        }
    }

    @Nullable
    static String chat(int style) {
        switch (style) {
            case 38: return MIC_CHAT;
            case 39: return KEYS_CHAT;
            case 40: return ORBIT_CHAT;
            case 41: return PLANE_CHAT;
            default: return null;
        }
    }

    // Mic Drop: a band of notebook pages (ruled blue lines, a red margin, each page's corner curling
    // up), music notes and stars riding round it, and the fox in its red hoodie bobbing to the beat
    // with a swinging hand mic at the bottom. Once a loop a page lifts off and flutters away.
    static final String MIC_RING = """
            const float3 INK = float3(0.1, 0.05, 0.04);
            float3 nE(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            // Lit material: wrap light, key light, a sharp specular and a rim.
            float3 shd(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return clamp(alb * (0.28 + 0.2 * wr + 0.72 * dif) + float3(1.0, 0.97, 0.9) * s + float3(1.0, 0.9, 0.8) * rim * 0.22, 0.0, 1.0);
            }
            float3 keyL(float a) {
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                return normalize(float3(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))), 0.75));
            }
            float sdTri(float2 p, float2 a, float2 b, float2 c) {
                float2 e0 = b - a, e1 = c - b, e2 = a - c, v0 = p - a, v1 = p - b, v2 = p - c;
                float2 q0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 q1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 q2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float s = sign(e0.x * e2.y - e0.y * e2.x);
                float2 d = min(min(float2(dot(q0, q0), s * (v0.x * e0.y - v0.y * e0.x)), float2(dot(q1, q1), s * (v1.x * e1.y - v1.y * e1.x))), float2(dot(q2, q2), s * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * sign(d.y);
            }
            float sdStar(float2 p, float r, float rf) {
                const float2 k1 = float2(0.809017, -0.587785);
                const float2 k2 = float2(-0.809017, -0.587785);
                p.x = abs(p.x);
                p -= 2.0 * max(dot(k1, p), 0.0) * k1;
                p -= 2.0 * max(dot(k2, p), 0.0) * k2;
                p.x = abs(p.x);
                p.y -= r;
                float2 ba = rf * float2(-k1.y, k1.x) - float2(0.0, 1.0);
                float h = clamp(dot(p, ba) / dot(ba, ba), 0.0, r);
                return length(p - ba * h) * sign(p.y * ba.x - p.x * ba.y);
            }
            // A note or a star riding the band, in its cell frame (strokes, y away from the band).
            float4 motif(float4 c, float2 g, float id, float3 L) {
                bool star = mod(id, 2.0) > 0.5;
                if (star) {
                    float d = sdStar(g, 0.42, 0.45);
                    c = over(c, INK, fill(d - 0.09) * 0.85);
                    float an = atan(g.x, g.y), f = fract(an * 5.0 / TAU + 0.5) - 0.5;
                    float rg = (floor(an * 5.0 / TAU + 0.5)) * TAU / 5.0;
                    float2 side = float2(cos(rg), -sin(rg)) * sign(f);
                    float3 n = normalize(float3(side * 0.6 + normalize(g + 1e-3) * 0.25, 0.75));
                    return over(c, shd(float3(1.0, 0.8, 0.2), n, L, 0.7, 30.0), fill(d));
                }
                float2 h = rot(g - float2(-0.12, -0.26), 0.45);
                float hd = sdEllipse(h, float2(0.22, 0.15));
                float st = sdBox(g - float2(0.07, 0.08), float2(0.04, 0.36));
                float fl = sdEllipse(rot(g - float2(0.2, 0.34), -0.8), float2(0.17, 0.07));
                float d = min(hd, min(st, fl));
                c = over(c, INK, fill(d - 0.09) * 0.85);
                float3 col = mod(id, 4.0) < 1.5 ? float3(1.0, 0.45, 0.2) : float3(0.95, 0.25, 0.2);
                c = over(c, shd(col, float3(0.0, 0.0, 1.0), L, 0.0, 8.0), fill(min(st, fl)));
                return over(c, shd(col, nE(h, float2(0.0), float2(0.22, 0.15)), L, 0.8, 30.0), fill(hd));
            }
            // The fox: hooded head facing us, ears up towards the photo, the mic in its paw.
            float4 fox(float4 c, float2 q, float3 L) {
                float2 m = float2(abs(q.x), q.y);
                float head = smin(sdEllipse(q - float2(0.0, 1.0), float2(0.78, 0.66)), sdEllipse(m - float2(0.46, 0.74), float2(0.42, 0.34)), 0.15);
                float ear = sdTri(m, float2(0.18, 1.42), float2(0.8, 1.2), float2(0.6, 2.1)) - 0.06;
                float hood = sdEllipse(q - float2(0.0, 0.3), float2(1.02, 0.42));
                float2 u = rot(q - float2(0.95, 0.3), -0.32 * sin(uT * TAU / 2.0));
                float hdl = sdSeg(u, float2(0.0), float2(0.16, 0.62)) - 0.09;
                float ball = sdCircle(u - float2(0.2, 0.92), 0.3);
                float paw = sdCircle(u - float2(0.07, 0.25), 0.17);
                c = over(c, INK, fill(min(min(min(head, ear), hood), min(min(hdl, ball), paw)) - 0.11) * 0.9);
                float3 fur = float3(0.96, 0.52, 0.16), cream = float3(0.99, 0.96, 0.91);
                c = over(c, shd(float3(0.86, 0.17, 0.22), nE(q, float2(0.0, 0.3), float2(1.02, 0.42)), L, 0.25, 14.0), fill(hood));
                c = over(c, float3(0.97, 0.95, 0.92), fill(abs(sdSeg(m, float2(0.25, 0.3), float2(0.3, -0.02))) - 0.035));
                float2 ec = float2(0.55, 1.6);
                float3 en = normalize(float3(normalize(m - ec + float2(0.0, 0.3)) * 0.5, 0.85));
                en.x *= sign(q.x + 1e-4);
                float3 ecol = m.y > 1.82 ? float3(0.22, 0.12, 0.08) : fur;
                c = over(c, shd(ecol, en, L, 0.2, 16.0), fill(ear));
                c = over(c, float3(0.98, 0.8, 0.72) * (0.75 + 0.25 * dot(en, L)), fill(sdTri(m, float2(0.33, 1.42), float2(0.68, 1.3), float2(0.58, 1.8))));
                float3 hn = nE(q, float2(0.0, 1.0), float2(0.9, 0.75));
                float3 hc = mix(fur, cream, fill(sdEllipse(m - float2(0.42, 0.72), float2(0.42, 0.28))) * step(0.12, m.x));
                c = over(c, shd(hc, hn, L, 0.3, 18.0), fill(head));
                c = over(c, shd(cream, nE(q, float2(0.0, 0.7), float2(0.3, 0.24)), L, 0.3, 20.0), fill(sdEllipse(q - float2(0.0, 0.7), float2(0.28, 0.22))));
                c = over(c, shd(INK, nE(q, float2(0.0, 0.82), float2(0.12, 0.08)), L, 1.0, 40.0), fill(sdEllipse(q - float2(0.0, 0.82), float2(0.12, 0.08))));
                float blink = 1.0 - step(0.96, fract(uT / 4.0));
                c = over(c, INK, fill(sdEllipse(m - float2(0.3, 1.08), float2(0.09, 0.13 * blink + 0.02))));
                c = over(c, float3(1.0), fill(sdCircle(m - float2(0.27, 1.14), 0.035)) * blink);
                // The mic: brushed dark handle, a ball grille with a mesh and a sharp highlight.
                float3 un = normalize(float3(clamp(sdSeg(u, float2(0.0), float2(0.16, 0.62)) / 0.09, 0.0, 1.0) * normalize(float2(1.0, -0.26)) * sign(u.x - u.y * 0.26 + 1e-4), 0.6));
                c = over(c, shd(float3(0.16, 0.16, 0.18), un, L, 0.9, 40.0), fill(hdl));
                float3 bn = nE(u, float2(0.2, 0.92), float2(0.3));
                float mesh = 0.8 + 0.2 * step(0.5, fract((u.x + u.y) * 9.0)) * step(0.5, fract((u.x - u.y) * 9.0));
                c = over(c, shd(float3(0.62, 0.64, 0.68) * mesh, bn, L, 1.1, 50.0), fill(ball));
                c = over(c, INK, fill(abs(sdSeg(u, float2(-0.08, 0.72), float2(0.45, 0.68))) - 0.03) * fill(ball));
                return over(c, shd(fur, nE(u, float2(0.07, 0.25), float2(0.17)), L, 0.2, 14.0), fill(paw));
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                if (v > 1.2 || v < -2.6) return c;
                c = over(c, INK, fill(abs(v) - 0.64) * 0.85);
                // Notebook pages round the ring, lit as a rounded strip; each page's end curls up.
                float id;
                float n = fit(7.0);
                float2 g = cells(p, n, 0.0, id);
                float cl = ringLen() / n;
                float cu = smoothstep(cl * 0.5 - 0.9, cl * 0.5, g.x);
                float2 rn = normalize(p), tg = float2(-rn.y, rn.x);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k * 0.8 - tg * cu * 0.7, sqrt(max(1.0 - k * k, 0.0)) + 0.25));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float sp = pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 30.0);
                float3 alb = float3(0.99, 0.96, 0.88) * (0.96 + 0.06 * vnoise(float2(g.x * 3.0 + id * 7.0, v * 5.0)));
                alb = mix(alb, float3(0.56, 0.65, 0.86), fill(min(abs(v + 0.08), abs(v - 0.26)) - 0.04));
                alb = mix(alb, float3(0.92, 0.32, 0.34), fill(abs(v + 0.32) - 0.035));
                float3 col = alb * (0.66 + 0.45 * dif) + float3(1.0) * sp * 0.3;
                col *= 1.0 - 0.35 * fill(g.x + cl * 0.5 - 0.35) * (1.0 - smoothstep(-cl * 0.5, -cl * 0.5 + 0.5, g.x));
                col = mix(col, INK, fill(abs(abs(g.x) - cl * 0.5) - 0.03) * 0.5);
                c = over(c, col, band(p));
                // Notes and stars going round once a loop.
                float mn = fit(3.6), mid;
                float2 mg = cells(p, mn, uT / 24.0, mid);
                float fa = 0.5 + 0.02 * sin(uT * TAU / 24.0), mt = (mid + 0.5) / mn + uT / 24.0;
                if (abs(mg.x) < 0.8 && abs(mg.y) < 0.8 && abs(fract(mt - fa + 0.5) - 0.5) * ringLen() > 2.2) c = motif(c, mg, mid, keyL(mt));
                // A page lifts off near the fox and flutters away once a loop.
                float pk = clamp((uT - 6.0) / 5.0, 0.0, 1.0);
                if (pk > 0.0 && pk < 1.0) {
                    float pa = 0.46 - pk * 0.32;
                    float2 pq = at(p, pa);
                    pq.y = -pq.y - sin(pk * PI) * 1.4;
                    float fa = 0.8 * sin(pk * TAU * 2.5);
                    pq = rot(pq, fa);
                    pq.x /= 0.55 + 0.45 * abs(cos(pk * TAU * 1.5));
                    float pd = sdBox(pq, float2(0.62, 0.45));
                    float al = sin(pk * PI);
                    c = over(c, INK, fill(pd - 0.07) * al * 0.8);
                    float3 pc = mix(float3(0.95, 0.94, 0.9), float3(0.56, 0.65, 0.86), fill(abs(fract(pq.y * 4.0 + 0.5) - 0.5) - 0.06) * 0.7);
                    c = over(c, pc * (0.7 + 0.3 * abs(cos(pk * TAU * 1.5))), fill(pd) * al);
                }
                // The fox sits on the bottom of the ring, bobbing on the beat, with its shadow on the paper.
                float2 q = at(p, fa);
                q.y = -q.y + 0.45 - 0.06 * abs(sin(uT * PI));
                q /= 1.3;
                if (abs(q.x) < 1.6 && q.y > -0.6 && q.y < 2.3) {
                    float3 L = keyL(fa);
                    c = over(c, float3(0.15, 0.08, 0.05), 0.4 * exp(-dot((q - float2(0.25, -0.05)) / float2(1.3, 0.4), (q - float2(0.25, -0.05)) / float2(1.3, 0.4))) * band(p));
                    c = fox(c, q, L);
                }
                return c;
            }
            """;
    // Mic Drop chat: a small stage at night. Notebook paper on the back wall (doodled notes and
    // stars at the edges), a mic on its stand under a soft spotlight with dust in the beam, a stack
    // of notebooks with lit page edges on the boards. Once a loop a loose page drifts across.
    static final String MIC_CHAT = """
            float sdStar(float2 p, float r, float rf) {
                const float2 k1 = float2(0.809017, -0.587785);
                const float2 k2 = float2(-0.809017, -0.587785);
                p.x = abs(p.x);
                p -= 2.0 * max(dot(k1, p), 0.0) * k1;
                p -= 2.0 * max(dot(k2, p), 0.0) * k2;
                p.x = abs(p.x);
                p.y -= r;
                float2 ba = rf * float2(-k1.y, k1.x) - float2(0.0, 1.0);
                float h = clamp(dot(p, ba) / dot(ba, ba), 0.0, r);
                return length(p - ba * h) * sign(p.y * ba.x - p.x * ba.y);
            }
            // Spotlight: source above the top edge, swaying a little; returns the beam strength.
            float beam(float2 uv) {
                float2 s = uv - float2(0.66 + 0.02 * sin(uT * TAU / 60.0), -0.15);
                float w = abs(s.x) / max(s.y, 0.01);
                return smoothstep(0.2, 0.12, w);
            }
            // A lit cylinder across x (centre cx, radius r): cos of the angle to the key light.
            float cyl(float x, float cx, float r) {
                float e = clamp((x - cx) / r, -1.0, 1.0);
                return clamp(-e * 0.55 + sqrt(1.0 - e * e) * 0.8, 0.0, 1.0);
            }
            float4 book(float4 c, float2 uv, float2 ctr, float w, float h, float3 cov, float pages) {
                float2 q = uv - ctr;
                float sk = 0.018;
                float top = sdBox(float2(q.x - sk * 0.5 - (q.y + h) * 0.5, q.y + h + sk * 0.25), float2(w, sk * 0.25));
                float fr = sdBox(q, float2(w, h));
                c = over(c, float3(0.06, 0.04, 0.04), fillp(min(fr, top) - 0.002, 1.2));
                float3 tc = cov * 1.25 + 0.05;
                c = over(c, tc * (0.9 + 0.1 * (q.x / w)), fillp(top, 1.0));
                float lx = 0.75 - 0.25 * q.x / w;
                float3 fc = cov * lx;
                if (pages > 0.5 && abs(q.y) < h - 0.006 && abs(q.x) < w - 0.01) {
                    fc = float3(0.96, 0.93, 0.85) * lx * (0.9 + 0.1 * sin(q.y * 900.0));
                }
                fc = mix(fc, cov * 0.45, fillp(abs(abs(q.x) - w + 0.035) - 0.003, 1.0) * (1.0 - pages));
                c = over(c, fc + float3(1.0, 0.95, 0.8) * 0.15 * smoothstep(-h, -h * 0.5, q.y), fillp(fr, 1.0));
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), fl = H - 0.4, x = uv.x;
                float bm = beam(uv);
                // Back wall: a big sheet of notebook paper, ruled lines, the red margin.
                float3 c = float3(0.93, 0.9, 0.82) * (0.92 + 0.08 * vnoise(uv * float2(60.0, 20.0)));
                float dl = abs(fract(uv.y / 0.05 + 0.5) - 0.5) * 0.05;
                c = mix(c, float3(0.55, 0.64, 0.86), fillp(dl - 0.0011, 1.0) * 0.8 * step(0.12, uv.y));
                c = mix(c, float3(0.9, 0.35, 0.36), fillp(abs(x - 0.14) - 0.0012, 1.0) * 0.8);
                // Doodles at the edges: blue-ink stars and notes.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float2 dp = float2(fi < 2.5 ? 0.06 + 0.8 * step(1.5, fi) + 0.06 * fi : 0.9 - 0.03 * fi, 0.12 + 0.16 * fi + 0.05 * hash(fi));
                    float2 q = rot(uv - dp, 0.3 * sin(uT * TAU / 30.0 + fi));
                    float d = mod(fi, 2.0) < 0.5 ? abs(sdStar(float2(q.x, -q.y), 0.03, 0.45)) : min(abs(sdEllipse(rot(q - float2(-0.01, 0.02), 0.4), float2(0.013, 0.009))), sdSeg(q, float2(0.002, 0.02), float2(0.002, -0.03)));
                    c = mix(c, float3(0.25, 0.32, 0.62), fillp(d - 0.0012, 1.0) * 0.8);
                }
                c *= 0.5 + 0.25 * (1.0 - x * 0.6) * (1.0 - uv.y / H * 0.5);
                c += float3(1.0, 0.92, 0.72) * bm * 0.35 * (0.5 + 0.5 * smoothstep(0.0, fl, uv.y));
                // Stage boards in perspective with a pool of light under the beam.
                if (uv.y > fl) {
                    float d = uv.y - fl, z = 0.05 / (d + 0.03);
                    float pl = fract(z * 2.0 + 0.4);
                    float3 wd = float3(0.42, 0.26, 0.15) * (0.85 + 0.15 * vnoise(float2(x * 4.0 * z, z * 6.0)));
                    wd *= 0.7 + 0.3 * smoothstep(0.0, 0.08, pl) + 0.15 * smoothstep(0.9, 1.0, pl);
                    float pool = exp(-dot((uv - float2(0.66, H - 0.2)) / float2(0.32, 0.09), (uv - float2(0.66, H - 0.2)) / float2(0.32, 0.09)));
                    c = wd * (0.4 + 0.25 * (1.0 - x * 0.5)) + float3(1.0, 0.85, 0.6) * pool * 0.45;
                    c = mix(c, float3(0.05, 0.03, 0.03), fillp(abs(d) - 0.003, 1.0) * 0.6);
                }
                // The mic stand: base, pole, clip and the mic, with shadows on the boards.
                float cx = 0.66, bb = H - 0.18, tp = bb - 0.42;
                float2 bq = uv - float2(cx, bb);
                c *= 1.0 - 0.55 * exp(-dot(bq / float2(0.14, 0.03), bq / float2(0.14, 0.03)));
                c *= 1.0 - 0.35 * fillp(sdSeg(uv, float2(cx, bb), float2(cx + 0.3, bb + 0.06)) - 0.008, 6.0);
                float3 mt = float3(0.2, 0.2, 0.22);
                if (abs(x - cx) < 0.15 && uv.y > tp - 0.15 && uv.y < bb + 0.04) {
                    float bs = sdEllipse(bq, float2(0.1, 0.022));
                    c = mix(c, float3(0.03), fillp(bs - 0.002, 1.2));
                    c = mix(c, mt * (0.6 + 1.2 * smoothstep(0.02, -0.02, bq.y)), fillp(bs, 1.0));
                    float po = max(abs(x - cx) - 0.007, max(tp - uv.y, uv.y - bb));
                    c = mix(c, float3(0.03), fillp(po - 0.002, 1.2));
                    c = mix(c, mt * (0.4 + 1.2 * cyl(x, cx, 0.007)) + float3(1.0, 0.95, 0.85) * pow(cyl(x, cx - 0.003, 0.007), 8.0) * 0.5, fillp(po, 1.0));
                    float2 ma = float2(cx, tp), mb = float2(cx - 0.05, tp - 0.08);
                    float hd = sdSeg(uv, ma, mb) - 0.011;
                    float2 bc = mb + normalize(mb - ma) * 0.034;
                    float bl = length(uv - bc) - 0.036;
                    c = mix(c, float3(0.03), fillp(min(hd, bl) - 0.002, 1.2));
                    c = mix(c, float3(0.12) + float3(0.6) * pow(clamp(1.0 - abs(hd + 0.006) / 0.006, 0.0, 1.0), 4.0) * 0.4, fillp(hd, 1.0));
                    float2 e = (uv - bc) / 0.036;
                    float3 n = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0))));
                    float3 L = normalize(float3(-0.4, -0.75, 0.55));
                    float mesh = 0.8 + 0.2 * step(0.5, fract((e.x + e.y) * 5.0)) * step(0.5, fract((e.x - e.y) * 5.0));
                    float3 gc = float3(0.62, 0.64, 0.68) * mesh * (0.3 + 0.8 * max(dot(n, L), 0.0));
                    gc += pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 40.0) * 0.9;
                    c = mix(c, gc, fillp(bl, 1.0));
                }
                // Dust drifting slowly through the beam.
                float2 dg = uv * 34.0 + float2(0.0, -uT * 4.0 / 120.0 * 1.0) + float2(0.3 * sin(uT * TAU / 120.0), 0.0);
                float2 di = floor(dg), df = fract(dg) - 0.5;
                float2 dpos = float2(hash2(di), hash2(di + 3.1)) - 0.5;
                float tw = 0.5 + 0.5 * sin(uT * TAU / 12.0 + hash2(di + 7.0) * 6.28);
                c += float3(1.0, 0.95, 0.8) * bm * smoothstep(0.08, 0.0, length(df - dpos * 0.7)) * tw * step(0.75, hash2(di + 1.7)) * 0.6;
                // A stack of notebooks on the left, lit from above.
                float4 bk = float4(0.0);
                bk = book(bk, uv, float2(0.2, H - 0.11), 0.15, 0.022, float3(0.55, 0.15, 0.16), 1.0);
                bk = book(bk, uv, float2(0.19, H - 0.165), 0.13, 0.02, float3(0.2, 0.3, 0.55), 0.0);
                bk = book(bk, uv, float2(0.21, H - 0.215), 0.12, 0.018, float3(0.85, 0.6, 0.2), 1.0);
                c = c * (1.0 - bk.a) + bk.rgb;
                // A loose page drifts across the top once a loop.
                float pk = clamp((uT - 30.0) / 24.0, 0.0, 1.0);
                if (pk > 0.0 && pk < 1.0) {
                    float2 pq = uv - float2(-0.12 + 1.24 * pk, 0.3 + 0.08 * sin(pk * TAU * 1.5) + 0.12 * pk);
                    float fl2 = cos(pk * TAU * 2.0);
                    pq = rot(pq, 0.5 * sin(pk * TAU * 2.5));
                    pq.x /= 0.35 + 0.65 * abs(fl2);
                    float pd = sdBox(pq, float2(0.06, 0.08));
                    float3 pc = float3(0.96, 0.94, 0.88) * (0.7 + 0.3 * abs(fl2));
                    pc = mix(pc, float3(0.55, 0.64, 0.86), fillp(abs(fract(pq.y / 0.02 + 0.5) - 0.5) * 0.02 - 0.0008, 1.0) * 0.7);
                    c = mix(c, float3(0.1, 0.08, 0.06), fillp(pd + 0.004, 8.0) * 0.25);
                    c = mix(c, float3(0.15, 0.1, 0.08), fillp(pd - 0.002, 1.2));
                    c = mix(c, pc, fillp(pd, 1.0));
                }
                return c;
            }
            """;
    // Storm Keys: the band is a real keyboard (ivory keys with bevels and gaps, raised glossy black
    // keys in groups of two and three), keys pressed in turn round the ring; raindrops, bolts and
    // notes ride round; the panda head sits at the bottom under its own small rain cloud.
    static final String KEYS_RING = """
            const float3 INK = float3(0.05, 0.05, 0.06);
            float3 nE(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 shd(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return clamp(alb * (0.3 + 0.2 * wr + 0.7 * dif) + float3(1.0, 0.98, 0.95) * s + float3(0.75, 0.85, 1.0) * rim * 0.25, 0.0, 1.0);
            }
            float3 keyL(float a) {
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                return normalize(float3(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))), 0.75));
            }
            // Raindrop, bolt or note riding round, in its cell frame (y towards the photo).
            float4 motif(float4 c, float2 g, float id, float3 L) {
                float k = mod(id, 3.0);
                float d;
                float3 col;
                float3 n = float3(0.0, 0.0, 1.0);
                if (k < 0.5) {
                    d = smin(sdCircle(g - float2(0.0, -0.12), 0.24), sdSeg(g, float2(0.0, -0.1), float2(0.0, 0.34)) - 0.02, 0.2);
                    col = float3(0.62, 0.77, 1.0);
                    n = nE(g, float2(0.0, -0.06), float2(0.26, 0.36));
                } else if (k < 1.5) {
                    d = min(min(sdSeg(g, float2(0.12, 0.42), float2(-0.1, 0.02)), sdSeg(g, float2(-0.1, 0.02), float2(0.1, 0.0))), sdSeg(g, float2(0.1, 0.0), float2(-0.1, -0.4))) - 0.07;
                    col = float3(1.0, 0.86, 0.25);
                } else {
                    float2 h = rot(g - float2(-0.12, -0.24), 0.45);
                    float hd = sdEllipse(h, float2(0.2, 0.14));
                    d = min(hd, min(sdBox(g - float2(0.06, 0.08), float2(0.035, 0.33)), sdEllipse(rot(g - float2(0.18, 0.33), -0.8), float2(0.15, 0.06))));
                    col = float3(0.92, 0.93, 0.96);
                    n = hd < 0.0 ? nE(h, float2(0.0), float2(0.2, 0.14)) : n;
                }
                c = over(c, INK, fill(d - 0.08) * 0.9);
                return over(c, shd(col, n, L, 0.8, 30.0), fill(d));
            }
            float4 panda(float4 c, float2 q, float3 L) {
                float2 m = float2(abs(q.x), q.y);
                float head = sdEllipse(q - float2(0.0, 1.0), float2(0.86, 0.74));
                float ear = sdCircle(m - float2(0.62, 1.62), 0.3);
                float coat = sdEllipse(q - float2(0.0, 0.25), float2(1.0, 0.4));
                c = over(c, INK, fill(min(min(head, ear), coat) - 0.11) * 0.9);
                c = over(c, shd(float3(0.24, 0.24, 0.27), nE(q, float2(0.0, 0.25), float2(1.0, 0.4)), L, 0.3, 16.0), fill(coat));
                c = over(c, shd(float3(0.6, 0.62, 0.68), float3(0.0, 0.4, 0.9), L, 0.2, 10.0), fill(abs(q.x + 0.05 * q.y) - 0.04) * fill(coat) * step(q.y, 0.45));
                c = over(c, shd(float3(0.1, 0.1, 0.11), nE(m, float2(0.62, 1.62), float2(0.3)), L, 0.35, 20.0), fill(ear));
                c = over(c, shd(float3(0.96, 0.96, 0.95), nE(q, float2(0.0, 1.0), float2(0.86, 0.74)), L, 0.35, 22.0), fill(head));
                float2 pe = rot(m - float2(0.33, 1.02), -0.55);
                float pd = sdEllipse(pe, float2(0.21, 0.15));
                c = over(c, shd(float3(0.08, 0.08, 0.09), nE(pe, float2(0.0), float2(0.21, 0.15)), L, 0.5, 30.0), fill(pd));
                float blink = 1.0 - step(0.95, fract(uT / 3.0 + 0.3));
                c = over(c, float3(0.97), fill(sdCircle(m - float2(0.33, 1.05), 0.06 * blink + 0.005)));
                c = over(c, INK, fill(sdCircle(m - float2(0.34, 1.05), 0.035 * blink)));
                c = over(c, shd(float3(0.08), nE(q, float2(0.0, 0.78), float2(0.13, 0.09)), L, 1.0, 40.0), fill(sdEllipse(q - float2(0.0, 0.78), float2(0.13, 0.09))));
                return over(c, INK, fill(abs(sdCircle(m - float2(0.09, 0.66), 0.09)) - 0.025) * step(m.y, 0.66));
            }
            float4 cloud(float4 c, float2 q, float3 L) {
                float d = min(min(sdCircle(q - float2(-0.3, 0.0), 0.3), sdCircle(q - float2(0.1, 0.12), 0.38)), sdCircle(q - float2(0.45, -0.02), 0.26));
                d = min(d, sdBox(q - float2(0.08, -0.12), float2(0.55, 0.14)));
                // Rain falling to the band, a drop every half second per streak.
                float2 r = float2(q.x + 0.15 * q.y, q.y);
                float sx = fract(r.x / 0.22 + 0.5) - 0.5, col = floor(r.x / 0.22 + 0.5);
                float fall = fract(-q.y / 0.5 + uT * 2.0 + hash(col) * 3.0);
                float rain = fill(abs(sx * 0.22) - 0.025) * smoothstep(0.5, 0.9, fall) * step(abs(q.x - 0.08), 0.5) * step(q.y, -0.2) * step(-1.6, q.y);
                c = over(c, float3(0.75, 0.85, 1.0), rain * 0.85);
                c = over(c, INK, fill(d - 0.09) * 0.85);
                float3 n = normalize(float3(nE(q, float2(0.08, 0.05), float2(0.75, 0.4)).xy, 0.8));
                return over(c, shd(float3(0.7, 0.75, 0.84), n, L, 0.15, 10.0), fill(d));
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                if (v > 1.2 || v < -2.6) return c;
                c = over(c, INK, fill(abs(v) - 0.64) * 0.9);
                // One octave per cell: seven ivory keys, black keys after the 1st, 2nd, 4th, 5th, 6th.
                float id;
                float n = fit(4.2);
                float2 g = cells(p, n, 0.0, id);
                float cl = ringLen() / n, kw = cl / 7.0;
                float u = (g.x / cl + 0.5) * 7.0, ki = floor(u), kx = (fract(u) - 0.5) * kw;
                float gid = id * 7.0 + ki;
                float pr = smoothstep(0.75, 1.0, cos((gid / (n * 7.0) - uT / 6.0) * TAU * 3.0));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float2 rn = normalize(p), tg = float2(-rn.y, rn.x);
                // Ivory: a rounded bevel on each key, darker and lower when pressed.
                float ex = clamp(kx / (kw * 0.5), -1.0, 1.0), ey = clamp(v * 2.0, -1.0, 1.0);
                float bx = smoothstep(0.6, 1.0, abs(ex)) * sign(ex), by = smoothstep(0.7, 1.0, abs(ey)) * sign(ey);
                float3 N = normalize(float3(tg * bx * 0.8 + rn * by * 0.6, 1.0));
                float dif = max(dot(N, Ls), 0.0);
                float3 iv = float3(0.95, 0.93, 0.87) * (0.55 + 0.5 * dif) * (1.0 - 0.22 * pr);
                iv += pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.3;
                iv = mix(iv, float3(0.3, 0.32, 0.36), fill(kw * 0.5 - 0.05 - abs(kx)) * band(p));
                c = over(c, iv, band(p));
                // Black keys on the inner half, raised and glossy, with a shadow on the ivory.
                float fb = fract(u + 0.5), bi = floor(u + 0.5);
                float bk = step(0.5, bi) * (1.0 - step(2.5, bi) * step(bi, 3.5)) * step(bi, 6.5);
                float bxk = (fb - 0.5) * kw;
                float bp = smoothstep(0.75, 1.0, cos(((id * 7.0 + bi + 0.5) / (n * 7.0) - uT / 6.0 + 0.04) * TAU * 3.0));
                float bd = sdBox(float2(bxk, v + 0.18), float2(kw * 0.3, 0.32)) - 0.04;
                c = over(c, float3(0.0), fill(sdBox(float2(bxk + 0.08, v + 0.13), float2(kw * 0.3, 0.32))) * bk * band(p) * 0.4);
                float bex = clamp(bxk / (kw * 0.3), -1.0, 1.0);
                float3 BN = normalize(float3(tg * bex * 0.9 * smoothstep(0.4, 1.0, abs(bex)) + rn * smoothstep(-0.2, -0.5, v) * 0.6, 1.0));
                float3 bc = float3(0.06, 0.06, 0.07) * (0.6 + 0.8 * max(dot(BN, Ls), 0.0)) * (1.0 - 0.4 * bp);
                bc += pow(max(dot(BN, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 60.0) * 0.8 + float3(0.4, 0.45, 0.55) * 0.25 * pow(clamp(1.0 - BN.z, 0.0, 1.0), 2.0);
                c = over(c, bc, fill(bd) * bk * band(p));
                // Raindrops, bolts and notes riding round.
                float fa = 0.5, mn = fit(5.0), mid;
                float2 mg = cells(p, mn, -uT / 24.0, mid);
                float mt = (mid + 0.5) / mn - uT / 24.0;
                if (abs(mg.x) < 0.8 && abs(mg.y) < 0.8 && abs(fract(mt - fa + 0.5) - 0.5) * ringLen() > 2.6) c = motif(c, float2(mg.x, -mg.y), mid, keyL(mt));
                // The panda, nodding along, its shadow on the keys, a rain cloud over its shoulder.
                float2 q = at(p, fa);
                q.y = -q.y + 0.45;
                q /= 1.3;
                float3 L = keyL(fa);
                float2 cq = q - float2(-1.3, 1.55 + 0.05 * sin(uT * TAU / 4.0));
                if (abs(cq.x) < 1.0 && cq.y > -1.8 && cq.y < 0.6) c = cloud(c, cq, L);
                if (abs(q.x) < 1.4 && q.y > -0.6 && q.y < 2.1) {
                    q = rot(q - float2(0.0, 0.2), 0.06 * sin(uT * TAU / 2.0)) + float2(0.0, 0.2);
                    c = over(c, float3(0.0), 0.4 * exp(-dot((q - float2(0.25, -0.05)) / float2(1.3, 0.4), (q - float2(0.25, -0.05)) / float2(1.3, 0.4))) * band(p));
                    c = panda(c, q, L);
                }
                return c;
            }
            """;
    // Storm Keys chat: a rainy evening. A soft cloud bank at the top, rain running down at the
    // edges, and at the bottom a glossy black grand piano with its lid open, lit from a window on
    // the left, the gold frame and strings showing under the lid, mirrored in the polished floor.
    static final String KEYS_CHAT = """
            float cyl(float x, float cx, float r) {
                float e = clamp((x - cx) / r, -1.0, 1.0);
                return clamp(-e * 0.55 + sqrt(1.0 - e * e) * 0.8, 0.0, 1.0);
            }
            // The piano's side, lid and legs. Returns colour and coverage; f = the floor line.
            float4 piano(float2 uv, float f, float refl) {
                float2 q = uv;
                if (q.x < 0.0 || q.x > 1.0 || q.y < f - 0.62 || q.y > f + 0.01) return float4(0.0);
                float top = f - 0.27, bot = f - 0.16;
                float body = sdBox(q - float2(0.56, (top + bot) * 0.5), float2(0.36, (bot - top) * 0.5)) - 0.01;
                body = min(body, sdEllipse(q - float2(0.9, (top + bot) * 0.5 + 0.005), float2(0.05, (bot - top) * 0.5 + 0.004)));
                float keys = sdBox(q - float2(0.15, top + 0.035), float2(0.06, 0.012));
                float cheek = sdBox(q - float2(0.21, top + 0.04), float2(0.012, 0.04));
                float lid = sdSeg(q, float2(0.24, top - 0.005), float2(0.86, top - 0.3)) - 0.006;
                float prop = sdSeg(q, float2(0.7, top), float2(0.66, top - 0.225)) - 0.003;
                float harp = max(max(sdBox(q - float2(0.56, top - 0.02), float2(0.33, 0.02)), -(q.y - top + 0.03 + (q.x - 0.24) * 0.04)), -lid);
                float l1 = sdBox(q - float2(0.27, (bot + f) * 0.5), float2(0.014, (f - bot) * 0.5));
                float l2 = sdBox(q - float2(0.84, (bot + f) * 0.5), float2(0.014, (f - bot) * 0.5));
                float ped = sdBox(q - float2(0.5, f - 0.04), float2(0.03, 0.006));
                float lyre = sdBox(q - float2(0.5, (bot + f - 0.04) * 0.5), float2(0.006, (f - 0.04 - bot) * 0.5));
                float all = min(min(min(body, keys), min(lid, prop)), min(min(l1, l2), min(ped, min(lyre, cheek))));
                float a = clamp(0.5 - min(all, harp) * uRes.x / 1.2, 0.0, 1.0);
                if (a <= 0.0) return float4(0.0);
                // Lacquer: near black, the window from the left caught as a few narrow soft streaks that
                // bend with the rounded side and fade downwards, a faint broad sheen, a lit top bevel.
                float3 c = float3(0.02, 0.02, 0.025);
                float yy = clamp((q.y - top) / (bot - top), 0.0, 1.0), sx = q.x - 0.33 - 0.04 * yy * yy;
                float wv = exp(-sx * sx / 0.00006) * 0.5 + exp(-(sx - 0.03) * (sx - 0.03) / 0.00002) * 0.3 + exp(-(sx + 0.035) * (sx + 0.035) / 0.0002) * 0.12;
                wv = (wv + 0.06 * exp(-sx * sx / 0.012)) * (1.0 - 0.7 * yy) * step(0.0, -body);
                c += float3(0.55, 0.62, 0.75) * wv * 0.5;
                c += float3(0.7, 0.78, 0.9) * smoothstep(0.012, 0.0, abs(q.y - top - 0.006)) * step(body, 0.0) * (1.0 - q.x * 0.6);
                c += float3(0.25, 0.28, 0.35) * smoothstep(-0.03, 0.0, body) * step(body, 0.0) * 0.5;
                if (harp < 0.0 && body > 0.0) {
                    float sx = fract(q.x * 260.0);
                    c = float3(0.78, 0.6, 0.28) * (0.5 + 0.5 * smoothstep(top - 0.04, top, q.y)) + float3(0.9, 0.85, 0.7) * step(0.8, sx) * 0.25;
                }
                if (lid < 0.0) c = float3(0.03) + float3(0.6, 0.66, 0.78) * smoothstep(0.004, -0.004, lid + 0.003) * 0.5 * (1.0 - (q.x - 0.24) * 1.2);
                if (prop < 0.0) c = float3(0.05) + float3(0.5) * cyl(q.x, 0.68, 0.003) * 0.4;
                if (keys < 0.0) {
                    float kx = fract(q.x * 180.0);
                    c = float3(0.93, 0.91, 0.85) * (0.6 + 0.4 * smoothstep(top + 0.05, top + 0.025, q.y)) * (0.75 + 0.25 * step(0.12, kx));
                    if (q.y < top + 0.03 && fract(q.x * 180.0 / 7.0 * 5.0) < 0.35) c = float3(0.04);
                }
                if (min(l1, l2) < 0.0) c = float3(0.02) + float3(0.6, 0.66, 0.78) * pow(cyl(q.x, q.x < 0.5 ? 0.27 : 0.84, 0.014), 6.0) * 0.6;
                if (min(ped, lyre) < 0.0) c = float3(0.85, 0.66, 0.3) * (0.4 + 0.6 * cyl(q.x, 0.5, 0.03));
                return float4(c * a * refl, a);
            }
            float3 scene(float2 uv) {
                float H = uH(), f = H - 0.1, x = uv.x;
                float a = uT * TAU / 120.0;
                // Evening sky through tall windows: a soft cloud bank on top, rain on the glass.
                float3 c = mix(float3(0.32, 0.38, 0.5), float3(0.12, 0.14, 0.2), smoothstep(0.0, f, uv.y));
                float cl = fbm(float2(x * 3.0 + cos(a) * 0.6, uv.y * 5.0 + sin(a) * 0.4));
                float bank = smoothstep(0.5, 0.0, uv.y) * smoothstep(0.35, 0.65, cl + 0.3 * smoothstep(0.35, 0.0, uv.y));
                float3 cc = mix(float3(0.5, 0.56, 0.68), float3(0.86, 0.9, 0.96), smoothstep(0.4, 0.8, cl) * (1.0 - uv.y * 1.5));
                c = mix(c, cc, bank);
                // Rain streaks, thicker at the edges, a quiet middle.
                float edge = smoothstep(0.28, 0.02, min(x, 1.0 - x));
                float rc = floor(x * 90.0), rx = fract(x * 90.0) - 0.5;
                float rp = fract(uv.y * 2.5 + hash(rc) * 7.0 - uT * 1.5 * (0.6 + 0.4 * step(0.5, hash(rc + 3.0))));
                float st = smoothstep(0.75, 1.0, rp) * smoothstep(0.25, 0.0, abs(rx)) * step(0.4, hash(rc + 9.0));
                c += float3(0.7, 0.8, 0.95) * st * (0.12 + 0.35 * edge);
                // Window bars (the room's frame) and the cold light falling in from the left.
                float fx = abs(fract(x * 2.0) - 0.5) * 0.5;
                c = mix(c, float3(0.06, 0.06, 0.08), fillp(fx - 0.006, 1.0) * step(uv.y, f - 0.36));
                c = mix(c, float3(0.06, 0.06, 0.08), fillp(abs(uv.y - (f - 0.36)) - 0.012, 1.0));
                if (uv.y > f - 0.36) {
                    float3 wall = float3(0.13, 0.13, 0.16) * (1.0 + 0.6 * exp(-x * 3.0));
                    c = uv.y > f ? float3(0.0) : wall;
                }
                // Polished floor with the piano's mirror image.
                if (uv.y > f) {
                    float d = uv.y - f;
                    float3 fl = float3(0.2, 0.13, 0.08) * (0.7 + 0.2 * vnoise(float2(x * 3.0, d * 80.0))) * (0.6 + 0.6 * exp(-x * 2.5));
                    float4 rf = piano(float2(x, f - d * 1.2), f, 0.35);
                    c = fl * (1.0 - rf.a * 0.7) + rf.rgb;
                    c += float3(0.5, 0.58, 0.72) * 0.25 * exp(-d * 30.0) * smoothstep(0.7, 0.0, x);
                }
                // Soft shadow under the piano, then the piano.
                c *= 1.0 - 0.6 * exp(-pow(abs(uv.y - f) / 0.012, 2.0)) * smoothstep(0.1, 0.2, x) * smoothstep(0.98, 0.88, x);
                float4 pn = piano(uv, f, 1.0);
                c = c * (1.0 - pn.a) + pn.rgb;
                // A drift of fine mist in the light from the window.
                c += float3(0.6, 0.7, 0.85) * 0.06 * vnoise(float2(x * 4.0 + cos(a) * 1.5, uv.y * 3.0 + sin(a) * 1.5)) * smoothstep(f - 0.6, f, uv.y) * smoothstep(0.8, 0.0, x);
                return c;
            }
            """;
    // Orbit: a band of deep space (two layers of stars drifting at different speeds, a nebula
    // sheen) with planets, stars and comets riding round; the astronaut's helmet at the bottom with
    // the band reflected in its visor and a gold chain; a small ringed planet orbits once a loop.
    static final String ORBIT_RING = """
            const float3 INK = float3(0.04, 0.03, 0.1);
            float3 nE(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 shd(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return clamp(alb * (0.25 + 0.2 * wr + 0.72 * dif) + float3(1.0, 0.98, 0.95) * s + float3(0.85, 0.55, 0.95) * rim * 0.35, 0.0, 1.0);
            }
            float3 keyL(float a) {
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                return normalize(float3(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))), 0.75));
            }
            float sdStar(float2 p, float r, float rf) {
                const float2 k1 = float2(0.809017, -0.587785);
                const float2 k2 = float2(-0.809017, -0.587785);
                p.x = abs(p.x);
                p -= 2.0 * max(dot(k1, p), 0.0) * k1;
                p -= 2.0 * max(dot(k2, p), 0.0) * k2;
                p.x = abs(p.x);
                p.y -= r;
                float2 ba = rf * float2(-k1.y, k1.x) - float2(0.0, 1.0);
                float h = clamp(dot(p, ba) / dot(ba, ba), 0.0, r);
                return length(p - ba * h) * sign(p.y * ba.x - p.x * ba.y);
            }
            // A ringed planet as a lit ball; tilt and colour vary.
            float4 planet(float4 c, float2 q, float r, float3 col, float3 L) {
                float2 rq = rot(q, 0.35);
                float rg = abs(length(rq / float2(1.0, 0.3)) - r * 1.6) - r * 0.18;
                float d = sdCircle(q, r);
                float back = step(0.0, rq.y);
                c = over(c, INK, fill(min(d, rg) - 0.07) * 0.85);
                c = over(c, float3(0.95, 0.85, 0.6) * 0.8, fill(rg) * back);
                float3 n = nE(q, float2(0.0), float2(r));
                c = over(c, shd(col * (0.9 + 0.15 * sin(q.y / r * 7.0)), n, L, 0.5, 24.0), fill(d));
                return over(c, float3(0.95, 0.85, 0.6), fill(rg) * (1.0 - back) * step(0.0, d - 0.0) + fill(rg) * (1.0 - back) * step(d, 0.0));
            }
            float4 motif(float4 c, float2 g, float id, float3 L) {
                float k = mod(id, 3.0);
                if (k < 0.5) return planet(c, g, 0.26, float3(0.7, 0.5, 1.0), L);
                if (k < 1.5) {
                    float d = sdStar(g, 0.4, 0.45);
                    c = over(c, INK, fill(d - 0.08) * 0.85);
                    float an = atan(g.x, g.y), f = fract(an * 5.0 / TAU + 0.5) - 0.5;
                    float rg = floor(an * 5.0 / TAU + 0.5) * TAU / 5.0;
                    float3 n = normalize(float3(float2(cos(rg), -sin(rg)) * sign(f) * 0.6 + normalize(g + 1e-3) * 0.25, 0.75));
                    return over(c, shd(float3(1.0, 0.93, 0.55), n, L, 0.8, 30.0), fill(d));
                }
                // Comet tail: a long tapering cyan plume with a white-hot core and a soft ink edge.
                float tw = clamp((g.x + 0.98) / 1.18, 0.0, 1.0);
                float2 tg = float2(g.x, g.y + 0.04 * sin(g.x * 7.0 - uT * TAU) * (1.0 - tw));
                float ts = sdSeg(tg, float2(0.2, 0.0), float2(-0.98, 0.0)) + 0.3 * tw - 0.3 * sqrt(tw);
                c = over(c, INK, fill(ts - 0.3 * tw - 0.08) * min(tw * 2.0, 1.0) * 0.85);
                c = over(c, float3(0.3, 0.85, 1.0), fill(ts - 0.3 * tw) * (0.55 + 0.45 * tw));
                c = over(c, float3(0.95, 1.0, 1.0), fill(ts + 0.12 * tw) * tw);
                float d = sdCircle(g - float2(0.2, 0.0), 0.17);
                c = over(c, INK, fill(d - 0.07) * 0.85);
                return over(c, shd(float3(0.85, 0.95, 1.0), nE(g, float2(0.2, 0.0), float2(0.17)), L, 1.0, 30.0), fill(d));
            }
            float4 astro(float4 c, float2 q, float3 L) {
                float hel = sdCircle(q - float2(0.0, 1.0), 0.95);
                float ant = sdSeg(q, float2(-0.45, 1.75), float2(-0.62, 2.1)) - 0.05;
                float suit = sdEllipse(q - float2(0.0, 0.2), float2(1.05, 0.42));
                c = over(c, INK, fill(min(min(hel, ant), suit) - 0.11) * 0.9);
                c = over(c, shd(float3(0.88, 0.89, 0.93), nE(q, float2(0.0, 0.2), float2(1.05, 0.42)), L, 0.35, 20.0), fill(suit));
                c = over(c, shd(float3(0.95, 0.45, 0.25), nE(q, float2(0.62, 0.3), float2(0.14)), L, 0.3, 20.0), fill(sdCircle(q - float2(0.62, 0.3), 0.14)));
                c = over(c, shd(float3(0.7), float3(0.0, 0.3, 0.95), L, 0.5, 20.0), fill(ant));
                float bl = 0.5 + 0.5 * sin(uT * TAU);
                c = over(c, float3(1.0, 0.45, 0.25) * (0.6 + 0.5 * bl), fill(sdCircle(q - float2(-0.64, 2.14), 0.11)));
                c = over(c, float3(1.0, 0.5, 0.3), exp(-length(q - float2(-0.64, 2.14)) * 5.0) * 0.4 * bl * (1.0 - fill(hel)));
                float3 hn = nE(q, float2(0.0, 1.0), float2(0.95));
                c = over(c, shd(float3(0.96, 0.96, 0.98), hn, L, 0.6, 30.0), fill(hel));
                // Visor: the band and the stars reflected, bent round the glass; a gold rim.
                float2 vq = q - float2(0.08, 0.98);
                float vd = sdEllipse(vq, float2(0.66, 0.5));
                c = over(c, float3(0.98, 0.78, 0.35) * (0.6 + 0.5 * max(dot(hn, L), 0.0)), fill(vd - 0.09));
                float3 vn = nE(vq, float2(0.0), float2(0.66, 0.5));
                float3 rv3 = reflect(float3(0.0, 0.0, -1.0), vn);
                float3 vc = mix(float3(0.1, 0.08, 0.3), float3(0.48, 0.21, 0.72), clamp(0.5 + rv3.y * 0.8, 0.0, 1.0));
                vc = mix(vc, float3(0.23, 0.31, 0.85), smoothstep(0.3, -0.4, rv3.y) * 0.6);
                vc += step(0.92, hash2(floor(rv3.xy * 14.0))) * smoothstep(0.08, 0.0, length(fract(rv3.xy * 14.0) - 0.5)) * 0.9;
                vc += float3(1.0) * pow(max(dot(vn, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 60.0) * 1.2;
                vc += float3(0.85, 0.55, 0.95) * pow(clamp(1.0 - vn.z, 0.0, 1.0), 2.0) * 0.4;
                c = over(c, clamp(vc, 0.0, 1.0), fill(vd));
                c = over(c, float3(1.0), fill(sdEllipse(rot(vq - float2(-0.3, 0.22), 0.6), float2(0.18, 0.06))) * 0.7);
                // Gold chain over the suit with a star pendant that catches the light.
                float ch = abs(sdEllipse(q - float2(0.0, 0.32), float2(0.55, 0.2))) - 0.035;
                c = over(c, float3(1.0, 0.8, 0.3) * (0.7 + 0.4 * step(0.5, fract(q.x * 8.0))), fill(ch) * step(q.y, 0.32));
                float2 sq = q - float2(0.0, 0.04);
                float sd = sdStar(sq, 0.16, 0.45);
                c = over(c, INK, fill(sd - 0.05));
                float gl = pow(0.5 + 0.5 * sin(uT * TAU / 3.0), 8.0);
                c = over(c, float3(1.0, 0.82, 0.3) * (0.8 + 0.3 * sq.x * -3.0) + gl * 0.5, fill(sd));
                return over(c, float3(1.0), fill(min(abs(sq.x) + abs(sq.y) * 4.0, abs(sq.y) + abs(sq.x) * 4.0) * 1.0 - 0.06 - 0.25 * gl) * gl);
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                if (v > 1.2 || v < -2.6) return c;
                c = over(c, INK, fill(abs(v) - 0.64) * 0.9);
                // Deep space tube: lit like glass, nebula sheen, two layers of drifting stars.
                float a = turns(p), L0 = ringLen();
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float3 sp = mix(float3(0.23, 0.31, 0.85), float3(0.48, 0.21, 0.72), 0.5 + 0.5 * sin(a * TAU * 2.0));
                float an = (a + uT / 24.0) * TAU;
                float nb = vnoise(float2(cos(an), sin(an)) * (6.0 + v * 0.8));
                sp = mix(sp, float3(0.85, 0.55, 0.95), smoothstep(0.55, 0.9, nb) * 0.45);
                sp *= 0.55 + 0.6 * dif;
                float id1, id2;
                float2 s1 = cells(p, floor(L0 * 1.2), uT / 24.0, id1);
                float2 s2 = cells(p, floor(L0 * 0.7), -uT / 24.0, id2);
                float h1 = hash(id1), h2 = hash(id2 + 31.0);
                sp += float3(1.0) * fill(length(float2(s1.x, s1.y - (h1 - 0.5) * 0.8)) - 0.05) * step(0.6, h1) * 0.7;
                sp += float3(0.9, 0.85, 1.0) * fill(length(float2(s2.x, s2.y - (h2 - 0.5) * 0.7)) - 0.09) * step(0.7, h2) * (0.6 + 0.4 * sin(uT * TAU / 2.0 + h2 * 9.0));
                sp += pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 40.0) * 0.5;
                c = over(c, sp, band(p));
                float fa = 0.5;
                float mn = fit(6.0), mid;
                float2 mg = cells(p, mn, uT / 24.0, mid);
                float mt = (mid + 0.5) / mn + uT / 24.0;
                if (abs(mg.x) < 1.0 && abs(mg.y) < 0.8 && abs(fract(mt - fa + 0.5) - 0.5) * L0 > 2.6) c = motif(c, float2(mg.x, -mg.y), mid, keyL(mt));
                // The ringed planet orbiting once a loop, just inside the band, passing behind the hero.
                float pa = uT / 24.0 + 0.25;
                float2 pq = at(p, pa);
                pq = float2(pq.x, -pq.y - 1.25);
                if (length(pq) < 1.2) c = planet(c, pq, 0.38, float3(0.95, 0.55, 0.35), keyL(pa));
                // The astronaut's helmet, floating up and down a little.
                float2 q = at(p, fa);
                q.y = -q.y + 0.45 - 0.08 * sin(uT * TAU / 6.0);
                q /= 1.25;
                if (abs(q.x) < 1.4 && q.y > -0.6 && q.y < 2.4) {
                    c = over(c, float3(0.0), 0.4 * exp(-dot((q - float2(0.25, -0.05)) / float2(1.3, 0.4), (q - float2(0.25, -0.05)) / float2(1.3, 0.4))) * band(p));
                    c = astro(c, q, keyL(fa));
                }
                return c;
            }
            """;
    // Orbit chat: deep space. A spiral galaxy turning slowly at the top, a lit ringed planet in the
    // bottom right with the ring's shadow on it, a cratered moon on the left, twinkling stars, and
    // once a loop a small rocket crossing.
    static final String ORBIT_CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), x = uv.x;
                float a = uT * TAU / 120.0;
                float3 Ld = normalize(float3(-0.6, -0.55, 0.6));
                // Space: deep blue to violet, a faint nebula, stars in two layers.
                float3 c = mix(float3(0.05, 0.06, 0.2), float3(0.17, 0.07, 0.27), smoothstep(0.0, H, uv.y + 0.2 * x));
                float nb = fbm(uv * 2.5 + float2(cos(a), sin(a)) * 0.3);
                c += float3(0.45, 0.2, 0.6) * smoothstep(0.5, 0.85, nb) * 0.35 + float3(0.15, 0.2, 0.55) * smoothstep(0.45, 0.2, nb) * 0.15;
                for (int i = 0; i < 2; i++) {
                    float sc = i == 0 ? 60.0 : 24.0;
                    float2 g = uv * sc + float2(float(i) * 17.0, 0.0);
                    float2 id = floor(g), f = fract(g) - 0.5;
                    float h = hash2(id);
                    float2 o = float2(hash2(id + 1.3), hash2(id + 2.7)) - 0.5;
                    float tw = 0.6 + 0.4 * sin(uT * TAU / 10.0 + h * 40.0);
                    float d = length(f - o * 0.6);
                    c += float3(0.9, 0.9, 1.0) * smoothstep(i == 0 ? 0.09 : 0.06, 0.0, d) * step(i == 0 ? 0.8 : 0.9, h) * tw * (i == 0 ? 0.7 : 1.0);
                }
                // The galaxy: a log spiral seen at a slant, turning once a loop.
                float2 gq = rot(uv - float2(0.62, 0.3), 0.4) * float2(1.0, 2.3);
                float r = length(gq) + 0.001, an = atan(gq.y, gq.x);
                if (r < 0.4) {
                    float arm = pow(0.5 + 0.5 * cos(2.0 * (an - log(r) * 2.6 + a)), 3.0);
                    float dust = vnoise(float2(an * 3.0 + log(r) * 8.0, r * 30.0));
                    float gl = (arm * (0.6 + 0.4 * dust) * 0.9 + 0.1) * exp(-r / 0.08) + 1.2 * exp(-r * r / 0.0012);
                    float3 gc = mix(float3(0.55, 0.45, 1.0), float3(1.0, 0.6, 0.85), arm) + float3(1.0, 0.92, 0.75) * exp(-r * r / 0.002);
                    c += gc * clamp(gl, 0.0, 1.2) * 0.7;
                }
                // The moon on the left: a lit ball with soft craters.
                float2 mq = (uv - float2(0.13, H - 0.62)) / 0.06;
                float md = length(mq);
                if (md < 1.05) {
                    float3 n = normalize(float3(mq, sqrt(max(1.0 - md * md, 0.0))));
                    float cr = vnoise(mq * 3.0 + 4.0);
                    float3 mc = float3(0.75, 0.74, 0.8) * (0.85 + 0.25 * smoothstep(0.6, 0.3, cr));
                    mc *= 0.04 + 1.1 * max(dot(n, Ld), 0.0);
                    c = mix(c, mc, clamp((1.0 - md) * 40.0, 0.0, 1.0));
                }
                // The ringed planet in the bottom right.
                float2 pc = float2(0.86, H - 0.2);
                float R = 0.3;
                float2 pq = (uv - pc) / R;
                float2 rq = rot(pq, -0.35);
                float re = length(rq / float2(1.0, 0.28));
                float ringM = smoothstep(1.35, 1.38, re) * smoothstep(2.15, 2.1, re) * (1.0 - 0.45 * smoothstep(0.02, 0.0, abs(re - 1.75) - 0.04));
                float3 rc = mix(float3(0.95, 0.82, 0.6), float3(0.75, 0.6, 0.5), 0.5 + 0.5 * sin(re * 30.0)) * (0.4 + 0.7 * smoothstep(1.0, -1.5, rq.x));
                float pd = length(pq);
                c = mix(c, rc, ringM * 0.9 * step(rq.y, 0.0) * step(1.0, pd));
                if (pd < 1.0) {
                    float3 n = normalize(float3(pq, sqrt(max(1.0 - pd * pd, 0.0))));
                    float lat = rot(pq, -0.35).y;
                    float3 pcol = mix(float3(0.95, 0.55, 0.35), float3(0.85, 0.4, 0.45), 0.5 + 0.5 * sin(lat * 9.0 + vnoise(pq * 4.0 + float2(cos(a), sin(a))) * 2.0));
                    pcol = mix(pcol, float3(0.98, 0.85, 0.6), smoothstep(0.7, 0.9, abs(sin(lat * 4.5 + 0.6))) * 0.4);
                    // The ring's shadow: a band on the planet, shifted along the light.
                    float2 sq = rot(pq + float2(0.12, 0.25), -0.35);
                    float se = length(sq / float2(1.0, 0.28));
                    float sh = smoothstep(1.3, 1.4, se) * smoothstep(2.2, 2.1, se) * step(0.0, sq.y);
                    float dif = max(dot(n, Ld), 0.0);
                    float3 col = pcol * (0.03 + 1.15 * dif * (1.0 - 0.75 * sh));
                    col += float3(0.6, 0.5, 1.0) * pow(1.0 - n.z, 3.0) * 0.4 * (0.3 + dif);
                    c = mix(c, col, clamp((1.0 - pd) * R * uRes.x / 1.5, 0.0, 1.0));
                }
                c = mix(c, rc, ringM * 0.95 * step(0.0, rq.y));
                // Once a loop a small rocket crosses the upper half.
                float k = clamp((uT - 60.0) / 24.0, 0.0, 1.0);
                if (k > 0.0 && k < 1.0) {
                    float2 rp = float2(-0.1 + 1.2 * k, 0.95 - 0.5 * k);
                    float2 rd = normalize(float2(1.2, -0.5));
                    float2 q = float2(dot(uv - rp, rd), dot(uv - rp, float2(-rd.y, rd.x))) / 0.02;
                    float body = sdEllipse(q, float2(1.6, 0.55));
                    float fin = sdBox(q - float2(-1.2, 0.0), float2(0.35, 0.95)) + 0.1 * abs(q.x + 1.2);
                    float fl = sdEllipse(q - float2(-2.3, 0.0), float2(0.9 + 0.25 * sin(uT * 30.0), 0.3));
                    c += float3(1.0, 0.6, 0.25) * fillp(fl * 0.02, 2.0) * 0.9;
                    c = mix(c, float3(0.03, 0.02, 0.08), fillp(min(body, fin) * 0.02 - 0.002, 1.0));
                    float3 bc = float3(0.92, 0.92, 0.96) * (0.35 + 0.8 * clamp(0.5 + 0.8 * q.y / 0.55, 0.0, 1.0));
                    c = mix(c, float3(0.9, 0.3, 0.25) * (0.5 + 0.5 * step(0.0, q.y)), fillp(fin * 0.02, 1.0));
                    c = mix(c, bc, fillp(body * 0.02, 1.0));
                    c = mix(c, float3(0.3, 0.55, 0.95), fillp((length(q - float2(0.4, 0.0)) - 0.22) * 0.02, 1.0));
                }
                return c;
            }
            """;
    // Paper Plane: a warm sunlit band with slow rays and glints, hearts and puffs riding round,
    // the bunny in its yellow hoodie at the bottom with its long ears swaying, and a faceted paper
    // plane looping the ring every 6 s with a dotted trail.
    static final String PLANE_RING = """
            const float3 INK = float3(0.2, 0.09, 0.04);
            float3 nE(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 shd(float3 alb, float3 n, float3 L, float sp, float pw) {
                float nl = dot(n, L), dif = max(nl, 0.0), wr = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float s = pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), pw) * sp;
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return clamp(alb * (0.32 + 0.2 * wr + 0.65 * dif) + float3(1.0, 0.98, 0.92) * s + float3(1.0, 0.8, 0.45) * rim * 0.3, 0.0, 1.0);
            }
            float3 keyL(float a) {
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                return normalize(float3(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))), 0.75));
            }
            float sdHeart(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return length(p - float2(0.25, 0.75)) - 0.353553;
                return min(length(p - float2(0.0, 1.0)), length(p - 0.5 * max(p.x + p.y, 0.0))) * sign(p.x - p.y);
            }
            // Heart or puff riding the band (cell frame, y towards the photo).
            float4 motif(float4 c, float2 g, float id, float3 L) {
                if (mod(id, 2.0) < 0.5) {
                    float2 h = (g + float2(0.0, 0.33)) / 0.62;
                    float d = sdHeart(h) * 0.62;
                    c = over(c, INK, fill(d - 0.08) * 0.85);
                    return over(c, shd(float3(1.0, 0.42, 0.55), nE(g, float2(0.0, 0.0), float2(0.4, 0.36)), L, 0.8, 30.0), fill(d));
                }
                float d = min(min(sdCircle(g - float2(-0.22, -0.05), 0.22), sdCircle(g - float2(0.05, 0.08), 0.3)), sdCircle(g - float2(0.3, -0.06), 0.2));
                c = over(c, INK, fill(d - 0.07) * 0.7);
                return over(c, shd(float3(1.0, 0.98, 0.94), nE(g, float2(0.03, 0.02), float2(0.55, 0.36)), L, 0.2, 10.0), fill(d));
            }
            float4 bunny(float4 c, float2 q, float3 L) {
                float2 m = float2(abs(q.x), q.y);
                float sw = 0.12 * sin(uT * TAU / 3.0);
                float2 e1 = rot(q - float2(0.3, 1.25), -0.18 + sw), e2 = rot(q - float2(-0.3, 1.25), 0.18 + sw * 0.7);
                float ear1 = sdEllipse(e1 - float2(0.0, 0.42), float2(0.18, 0.44)), ear2 = sdEllipse(e2 - float2(0.0, 0.42), float2(0.18, 0.44));
                float head = sdEllipse(q - float2(0.0, 0.88), float2(0.74, 0.6));
                float hood = sdEllipse(q - float2(0.0, 0.25), float2(1.0, 0.4));
                c = over(c, INK, fill(min(min(ear1, ear2), min(head, hood)) - 0.11) * 0.9);
                float3 fur = float3(0.98, 0.95, 0.9);
                c = over(c, shd(float3(1.0, 0.8, 0.2), nE(q, float2(0.0, 0.25), float2(1.0, 0.4)), L, 0.3, 18.0), fill(hood));
                c = over(c, shd(fur, nE(e1, float2(0.0, 0.42), float2(0.18, 0.44)), L, 0.25, 16.0), fill(ear1));
                c = over(c, shd(fur, nE(e2, float2(0.0, 0.42), float2(0.18, 0.44)), L, 0.25, 16.0), fill(ear2));
                c = over(c, float3(1.0, 0.7, 0.75) * 0.9, fill(sdEllipse(e1 - float2(0.0, 0.44), float2(0.08, 0.32))));
                c = over(c, float3(1.0, 0.7, 0.75) * 0.8, fill(sdEllipse(e2 - float2(0.0, 0.44), float2(0.08, 0.32))));
                c = over(c, shd(fur, nE(q, float2(0.0, 0.88), float2(0.74, 0.6)), L, 0.35, 22.0), fill(head));
                c = over(c, float3(1.0, 0.65, 0.7), fill(sdEllipse(m - float2(0.42, 0.7), float2(0.12, 0.07))) * 0.6);
                float blink = 1.0 - step(0.95, fract(uT / 4.0 + 0.6));
                c = over(c, INK, fill(sdEllipse(m - float2(0.26, 0.92), float2(0.075, 0.1 * blink + 0.015))));
                c = over(c, float3(1.0), fill(sdCircle(m - float2(0.24, 0.97), 0.03)) * blink);
                c = over(c, float3(0.98, 0.5, 0.58), fill(sdEllipse(q - float2(0.0, 0.74), float2(0.08, 0.055))));
                return over(c, float3(0.97), fill(abs(sdSeg(m, float2(0.25, 0.25), float2(0.3, -0.05))) - 0.03));
            }
            float sdTri(float2 p, float2 a, float2 b, float2 k) {
                float2 e0 = b - a, e1 = k - b, e2 = a - k, v0 = p - a, v1 = p - b, v2 = p - k;
                float2 p0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 p1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 p2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float sg = e0.x * e2.y - e0.y * e2.x < 0.0 ? -1.0 : 1.0;
                float2 d = min(min(float2(dot(p0, p0), sg * (v0.x * e0.y - v0.y * e0.x)), float2(dot(p1, p1), sg * (v1.x * e1.y - v1.y * e1.x))), float2(dot(p2, p2), sg * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * (d.y < 0.0 ? -1.0 : 1.0);
            }
            float sgn1(float v) { return v < 0.0 ? -1.0 : 1.0; }
            float3 paper(float3 n, float3 L, float2 q, float sh) {
                n *= sgn1(n.z);
                float dif = max(dot(n, L), 0.0);
                float3 pc = float3(0.99, 0.98, 0.95) * (0.42 + 0.66 * dif) * sh;
                pc *= 0.82 + 0.18 * smoothstep(0.0, 0.25, abs(q.y));
                return pc + float3(1.0, 0.97, 0.9) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.3;
            }
            // The folded paper plane from above, nose forward (x): two wings in a shallow V and the keel
            // below the centre fold, banked by r radians, each face lit on its own, a thin ink outline.
            float4 plane(float4 c, float2 q, float3 L, float r, float S) {
                const float D = 0.55;
                float y1 = cos(D + r), y2 = -cos(D - r), ky = sin(r);
                y1 = sgn1(y1) * max(abs(y1), 0.07); y2 = sgn1(y2) * max(abs(y2), 0.07); ky = sgn1(ky) * max(abs(ky), 0.07);
                float2 N = float2(1.0, 0.0), T = float2(-0.85, 0.0);
                float w1 = sdTri(q, N, T, float2(-0.78, 0.66 * y1)) * S;
                float w2 = sdTri(q, N, T, float2(-0.78, 0.66 * y2)) * S;
                float kl = sdTri(q, float2(0.7, 0.0), T, float2(-0.85, 0.26 * ky)) * S;
                c = over(c, INK, fill(min(min(w1, w2), kl) - 0.11));
                float3 kc = paper(float3(0.0, cos(r), sin(r)), L, q, 0.8);
                c = over(c, kc, fill(kl));
                float3 c1 = paper(float3(0.0, -sin(D + r), cos(D + r)), L, q, 1.0);
                float3 c2 = paper(float3(0.0, sin(D - r), cos(D - r)), L, q, 1.0);
                bool top1 = sin(D + r) > sin(D - r);
                c = over(c, top1 ? c2 : c1, fill(top1 ? w2 : w1));
                c = over(c, INK, fill(top1 ? w1 - 0.035 : w2 - 0.035) * 0.6);
                c = over(c, top1 ? c1 : c2, fill(top1 ? w1 : w2));
                float2 cr = float2(-0.78, 0.22 * (top1 ? y1 : y2));
                c = over(c, INK, fill(sdSeg(q, N, cr) * S - 0.02) * 0.3 * fill(top1 ? w1 : w2));
                return over(c, INK, fill(sdSeg(q, T, N) * S - 0.03) * 0.7);
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                if (v > 1.2 || v < -2.6) return c;
                c = over(c, INK, fill(abs(v) - 0.64) * 0.85);
                // Sunshine tube: yellow to orange, lit from the top left, slow rays and glints.
                float a = turns(p);
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 Ls = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, Ls), 0.0);
                float3 sc = mix(float3(1.0, 0.84, 0.29), float3(1.0, 0.54, 0.18), 0.5 + 0.5 * sin(a * TAU + 0.8));
                float ry = 0.5 + 0.5 * sin((a * fit(2.5) - uT / 12.0) * TAU + v * 2.0);
                sc = mix(sc, float3(1.0, 0.95, 0.7), smoothstep(0.6, 1.0, ry) * 0.35);
                float3 col = sc * (0.6 + 0.5 * dif) + float3(1.0, 0.98, 0.9) * pow(max(dot(N, normalize(Ls + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.5;
                float an = (a - uT / 24.0) * TAU;
                col += float3(1.0, 1.0, 0.9) * smoothstep(0.8, 0.95, vnoise(float2(cos(an), sin(an)) * 9.0 + v)) * smoothstep(0.2, -0.4, v) * 0.5;
                c = over(c, col, band(p));
                float fa = 0.5, L0 = ringLen();
                float mn = fit(5.0), mid;
                float2 mg = cells(p, mn, -uT / 24.0, mid);
                float mt = (mid + 0.5) / mn - uT / 24.0;
                if (abs(mg.x) < 0.8 && abs(mg.y) < 0.8 && abs(fract(mt - fa + 0.5) - 0.5) * L0 > 2.6) c = motif(c, float2(mg.x, -mg.y), mid, keyL(mt));
                float2 q = at(p, fa);
                q.y = -q.y + 0.6;
                q /= 1.35;
                if (abs(q.x) < 1.4 && q.y > -0.6 && q.y < 2.4) {
                    c = over(c, float3(0.3, 0.1, 0.0), 0.35 * exp(-dot((q - float2(0.25, -0.05)) / float2(1.3, 0.4), (q - float2(0.25, -0.05)) / float2(1.3, 0.4))) * band(p));
                    c = bunny(c, q, keyL(fa));
                }
                // The paper plane loops the ring every 6 s, banking as it goes, a dotted trail behind.
                float pa = uT / 6.0;
                float2 pq = at(p, pa);
                pq.y = -pq.y - 0.25 * sin(uT * TAU / 3.0);
                float tx = fract(pa - turns(p)) * L0 - 1.5, ty = -v - 0.25 * sin(uT * TAU / 3.0);
                if (tx > 0.0 && tx < 4.0) {
                    float dx = fract(tx / 0.55) - 0.5;
                    c = over(c, float3(1.0), fill(length(float2(dx * 0.55, ty + 0.15 * sin(tx * 1.2))) - 0.07) * smoothstep(3.6, 0.5, tx) * 0.9);
                }
                if (pq.x > -1.6 && pq.x < 1.6 && abs(pq.y) < 1.5) {
                    c = over(c, float3(0.3, 0.1, 0.0), fill(sdEllipse(pq + float2(0.1, 0.3), float2(0.9, 0.25))) * 0.3 * band(p));
                    c = plane(c, pq / 1.55, keyL(pa), 0.5 * cos(uT * TAU / 3.0), 1.55);
                }
                return c;
            }
            """;
    // Paper Plane chat: a low sun over soft rolling hills (lit rims towards the sun, haze in the
    // distance), glossy balloons bobbing at the edges, soft clouds, and a folded paper plane
    // gliding across once a minute.
    static final String PLANE_CHAT = """
            float hill(float x, float s, float k) { return 0.035 * sin(x * 5.0 * k + s) + 0.02 * sin(x * 9.0 * k + s * 2.3); }
            float hillD(float x, float s, float k) { return 0.175 * k * cos(x * 5.0 * k + s) + 0.18 * k * cos(x * 9.0 * k + s * 2.3); }
            float sdTri(float2 p, float2 a, float2 b, float2 k) {
                float2 e0 = b - a, e1 = k - b, e2 = a - k, v0 = p - a, v1 = p - b, v2 = p - k;
                float2 p0 = v0 - e0 * clamp(dot(v0, e0) / dot(e0, e0), 0.0, 1.0);
                float2 p1 = v1 - e1 * clamp(dot(v1, e1) / dot(e1, e1), 0.0, 1.0);
                float2 p2 = v2 - e2 * clamp(dot(v2, e2) / dot(e2, e2), 0.0, 1.0);
                float sg = e0.x * e2.y - e0.y * e2.x < 0.0 ? -1.0 : 1.0;
                float2 d = min(min(float2(dot(p0, p0), sg * (v0.x * e0.y - v0.y * e0.x)), float2(dot(p1, p1), sg * (v1.x * e1.y - v1.y * e1.x))), float2(dot(p2, p2), sg * (v2.x * e2.y - v2.y * e2.x)));
                return -sqrt(d.x) * (d.y < 0.0 ? -1.0 : 1.0);
            }
            float sgn1(float v) { return v < 0.0 ? -1.0 : 1.0; }
            float3 paper(float3 n, float3 L, float2 q, float sh) {
                n *= sgn1(n.z);
                float dif = max(dot(n, L), 0.0);
                float3 pc = float3(0.99, 0.98, 0.95) * (0.42 + 0.66 * dif) * sh;
                pc *= 0.82 + 0.18 * smoothstep(0.0, 0.25, abs(q.y));
                return pc + float3(1.0, 0.97, 0.9) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.3;
            }
            float3 balloon(float3 c, float2 uv, float2 ctr, float r, float3 bc, float ph) {
                float2 o = ctr + float2(0.01 * sin(uT * TAU / 20.0 + ph), 0.015 * sin(uT * TAU / 15.0 + ph));
                float2 q = (uv - o) / r;
                float sx = 0.08 * sin(q.y * 2.0 + uT * TAU / 10.0 + ph);
                c = mix(c, float3(0.95, 0.92, 0.85), fillp((abs(q.x - sx) - 0.025) * r, 1.0) * step(1.1, q.y) * step(q.y, 4.0) * 0.8);
                float d = length(q / float2(1.0, 1.18)) - 1.0;
                float tie = max(abs(q.x) - 0.12 + (q.y - 1.15) * 0.8, abs(q.y - 1.22) - 0.1);
                c = mix(c, bc * 0.5, fillp(min(d, tie) * r - 0.002, 1.2));
                float2 e = q / float2(1.0, 1.18);
                float3 n = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0))));
                float3 L = normalize(float3(0.1, 0.45, 0.88));
                float3 bcol = bc * (0.35 + 0.75 * max(dot(n, L), 0.0)) + bc * float3(1.0, 0.8, 0.6) * pow(1.0 - n.z, 2.0) * 0.4;
                bcol += pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 50.0) * 0.8;
                bcol += float3(1.0) * fillp((length((q - float2(-0.38, -0.45)) / float2(0.16, 0.26)) - 1.0) * r * 0.2, 1.0) * 0.6;
                c = mix(c, bcol, fillp(d * r, 1.0));
                return mix(c, bc * 0.75, fillp(tie * r, 1.0));
            }
            float3 scene(float2 uv) {
                float H = uH(), x = uv.x, hz = H - 0.5;
                float a = uT * TAU / 120.0;
                float2 sun = float2(0.5, hz - 0.03);
                // Sky: pale blue at the top warming to peach and gold at the horizon.
                float t = clamp(uv.y / hz, 0.0, 1.0);
                float3 c = mix(float3(0.55, 0.75, 0.95), float3(1.0, 0.82, 0.62), smoothstep(0.2, 0.85, t));
                c = mix(c, float3(1.0, 0.62, 0.3), smoothstep(0.8, 1.0, t) * 0.7);
                float2 sq = uv - sun;
                float sd = length(sq);
                float ang = atan(sq.y, sq.x);
                c += float3(1.0, 0.7, 0.35) * 0.18 * smoothstep(0.6, 0.0, sd) * (0.6 + 0.4 * pow(0.5 + 0.5 * cos(ang * 12.0 + a), 4.0)) * step(uv.y, hz + 0.1);
                c += float3(1.0, 0.75, 0.4) * 0.5 * exp(-sd * 9.0);
                c = mix(c, mix(float3(1.0, 0.95, 0.65), float3(1.0, 0.65, 0.25), clamp((sq.y + 0.11) / 0.2, 0.0, 1.0)), fillp(sd - 0.11, 1.5));
                // Soft clouds near the top, drifting on a slow loop.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 cp = float2(fract(0.15 + fi * 0.37 + 0.04 * sin(a + fi * 2.0)) * 1.3 - 0.15, 0.12 + 0.16 * fi);
                    float2 q = (uv - cp) / float2(0.2, 0.07);
                    float cd = length(q) - 1.0 + 0.25 * vnoise(q * 2.0 + fi * 5.0 + float2(cos(a), sin(a)));
                    float3 cc = mix(float3(1.0, 0.97, 0.94), float3(0.98, 0.78, 0.68), clamp(q.y * 0.6 + 0.4, 0.0, 1.0));
                    c = mix(c, cc, smoothstep(0.15, -0.25, cd) * (0.85 - 0.25 * step(0.5, abs(cp.x - 0.5)) * 0.0));
                }
                // Three layers of rolling hills, lit along their tops by the low sun, hazy far away.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i), k = 1.0 - fi * 0.25;
                    float base = hz + 0.03 + fi * 0.12;
                    float yh = base - hill(x, fi * 3.1, k) * (1.0 + fi * 0.8);
                    if (uv.y > yh) {
                        float slope = hillD(x, fi * 3.1, k) * (1.0 + fi * 0.8);
                        float3 g = mix(float3(0.95, 0.72, 0.55), mix(float3(0.55, 0.7, 0.35), float3(0.35, 0.55, 0.25), fi * 0.5), 0.35 + fi * 0.3);
                        float lit = 0.7 - 0.3 * clamp(slope * (0.5 - x) * 6.0, -1.0, 1.0) + 0.3 * exp(-(uv.y - yh) * 30.0) - 0.25 * smoothstep(0.0, 0.3, uv.y - yh);
                        g *= lit;
                        g *= 0.82 + 0.24 * vnoise(float2(x * 7.0, uv.y * 10.0) + fi * 7.0);
                        g *= 0.88 + 0.14 * vnoise(float2(x * (70.0 + fi * 50.0), uv.y * 30.0));
                        g += float3(1.0, 0.75, 0.4) * exp(-(uv.y - yh) * 90.0) * 0.4 * (0.45 + 0.55 * smoothstep(0.6, 0.0, abs(x - 0.5)));
                        g = mix(g, float3(1.0, 0.82, 0.62), (0.55 - fi * 0.22) * exp(-(uv.y - yh) * 6.0));
                        c = g;
                    }
                }
                // A thin warm mist drifting slowly along the far valleys.
                c = mix(c, float3(1.0, 0.86, 0.7), 0.22 * exp(-abs(uv.y - hz - 0.1 - 0.012 * sin(x * 7.0 + a)) * 30.0) * (0.6 + 0.4 * vnoise(float2(x * 5.0 + 3.0 * cos(a), 3.0 * sin(a)))));
                // Glossy balloons at the edges.
                c = balloon(c, uv, float2(0.08, H - 0.95), 0.06, float3(1.0, 0.36, 0.42), 0.0);
                c = balloon(c, uv, float2(0.92, H - 1.1), 0.055, float3(0.3, 0.7, 1.0), 2.0);
                c = balloon(c, uv, float2(0.84, H - 0.8), 0.045, float3(0.45, 0.88, 0.5), 4.0);
                // The paper plane: once a minute it glides across, banking, its two wings lit apart.
                float k = clamp((mod(uT, 60.0) - 18.0) / 20.0, 0.0, 1.0);
                if (k > 0.0 && k < 1.0) {
                    float2 pp = float2(1.12 - 1.24 * k, 0.55 + 0.12 * k + 0.04 * sin(k * TAU * 1.5));
                    float roll = 0.55 + 0.35 * sin(k * TAU * 1.5);
                    float2 q = (uv - pp) / 0.085;
                    q = rot(q, -0.12 - 0.15 * cos(k * TAU * 1.5));
                    q.x = -q.x;
                    float D = 0.55, r = roll - 0.55, y1 = cos(D + r), y2 = -cos(D - r);
                    y1 = sgn1(y1) * max(abs(y1), 0.07); y2 = sgn1(y2) * max(abs(y2), 0.07);
                    float2 N = float2(1.0, 0.0), T = float2(-0.85, 0.0);
                    float w1 = sdTri(q, N, T, float2(-0.78, 0.66 * y1)) * 0.085, w2 = sdTri(q, N, T, float2(-0.78, 0.66 * y2)) * 0.085;
                    float kl = sdTri(q, float2(0.7, 0.0), T, float2(-0.85, 0.26 * sgn1(sin(r)) * max(abs(sin(r)), 0.07))) * 0.085;
                    float3 L = normalize(float3(0.35, -0.55, 0.75)), ink = float3(0.3, 0.18, 0.12);
                    c = mix(c, ink, fillp(min(min(w1, w2), kl) - 0.0025, 1.0) * 0.85);
                    c = mix(c, paper(float3(0.0, cos(r), sin(r)), L, q, 0.8), fillp(kl, 1.0));
                    float3 c1 = paper(float3(0.0, -sin(D + r), cos(D + r)), L, q, 1.0), c2 = paper(float3(0.0, sin(D - r), cos(D - r)), L, q, 1.0);
                    bool top1 = sin(D + r) > sin(D - r);
                    float wt = top1 ? w1 : w2;
                    c = mix(c, top1 ? c2 : c1, fillp(top1 ? w2 : w1, 1.0));
                    c = mix(c, ink, fillp(wt - 0.0015, 1.0) * 0.5);
                    c = mix(c, top1 ? c1 : c2, fillp(wt, 1.0));
                    c = mix(c, ink, fillp(sdSeg(q, N, float2(-0.78, 0.22 * (top1 ? y1 : y2))) * 0.085 - 0.0008, 1.0) * 0.3 * fillp(wt, 1.0));
                    c = mix(c, ink, fillp(sdSeg(q, T, N) * 0.085 - 0.0012, 1.0) * 0.7);
                }
                return c;
            }
            """;
}
