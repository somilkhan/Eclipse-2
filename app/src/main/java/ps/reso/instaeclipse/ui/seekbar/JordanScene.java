package ps.reso.instaeclipse.ui.seekbar;

/**
 * Jordan: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/jordan.md
 */
final class JordanScene {

    private JordanScene() {}

    // Jordan: Al-Khazneh, Petra's Treasury, carved into a cliff where the rose sandstone band swells at
    // 12 o'clock (raymarched, real shadows), the band a rounded moulding with swirling strata, and a
    // small camel in a shemagh saddle cloth walking a lap behind the cliff.
    static final String RING = """
            float jorBox(float3 p, float3 b) { float3 q = abs(p) - b; return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0); }
            float jorTri(float2 p, float hw, float h) { float2 q = float2(abs(p.x), p.y); return max(dot(q - float2(0.0, h), normalize(float2(h, hw))), -q.y); }
            // The facade, 10 units tall, base at y = 0, cliff face at z = 0, recess back wall at z = -1.4.
            float jorMap(float3 p) {
                float ax = abs(p.x);
                float rock = max(p.z, -max(sdBox(p.xy - float2(0.0, 5.3), float2(3.45, 5.6)), -p.z - 1.4));
                float d = jorBox(p - float3(0.0, 0.18, -1.0), float3(3.35, 0.18, 0.45));
                // Lower storey: six columns with blocked capitals, entablature, the central pediment.
                float cx = 0.55 + 1.1 * clamp(floor(ax / 1.1), 0.0, 2.0);
                float3 c = float3(ax - cx, p.y, p.z + 0.62);
                d = min(d, max(length(c.xz) - 0.21, abs(p.y - 2.0) - 1.65));
                d = min(d, jorBox(c - float3(0.0, 3.72, 0.0), float3(0.28, 0.14, 0.28)));
                d = min(d, jorBox(p - float3(0.0, 4.12, -0.9), float3(3.35, 0.26, 0.55)));
                d = min(d, max(jorTri(p.xy - float2(0.0, 4.38), 2.25, 0.95), abs(p.z + 0.95) - 0.5));
                d = min(d, jorBox(p - float3(0.0, 5.1, -1.15), float3(3.35, 0.3, 0.27)));
                // Upper storey: tholos with cone and urn, side pavilions with half pediments.
                float r = length(float2(p.x, p.z + 0.8));
                d = min(d, max(r - 0.78, abs(p.y - 6.65) - 1.25));
                d = min(d, max(r - 0.92, abs(p.y - 8.0) - 0.13));
                d = min(d, max(r - 0.92 * clamp((9.05 - p.y) / 0.92, 0.0, 1.0), abs(p.y - 8.6) - 0.46) * 0.7);
                d = min(d, sdEllipse(float2(r, p.y - 9.48), float2(0.3, 0.38)));
                float px = ax < 2.4 ? 1.78 : 3.02;
                d = min(d, max(length(float2(ax - px, p.z + 0.85)) - 0.16, abs(p.y - 6.65) - 1.25));
                d = min(d, jorBox(p - float3(0.0, 8.05, -0.95), float3(3.35, 0.16, 0.42)) + step(ax, 1.45) * 9.0);
                d = min(d, max(max(jorTri(p.xy - float2(0.0, 8.2), 3.4, 1.45), abs(p.z + 1.0) - 0.42), 1.5 - ax));
                return min(rock, d);
            }
            float4 jorHero(float2 q) {
                // q: strokes, x right, y outwards (up at 12 o'clock); the cliff block.
                float top = 0.95 - 0.35 * abs(q.x) * abs(q.x) + 0.18 * (vnoise(float2(q.x * 3.0, 2.0)) - 0.5);
                float blk = max(sdBox(q - float2(0.0, -0.65), float2(1.45, 1.6)) - 0.1, q.y - top);
                float R = uR / uW;
                float bd = abs(length(float2(q.x, q.y + R)) - R) - 0.5;
                float sm = smin(blk, bd, 0.45);
                if (sm > 0.4 || abs(q.x) > 2.6) return float4(0.0);
                float keep = 1.0 - smoothstep(-0.05, 0.2, blk) * fill(bd);
                float4 c = over(float4(0.0), float3(0.09, 0.03, 0.03), fill(sm - 0.12) * 0.92 * keep);
                float a = fill(sm) * keep;
                if (a <= 0.0) return c;
                float S = 0.315;
                float2 u = (q - float2(0.0, -2.12)) / S;
                float yaw = 0.32;
                float3 ro = float3(u, 4.0), rd = float3(0.0, 0.0, -1.0);
                ro.xz = rot(ro.xz, yaw); rd.xz = rot(rd.xz, yaw);
                float t = 0.0;
                for (int i = 0; i < 32; i++) {
                    float d = jorMap(ro + rd * t);
                    if (d < 0.01 || t > 8.0) break;
                    t += d;
                }
                float3 pp = ro + rd * t;
                float2 e = float2(0.03, -0.03);
                float3 n = normalize(e.xyy * jorMap(pp + e.xyy) + e.yyx * jorMap(pp + e.yyx) + e.yxy * jorMap(pp + e.yxy) + e.xxx * jorMap(pp + e.xxx));
                float sw = sin(uT * TAU / 24.0);
                float3 L = normalize(float3(-0.55 + 0.3 * sw, 0.7, 0.55));
                L.xz = rot(L.xz, yaw);
                float sh = 1.0, st = 0.08;
                for (int i = 0; i < 7; i++) { float h = jorMap(pp + n * 0.02 + L * st); sh = min(sh, 6.0 * h / st); st += clamp(h, 0.15, 0.8); }
                sh = clamp(sh, 0.0, 1.0);
                float ao = clamp(0.45 + 0.55 * jorMap(pp + n * 0.5) / 0.5, 0.0, 1.0);
                ao *= smoothstep(-1.5, -0.3, pp.z) * 0.7 + 0.3;
                // Rose sandstone with its strata; the facade itself a smoother, paler cut.
                float sb = sin(pp.y * 2.3 + 1.6 * vnoise(pp.xy * 0.7 + 3.0));
                float3 alb = mix(float3(0.7, 0.34, 0.29), float3(0.84, 0.52, 0.42), 0.5 + 0.5 * sb);
                alb = mix(alb, float3(0.48, 0.22, 0.24), smoothstep(0.75, 1.0, -sb) * 0.6);
                if (pp.z < -0.05) alb = float3(0.93, 0.63, 0.52);
                if (abs(pp.x) < 0.5 && pp.y < 3.1 && pp.z < -1.3) alb *= 0.35;
                float dif = max(dot(n, L), 0.0) * sh;
                float3 h = normalize(L - rd);
                float3 col = alb * alb * (float3(2.6, 2.1, 1.65) * dif + float3(0.42, 0.33, 0.4) * (0.5 + 0.5 * n.y) * ao)
                        + float3(1.0, 0.85, 0.7) * pow(max(dot(n, h), 0.0), 30.0) * 0.35 * sh;
                col += alb * float3(0.35, 0.12, 0.08) * pow(1.0 - max(-dot(n, rd), 0.0), 3.0) * ao;
                col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);
                return over(c, sqrt(clamp(col, 0.0, 1.0)), a);
            }
            float4 jorCamel(float4 c, float2 q) {
                // q: x forward, y up (towards the avatar), strokes; feet on the band's inner edge.
                float s = sin(uT * TAU * 2.0);
                float d = smin(sdEllipse(q - float2(-0.05, 1.05), float2(0.74, 0.3)), sdEllipse(q - float2(-0.14, 1.3), float2(0.4, 0.34)), 0.15);
                d = smin(d, min(sdSeg(q, float2(0.55, 1.08), float2(0.9, 1.6)) - 0.14, sdEllipse(q - float2(1.06, 1.64), float2(0.26, 0.13))), 0.1);
                d = min(d, min(min(sdSeg(q, float2(0.45, 1.0), float2(0.45 + 0.16 * s, 0.52)), sdSeg(q, float2(-0.5, 1.0), float2(-0.5 - 0.16 * s, 0.52))),
                        min(sdSeg(q, float2(0.3, 1.0), float2(0.3 - 0.16 * s, 0.52)), sdSeg(q, float2(-0.62, 1.0), float2(-0.62 + 0.16 * s, 0.52)))) - 0.08);
                c = over(c, float3(0.12, 0.05, 0.03), fill(d - 0.13) * 0.9);
                float3 fur = mix(float3(0.5, 0.3, 0.16), float3(0.9, 0.68, 0.42), clamp(q.y - 0.75, 0.0, 1.0));
                c = over(c, fur, fill(d));
                float2 sb = q - float2(-0.12, 1.14);
                float chk = abs(step(0.5, fract(sb.x * 3.0)) - step(0.5, fract(sb.y * 3.0 + 0.25)));
                c = over(c, mix(float3(0.98, 0.95, 0.9), float3(0.78, 0.1, 0.12), chk) * (0.85 + 0.3 * clamp(sb.y * 3.0 + 0.5, 0.0, 1.0)), fill(sdBox(sb, float2(0.26, 0.17))));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p);
                if (v < -2.3 || v > 1.2) return float4(0.0);
                float4 c = float4(0.0);
                // The band: a rounded sandstone moulding, lit from the top left.
                float2 rh = p / max(length(p), 1.0);
                float s = clamp(v * 2.0, -1.0, 1.0) * 0.9;
                float3 n = float3(rh * s, sqrt(1.0 - s * s));
                float3 L = normalize(float3(-0.5, -0.65, 0.6));
                float dif = max(dot(n, L), 0.0);
                float2 w = p / uW;
                float sb = sin(v * 3.2 + 2.4 * vnoise(w * 0.45) + 1.2 * vnoise(w * 1.3 + 4.0));
                float3 alb = mix(float3(0.75, 0.38, 0.31), float3(0.9, 0.62, 0.48), 0.5 + 0.5 * sb);
                alb = mix(alb, float3(0.93, 0.8, 0.62), smoothstep(0.8, 1.0, sb) * 0.7);
                alb = mix(alb, float3(0.45, 0.2, 0.23), smoothstep(0.7, 1.0, -sb) * 0.7);
                float3 col = alb * (0.38 + 0.8 * dif) + float3(1.0, 0.88, 0.75) * pow(max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.3;
                c = over(c, float3(0.12, 0.04, 0.04), fill(abs(v) - 0.66) * 0.9);
                c = over(c, col, band(p));
                // The camel walks a lap in 24 s and passes behind the cliff.
                float2 q = at(p, uT / 24.0 + 0.5);
                q.y = -q.y;
                c = jorCamel(c, (q - float2(0.0, 0.5)) / 0.95 + float2(0.0, 0.5));
                c = over(c, float3(0.0), 0.0);
                float2 h = at(p, 0.0);
                float4 hero = jorHero(h);
                return hero + c * (1.0 - hero.a);
            }
            """;

    // Jordan: Wadi Rum at sunset. Flat-topped red mesas, two dune ridges with sand blowing off
    // their crests, the Treasury carved into a rose cliff at the right, and once a loop a small
    // caravan walks the far ridge.
    static final String CHAT = """
            float3 jorTreasury(float3 c, float2 q) {
                // q: facade base centre, y up, width units.
                float3 lit = float3(0.93, 0.62, 0.5), dk = float3(0.45, 0.18, 0.16);
                c = mix(c, dk, fillp(sdBox(q - float2(0.0, 0.11), float2(0.075, 0.115)), 2.0) * 0.7);
                float lower = sdBox(q - float2(0.0, 0.04), float2(0.062, 0.04));
                float ped = max(sdBox(q - float2(0.0, 0.092), float2(0.05, 0.014)), (q.y - 0.08) * 0.9 + abs(q.x) * 0.5 - 0.026);
                float side = sdBox(float2(abs(q.x) - 0.048, q.y - 0.145), float2(0.016, 0.035));
                float thol = sdBox(q - float2(0.0, 0.145), float2(0.02, 0.035));
                float roof = max(abs(q.x) * 1.4 + (q.y - 0.2), -(q.y - 0.18));
                float f = min(min(lower, ped), min(min(side, thol), roof));
                c = mix(c, lit, fillp(f, 1.5));
                float col = abs(fract((q.x + 0.062) / 0.0207) - 0.5) * 0.0207;
                c = mix(c, dk * 1.2, fillp(col - 0.0025, 1.0) * fillp(lower, 1.0) * step(q.y, 0.07) * 0.8);
                c = mix(c, dk, fillp(sdBox(q - float2(0.0, 0.03), float2(0.009, 0.03)), 1.0) * 0.8);
                return c;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.36, 0.4, 0.52), float3(0.96, 0.66, 0.46), smoothstep(0.05, 0.72, y));
                // The low sun, breathing a little.
                float2 sp = float2(0.3, H * 0.69);
                float sd = length(uv - sp);
                c += float3(0.3, 0.16, 0.06) * exp(-sd * 5.0) * (0.85 + 0.15 * sin(t * TAU / 30.0));
                c = mix(c, float3(1.0, 0.88, 0.66), fillp(sd - 0.06, 3.0) * 0.9);
                // Mesas: flat tops, steep sides.
                float r = vnoise(float2(x * 40.0, 0.5)) * 0.008;
                float m = H * 0.73 - 0.1 * smoothstep(0.02, 0.07, x) * (1.0 - smoothstep(0.36, 0.42, x))
                        - 0.06 * smoothstep(0.52, 0.56, x) * (1.0 - smoothstep(0.7, 0.75, x)) - r;
                c = mix(c, mix(float3(0.62, 0.32, 0.3), float3(0.78, 0.42, 0.34), smoothstep(m, m + 0.12, uv.y)), fillp(m - uv.y, 2.0));
                // Far dune ridge and the caravan on it.
                float d1 = H * 0.79 + 0.025 * sin(x * 6.0 + 1.0) + 0.012 * sin(x * 13.0);
                float3 sand1 = float3(0.86, 0.5, 0.34);
                c = mix(c, sand1, fillp(d1 - uv.y, 2.0));
                float k = fract(t / 120.0);
                for (int i = 0; i < 3; i++) {
                    float cx = -0.15 + k * 1.3 - float(i) * 0.035;
                    float gy = H * 0.79 + 0.025 * sin(cx * 6.0 + 1.0) + 0.012 * sin(cx * 13.0);
                    float2 q = uv - float2(cx, gy);
                    float cam = min(sdEllipse(q - float2(0.0, -0.012), float2(0.011, 0.006)), sdSeg(q, float2(0.008, -0.013), float2(0.014, -0.02)) - 0.002);
                    cam = min(cam, abs(q.x) < 0.009 ? max(q.y - 0.0, -q.y - 0.012) * 1.0 + 0.0 * q.x : 1.0);
                    cam = min(cam, sdBox(float2(abs(abs(q.x) - 0.006), q.y + 0.004), float2(0.0012, 0.005)));
                    c = mix(c, float3(0.38, 0.17, 0.14), fillp(cam, 1.2) * 0.8);
                }
                // Near dune with a lit face and a shadow face, sand streaming off the crest.
                float d2 = H * 0.88 + 0.035 * sin(x * 4.0 - 2.0) + 0.015 * sin(x * 9.0 + 1.0);
                float slope = cos(x * 4.0 - 2.0) * 0.14 + cos(x * 9.0 + 1.0) * 0.135;
                float3 sand2 = mix(float3(0.95, 0.62, 0.4), float3(0.72, 0.36, 0.26), smoothstep(-0.05, 0.1, slope));
                c = mix(c, sand2, fillp(d2 - uv.y, 2.0));
                float drift = fbm(float2(x * 3.0 + sin(t * TAU / 120.0) * 2.0, (uv.y - d2) * 60.0));
                c = mix(c, float3(1.0, 0.8, 0.6), smoothstep(0.55, 0.8, drift) * fillp(abs(uv.y - d2 + 0.012) - 0.014, 10.0) * 0.35);
                // Rose cliff with the Treasury.
                float cl = 0.8 + 0.015 * sin(uv.y * 14.0) + 0.01 * vnoise(float2(0.5, uv.y * 30.0)) - 0.12 * smoothstep(H * 0.6, H * 0.56, uv.y) * 0.0;
                float top = H * 0.6 + (x - 0.8) * 0.25;
                float cliff = max(cl - x, top - uv.y);
                float3 rock = mix(float3(0.7, 0.32, 0.28), float3(0.82, 0.46, 0.38), 0.5 + 0.5 * sin(uv.y * 40.0 + sin(x * 20.0) * 2.0));
                c = mix(c, rock, fillp(cliff, 2.0));
                c = jorTreasury(c, float2(uv.x - 0.905, H * 0.9 - uv.y));
                return c;
            }
            """;

    // Jordan, small: the Treasury as a bold sticker standing on the two-tone rose band at 6 o'clock
    // (so it stands upright over the photo's edge); a warm glint slides across it in 24 s.
    static final String SMALL = """
            float jorSTri(float2 p, float hw, float h) { float2 q = float2(abs(p.x), p.y); return max(dot(q - float2(0.0, h), normalize(float2(h, hw))), -q.y); }
            float4 jorSLit(float4 c, float d, float k, float2 q, float3 col, float g) {
                // Flat part lit by a key from the top left, and a warm glint sliding across.
                float l = clamp(0.45 - 0.09 * q.x + 0.05 * (q.y - 5.0), 0.0, 1.0);
                float3 lc = col * (0.66 + 0.5 * l) + float3(0.4, 0.26, 0.16) * exp(-(q.x - g) * (q.x - g) * 0.5) * 0.55;
                return sCol(c, d, k, lc);
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.86, 0.5, 0.4), float3(0.7, 0.34, 0.29), fit(3.0));
                float k = 0.4;
                float2 q = sAt(p, 0.5, k) + float2(0.0, 1.5);
                if (abs(q.x) > 5.0 || q.y < -1.5 || q.y > 11.5) return c;
                float g = mix(-6.0, 6.0, smoothstep(0.0, 1.0, fract(uT / 24.0) * 3.0 - 1.0));
                float ax = abs(q.x);
                // Lower storey with its pediment; the upper storey's pavilions with half pediments
                // rising to the tholos; the tholos with its cone and urn.
                float low = sdBox(q - float2(0.0, 2.1), float2(3.3, 2.1));
                low = min(low, jorSTri(q - float2(0.0, 4.15), 2.35, 1.0));
                float pav = sdBox(float2(ax - 2.45, q.y - 6.75), float2(0.85, 1.25));
                pav = min(pav, max(jorSTri(q - float2(0.0, 8.0), 3.4, 1.55), 1.6 - ax));
                float tho = sdBox(q - float2(0.0, 6.75), float2(0.85, 1.3));
                tho = min(tho, jorSTri(q - float2(0.0, 8.05), 1.0, 1.0));
                tho = min(tho, sdEllipse(q - float2(0.0, 9.45), float2(0.42, 0.5)));
                float3 st = float3(0.96, 0.66, 0.54);
                c = sInk(c, low, k);
                c = jorSLit(c, low, k, q, st, g);
                c = sInk(c, min(pav, tho), k);
                c = jorSLit(c, pav, k, q, st * 0.88, g);
                c = jorSLit(c, tho, k, q, st, g);
                // The doorway and the columns' shadow lines, the only details kept.
                float col = abs(fract(q.x / 1.1) - 0.5) * 1.1;
                c = over(c, float3(0.55, 0.24, 0.21), fill((max(col - 0.13, abs(q.y - 2.0) - 1.65)) * k) * 0.85);
                c = over(c, float3(0.3, 0.09, 0.08), fill(sdBox(q - float2(0.0, 1.3), float2(0.45, 1.3)) * k));
                // One specular highlight on the urn.
                c = over(c, float3(1.0, 0.95, 0.85), fill((length(q - float2(-0.14, 9.6)) - 0.14) * k) * 0.9);
                return c;
            }
            """;
}
