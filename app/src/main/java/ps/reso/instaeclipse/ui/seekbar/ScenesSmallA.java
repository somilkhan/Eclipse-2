package ps.reso.instaeclipse.ui.seekbar;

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
            // Duck: a duckling sticker paddling on the bottom arc, always upright; the water band runs past it.
            float3 duckSh(float3 lo, float3 hi, float2 e) {
                float3 n = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.1));
                float l = clamp(dot(n, normalize(float3(-0.55, 0.6, 0.6))), 0.0, 1.0);
                return mix(lo, hi, l);
            }
            float4 ring(float2 p) {
                // Water band: two teal tones running round, a bevel highlight on its upper edge.
                float id;
                float v = rv(p);
                cells(p, fit(3.0), uT / 12.0, id);
                float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9);
                float3 w = mod(id, 2.0) < 0.5 ? float3(0.16, 0.5, 0.6) : float3(0.3, 0.68, 0.78);
                w = mix(w, float3(0.08, 0.32, 0.42), smoothstep(0.1, 0.5, v) * 0.6);
                c = over(c, w, band(p));
                c = over(c, float3(0.85, 0.97, 1.0), fill(abs(v + 0.28) - 0.09) * band(p) * 0.6);
                float k = 4.0;
                float g = (0.5 + 0.05 * sin(uT * TAU / 12.0)) * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 0.55 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q.y -= 0.03 * sin(uT * TAU / 1.5);
                q = rot(q, 0.06 * sin(uT * TAU / 3.0));
                float2 bc = float2(-0.08, 0.22), br = float2(0.5, 0.3), hc = float2(0.26, 0.62);
                float body = sdEllipse(q - bc, br);
                float tail = sdEllipse(rot(q - float2(-0.52, 0.34), -0.7), float2(0.15, 0.07));
                float head = sdCircle(q - hc, 0.26);
                float d = smin(smin(body, head, 0.1), tail, 0.06);
                float bk = sdEllipse(q - float2(0.56, 0.56), float2(0.18, 0.08));
                c = sInk(c, min(d, bk), k);
                float3 lo = float3(0.93, 0.56, 0.06), hi = float3(1.0, 0.92, 0.42);
                c = sCol(c, d, k, duckSh(lo, hi, clamp(head < body ? (q - hc) / 0.26 : (q - bc) / br, -1.0, 1.0)));
                c = sCol(c, max(sdEllipse(rot(q - float2(-0.16, 0.26), 0.2), float2(0.28, 0.13)), d), k, duckSh(lo * 0.92, hi * 0.95, (q - float2(-0.16, 0.3)) / float2(0.28, 0.13)));
                c = sCol(c, bk, k, duckSh(float3(0.85, 0.32, 0.04), float3(1.0, 0.62, 0.3), (q - float2(0.56, 0.58)) / float2(0.18, 0.08)));
                c = sCol(c, sdCircle(q - float2(0.33, 0.68), 0.055), k, INK);
                c = over(c, float3(1.0), fill((length((q - float2(0.17, 0.75)) / float2(1.3, 1.0)) - 0.07) * k) * 0.85);
                // The water line: the band laps over the bottom of the body, with a little wake behind.
                float wl = fill((q.y - 0.02 - 0.02 * sin(q.x * 18.0 - uT * TAU / 1.5)) * k) * fill(d * k - 0.4);
                c = over(c, w * 0.95, wl * 0.85);
                c = over(c, float3(0.9, 0.98, 1.0), fill((abs(q.y - 0.05 + 0.25 * (q.x + 0.6)) - 0.025) * k) * step(q.x, -0.62) * step(-1.1, q.x) * 0.8);
                return c;
            }
            """;

    // Cat: a ginger cat's head with pointed ears, on a ginger tabby band.
    static final String CAT = """
            // Cat: a ginger tabby's head sticker sitting on the bottom arc, always upright, on a striped fur band.
            float catEar(float2 p, float w, float h) {
                p.x = abs(p.x);
                return max(-p.y, (p.x * h + p.y * w - w * h) / length(float2(h, w)));
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = sBand(p, float3(0.95, 0.58, 0.22), float3(0.74, 0.35, 0.1), fit(2.0));
                c = over(c, float3(1.0, 0.9, 0.7), fill(abs(v + 0.24) - 0.09) * band(p) * 0.5);
                float k = 4.0;
                float g = (0.5 + 0.06 * sin(uT * TAU / 12.0)) * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 1.25 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q = rot(q, 0.1 * sin(uT * TAU / 6.0));
                float2 m = float2(abs(q.x), q.y);
                float head = sdEllipse(q, float2(0.46, 0.38));
                float ear = catEar(rot(m - float2(0.26, 0.18), 0.35), 0.19, 0.44);
                float d = min(head, ear);
                c = sInk(c, d, k);
                // Ball shading: key light from the top left, darker ginger away from it.
                float3 nn = normalize(float3(q / float2(0.46, 0.4), sqrt(max(1.0 - dot(q / float2(0.46, 0.4), q / float2(0.46, 0.4)), 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                float3 gin = mix(float3(0.78, 0.36, 0.1), float3(1.0, 0.74, 0.36), lit);
                c = sCol(c, d, k, gin);
                c = sCol(c, catEar(rot(m - float2(0.26, 0.2), 0.35), 0.09, 0.26), k, float3(0.95, 0.56, 0.56));
                // Tabby marks: three bars on the forehead, cheek strokes.
                float st = min(sdBox(q - float2(0.0, 0.25), float2(0.035, 0.09)), sdBox(rot(m - float2(0.12, 0.24), 0.25), float2(0.03, 0.07)));
                st = min(st, sdSeg(m, float2(0.46, 0.02), float2(0.33, -0.02)) - 0.025);
                c = sCol(c, max(st, head), k, float3(0.6, 0.26, 0.06));
                c = sCol(c, sdEllipse(m - float2(0.1, -0.17), float2(0.13, 0.1)), k, float3(1.0, 0.93, 0.82) * (0.85 + 0.2 * lit));
                c = sCol(c, sdEllipse(m - float2(0.17, 0.04), float2(0.06, 0.08)), k, INK);
                c = sCol(c, sdCircle(m - float2(0.15, 0.07), 0.022), k, float3(1.0));
                c = sCol(c, sdEllipse(q - float2(0.0, -0.1), float2(0.05, 0.035)), k, float3(0.85, 0.35, 0.4));
                c = over(c, float3(1.0), fill((length((q - float2(-0.2, 0.22)) / float2(1.5, 1.0)) - 0.055) * k) * 0.75);
                return c;
            }
            """;

    // Anime: one big sakura petal tumbling round a manga paper band.
    static final String ANIME = """
            // Anime: one big sakura petal sticker (shaded, notch clear) tumbling round a paper band.
            float animeP(float2 q) {
                float d = sdEllipse(q - float2(0.0, 0.3), float2(0.95, 1.15));
                d = max(d, dot(float2(abs(q.x), q.y), float2(0.91, -0.41)) - 0.62);
                return max(d, ((q.y - 0.75) - 1.4 * abs(q.x)) * 0.55);
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.98, 0.95, 0.89), float3(0.93, 0.36, 0.3), fit(4.0));
                float v = rv(p);
                c = over(c, float3(1.0), fill(abs(v + 0.2) - 0.1) * band(p) * 0.4);
                c = over(c, INK, fill(abs(v - 0.3) - 0.07) * band(p) * 0.25);
                float k = 4.6;
                float a = uT / 24.0;
                float2 q = sAt(p, a, k) - float2(0.0, 0.45);
                q = rot(q, -1.2 + 0.35 * sin(uT * TAU / 3.0));
                float sq = 0.75 + 0.25 * cos(uT * TAU / 1.5);
                float2 u = float2(q.x / sq, q.y) / 0.3;
                float d = animeP(u) * 0.3 * sq;
                c = sInk(c, d, k);
                // Key light from the screen's top left, turned into the sticker's frame.
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                float2 lq = normalize(rot(float2(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g)))), -1.2 + 0.35 * sin(uT * TAU / 3.0)));
                float lit = clamp(0.5 + 0.5 * dot(u / float2(1.0, 1.6), lq), 0.0, 1.0);
                float3 pk = mix(float3(0.9, 0.36, 0.54), float3(1.0, 0.8, 0.87), clamp(u.y * 0.3 + 0.45, 0.0, 1.0));
                c = sCol(c, d, k, pk * (0.6 + 0.55 * lit));
                c = sCol(c, max(d, sdSeg(u, float2(0.0, -1.2), float2(0.0, 0.6)) * 0.3 * sq - 0.02), k, float3(0.82, 0.3, 0.48));
                float2 hp = lq * float2(0.5, 0.75);
                c = over(c, float3(1.0), fill((length((u - hp) / float2(1.0, 1.6)) - 0.22) * 0.3 * k) * 0.8);
                return c;
            }
            """;

    // Snail: a snail with a big brown shell crawling round a green leaf band.
    static final String SNAIL = """
            // Snail: a snail sticker with a big spiral shell, upright on the bottom arc of a leaf band.
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = sBand(p, float3(0.3, 0.56, 0.18), float3(0.42, 0.68, 0.25), fit(3.0));
                c = over(c, float3(0.75, 0.9, 0.5), fill(abs(v + 0.05) - 0.07) * band(p) * 0.7);
                c = over(c, float3(1.0), fill(abs(v + 0.3) - 0.06) * band(p) * 0.3);
                float k = 4.0;
                float g = (0.5 + 0.06 * sin(uT * TAU / 24.0)) * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 0.45 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                float st = 1.0 + 0.06 * sin(uT * TAU / 2.0);
                float body = sdEllipse((q - float2(0.08, 0.06)) / float2(st, 1.0), float2(0.56, 0.11));
                body = min(body, sdSeg(q, float2(0.42 * st, 0.08), float2(0.52 * st, 0.36)) - 0.1);
                float stalk = min(sdSeg(q, float2(0.5 * st, 0.36), float2(0.66 * st, 0.62)), sdSeg(q, float2(0.48 * st, 0.36), float2(0.5 * st, 0.64))) - 0.035;
                float eyes = min(sdCircle(q - float2(0.66 * st, 0.62), 0.06), sdCircle(q - float2(0.5 * st, 0.64), 0.06));
                float2 sc = q - float2(-0.1, 0.44);
                float sh = sdCircle(sc, 0.36);
                c = sInk(c, min(min(body, min(stalk, eyes)), sh), k);
                float3 cream = mix(float3(0.72, 0.64, 0.52), float3(0.92, 0.86, 0.74), clamp(q.y * 3.0 + 0.3, 0.0, 1.0));
                c = sCol(c, min(body, min(stalk, eyes)), k, cream);
                // Shell: shaded ball with a dark spiral winding into the middle and one highlight.
                float2 se = sc / 0.36;
                float3 n = normalize(float3(se, sqrt(max(1.0 - dot(se, se), 0.0)) + 0.05));
                float lit = clamp(dot(n, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                float3 shc = mix(float3(0.5, 0.24, 0.08), float3(0.95, 0.64, 0.32), lit);
                c = sCol(c, sh, k, shc);
                float r = length(sc), an = atan(sc.y, sc.x);
                float sp = abs(fract(r / 0.12 - an / TAU) - 0.5) * 0.12 - 0.018;
                c = sCol(c, max(sp, max(sh + 0.03, 0.03 - r)), k, float3(0.32, 0.15, 0.05));
                c = over(c, float3(1.0), fill((length((sc - float2(-0.15, 0.16)) / float2(1.4, 1.0)) - 0.06) * k) * 0.85);
                c = sCol(c, sdCircle(q - float2(0.67 * st, 0.63), 0.025), k, INK);
                c = sCol(c, sdCircle(q - float2(0.51 * st, 0.65), 0.025), k, INK);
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
                // Pink and mint bead band, each bead rounded: lit on the top-left side with a bevel glint.
                float v = rv(p), id;
                float2 g = cells(p, fit(1.6), uT / 24.0, id);
                float2 Ls = normalize(float2(-0.55, -0.83));
                float lt = dot(normalize(p + 0.001), Ls);
                float3 bc = mod(id, 2.0) < 0.5 ? float3(1.0, 0.66, 0.78) : float3(0.56, 0.86, 0.74);
                float rr = length(float2(g.x * 0.9, v)) / 0.62;
                bc *= 1.08 - 0.3 * smoothstep(0.3, 1.0, rr) + 0.12 * lt * v;
                float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9);
                c = over(c, clamp(bc, 0.0, 1.0), band(p));
                c = over(c, float3(1.0), fill(length(float2(g.x, v) + float2(0.12, 0.3 * sign(lt + 0.001)) * 0.8) - 0.16) * 0.7);
                // The heart bead, beating, shaded across with one window highlight.
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float ph = fract(uT / 1.5);
                float s = 0.82 * (1.0 + 0.12 * exp(-ph * 14.0) + 0.08 * exp(-abs(ph - 0.22) * 16.0));
                float2 hq = (q - float2(0.0, 0.48 - 0.5 * s)) / s;
                float d = cuteHeart(hq) * s;
                c = sInk(c, d, k);
                float gr = clamp(hq.x * 0.55 - (hq.y - 0.55) * 0.5, -1.0, 1.0);
                c = sCol(c, d, k, float3(0.95, 0.27, 0.38) * (1.02 - 0.3 * gr));
                c = over(c, float3(0.5, 0.06, 0.16), fill(max(d * k, -(cuteHeart(hq * 1.15 + float2(-0.06, -0.08)) * s * k))) * 0.45);
                c = sCol(c, sdEllipse(rot(hq - float2(-0.3, 0.72), 0.6), float2(0.15, 0.09)) * s, k, float3(1.0, 0.93, 0.95));
                return c;
            }
            """;

    // Glass: one big liquid-glass drop with a light streak, round a clear glass band.
    static final String GLASS = """
            float4 ring(float2 p) {
                // Clear glass band: two tones (the lit rim and the slate edge) with a bevel highlight on
                // the side towards the light.
                float v = rv(p);
                float lt = dot(normalize(p + 0.001), normalize(float2(-0.55, -0.83)));
                float3 bc = mix(float3(0.42, 0.58, 0.74), float3(0.84, 0.93, 1.0), smoothstep(0.5, 0.0, abs(v + 0.2 * lt)));
                float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9);
                c = over(c, bc, band(p));
                c = over(c, float3(1.0), fill(abs(v - 0.28 * lt) - 0.07) * band(p) * (0.4 + 0.5 * abs(lt)));
                // The drop, wobbling round once every 8 s: rim gradient, the dark refracted edge, one glint.
                float k = 2.8;
                float2 q = sAt(p, uT / 8.0, k);
                float sw = 1.0 + 0.06 * sin(uT * TAU / 2.0);
                float2 dq = (q - float2(0.0, 0.42)) / float2(sw, 1.0 / sw);
                float2 pa = dq - float2(0.0, -0.04);
                float hh = clamp(pa.y / 0.6, 0.0, 1.0);
                float d = smin(sdCircle(pa, 0.34), length(pa - float2(0.0, 0.6 * hh)) - mix(0.3, 0.02, hh), 0.1);
                c = sInk(c, d, k);
                float rr = clamp(length(pa / float2(0.34, 0.4)), 0.0, 1.0);
                float gx = clamp(pa.x * 1.2 - pa.y * 1.0, -1.0, 1.0);
                c = sCol(c, d, k, mix(float3(0.78, 0.9, 1.0), float3(0.36, 0.52, 0.7), rr * rr * 0.8) * (1.0 - 0.18 * gx));
                c = over(c, float3(0.2, 0.32, 0.46), fill(max(d, -sdCircle(pa - float2(-0.07, 0.05), 0.3)) * k) * 0.55);
                c = over(c, float3(1.0, 0.92, 0.68), fill(sdEllipse(pa - float2(0.1, -0.14), float2(0.12, 0.06)) * k) * 0.8);
                c = sCol(c, sdEllipse(rot(pa - float2(-0.13, 0.13), 0.7), float2(0.13, 0.07)), k, float3(1.0));
                return c;
            }
            """;

    // Gaming: the green pixel snake stepping round a dark LCD band.
    static final String GAMING = """
            float4 ring(float2 p) {
                // Two-tone LCD band (screen and bezel) with a bevel glint and cream dots ahead of the hero.
                float v = rv(p), id;
                float lt = dot(normalize(p + 0.001), normalize(float2(-0.55, -0.83)));
                float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9);
                c = over(c, float3(0.3, 0.36, 0.33), band(p));
                c = over(c, float3(0.13, 0.19, 0.15), fill(abs(v) - 0.36));
                c = over(c, float3(0.8, 0.86, 0.84), fill(abs(v - 0.46 * sign(-lt)) - 0.05) * abs(lt) * 0.7);
                float n = fit(2.0);
                float2 g = cells(p, n, 0.0, id);
                float hp = fract(uT / 12.0);
                c = over(c, float3(1.0, 0.93, 0.8), fill(sdBox(float2(g.x, v), float2(0.2)) - 0.04) * step(hp, (id + 0.5) / n));
                // The hero: magenta ball, mint cap, antenna, one big eye; lit from the top left.
                float k = 2.0;
                float2 q = sAt(p, hp, k);
                q.y = -q.y + 0.4;
                float body = sdCircle(q, 0.62);
                float cap = sdEllipse(rot(q - float2(-0.25, 0.52), 0.45), float2(0.36, 0.2));
                float2 a1 = float2(-0.95 - 0.06 * sin(uT * TAU / 1.5), 0.78);
                float ant = min(sdSeg(q, float2(-0.4, 0.62), a1) - 0.06, sdCircle(q - a1, 0.15));
                float eye = sdCircle(q - float2(0.22, 0.5), 0.22);
                c = sInk(c, min(min(body, cap), min(ant, eye)), k);
                c = sCol(c, ant, k, float3(0.93, 0.42, 0.33));
                float gr = clamp(q.x * 0.6 - q.y * 0.6, -1.0, 1.0);
                c = sCol(c, body, k, float3(0.98, 0.34, 0.44) * (1.0 - 0.35 * gr));
                float jw = 0.1 + 0.35 * abs(sin(uT * PI * n / 12.0));
                float2 mq = q - float2(0.0, -0.08);
                float wd = max(dot(mq, float2(-sin(jw), cos(jw))), -dot(mq, float2(sin(jw), cos(jw))));
                c = sCol(c, max(wd, body + 0.08), k, float3(0.4, 0.05, 0.2));
                c = sCol(c, cap, k, mix(float3(0.5, 0.84, 0.7), float3(0.16, 0.56, 0.52), clamp(0.5 - (q.y - 0.52) * 3.0, 0.0, 1.0)));
                c = sCol(c, eye, k, float3(1.0));
                c = sCol(c, sdCircle(q - float2(0.3, 0.5), 0.1), k, INK);
                c = sCol(c, sdEllipse(rot(q - float2(-0.28, 0.12), 0.7), float2(0.14, 0.08)), k, float3(1.0, 0.85, 0.88));
                return c;
            }
            """;

    // Rocket: a red and white rocket with its flame, flying round a night sky band.
    static final String ROCKET = """
            float4 ring(float2 p) {
                // Night sky band, bevel-lit from the top left, with a few fixed stars.
                float v = rv(p);
                float2 nr = p / max(length(p), 1.0);
                float lf = dot(nr, normalize(float2(-0.55, -0.83)));
                float id;
                float2 g = cells(p, fit(3.0), 0.0, id);
                float3 bc = mod(id, 2.0) < 0.5 ? float3(0.1, 0.14, 0.36) : float3(0.16, 0.24, 0.52);
                bc *= 0.85 + 0.25 * lf * clamp(v * 2.0, -1.0, 1.0);
                bc += float3(0.7, 0.8, 1.0) * fill(abs(v - 0.3 * lf) - 0.07) * 0.22;
                bc = mix(bc, float3(1.0, 0.95, 0.8), fill(length(g - float2(0.4, -0.1)) - 0.12));
                float4 c = over(over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9), bc, band(p));
                // The rocket, three laps in 24 s, lit from the top left of the screen.
                float k = 2.5;
                float pos = uT / 8.0;
                float2 q = sAt(p, pos, k) - float2(0.0, 0.42);
                if (abs(q.x) > 1.8 || abs(q.y) > 0.9) return c;
                float ga = pos * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                float2 Lq = float2(dot(Ls, float2(cos(ga), sin(ga))), -dot(Ls, float2(sin(ga), -cos(ga))));
                float fl = 0.5 + 0.5 * sin(uT * TAU * 6.0);
                float fd = sdEllipse(q - float2(-0.86 - 0.1 * fl, 0.0), float2(0.4 + 0.14 * fl, 0.2));
                c = over(c, float3(1.0, 0.55, 0.15), exp(-max(fd, 0.0) * k * 4.0) * 0.55);
                c = over(c, INK, fill(fd * k - 0.2));
                c = sCol(c, fd, k, float3(1.0, 0.5, 0.12));
                c = sCol(c, fd + 0.09, k, float3(1.0, 0.95, 0.6));
                float body = sdEllipse(q, float2(0.62, 0.22));
                float fin = min(sdSeg(q, float2(-0.2, 0.0), float2(-0.52, 0.32)), sdSeg(q, float2(-0.2, 0.0), float2(-0.52, -0.32))) - 0.09;
                c = sInk(c, min(body, fin), k);
                // key-light gradient across the round hull
                float sh = clamp(0.5 - dot(q / float2(0.62, 0.22), Lq) * 0.45, 0.0, 1.0);
                c = sCol(c, fin, k, mix(float3(0.95, 0.24, 0.2), float3(0.55, 0.08, 0.08), sh));
                c = sCol(c, body, k, mix(float3(1.0, 1.0, 1.0), float3(0.62, 0.64, 0.72), sh));
                c = sCol(c, max(body, 0.3 - q.x), k, mix(float3(0.98, 0.26, 0.22), float3(0.58, 0.08, 0.08), sh));
                c = sCol(c, sdCircle(q - float2(0.04, 0.0), 0.1), k, mix(float3(0.55, 0.85, 1.0), float3(0.15, 0.4, 0.7), sh));
                // one specular streak along the lit side of the body
                float2 hp = q - float2(-0.05, 0.12 * sign(Lq.y + 0.001));
                c = sCol(c, max(sdEllipse(hp, float2(0.36, 0.05)), body + 0.04), k, float3(1.0));
                return c;
            }
            """;

    // Fish: one kohaku koi (white with a red patch) swimming round a teal pond band, tail swaying.
    static final String FISH = """
            float4 ring(float2 p) {
                // Teal pond band, bevel-lit from the top left, a sun glint running round.
                float v = rv(p);
                float2 nr = p / max(length(p), 1.0);
                float lf = dot(nr, normalize(float2(-0.55, -0.83)));
                float id;
                float2 g = cells(p, fit(3.0), 0.0, id);
                float3 bc = mod(id, 2.0) < 0.5 ? float3(0.08, 0.3, 0.3) : float3(0.16, 0.44, 0.4);
                bc *= 0.85 + 0.25 * lf * clamp(v * 2.0, -1.0, 1.0);
                bc += float3(0.8, 1.0, 0.9) * fill(abs(v - 0.3 * lf) - 0.07) * 0.22;
                float4 c = over(over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9), bc, band(p));
                // One kohaku koi, one lap in 12 s, lit from the top left of the screen.
                float k = 3.2;
                float pos = uT / 12.0;
                float2 q = sAt(p, pos, k) - float2(0.0, 0.22);
                if (abs(q.x) > 1.4 || abs(q.y) > 0.8) return c;
                float ga = pos * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                float2 Lq = float2(dot(Ls, float2(cos(ga), sin(ga))), -dot(Ls, float2(sin(ga), -cos(ga))));
                float w = 0.5 * sin(uT * TAU);
                q.y -= w * (0.25 - q.x) * (0.25 - q.x) * 0.35;
                float b = smin(sdEllipse(q - float2(0.22, 0.0), float2(0.38, 0.21)), sdEllipse(q - float2(-0.22, 0.0), float2(0.46, 0.15)), 0.15);
                float tail = sdEllipse(q - float2(-0.74, 0.04 * w), float2(0.16, 0.22));
                float fins = sdEllipse(rot(float2(q.x - 0.1, abs(q.y) - 0.22), -0.5), float2(0.15, 0.08));
                float d = min(b, min(tail, fins));
                // its shadow on the pond floor, away from the light
                c = over(c, float3(0.0, 0.06, 0.07), fill(sdEllipse(q + Lq * 0.16, float2(0.62, 0.2)) * k) * 0.35);
                c = sInk(c, d, k);
                float sh = clamp(0.5 - dot(q / float2(0.6, 0.21), Lq) * 0.4, 0.0, 1.0);
                c = sCol(c, min(tail, fins), k, mix(float3(1.0, 0.98, 0.94), float3(0.72, 0.74, 0.76), sh) * 0.95);
                c = sCol(c, b, k, mix(float3(1.0, 0.99, 0.95), float3(0.7, 0.72, 0.74), sh));
                c = sCol(c, max(b + 0.03, min(sdEllipse(q - float2(0.3, 0.03), float2(0.15, 0.3)), sdEllipse(q - float2(-0.2, -0.04), float2(0.12, 0.3)))), k, mix(float3(1.0, 0.36, 0.16), float3(0.66, 0.14, 0.06), sh));
                // one wet highlight along the spine on the lit side
                float2 hp = q - float2(0.12, 0.07 * sign(Lq.y + 0.001));
                c = sCol(c, max(sdEllipse(hp, float2(0.3, 0.045)), b + 0.04), k, float3(1.0));
                return c;
            }
            """;

    // Aurora: a bold green aurora curtain leaning over the photo above a dark pine, on a night band.
    static final String AURORA = """
            float4 ring(float2 p) {
                // Night band with snow on its outer half, bevel-lit from the top left.
                float v = rv(p);
                float2 nr = p / max(length(p), 1.0), Ls = normalize(float2(-0.55, -0.83));
                float lf = dot(nr, Ls);
                float3 bc = v > 0.1 ? float3(0.74, 0.82, 0.95) : float3(0.07, 0.12, 0.3);
                bc *= 0.8 + 0.25 * lf * clamp(v * 2.0, -1.0, 1.0);
                bc += float3(1.0) * fill(abs(v - 0.3 * lf) - 0.07) * 0.22;
                float4 c = over(over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9), bc, band(p));
                float k = 2.5;
                // The scene drifts along the bottom arc, 5 to 7 o'clock and back, the pine always upright.
                float g = (0.5 + sin(uT * TAU / 24.0) / 12.0) * TAU;
                float2 d0 = (p - float2(sin(g), -cos(g)) * uR) / uW;
                float2 q = float2(d0.x, -d0.y) / k;
                if (abs(q.x) > 1.6 || q.y < -0.6 || q.y > 1.7) return c;
                // The curtain: a glow, green at the foot, red-violet at the top.
                float wv = sin(q.x * 3.0 - uT * TAU / 4.0);
                float lo = 0.32 + 0.08 * wv;
                float hi = 1.05 + 0.14 * sin(q.x * 4.0 + uT * TAU / 6.0);
                float cur = max(max(lo - q.y, q.y - hi), abs(q.x + 0.1 * (q.y - 0.3)) - 0.78);
                c = sInk(c, cur, k);
                float hy = clamp((q.y - lo) / (hi - lo), 0.0, 1.0);
                float3 ac = mix(float3(0.45, 1.0, 0.62), float3(0.82, 0.46, 0.66), smoothstep(0.6, 1.0, hy));
                ac *= 1.0 - 0.3 * smoothstep(0.3, 0.7, sin(q.x * 14.0 + 0.6 * sin(uT * TAU / 3.0)));
                ac += float3(0.6, 1.0, 0.75) * exp(-hy * 6.0) * 0.35;
                c = sCol(c, cur, k, ac);
                // A pine standing on the snow, lit from the left, its snow cap catching the light.
                float2 tq = q - float2(0.5, 0.05);
                float hw = (0.95 - tq.y) * 0.42;
                float tree = max(abs(tq.x) - hw, max(-tq.y, tq.y - 0.95));
                c = sInk(c, tree, k);
                float u = clamp(tq.x / max(hw, 0.02), -1.0, 1.0);
                float3 pine = mix(float3(0.24, 0.62, 0.4), float3(0.07, 0.28, 0.18), u * 0.5 + 0.5);
                c = sCol(c, tree, k, pine);
                c = sCol(c, max(tree, 0.64 - tq.y - u * 0.05), k, mix(float3(0.97, 0.99, 1.0), float3(0.62, 0.72, 0.88), u * 0.5 + 0.5));
                c = over(c, float3(1.0), fill((length((tq - float2(-0.08, 0.76)) / float2(0.06, 0.05)) - 1.0) * 0.05 * k) * 0.9);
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
                // Pink ECG paper band, bevel-lit from the top left, a dark red trace line along it.
                float v = rv(p);
                float2 nr = p / max(length(p), 1.0);
                float lf = dot(nr, normalize(float2(-0.55, -0.83)));
                float id;
                float2 g = cells(p, fit(3.0), 0.0, id);
                float3 bc = mod(id, 2.0) < 0.5 ? float3(0.99, 0.9, 0.88) : float3(0.97, 0.78, 0.77);
                bc *= 0.86 + 0.16 * lf * clamp(v * 2.0, -1.0, 1.0);
                bc += float3(1.0) * fill(abs(v - 0.3 * lf) - 0.07) * 0.25;
                bc = mix(bc, float3(0.62, 0.04, 0.1), fill(abs(v) - 0.09) * 0.85);
                float4 c = over(over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9), bc, band(p));
                float k = 2.5;
                // It rides round the ring but always stands upright on the screen.
                float ga = uT / 24.0 * TAU;
                float2 cen = float2(sin(ga), -cos(ga)) * (uR - 0.45 * k * uW);
                float2 q = float2(p.x - cen.x, cen.y - p.y) / (uW * k);
                if (abs(q.x) > 1.3 || abs(q.y) > 1.3) return c;
                // The heart, lub-dub every 3 s, shaded from the top left with one gloss highlight.
                float ph = fract(uT / 3.0);
                float s = 1.0 * (1.0 + 0.14 * exp(-ph * 12.0) + 0.09 * exp(-abs(ph - 0.16) * 18.0));
                float2 hq = (q + float2(0.0, 0.5 * s)) / s;
                float d = hbHeart(hq) * s;
                c = sInk(c, d, k);
                float sh = clamp(0.5 + dot(hq - float2(0.0, 0.55), float2(0.55, -0.83)) * 0.9, 0.0, 1.0);
                float3 red = mix(float3(0.98, 0.26, 0.28), float3(0.55, 0.04, 0.1), sh);
                c = sCol(c, d, k, red);
                float2 e = q;
                float ln = min(min(sdSeg(e, float2(-0.5, 0.0), float2(-0.14, 0.0)), sdSeg(e, float2(-0.14, 0.0), float2(-0.04, 0.26))),
                        min(sdSeg(e, float2(-0.04, 0.26), float2(0.08, -0.22)), min(sdSeg(e, float2(0.08, -0.22), float2(0.16, 0.0)), sdSeg(e, float2(0.16, 0.0), float2(0.5, 0.0)))));
                c = sCol(c, max(ln - 0.055, d), k, float3(1.0));
                c = sCol(c, sdEllipse(rot(hq - float2(-0.3, 0.78), 0.6), float2(0.16, 0.08)) * s, k, float3(1.0, 0.92, 0.92));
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
                // Night band, two tones, with a bevel catching the top-left light.
                float4 c = sBand(p, float3(0.05, 0.08, 0.22), float3(0.1, 0.16, 0.34), fit(3.0));
                float v = rv(p), lt = dot(p / max(length(p), 1.0), float2(-0.55, -0.83));
                c = over(c, float3(0.75, 0.85, 1.0), fill(abs(v - 0.28 * sign(lt)) - 0.07) * abs(lt) * band(p) * 0.45);
                float k = 2.7, pos = uT / 6.0;
                float2 q = sAt(p, pos, k) - float2(0.0, 0.3);
                float g = pos * TAU;
                float2 L = normalize(float2(dot(float2(-0.55, -0.83), float2(cos(g), sin(g))), -dot(float2(-0.55, -0.83), float2(sin(g), -cos(g)))));
                float dust = cmTaper(q, float2(0.0, 0.0), float2(-1.3, 0.42), 0.22, 0.06);
                float ion = cmTaper(q, float2(0.0, 0.0), float2(-1.5, -0.04), 0.16, 0.04);
                float head = sdCircle(q, 0.3);
                c = sInk(c, min(head, min(dust, ion)), k);
                c = sCol(c, dust, k, mix(float3(0.98, 0.62, 0.22), float3(1.0, 0.85, 0.5), clamp(0.5 + dot(q, L), 0.0, 1.0)));
                c = sCol(c, ion, k, mix(float3(0.36, 0.6, 0.95), float3(0.7, 0.9, 1.0), clamp(0.5 + dot(q, L) * 1.5, 0.0, 1.0)));
                // Head: a shaded icy ball, lit from the top left, one sharp highlight.
                float sh = clamp(dot(q, L) / 0.3, -1.0, 1.0);
                c = sCol(c, head, k, mix(float3(0.42, 0.6, 0.85), float3(0.92, 0.97, 1.0), 0.55 + 0.45 * sh));
                c = sCol(c, sdCircle(q - L * 0.13, 0.075), k, float3(1.0));
                return c;
            }
            """;

    // Thread: a steel needle sewing round a denim band, its mustard thread trailing behind
    // along a bold running stitch.
    static final String THREAD = """
            float4 ring(float2 p) {
                // Denim band, two tones of indigo, with a bevel catching the top-left light.
                float4 c = sBand(p, float3(0.16, 0.25, 0.43), float3(0.2, 0.31, 0.51), fit(3.0));
                float v = rv(p), lt = dot(p / max(length(p), 1.0), float2(-0.55, -0.83));
                c = over(c, float3(0.6, 0.72, 0.95), fill(abs(v - 0.3 * sign(lt)) - 0.07) * abs(lt) * band(p) * 0.45);
                float id;
                float2 s = cells(p, fit(2.0), 0.0, id);
                float sd = sdBox(s, float2(0.5, 0.14));
                c = over(c, float3(0.05, 0.06, 0.12), fill(sdBox(s + float2(0.0, 0.06), float2(0.5, 0.14))) * band(p) * 0.6);
                c = over(c, mix(float3(0.78, 0.52, 0.14), float3(1.0, 0.8, 0.36), clamp(0.5 - s.y * 3.0 * sign(lt), 0.0, 1.0)), fill(sd) * band(p));
                float k = 2.8, pos = uT / 12.0;
                float2 q0 = sAt(p, pos, k);
                float g = pos * TAU;
                float2 L = normalize(float2(dot(float2(-0.55, -0.83), float2(cos(g), sin(g))), -dot(float2(-0.55, -0.83), float2(sin(g), -cos(g)))));
                float ang = 0.35 + 0.1 * sin(uT * TAU);
                float2 q = rot(q0 - float2(0.15, 0.55), -ang);
                float nd = sdSeg(q, float2(-0.55, 0.0), float2(0.7, 0.0)) - 0.13 * clamp((0.75 - q.x) / 0.6, 0.15, 1.0);
                float2 back = rot(float2(-0.5, 0.0), ang) + float2(0.15, 0.55);
                float th = min(sdSeg(q0, back, float2(-0.5, 0.25)), sdSeg(q0, float2(-0.5, 0.25), float2(-0.9, 0.0))) - 0.07;
                c = sPart(c, th, k, float3(0.94, 0.7, 0.24));
                c = sInk(c, nd, k);
                // Steel shaded across the needle towards the light, one specular line, the eye.
                float2 Lq = rot(L, -ang);
                float sh = clamp(q.y / 0.13 * sign(Lq.y + 1e-3), -1.0, 1.0);
                c = sCol(c, nd, k, mix(float3(0.38, 0.41, 0.48), float3(0.86, 0.89, 0.95), 0.5 + 0.5 * sh));
                c = sCol(c, max(nd, abs(q.y - 0.05 * sign(Lq.y + 1e-3)) - 0.025), k, float3(1.0));
                c = sCol(c, sdEllipse(q - float2(-0.38, 0.0), float2(0.1, 0.035)), k, INK);
                return c;
            }
            """;

    // Web: a spider hanging on its silk from a dark web band, bobbing over the photo.
    static final String WEB = """
            float4 ring(float2 p) {
                // Dark web band, two tones, a silk thread along it and a bevel catching the top-left light.
                float4 c = sBand(p, float3(0.14, 0.16, 0.2), float3(0.22, 0.25, 0.3), fit(3.0));
                float v = rv(p), lt = dot(p / max(length(p), 1.0), float2(-0.55, -0.83));
                c = over(c, float3(0.75, 0.8, 0.88), fill(abs(v - 0.3 * sign(lt)) - 0.07) * abs(lt) * band(p) * 0.45);
                c = over(c, float3(0.9, 0.93, 0.96), fill(abs(v + 0.05) - 0.05) * band(p) * 0.6);
                float k = 2.5;
                float a0 = uT / 24.0;
                float2 q = sAt(p, a0, k);
                float g = a0 * TAU;
                float2 L = normalize(float2(dot(float2(-0.55, -0.83), float2(cos(g), sin(g))), -dot(float2(-0.55, -0.83), float2(sin(g), -cos(g)))));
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
                float abd = sdCircle(b - float2(0.0, -0.14), 0.22);
                float d = min(lg - 0.065, smin(abd, sdCircle(b - float2(0.0, 0.14), 0.14), 0.06));
                c = over(c, rim, fill(d * k - 0.3));
                c = sCol(c, d, k, float3(0.18, 0.12, 0.09));
                // Abdomen shaded towards the light with one glossy highlight.
                float2 bq = float2(q.x, q.y - 0.8 - bob) - float2(0.0, -0.14);
                float sh = clamp(dot(bq, L) / 0.22, -1.0, 1.0);
                c = sCol(c, abd, k, mix(float3(0.22, 0.13, 0.08), float3(0.62, 0.42, 0.27), 0.5 + 0.5 * sh));
                c = sCol(c, max(abd, sdEllipse(bq + float2(0.0, 0.02), float2(0.06, 0.13))), k, float3(0.8, 0.64, 0.44));
                c = sCol(c, sdCircle(bq - L * 0.11, 0.05), k, float3(1.0, 0.97, 0.9));
                return c;
            }
            """;
}
