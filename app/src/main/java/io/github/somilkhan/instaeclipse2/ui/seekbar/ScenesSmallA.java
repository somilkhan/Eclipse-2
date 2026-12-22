package io.github.somilkhan.instaeclipse2.ui.seekbar;

import androidx.annotation.Nullable;

/** Small-size rings for characters 1-14, see {@link ScenesSmall}. */
final class ScenesSmallA {

    private ScenesSmallA() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 1: return DUCK;
            case 2: return CAT;
            case 3: return ANIME;
            case 4: return SNAIL;
            case 5: return CUTE;
            case 6: return GLASS;
            case 7: return GAMING;
            case 8: return ROCKET;
            case 9: return FISH;
            case 10: return AURORA;
            case 11: return HEART;
            case 12: return COMET;
            case 13: return THREAD;
            case 14: return WEB;
            default: return null;
        }
    }

    // Duck: one yellow duckling bobbing round on pond water.
    static final String DUCK = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.2, 0.56, 0.64), float3(0.36, 0.72, 0.8), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.04 * sin(uT * TAU / 1.5);
                float d = smin(sdEllipse(q - float2(-0.05, 0.32), float2(0.56, 0.3)),
                        sdCircle(q - float2(0.3, 0.8), 0.28), 0.12);
                float bk = sdEllipse(q - float2(0.64, 0.74), float2(0.2, 0.1));
                c = sInk(c, min(d, bk), k);
                c = sCol(c, d, k, float3(1.0, 0.82, 0.22));
                c = sCol(c, bk, k, float3(1.0, 0.5, 0.1));
                c = sCol(c, sdCircle(q - float2(0.38, 0.88), 0.065), k, INK);
                return c;
            }
            """;

    // Cat: a ginger cat's head with pointed ears, on a ginger tabby band.
    static final String CAT = """
            float catEar(float2 p, float w, float h) {
                p.x = abs(p.x);
                return max(-p.y, (p.x * h + p.y * w - w * h) / length(float2(h, w)));
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.95, 0.58, 0.22), float3(0.74, 0.35, 0.1), fit(3.0));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.04 * abs(sin(uT * TAU));
                float2 h = q - float2(0.0, 0.62);
                float d = sdEllipse(h, float2(0.46, 0.38));
                d = min(d, catEar(rot(h - float2(-0.25, 0.16), -0.35), 0.2, 0.48));
                d = min(d, catEar(rot(h - float2(0.25, 0.16), 0.35), 0.2, 0.48));
                c = sPart(c, d, k, float3(1.0, 0.68, 0.3));
                c = sCol(c, sdEllipse(h - float2(0.0, -0.14), float2(0.18, 0.12)), k, float3(1.0, 0.92, 0.8));
                c = sCol(c, sdCircle(float2(abs(h.x) - 0.17, h.y - 0.06), 0.065), k, INK);
                return c;
            }
            """;

    // Anime: one big sakura petal tumbling round a manga paper band.
    static final String ANIME = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.97, 0.95, 0.9), float3(0.74, 0.73, 0.72), fit(3.0));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.6);
                q = rot(q, uT * TAU / 3.0);
                float hh = clamp((0.12 - q.x) / 0.62, 0.0, 1.0);
                float d = smin(sdCircle(q - float2(0.12, 0.0), 0.32), length(q - float2(0.12 - 0.62 * hh, 0.0)) - mix(0.3, 0.03, hh), 0.1);
                d = max(d, -sdCircle(q - float2(0.5, 0.0), 0.16));
                c = sInk(c, d, k);
                float3 pk = mix(float3(0.93, 0.4, 0.58), float3(1.0, 0.8, 0.86), clamp(q.x * 1.1 + 0.5, 0.0, 1.0));
                c = sCol(c, d, k, pk);
                return c;
            }
            """;

    // Snail: a snail with a big brown shell crawling round a green leaf band.
    static final String SNAIL = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.3, 0.56, 0.18), float3(0.45, 0.7, 0.26), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float st = 1.0 + 0.08 * sin(uT * TAU / 2.0);
                float body = sdEllipse((q - float2(0.1, 0.24)) / float2(st, 1.0), float2(0.66, 0.13));
                body = min(body, sdSeg(q, float2(0.5 * st, 0.26), float2(0.66 * st, 0.56)) - 0.13);
                body = min(body, sdSeg(q, float2(0.66 * st, 0.56), float2(0.82 * st, 0.86)) - 0.08);
                float2 sc = q - float2(-0.12, 0.6);
                float sh = sdCircle(sc, 0.4);
                c = sInk(c, min(body, sh), k);
                c = sCol(c, body, k, float3(0.82, 0.76, 0.66));
                c = sCol(c, sh, k, float3(0.78, 0.46, 0.2));
                c = sCol(c, abs(sdCircle(sc - float2(0.04, -0.03), 0.2)) - 0.06, k, float3(0.4, 0.2, 0.08));
                return c;
            }
            """;

    // Cute: the red heart bead, beating, on a pink and mint bead band.
    static final String CUTE = """
            float cuteD2(float2 v) { return dot(v, v); }
            float cuteHeart(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return sqrt(cuteD2(p - float2(0.25, 0.75))) - 0.35355;
                return sqrt(min(cuteD2(p - float2(0.0, 1.0)), cuteD2(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(1.0, 0.68, 0.78), float3(0.6, 0.88, 0.76), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float ph = fract(uT / 1.5);
                float s = 0.8 * (1.0 + 0.12 * exp(-ph * 14.0) + 0.08 * exp(-abs(ph - 0.22) * 16.0));
                float2 hq = (q - float2(0.0, 0.48 - 0.5 * s)) / s;
                float d = cuteHeart(hq) * s;
                c = sPart(c, d, k, float3(0.95, 0.27, 0.38));
                c = sCol(c, sdCircle(hq - float2(-0.28, 0.68), 0.11) * s, k, float3(1.0, 0.85, 0.88));
                return c;
            }
            """;

    // Glass: one big liquid-glass drop with a light streak, round a clear glass band.
    static final String GLASS = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.62, 0.78, 0.9), float3(0.62, 0.78, 0.9), 1.0);
                float k = 2.8;
                float2 q = sAt(p, uT / 8.0, k);
                float sw = 1.0 + 0.06 * sin(uT * TAU / 2.0);
                float2 dq = (q - float2(0.0, 0.42)) / float2(sw, 1.0 / sw);
                float2 pa = dq - float2(0.0, -0.04);
                float hh = clamp(pa.y / 0.6, 0.0, 1.0);
                float d = smin(sdCircle(pa, 0.34), length(pa - float2(0.0, 0.6 * hh)) - mix(0.3, 0.02, hh), 0.1);
                c = sInk(c, d, k);
                c = sCol(c, d, k, float3(0.7, 0.86, 0.97));
                c = sCol(c, sdCircle(dq - float2(0.08, 0.0), 0.2), k, float3(0.42, 0.6, 0.78));
                c = sCol(c, sdEllipse(dq - float2(0.12, 0.17), float2(0.14, 0.08)), k, float3(1.0));
                return c;
            }
            """;

    // Gaming: the green pixel snake stepping round a dark LCD band.
    static final String GAMING = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.15, 0.2, 0.17), float3(0.22, 0.28, 0.24), fit(3.0));
                float n = fit(1.5);
                float id;
                float2 s = cells(p, n, 0.0, id);
                float h = floor(fract(uT / 12.0) * n);
                float dd = mod(h - id + n, n);
                float cw = ringLen() / n;
                float blk = dd < 4.0 ? sdBox(float2(s.x, s.y + 0.1), float2(cw * 0.5 - 0.26, 0.5)) : 1e3;
                c = sInk(c, blk, 1.0);
                c = sCol(c, blk, 1.0, dd < 0.5 ? float3(0.62, 0.96, 0.35) : float3(0.36, 0.78, 0.26));
                c = sCol(c, dd < 0.5 ? sdBox(float2(s.x - 0.15, s.y + 0.3), float2(0.16, 0.16)) : 1e3, 1.0, INK);
                return c;
            }
            """;

    // Rocket: a red and white rocket with its flame, flying round a night sky band.
    static final String ROCKET = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.1, 0.14, 0.36), float3(0.16, 0.24, 0.52), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 8.0, k) - float2(0.0, 0.42);
                float fl = 0.5 + 0.5 * sin(uT * TAU * 6.0);
                float fd = sdEllipse(q - float2(-0.72 - 0.06 * fl, 0.0), float2(0.24 + 0.1 * fl, 0.13));
                c = sCol(c, fd, k, float3(1.0, 0.55, 0.12));
                c = sCol(c, fd + 0.07, k, float3(1.0, 0.9, 0.45));
                float body = sdEllipse(q, float2(0.62, 0.22));
                float fin = min(sdSeg(q, float2(-0.2, 0.0), float2(-0.52, 0.32)), sdSeg(q, float2(-0.2, 0.0), float2(-0.52, -0.32))) - 0.09;
                c = sInk(c, min(body, fin), k);
                c = sCol(c, fin, k, float3(0.88, 0.16, 0.14));
                c = sCol(c, body, k, float3(0.96, 0.96, 0.98));
                c = sCol(c, max(body, 0.3 - q.x), k, float3(0.88, 0.16, 0.14));
                c = sCol(c, sdCircle(q - float2(0.04, 0.0), 0.1), k, float3(0.3, 0.62, 0.88));
                return c;
            }
            """;

    // Fish: one kohaku koi (white with a red patch) swimming round a teal pond band, tail swaying.
    static final String FISH = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.08, 0.3, 0.3), float3(0.16, 0.44, 0.4), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 12.0, k) - float2(0.0, 0.3);
                float w = 0.5 * sin(uT * TAU);
                q.y -= w * (0.25 - q.x) * (0.25 - q.x) * 0.35;
                float b = smin(sdEllipse(q - float2(0.22, 0.0), float2(0.38, 0.21)), sdEllipse(q - float2(-0.22, 0.0), float2(0.46, 0.15)), 0.15);
                float tail = sdEllipse(q - float2(-0.74, 0.04 * w), float2(0.16, 0.22));
                float fins = sdEllipse(rot(float2(q.x - 0.1, abs(q.y) - 0.22), -0.5), float2(0.15, 0.08));
                float d = min(b, min(tail, fins));
                c = sInk(c, d, k);
                c = sCol(c, d, k, float3(0.98, 0.97, 0.93));
                c = sCol(c, max(b, sdCircle(q - float2(0.08, 0.0), 0.22)), k, float3(0.92, 0.26, 0.12));
                return c;
            }
            """;

    // Aurora: a bold green aurora curtain leaning over the photo above a dark pine, on a night band.
    static final String AURORA = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.05, 0.09, 0.22), float3(0.08, 0.14, 0.3), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float wv = sin(q.x * 3.0 - uT * TAU / 4.0);
                float lo = 0.32 + 0.08 * wv;
                float hi = 1.05 + 0.14 * sin(q.x * 4.0 + uT * TAU / 6.0);
                float cur = max(max(lo - q.y, q.y - hi), abs(q.x + 0.1 * (q.y - 0.3)) - 0.78);
                c = sInk(c, cur, k);
                float3 ac = mix(float3(0.4, 1.0, 0.6), float3(0.82, 0.46, 0.66), smoothstep(0.65, 1.0, (q.y - lo) / (hi - lo)));
                ac *= 1.0 - 0.3 * smoothstep(0.3, 0.7, sin(q.x * 14.0 + 0.6 * sin(uT * TAU / 3.0)));
                c = sCol(c, cur, k, ac);
                float2 tq = q - float2(0.32, 0.15);
                float tree = max(abs(tq.x) - (0.62 - tq.y) * 0.4, max(-tq.y, tq.y - 0.62));
                c = sPart(c, tree, k, float3(0.04, 0.12, 0.1));
                return c;
            }
            """;

    // Heartbeat: a dark red heart with a white ECG spike across it, thumping lub-dub every 3 s,
    // on a pink ECG paper band.
    static final String HEART = """
            float hbD2(float2 v) { return dot(v, v); }
            float hbHeart(float2 p) {
                p.x = abs(p.x);
                if (p.y + p.x > 1.0) return sqrt(hbD2(p - float2(0.25, 0.75))) - 0.35355;
                return sqrt(min(hbD2(p - float2(0.0, 1.0)), hbD2(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.99, 0.9, 0.88), float3(0.95, 0.66, 0.66), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float ph = fract(uT / 3.0);
                float s = 0.85 * (1.0 + 0.14 * exp(-ph * 12.0) + 0.09 * exp(-abs(ph - 0.16) * 18.0));
                float2 hq = (q - float2(0.0, 0.48 - 0.5 * s)) / s;
                float d = hbHeart(hq) * s;
                c = sPart(c, d, k, float3(0.8, 0.08, 0.16));
                float2 e = q - float2(0.0, 0.48);
                float ln = min(min(sdSeg(e, float2(-0.5, 0.0), float2(-0.14, 0.0)), sdSeg(e, float2(-0.14, 0.0), float2(-0.04, 0.26))),
                        min(sdSeg(e, float2(-0.04, 0.26), float2(0.08, -0.22)), min(sdSeg(e, float2(0.08, -0.22), float2(0.16, 0.0)), sdSeg(e, float2(0.16, 0.0), float2(0.5, 0.0)))));
                c = sCol(c, max(ln - 0.055, d), k, float3(1.0));
                return c;
            }
            """;

    // Comet: an icy comet head with a blue ion tail and a warm dust tail, racing round a night band.
    static final String COMET = """
            float cmTaper(float2 p, float2 a, float2 b, float ra, float rb) {
                float2 pa = p - a, ba = b - a;
                float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
                return length(pa - ba * h) - mix(ra, rb, h);
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.05, 0.08, 0.2), float3(0.1, 0.16, 0.32), fit(3.0));
                float k = 2.7;
                float2 q = sAt(p, uT / 6.0, k) - float2(0.0, 0.3);
                float dust = cmTaper(q, float2(0.0, 0.0), float2(-1.3, 0.42), 0.22, 0.06);
                float ion = cmTaper(q, float2(0.0, 0.0), float2(-1.5, -0.04), 0.16, 0.04);
                float head = sdCircle(q, 0.27);
                c = sInk(c, min(head, min(dust, ion)), k);
                c = sCol(c, dust, k, float3(0.98, 0.7, 0.3));
                c = sCol(c, ion, k, float3(0.6, 0.84, 1.0));
                c = sCol(c, head, k, float3(0.8, 0.92, 1.0));
                c = sCol(c, sdCircle(q - float2(0.06, 0.04), 0.14), k, float3(1.0, 1.0, 0.95));
                return c;
            }
            """;

    // Thread: a steel needle sewing round a denim band, its mustard thread trailing behind
    // along a bold running stitch.
    static final String THREAD = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.18, 0.28, 0.46), float3(0.18, 0.28, 0.46), 1.0);
                float id;
                float2 s = cells(p, fit(2.0), 0.0, id);
                c = over(c, float3(0.94, 0.7, 0.24), fill(sdBox(s, float2(0.5, 0.14))) * band(p));
                float k = 2.8;
                float2 q0 = sAt(p, uT / 12.0, k);
                float ang = 0.35 + 0.1 * sin(uT * TAU);
                float2 q = rot(q0 - float2(0.15, 0.55), -ang);
                float nd = sdSeg(q, float2(-0.55, 0.0), float2(0.7, 0.0)) - 0.13 * clamp((0.75 - q.x) / 0.6, 0.15, 1.0);
                float2 back = rot(float2(-0.5, 0.0), ang) + float2(0.15, 0.55);
                float th = min(sdSeg(q0, back, float2(-0.5, 0.25)), sdSeg(q0, float2(-0.5, 0.25), float2(-0.9, 0.0))) - 0.07;
                c = sPart(c, th, k, float3(0.94, 0.7, 0.24));
                c = sInk(c, nd, k);
                c = sCol(c, nd, k, mix(float3(0.62, 0.65, 0.72), float3(0.95, 0.96, 1.0), clamp(q.y * 4.0 + 0.5, 0.0, 1.0)));
                return c;
            }
            """;

    // Web: a spider hanging on its silk from a dark web band, bobbing over the photo.
    static final String WEB = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.14, 0.16, 0.2), float3(0.24, 0.26, 0.3), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float bob = 0.08 * sin(uT * TAU / 3.0);
                float3 rim = uDark > 0.5 ? float3(0.85, 0.87, 0.9) : INK;
                float silk = max(abs(q.x) - 0.05, max(-q.y, q.y - 0.6 - bob));
                c = over(c, rim, fill(silk * k - 0.2));
                c = over(c, float3(0.95, 0.96, 0.98), fill(silk * k));
                float2 b = float2(abs(q.x), q.y - 0.8 - bob);
                float lg = min(min(sdSeg(b, float2(0.1, 0.06), float2(0.34, 0.24)), sdSeg(b, float2(0.34, 0.24), float2(0.42, 0.44))),
                        min(sdSeg(b, float2(0.1, 0.02), float2(0.4, 0.06)), sdSeg(b, float2(0.4, 0.06), float2(0.5, 0.2))));
                lg = min(lg, min(min(sdSeg(b, float2(0.1, -0.02), float2(0.4, -0.08)), sdSeg(b, float2(0.4, -0.08), float2(0.48, -0.24))),
                        min(sdSeg(b, float2(0.1, -0.06), float2(0.32, -0.24)), sdSeg(b, float2(0.32, -0.24), float2(0.36, -0.42)))));
                float d = min(lg - 0.055, smin(sdCircle(b - float2(0.0, -0.14), 0.22), sdCircle(b - float2(0.0, 0.14), 0.14), 0.06));
                c = over(c, rim, fill(d * k - 0.3));
                c = sCol(c, d, k, float3(0.16, 0.11, 0.1));
                c = sCol(c, sdEllipse(b - float2(0.0, -0.16), float2(0.1, 0.12)), k, float3(0.55, 0.36, 0.24));
                return c;
            }
            """;
}
