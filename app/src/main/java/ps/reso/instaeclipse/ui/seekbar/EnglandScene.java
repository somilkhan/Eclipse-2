package ps.reso.instaeclipse.ui.seekbar;

/**
 * England: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/england.md
 */
final class EnglandScene {

    private EnglandScene() {}

    // England: the band is navy cloth with gold braid and red-and-white Tudor roses; a guard
    // in a scarlet tunic and tall bearskin cap marches round it, rifle at the shoulder.
    static final String RING = """
            // Life Guard on a black horse. Model units: ground y = 0, plume top ~18.4, horse faces +x.
            float enCap(float3 p, float3 a, float3 b, float ra, float rb) {
                float3 pa = p - a, ba = b - a;
                float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
                return length(pa - ba * h) - mix(ra, rb, h);
            }
            float enEll(float3 p, float3 r) { float k = length(p / r); return k * (k - 1.0) / max(length(p / (r * r)), 1e-4); }
            float map(float3 p) {
                float side = p.z > 0.0 ? 1.0 : -1.0, s = sin(uT * TAU) * side;
                float3 q = float3(p.xy, abs(p.z));
                float b = enEll(p - float3(0.0, 9.0, 0.0), float3(5.3, 2.9, 2.3));
                b = smin(b, enCap(p, float3(4.0, 10.2, 0.0), float3(6.0, 13.9, 0.0), 1.8, 1.15), 1.0);
                b = smin(b, enCap(p, float3(6.2, 14.3, 0.0), float3(8.5, 12.3, 0.0), 1.2, 0.75), 0.6);
                b = min(b, enCap(q, float3(6.3, 15.0, 0.45), float3(6.0, 16.1, 0.5), 0.32, 0.1));
                b = smin(b, enCap(p, float3(-5.0, 10.2, 0.0), float3(-6.3, 5.6, 0.0), 0.65, 0.4), 0.6);
                for (int i = 0; i < 2; i++) {
                    float ls = i == 1 ? s : -s, hx = i == 1 ? 3.6 : -3.6;
                    float3 hip = float3(hx, 8.2, 1.1), kn = float3(hx + 0.6 * ls + 0.4, 4.4 + max(0.0, ls), 1.15);
                    float3 ft = float3(hx + 1.5 * ls, 0.5 + max(0.0, ls) * 1.6, 1.2);
                    b = smin(b, min(enCap(q, hip, kn, 1.1, 0.6), enCap(q, kn, ft, 0.55, 0.5)), 0.5);
                }
                b = min(b, enCap(q, float3(-0.4, 11.6, 1.3), float3(0.5, 8.1, 2.0), 0.62, 0.5));
                b = min(b, enEll(p - float3(-0.4, 14.0, 0.0), float3(1.3, 2.3, 1.25)));
                b = min(b, length(p - float3(-0.2, 16.9, 0.0)) - 0.9);
                b = min(b, enCap(q, float3(-0.3, 15.4, 1.15), float3(1.9, 12.6, 0.8), 0.45, 0.36));
                b = min(b, enEll(p - float3(-0.35, 17.4, 0.0), float3(1.05, 0.95, 1.0)));
                float sw = 0.15 * sin(uT * TAU + 1.0);
                return min(b, enCap(p, float3(-0.3, 18.4, 0.0), float3(-1.6 + sw, 15.9, 0.0), 0.4, 0.2));
            }
            float4 enMat(float3 p) {
                float3 q = float3(p.xy, abs(p.z));
                if (p.y > 17.9 && p.x < 0.1) return float4(0.97, 0.97, 0.96, 0.15);       // white plume
                if (length((p - float3(-0.35, 17.4, 0.0)) / float3(1.05, 0.95, 1.0)) < 1.12 && p.y > 16.95)
                    return float4(0.86, 0.88, 0.92, 1.0);                                  // steel helmet
                if (length(p - float3(-0.2, 16.9, 0.0)) < 1.0) return float4(0.96, 0.77, 0.63, 0.2);
                if (length((p - float3(-0.4, 14.0, 0.0)) / float3(1.3, 2.3, 1.25)) < 1.08)
                    return p.y > 13.3 ? float4(0.88, 0.9, 0.94, 1.0) : float4(0.74, 0.07, 0.11, 0.3);  // cuirass, tunic skirt
                if (enCap(q, float3(-0.3, 15.4, 1.15), float3(1.9, 12.6, 0.8), 0.45, 0.36) < 0.15)
                    return p.x > 1.35 ? float4(0.96, 0.96, 0.94, 0.25) : float4(0.74, 0.07, 0.11, 0.3);  // gauntlet, scarlet sleeve
                if (q.z > 1.45 && p.y > 7.6 && p.y < 11.8 && p.x > -1.4 && p.x < 1.4)
                    return p.y > 9.6 ? float4(0.95, 0.94, 0.9, 0.25) : float4(0.04, 0.04, 0.05, 1.0);  // breeches, jacked boots
                if (p.y > 10.0 && p.y < 11.9 && p.x > -3.2 && p.x < 2.2) return float4(0.11, 0.14, 0.3, 0.3);  // saddle cloth
                if (p.y < 1.1) return float4(0.05, 0.05, 0.05, 0.6);
                return float4(0.15, 0.12, 0.12, 0.8);                                       // black horse
            }
            float4 enHero(float2 q, float2 ls) {
                // q in strokes (x forward, y towards the photo), ls = the screen light in that frame.
                float s = 0.175;
                float2 m = float2(q.x / s, (q.y + 1.0) / s);
                float3 piv = float3(1.0, 9.2, 0.0);
                float rad = 11.0, r2 = dot(m - piv.xy, m - piv.xy);
                if (r2 > rad * rad) return float4(0.0);
                float cy = cos(-0.5), sy = sin(-0.5), cp = cos(0.2), sp = sin(0.2);
                float3x3 R = float3x3(cy, 0.0, sy, 0.0, 1.0, 0.0, -sy, 0.0, cy) * float3x3(1.0, 0.0, 0.0, 0.0, cp, -sp, 0.0, sp, cp);
                float3 rd = R * float3(0.0, 0.0, -1.0), ro = R * float3(m - piv.xy, 0.0) + piv;
                float t = -sqrt(rad * rad - r2), md = 1e3, mt = t;
                for (int i = 0; i < 32; i++) {
                    float d = map(ro + rd * t);
                    if (d < md) { md = d; mt = t; }
                    if (d < 0.02 || t > rad) break;
                    t += d * 0.9;
                }
                float px = 1.0 / (uW * s), ow = 0.13 / s;
                float ia = 1.0 - smoothstep(0.0, px, md - ow);
                if (ia <= 0.0) return float4(0.0);
                float a = 1.0 - smoothstep(0.0, px, md - 0.03);
                float4 c = float4(0.03, 0.025, 0.035, 1.0) * ia * 0.95;
                if (a <= 0.0) return c;
                float3 p = ro + rd * mt;
                float2 e = float2(0.08, -0.08);
                float3 n = normalize(e.xyy * map(p + e.xyy) + e.yyx * map(p + e.yyx) + e.yxy * map(p + e.yxy) + e.xxx * map(p + e.xxx));
                float3 w = n * R;
                float3 key = normalize(float3(ls * 0.75, 0.62));
                float4 mt4 = enMat(p);
                float3 alb = mt4.rgb * mt4.rgb;
                float ao = clamp(0.3 + 0.7 * map(p + n * 1.2) / 1.2, 0.0, 1.0) * (0.75 + 0.25 * smoothstep(2.0, 9.0, p.y));
                float nl = dot(w, key), dif = clamp(nl, 0.0, 1.0);
                float3 col = alb * (float3(2.4, 2.25, 2.0) * dif + float3(0.45, 0.52, 0.7) * (0.55 + 0.45 * dot(w, float3(ls, 0.0))) * ao);
                col += alb * float3(0.9, 0.5, 0.4) * clamp(nl * 0.5 + 0.5, 0.0, 1.0) * (1.0 - dif) * 0.35;
                float3 hv = normalize(key + float3(0.0, 0.0, 1.0));
                col += mt4.a * pow(clamp(dot(w, hv), 0.0, 1.0), 40.0) * 2.0;
                float fr = pow(1.0 - clamp(w.z, 0.0, 1.0), 3.0);
                float3 rf = reflect(float3(0.0, 0.0, -1.0), w);
                col += mt4.a * mt4.a * (0.08 + 0.9 * fr) * mix(float3(0.25, 0.22, 0.2), float3(0.9, 0.95, 1.05), clamp(dot(rf.xy, ls) * 0.8 + 0.5, 0.0, 1.0)) * ao;
                col += float3(0.6, 0.7, 0.9) * fr * 0.35 * ao;
                col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);
                return over(c, sqrt(clamp(col, 0.0, 1.0)), a);
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                float L = max(length(p), 1e-3);
                float2 rd = p / L, tg = float2(-rd.y, rd.x);
                float2 lsc = normalize(float2(-0.5, -0.8));
                float3 key = normalize(float3(lsc, 0.85));
                float3 hv = normalize(key + float3(0.0, 0.0, 1.0));
                // Scarlet cloth tube with gold cord at both edges and enamelled Tudor roses.
                c = over(c, float3(0.03, 0.025, 0.035), fill(abs(v) - 0.66) * 0.9);
                if (abs(v) < 0.7) {
                    float u = clamp(v / 0.5, -1.0, 1.0);
                    float3 N = float3(rd * u * 0.9, sqrt(max(1.0 - 0.81 * u * u, 0.0)));
                    float along = turns(p) * ringLen();
                    float3 base = float3(0.62, 0.05, 0.08) * (0.92 + 0.08 * sin(along * 9.0 + v * 9.0));
                    float gl = 0.12;
                    float cu = (abs(v) - 0.41) / 0.1;
                    if (abs(cu) < 1.0) {
                        float tw = fract(along * 2.2 + v * 4.0 * sign(v));
                        float cs = cu * 0.8 + (tw - 0.5) * 0.6;
                        N = normalize(N + float3(rd * sign(v) * cs, 0.0) + float3(tg * (tw - 0.5) * 0.8, 0.0));
                        base = float3(0.86, 0.66, 0.26) * (0.75 + 0.25 * smoothstep(0.0, 0.3, min(tw, 1.0 - tw)));
                        gl = 0.9;
                    }
                    float id;
                    float2 g = cells(p, fit(3.0), 0.0, id);
                    float r = length(g), ang = atan(g.y, g.x);
                    float pet = r - 0.27 * (0.84 + 0.16 * cos(ang * 5.0));
                    if (pet < 0.04) {
                        float inn = r - 0.16 * (0.82 + 0.18 * cos(ang * 5.0 + PI));
                        float2 dn = g / max(r, 1e-3) * clamp(r / 0.3, 0.0, 1.0) * 0.85;
                        N = normalize(float3(tg * dn.x + rd * dn.y, 0.6));
                        base = pet > 0.0 ? float3(0.08, 0.05, 0.05) : inn < 0.0 ? float3(0.97, 0.94, 0.88) : float3(0.85, 0.1, 0.14);
                        if (r < 0.06) base = float3(0.95, 0.75, 0.25);
                        gl = 0.5;
                    }
                    float dif = clamp(dot(N, key), 0.0, 1.0);
                    float3 lc = base * base * (0.3 + 1.9 * dif) + gl * pow(clamp(dot(N, hv), 0.0, 1.0), 26.0) * 1.2;
                    lc = lc * (2.2 * lc + 0.05) / (lc * (2.1 * lc + 0.62) + 0.14);
                    c = over(c, sqrt(clamp(lc, 0.0, 1.0)), band(p));
                }
                // The rider and his shadow on the band.
                float a = uT / 24.0;
                float2 q = at(p, a);
                q.y = -q.y;
                if (abs(q.x) < 2.4 && q.y > -1.3 && q.y < 2.6) {
                    float gA = a * TAU;
                    float2 tq = float2(cos(gA), sin(gA)), nq = float2(sin(gA), -cos(gA));
                    float2 ls = float2(dot(lsc, tq), -dot(lsc, nq));
                    c = over(c, float3(0.0), 0.45 * exp(-(q.x - 0.25) * (q.x - 0.25) / 1.21 - (q.y + 0.95) * (q.y + 0.95) / 0.05));
                    float4 h = enHero(q, ls);
                    c = h + c * (1.0 - h.a);
                }
                return c;
            }
            """;

    // England: a palace forecourt on a soft grey day. Pale stone front with a columned centre,
    // black railings with gilded tips, a sentry box with its guard; once a loop a mounted guard
    // rides slowly past behind the railings.
    static final String CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.62, 0.7, 0.8), float3(0.86, 0.86, 0.84), smoothstep(0.0, 0.75, y));
                float cl = fbm(float2(x * 2.0 + sin(t * TAU / 120.0) * 0.4, uv.y * 3.0));
                c = mix(c, float3(0.93, 0.93, 0.92), smoothstep(0.5, 0.8, cl) * (1.0 - y) * 0.6);
                // Palace front: long stone block, rows of windows, a columned centre, balustrade.
                float top = H * 0.7;
                float pf = max(top - uv.y, -1.0);
                float cx = abs(x - 0.5);
                float centre = max(cx - 0.14, top - 0.03 - uv.y);
                float ped = max(cx * 0.35 + top - 0.06 - uv.y, cx - 0.12);
                float bld = min(pf, min(centre, ped));
                c = mix(c, float3(0.82, 0.8, 0.74), fillp(bld, 1.5));
                c = mix(c, float3(0.72, 0.7, 0.65), fillp(abs(uv.y - top - 0.008) - 0.003, 1.0) * step(top, uv.y));
                float2 wv = float2(fract(x / 0.034) - 0.5, fract((uv.y - top) / 0.05) - 0.5);
                float win = step(abs(wv.x), 0.2) * step(abs(wv.y), 0.26) * step(top + 0.025, uv.y);
                c = mix(c, float3(0.52, 0.54, 0.58), win * step(0.15, cx) * 0.8);
                float colm = step(abs(fract(x / 0.02) - 0.5), 0.22) * step(cx, 0.12) * step(top + 0.005, uv.y);
                c = mix(c, float3(0.64, 0.62, 0.58), colm * 0.7);
                // Forecourt.
                float fy = H * 0.86;
                c = mix(c, float3(0.78, 0.74, 0.66), step(fy, uv.y));
                // Mounted guard riding past once a loop, behind the railings.
                float k = fract(t / 120.0);
                float2 hq = float2(x - (-0.2 + k * 1.4), fy + 0.005 - uv.y);
                float gait = sin(t * TAU / 1.5);
                float horse = sdEllipse(hq - float2(0.0, 0.06), float2(0.045, 0.022));
                horse = min(horse, sdSeg(hq, float2(0.035, 0.07), float2(0.055, 0.1)) - 0.009);
                horse = min(horse, sdEllipse(hq - float2(0.064, 0.098), float2(0.016, 0.008)));
                horse = min(horse, sdSeg(hq, float2(0.03, 0.05), float2(0.03 + 0.008 * gait, 0.0)) - 0.004);
                horse = min(horse, sdSeg(hq, float2(-0.03, 0.05), float2(-0.03 - 0.008 * gait, 0.0)) - 0.004);
                horse = min(horse, sdSeg(hq, float2(-0.045, 0.07), float2(-0.058, 0.04)) - 0.004);
                c = mix(c, float3(0.16, 0.12, 0.1), fillp(horse, 1.5));
                float rider = sdBox(hq - float2(0.0, 0.098), float2(0.01, 0.018)) - 0.003;
                c = mix(c, float3(0.75, 0.12, 0.12), fillp(rider, 1.2));
                c = mix(c, float3(0.85, 0.85, 0.82), fillp(sdCircle(hq - float2(0.0, 0.124), 0.008), 1.2));
                // Railings with gilded spear tips, stone piers every so often.
                float ry = H * 0.8;
                float bx = abs(fract(x / 0.018) - 0.5) * 0.018;
                float bar = max(bx - 0.0018, abs(uv.y - (ry + fy) * 0.5) - (fy - ry) * 0.5);
                c = mix(c, float3(0.1, 0.1, 0.12), fillp(bar, 1.0));
                float tip = max(bx * 1.6 + (ry - uv.y) * 0.6 - 0.002, uv.y - ry - 0.004);
                tip = max(tip, ry - 0.012 - uv.y);
                c = mix(c, float3(0.86, 0.68, 0.28), fillp(tip, 1.0));
                c = mix(c, float3(0.1, 0.1, 0.12), fillp(min(abs(uv.y - ry - 0.012), abs(uv.y - fy + 0.012)) - 0.002, 1.0));
                float px = abs(fract(x / 0.33 + 0.5) - 0.5) * 0.33;
                float pier = max(px - 0.018, ry - 0.03 - uv.y);
                c = mix(c, float3(0.8, 0.77, 0.7), fillp(max(pier, uv.y - fy), 1.5));
                c = mix(c, float3(0.86, 0.68, 0.28), fillp(sdCircle(float2(px, uv.y - ry + 0.042), 0.01), 1.2));
                // Sentry box with its guard.
                float2 sb = float2(x - 0.12, H * 0.95 - uv.y);
                float box = min(sdBox(sb - float2(0.0, 0.06), float2(0.028, 0.06)), max(abs(sb.x) * 0.5 + sb.y - 0.135, 0.12 - sb.y));
                c = mix(c, float3(0.2, 0.2, 0.24), fillp(box, 1.5));
                c = mix(c, float3(0.12, 0.12, 0.14), fillp(sdBox(sb - float2(0.0, 0.055), float2(0.02, 0.05)), 1.0));
                c = mix(c, float3(0.82, 0.14, 0.14), fillp(sdBox(sb - float2(0.0, 0.05), float2(0.009, 0.016)), 1.0));
                c = mix(c, float3(0.08, 0.08, 0.1), fillp(min(sdEllipse(sb - float2(0.0, 0.085), float2(0.01, 0.016)), sdBox(sb - float2(0.0, 0.018), float2(0.007, 0.016))), 1.0));
                return c;
            }
            """;

    // England: navy and gold band, one Queen's Guard in a red tunic and a tall black bearskin.
    static final String SMALL = """
            // Shade a flat part like a rounded solid: o = offset from the part's centre / its size.
            float3 enLit(float3 c, float2 o, float2 ls) {
                float l = clamp(dot(o, ls), -1.0, 1.0);
                float sp = exp(-dot(o - ls * 0.45, o - ls * 0.45) * 14.0);
                return c * (0.78 + 0.42 * l) + sp * 0.35;
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.74, 0.07, 0.1), float3(0.72, 0.54, 0.2), fit(4.0));
                float k = 2.7, a = uT / 24.0;
                float2 q = sAt(p, a, k);
                if (abs(q.x) > 0.8 || q.y < -0.6 || q.y > 1.3) return c;
                float g = a * TAU;
                float2 lsc = normalize(float2(-0.5, -0.8));
                float2 ls = float2(dot(lsc, float2(cos(g), sin(g))), -dot(lsc, float2(sin(g), -cos(g))));
                q.y -= 0.03 * abs(sin(uT * TAU / 1.5));
                float tunic = sdBox(q - float2(0.0, 0.04), float2(0.3, 0.16)) - 0.1;
                float head = sdCircle(q - float2(0.0, 0.4), 0.15);
                float cap = sdEllipse(q - float2(0.0, 0.82), float2(0.23, 0.33));
                c = sInk(c, min(min(tunic, head), cap), k);
                c = sCol(c, tunic, k, enLit(float3(0.82, 0.08, 0.11), (q - float2(0.0, 0.06)) / 0.4, ls));
                c = sCol(c, max(tunic, abs(q.y + 0.07) - 0.05), k, enLit(float3(0.97, 0.96, 0.93), float2(q.x / 0.4, 0.0), ls));
                c = sCol(c, max(tunic, abs(q.y - 0.27) - 0.04), k, float3(0.1, 0.12, 0.3));
                c = sCol(c, head, k, enLit(float3(0.95, 0.76, 0.62), (q - float2(0.0, 0.4)) / 0.15, ls));
                float2 cq = (q - float2(0.0, 0.82)) / float2(0.23, 0.33);
                float fur = 0.9 + 0.1 * sin(q.x * 70.0 + q.y * 40.0);
                c = sCol(c, cap, k, enLit(float3(0.11, 0.1, 0.12) * fur, cq, ls));
                c = sCol(c, max(abs(length(q - float2(0.0, 0.43)) - 0.15) - 0.022, q.y - 0.36), k, float3(0.95, 0.75, 0.3));
                return c;
            }
            """;
}
