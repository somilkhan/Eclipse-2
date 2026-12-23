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
            // The goo field in strokes: a wobbling band, drops that swell, stretch towards the photo and fall
            // off, and the blob riding round (12 s lap, squashing). One field, so the lighting melts through
            // every join like real goo.
            float ozF(float2 p) {
                float v = rv(p), a = turns(p);
                float wob = 0.07 * sin((a * fit(5.0) - uT / 4.0) * TAU);
                float d = abs(v - wob) - 0.5;
                float id;
                float2 q = cells(p, fit(4.0), uT / 24.0, id);
                float on = step(0.4, hash(id * 4.13 + 0.3));
                float per = hash(id * 2.71) < 0.5 ? 3.0 : 4.0;
                float ph = fract(uT / per + hash(id * 1.37 + 2.0));
                float grow = ph < 0.7 ? smoothstep(0.0, 0.7, ph) : 1.0 - smoothstep(0.7, 0.86, ph);
                float by = -0.45 - 1.0 * grow, br = 0.24 + 0.14 * grow;
                float drip = smin(sdSeg(q, float2(0.0, -0.3), float2(0.0, by)) - (0.2 - 0.09 * grow), sdCircle(q - float2(0.0, by), br), 0.25);
                d = on > 0.5 ? smin(d, drip, 0.3) : d;
                float fall = clamp((ph - 0.72) / 0.28, 0.0, 1.0);
                float drop = (on > 0.5 && ph > 0.72) ? sdCircle(q - float2(0.0, -1.45 - fall * 0.35), 0.32 * (1.0 - fall * 0.6)) : 9.0;
                float2 b = at(p, uT / 12.0);
                b.y = -b.y;
                float sq = 0.08 * sin(uT * TAU / 1.5);
                d = smin(d, sdEllipse(b - float2(0.0, 0.75 + sq), float2(1.45 - sq, 1.15 + sq)), 0.35);
                return min(d, drop);
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p);
                if (v < -2.5 || v > 1.3) return float4(0.0);
                float d = ozF(p);
                // Soft shadow the goo throws down and right, away from the key light at the top left.
                float ds = ozF(p - float2(0.35, 0.5) * uW);
                if (min(d, ds) > 0.5) return float4(0.0);
                float4 c = float4(0.0);
                c = over(c, float3(0.0), clamp(0.5 - ds * 1.6, 0.0, 1.0) * 0.28 * step(0.0, d));
                // Outline: dark on light screens, a cool grey rim on dark ones so the black reads.
                float dark = uDark > 0.5 ? 1.0 : 0.0;
                c = over(c, mix(float3(0.0), float3(0.42, 0.42, 0.52), dark), fill(d - 0.12) * mix(0.65, 0.75, dark));
                // Normal from the field: the slope of the goo at its edge rolls over to face us inside.
                float2 g = float2(ozF(p + float2(1.0, 0.0)) - d, ozF(p + float2(0.0, 1.0)) - d);
                g = g / max(length(g), 0.0001);
                float u = 1.0 - clamp(-d / 0.55, 0.0, 1.0);
                float3 n = normalize(float3(g * u, sqrt(max(1.0 - u * u, 0.0)) + 0.02));
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float dif = max(dot(n, Lk), 0.0);
                float3 h = normalize(Lk + float3(0.0, 0.0, 1.0));
                float nh = max(dot(n, h), 0.0);
                float fr = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.5);
                // Black goo: almost no colour of its own, it is all reflection: a cool sky above, a violet
                // sheen sliding slowly along it, a sharp white key highlight and a grey rim from behind.
                float3 g0 = float3(0.022, 0.02, 0.03) * (0.6 + 0.9 * dif);
                float3 sky = mix(float3(0.06, 0.04, 0.1), float3(0.45, 0.5, 0.66), clamp(0.5 - n.y * 0.6, 0.0, 1.0));
                g0 += sky * fr * 0.55;
                float sh = smoothstep(0.55, 1.0, sin((a * fit(9.0) - uT / 6.0) * TAU + v * 1.5));
                g0 += float3(0.16, 0.08, 0.26) * (sh * 0.7 + 0.25) * fr;
                g0 += float3(0.82, 0.86, 0.96) * (pow(nh, 70.0) * 1.3 + pow(nh, 12.0) * 0.12);
                float bk = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.0) * max(dot(n.xy, float2(0.6, 0.8)), 0.0);
                g0 += float3(0.42, 0.42, 0.52) * bk * mix(0.25, 0.7, dark);
                c = over(c, clamp(g0, 0.0, 1.0), fill(d));
                // Eyes and a little white grin on the blob, lit like glossy beads.
                float pos = uT / 12.0;
                float2 b = at(p, pos);
                if (abs(b.x) < 2.0) {
                    b.y = -b.y;
                    float gg = pos * TAU;
                    float2 tg = float2(cos(gg), sin(gg)), nr = float2(sin(gg), -cos(gg)), Ls = normalize(float2(-0.55, -0.83));
                    float2 Lb = float2(dot(Ls, tg), -dot(Ls, nr));
                    float sq = 0.08 * sin(uT * TAU / 1.5);
                    float blink = step(0.04, abs(fract(uT / 4.0) - 0.5));
                    for (int i = 0; i < 2; i++) {
                        float2 e = b - float2(-0.3 + 0.8 * float(i), 0.62 + sq);
                        float2 er = float2(0.27, 0.31 * blink + 0.03);
                        float2 en = e / er;
                        float sh2 = clamp(0.8 + 0.3 * dot(en, Lb), 0.0, 1.0);
                        c = over(c, float3(0.97, 0.95, 0.86) * sh2, fill(sdEllipse(e, er)));
                        c = over(c, float3(0.02), fill(sdCircle(e - float2(0.08, 0.06), 0.14)) * blink);
                        c = over(c, float3(1.0), fill(sdCircle(e - Lb * 0.12, 0.05)) * blink);
                    }
                    float2 m = b - float2(0.1, 1.16 + sq);
                    float grin = max(abs(length(m + float2(0.0, 0.5)) - 0.62) - 0.07, -0.18 - m.y);
                    c = over(c, float3(0.97, 0.95, 0.86), fill(grin));
                }
                return c;
            }
            """;

    // Black ooze: a slow lava lamp of black ink in a dim room. Glossy blobs rise and sink along the
    // sides, an ink pool sways at the bottom and the ceiling drips now and then.
    static final String OOZE_CHAT = """
            // The ink field in width units: the ceiling and floor pools, six blobs rising and sinking along
            // the sides and a drip from the ceiling every 30 s.
            float ozC(float2 uv) {
                float H = uH(), t = uT;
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
                float k = fract(t / 30.0);
                float dx = 0.25 + 0.5 * hash(floor(t / 30.0) + 1.0);
                float dl = smoothstep(0.0, 0.5, k) * 0.12;
                float fy = 0.08 + dl + smoothstep(0.5, 1.0, k) * (H - 0.15);
                d = smin(d, sdSeg(uv, float2(dx, 0.05), float2(dx, 0.08 + dl)) - 0.012, 0.03);
                return min(d, sdCircle(uv - float2(dx, fy), 0.018 * (1.0 - smoothstep(0.85, 1.0, k))));
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                // A dim room, the lamp glowing softly behind the middle.
                float3 c = mix(float3(0.22, 0.21, 0.25), float3(0.12, 0.11, 0.14), uv.y / H);
                c += (fbm(uv * 3.0 + float2(0.0, t / 60.0)) - 0.5) * 0.04;
                float2 lc = float2(0.5, H * 0.5);
                float glow = exp(-length((uv - lc) * float2(1.0, 0.5)) * 3.0);
                c += float3(0.08, 0.06, 0.11) * glow;
                float d = ozC(uv);
                // Soft shadow of the ink on the wall, down and right of it.
                float ds = ozC(uv - float2(0.012, 0.018));
                c *= 1.0 - 0.35 * clamp(0.5 - ds * 30.0, 0.0, 1.0) * step(0.0, d);
                if (d > 0.01) return c;
                // Ink lit in 3D: the field's slope gives the normal, rolling over at the edge like a bead.
                float e = 1.5 / uRes.x;
                float2 g = float2(ozC(uv + float2(e, 0.0)) - d, ozC(uv + float2(0.0, e)) - d);
                g = g / max(length(g), 0.00001);
                float u = 1.0 - clamp(-d / 0.035, 0.0, 1.0);
                float3 n = normalize(float3(g * u, sqrt(max(1.0 - u * u, 0.0)) + 0.02));
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float nh = max(dot(n, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0);
                float fr = pow(clamp(1.0 - n.z, 0.0, 1.0), 2.5);
                float3 g0 = float3(0.03, 0.025, 0.04) * (0.6 + 0.8 * max(dot(n, Lk), 0.0));
                g0 += mix(float3(0.06, 0.04, 0.1), float3(0.35, 0.38, 0.5), clamp(0.5 - n.y * 0.6, 0.0, 1.0)) * fr * 0.5;
                // The lamp behind lights the rims that face it in violet; depth haze greys the far blobs.
                float2 tl = normalize(lc - uv + 0.0001);
                g0 += float3(0.3, 0.2, 0.45) * fr * max(dot(n.xy, tl), 0.0) * (0.4 + 1.2 * glow);
                g0 += float3(0.85, 0.88, 0.98) * (pow(nh, 60.0) * 0.9 + pow(nh, 10.0) * 0.08);
                return mix(c, g0, fillp(d, 1.5));
            }
            """;

    // Katana: a real-proportioned sword (blade about three times the hilt, a gentle curve) rides round a
    // braided silk cord, the sageo. It is one rigid model in its own frame, never bent along the ring.
    // Every 6 s it slashes a quarter turn, leaving a silver crescent that fades, and a glint runs down the steel.
    static final String KATANA_RING = """
            // Where the sword is: its middle at turn kaTurn(), x along it (strokes, 0 = the guard, + towards the
            // point), y across it (+ the edge, outwards). The slight curve (sori) follows the ring a little.
            float kaE() { return 1.0 - pow(1.0 - smoothstep(0.0, 0.14, fract(uT / 6.0)), 3.0); }
            float kaTurn() { return (floor(uT / 6.0) + kaE()) * 0.25; }
            float2 kaFrame(float2 p) {
                float2 q = at(p, kaTurn()) / 1.35;                                  // the sword is 1.35 strokes to its unit
                float x = q.x + 2.3;
                return float2(x, q.y + 0.78 + 0.03 * (x - 2.3) * (x - 2.3));
            }
            const float KTIP = 6.6;
            float kf(float d) { return fill(d * 1.35); }
            float kaGeo(float2 xv) {
                float x = xv.x, v = xv.y;
                float tp = sqrt(clamp((KTIP - x) / 1.1, 0.0, 1.0));
                float blade = max(max(-0.2 - v, v - (-0.2 + 0.42 * tp)), max(0.3 - x, x - KTIP));
                float hilt = min(sdBox(float2(x + 1.45, v), float2(1.25, 0.27)) - 0.03, sdBox(float2(x + 2.78, v), float2(0.09, 0.3)) - 0.03);
                return min(min(blade, sdBox(float2(x - 0.2, v), float2(0.12, 0.26))), min(sdEllipse(float2(x - 0.02, v), float2(0.12, 0.66)), hilt));
            }
            float3 kaLit(float3 alb, float3 n, float3 L, float sp, float pw) {
                float dif = max(dot(n, L), 0.0);
                float nh = max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0);
                float rim = pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0);
                return alb * (0.45 + 0.7 * dif) + float3(1.0, 0.98, 0.92) * pow(nh, pw) * sp + float3(0.75, 0.82, 1.0) * rim * 0.25;
            }
            float4 ring(float2 p) {
                float v0 = rv(p);
                if (v0 < -2.0 || v0 > 1.6) return float4(0.0);
                float L = ringLen(), u = fract(uT / 6.0), e = kaE(), aS = kaTurn();
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float4 c = float4(0.0);
                // The sageo: a braided indigo silk cord round the ring, round in section, the plait running along it.
                float s = turns(p) * L;
                float cv = clamp(v0 / 0.42, -1.0, 1.0);
                float2 rd = p / max(length(p), 1.0);
                float3 cn = normalize(float3(rd * cv, sqrt(max(1.0 - cv * cv, 0.0)) + 0.1));
                float pl = abs(fract(s / 0.55 + abs(v0) * 0.9) - 0.5);
                float3 silk = mix(float3(0.13, 0.12, 0.22), float3(0.36, 0.33, 0.56), smoothstep(0.32, 0.1, pl));
                c = over(c, float3(0.04, 0.04, 0.06), fill(abs(v0) - 0.54) * 0.9);
                c = over(c, clamp(kaLit(silk, cn, Lk, 0.25, 16.0), 0.0, 1.0), fill(abs(v0) - 0.42));
                // The cut: a silver crescent along the path of the swing, thin at its ends, fading after it.
                float sw = smoothstep(0.0, 0.02, u) * (1.0 - smoothstep(0.12, 0.4, u));
                float tailT = aS - 5.0 * 1.35 / L;                                          // from the pommel back to where the swing began
                float back = fract(tailT - turns(p)) * L, len = max(e, 0.05) * 0.25 * L;
                float f = clamp(back / len, 0.0, 1.0);
                float cr = abs(v0 + 0.75 + 0.3 * f) - 0.3 * sin(clamp(0.15 + f, 0.0, 1.0) * PI);
                c = over(c, uDark > 0.5 ? float3(0.93, 0.96, 1.0) : float3(0.5, 0.56, 0.68), fill(cr) * sw * step(back, len) * (1.0 - f * 0.5) * 0.9);
                // The sword, its soft shadow first, then a thin dark outline.
                float2 xv = kaFrame(p);
                float x = xv.x, v = xv.y;
                float all = kaGeo(xv), sh = kaGeo(kaFrame(p - float2(0.3, 0.45) * uW));
                if (min(all, sh) > 0.6) return c;
                float g = aS * TAU;
                float2 nA = float2(sin(g), -cos(g)), tA = float2(cos(g), sin(g));
                c = over(c, float3(0.0), clamp(0.5 - sh * 1.5, 0.0, 1.0) * 0.3 * step(0.0, all));
                c = over(c, float3(0.05, 0.05, 0.07), kf(all - 0.1) * 0.9);
                // Blade section: the flat by the spine, the ridge line (shinogi), the face to the edge and a
                // polished edge facet, each tilting the normal so the key light lays a streak along the steel.
                float tp = sqrt(clamp((KTIP - x) / 1.1, 0.0, 1.0));
                float edge = -0.2 + 0.42 * tp;
                float blade = max(max(-0.2 - v, v - edge), max(0.3 - x, x - KTIP));
                float w = (v + 0.2) / max(edge + 0.2, 0.01);
                float tilt = w < 0.35 ? -0.35 : (w < 0.86 ? 0.35 + 0.5 * (w - 0.35) : 1.3);
                float3 n = normalize(float3(nA * tilt, 1.0));
                float ham = 0.55 + 0.12 * sin(x * 3.4) + 0.06 * sin(x * 7.3);
                float hm = smoothstep(-0.08, 0.1, w - ham) * (0.75 + 0.25 * vnoise(float2(x * 4.0, w * 6.0)));
                float3 st = mix(float3(0.36, 0.4, 0.47), float3(0.62, 0.67, 0.74), clamp(0.5 + 0.5 * dot(n, Lk), 0.0, 1.0));
                st = mix(st, float3(0.9, 0.92, 0.94), hm * 0.9);
                st = kaLit(st, n, Lk, 1.1, 90.0);
                st = mix(st, float3(0.2, 0.22, 0.27), kf(abs(w - 0.35) * (edge + 0.2) - 0.015) * 0.6);
                float gx = (x - (u - 0.12) / 0.2 * (KTIP + 1.0)) / 0.6;
                float gl = (u > 0.12 && u < 0.35) ? exp(-gx * gx) : 0.0;
                float shim = smoothstep(0.85, 1.0, sin((x / KTIP - uT / 3.0) * TAU)) * 0.25;
                st += float3(1.0) * (gl * 0.9 + shim * smoothstep(0.6, 1.0, w));
                c = over(c, clamp(st, 0.0, 1.0), kf(blade));
                // Brass collar.
                float2 hq = float2((x - 0.2) / 0.15, v / 0.28);
                float3 hn = normalize(float3(tA * hq.x * 0.6 + nA * hq.y * 0.8, 0.8));
                c = over(c, clamp(kaLit(float3(0.85, 0.64, 0.26), hn, Lk, 0.9, 40.0), 0.0, 1.0), kf(sdBox(float2(x - 0.2, v), float2(0.12, 0.26))));
                // Iron guard seen edge-on, with a brass rim.
                float tsu = sdEllipse(float2(x - 0.02, v), float2(0.12, 0.66));
                float2 te = float2((x - 0.02) / 0.12, v / 0.66);
                float3 tn = normalize(float3(tA * te.x + nA * te.y * 0.5, sqrt(max(1.0 - dot(te, te), 0.0)) + 0.15));
                c = over(c, clamp(kaLit(float3(0.62, 0.46, 0.18), tn, Lk, 0.8, 30.0), 0.0, 1.0), kf(tsu));
                c = over(c, clamp(kaLit(float3(0.1, 0.09, 0.1), tn, Lk, 0.6, 40.0), 0.0, 1.0), kf(tsu + 0.08));
                // Hilt: a round grip, cord diamonds over pale ray skin, a brass cap.
                float grip = sdBox(float2(x + 1.45, v), float2(1.25, 0.27)) - 0.03;
                float gv = clamp(v / 0.3, -1.0, 1.0);
                float3 gn = normalize(float3(nA * gv, sqrt(max(1.0 - gv * gv, 0.0)) + 0.1));
                float dm = abs(fract(x / 0.5) - 0.5) * 0.5 + abs(v) * 0.55 - 0.12;
                float3 skin = float3(0.93, 0.9, 0.82) * (0.7 + 0.3 * smoothstep(0.0, 0.08, -dm));
                float3 cord = float3(0.15, 0.14, 0.24) * (1.0 + 0.6 * smoothstep(0.0, 0.12, dm));
                c = over(c, clamp(kaLit(mix(cord, skin, kf(dm)), gn, Lk, 0.35, 20.0), 0.0, 1.0), kf(grip));
                float cap = sdBox(float2(x + 2.78, v), float2(0.09, 0.3)) - 0.03;
                c = over(c, clamp(kaLit(float3(0.62, 0.46, 0.18), gn, Lk, 0.9, 30.0), 0.0, 1.0), kf(cap));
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
                // The moon as a lit ball: a soft terminator and faint maria.
                float2 mq = (uv - mo) / 0.1;
                float3 mn = float3(mq, sqrt(max(1.0 - dot(mq, mq), 0.0)));
                float3 mc = float3(0.93, 0.91, 0.82) * (0.72 + 0.28 * max(dot(mn, normalize(float3(-0.4, -0.3, 0.86))), 0.0));
                mc *= 1.0 - 0.05 * smoothstep(0.5, 0.8, vnoise(mq * 1.6 + 3.0));
                c = mix(c, mc, fillp(md - 0.1, 2.0));
                // Bamboo stalks at the edges, lit as cylinders by the moon: the side facing it bright with a
                // cool rim, the far side dark, nodes as raised rings. Far stalks fade into the blue haze.
                for (int i = 0; i < 6; i++) {
                    float fi = float(i);
                    float far = (fi == 1.0 || fi == 4.0) ? 1.0 : 0.0;
                    float bx = fi < 3.0 ? 0.02 + fi * 0.065 : 0.87 + (fi - 3.0) * 0.065;
                    float w = (far > 0.5 ? 0.011 : 0.019) + 0.006 * hash(fi);
                    bx += 0.012 * sin(t * TAU / 20.0 + fi) * (1.0 - uv.y / H);
                    float d = abs(uv.x - bx) - w;
                    if (d > 0.004) continue;
                    float xn = clamp((uv.x - bx) / w, -1.0, 1.0);
                    float3 n = float3(xn, 0.0, sqrt(max(1.0 - xn * xn, 0.0)));
                    float3 Lm = normalize(float3(sign(mo.x - bx) * 0.75, 0.0, 0.55));
                    float dif = max(dot(n, Lm), 0.0);
                    float ny = fract(uv.y / 0.28 + hash(fi * 5.0)) * 0.28;
                    float node = exp(-pow((ny - 0.14) / 0.006, 2.0));
                    float3 alb = mix(float3(0.07, 0.15, 0.11), float3(0.1, 0.2, 0.15), hash(fi * 2.0));
                    float3 col = alb * (0.35 + 1.1 * dif);
                    col += float3(0.62, 0.7, 0.75) * pow(max(dot(n, normalize(Lm + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.35;
                    col += float3(0.5, 0.58, 0.62) * pow(clamp(1.0 - n.z, 0.0, 1.0), 3.0) * step(0.0, xn * sign(mo.x - bx)) * 0.6;
                    col = mix(col, col * 0.45, smoothstep(0.004, 0.0, abs(ny - 0.146)));
                    col += float3(0.12, 0.14, 0.12) * smoothstep(0.004, 0.0, abs(ny - 0.134)) * (0.4 + dif);
                    col = mix(col, float3(0.22, 0.28, 0.36), far * 0.45);
                    c = mix(c, float3(0.02, 0.03, 0.04), fillp(d - 0.0025, 1.5) * 0.7);
                    c = mix(c, col, fillp(d, 1.5));
                }
                // Mist low down, drifting, thicker towards the bottom.
                float mist = smoothstep(H * 0.55, H, uv.y) * fbm(float2(uv.x * 3.0 + t / 60.0, uv.y * 5.0));
                c = mix(c, float3(0.32, 0.38, 0.45), mist * 0.55);
                // Falling leaves, a lit side and a dark side as they turn.
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float per = fi < 2.0 ? 40.0 : 60.0;
                    float ph = fract(t / per + hash(fi * 7.7));
                    float2 o = float2(0.15 + 0.7 * hash(fi * 3.3) + 0.06 * sin(ph * TAU * 3.0), -0.05 + ph * (H + 0.1));
                    float tw = sin(ph * TAU * 3.0) * 0.8 + fi;
                    float2 q = rot(uv - o, tw);
                    float fl = cos(ph * TAU * 6.0 + fi);
                    float3 lc = mix(float3(0.12, 0.2, 0.14), float3(0.34, 0.48, 0.32), 0.5 + 0.5 * fl);
                    c = mix(c, lc, fillp(sdEllipse(q, float2(0.03, 0.004 + 0.004 * abs(fl))), 1.5));
                }
                // The slash, once a minute: a thin silver arc with a soft afterglow.
                float k = fract(t / 60.0);
                float2 q = rot(uv - mo, -0.5);
                float sl = smoothstep(0.0, 0.01, k) * (1.0 - smoothstep(0.02, 0.07, k));
                float len = smoothstep(0.0, 0.02, k) * 0.45;
                float sd = abs(q.y) - 0.0015 * (1.0 - abs(q.x) / max(len, 0.01));
                c += float3(0.4, 0.45, 0.55) * exp(-abs(q.y) * 120.0) * step(abs(q.x), len) * sl * 0.5;
                c = mix(c, float3(0.95, 0.97, 1.0), fillp(sd, 1.0) * step(abs(q.x), len) * sl);
                return c;
            }
            """;

    // Reaper: a strip of moonlit mist. A small hooded reaper in a dark cloak floats round it with
    // his little scythe, chasing a golden hourglass whose sand runs out with the loop (it flips at
    // the end); the gap between them opens and closes.
    static final String CHASE_RING = """
            // The key light (top left of the screen) in the frame of something riding the ring at turn a:
            // x forward, y towards the photo.
            float2 rpL(float a) {
                float g = a * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                return float2(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))));
            }
            float3 rpLit(float3 alb, float3 n, float3 L, float sp, float3 rimC) {
                float dif = max(dot(n, L), 0.0) * 0.8 + 0.2 * (dot(n, L) * 0.5 + 0.5);
                float nh = max(dot(n, normalize(L + float3(0.0, 0.0, 1.0))), 0.0);
                return alb * (0.4 + 0.85 * dif) + float3(1.0, 0.97, 0.9) * pow(nh, 40.0) * sp + rimC * pow(clamp(1.0 - n.z, 0.0, 1.0), 2.5);
            }
            float4 rpGlass(float4 c, float2 q, float f, float3 L) {
                // q: x along the ring, y towards the photo, strokes. Sand in the upper bulb f, 0..1.
                float ay = abs(q.y - 0.75);
                float hw = 0.08 + 0.5 * smoothstep(0.0, 0.55, ay);
                float gl = max(abs(q.x) - hw, ay - 0.62);
                float caps = min(sdBox(q - float2(0.0, 0.08), float2(0.58, 0.09)), sdBox(q - float2(0.0, 1.42), float2(0.58, 0.09))) - 0.03;
                float posts = sdBox(float2(abs(q.x) - 0.5, q.y - 0.75), float2(0.05, 0.62));
                float fr = min(caps, posts);
                c = over(c, float3(0.1, 0.06, 0.02), fill(min(gl, fr) - 0.12) * 0.9);
                // Glass: clear in the middle, bright at the curved edges (Fresnel), one window highlight.
                float xn = clamp(q.x / max(hw, 0.05), -1.0, 1.0);
                float3 gn = normalize(float3(xn, 0.0, sqrt(max(1.0 - xn * xn, 0.0)) + 0.05));
                float fres = pow(clamp(1.0 - gn.z, 0.0, 1.0), 2.0);
                c = over(c, float3(0.86, 0.92, 0.98), fill(gl) * (0.25 + 0.6 * fres));
                float top = max(gl, max(q.y - 0.72, (0.72 - 0.55 * f) - q.y));
                float bot = max(gl, max((1.37 - 0.55 * (1.0 - f)) - q.y, q.y - 1.37));
                float stream = max(abs(q.x) - 0.04, abs(q.y - 1.0) - 0.3) + step(f, 0.01) * 9.0;
                float3 sand = float3(0.98, 0.78, 0.3) * (0.7 + 0.45 * clamp(0.5 + 0.5 * dot(float2(xn, 0.3), L.xy), 0.0, 1.0));
                c = over(c, sand, fill(min(min(top, bot), stream)));
                c = over(c, float3(1.0), fill(abs(q.x + hw * 0.45) - 0.04) * fill(gl + 0.06) * 0.55);
                // Wooden caps and posts, rounded.
                float px = clamp((abs(q.x) - 0.5) / 0.06, -1.0, 1.0) * sign(q.x);
                float cy = clamp((abs(q.y - 0.75) - 0.67) / 0.12, -1.0, 1.0) * sign(q.y - 0.75);
                float3 wn = normalize(float3(posts < caps ? px : 0.0, posts < caps ? 0.0 : cy, 0.8));
                c = over(c, rpLit(float3(0.62, 0.42, 0.22), wn, L, 0.5, float3(0.2, 0.15, 0.1)), fill(fr));
                return c;
            }
            float4 rpReaper(float4 c, float2 q, float t, float3 L) {
                // q: x forward, y towards the photo, strokes. He flies head first, cloak trailing.
                float wave = 0.1 * sin(q.x * 5.0 - t * TAU * 2.0) * clamp(-q.x, 0.0, 1.5);
                float hood = sdCircle(q - float2(0.5, 0.0), 0.52);
                float2 tq = q - float2(0.0, wave);
                float hwid = 0.48 + 0.12 * tq.x;
                float tail = max(abs(tq.y) - hwid, max(tq.x - 0.5, -tq.x - 1.35));
                float notch = tq.x < -0.95 ? 0.3 * smoothstep(-0.95, -1.4, tq.x) - abs(tq.y + 0.05) : -9.0;
                tail = max(tail, notch);
                hood = smin(hood, sdSeg(q, float2(0.35, 0.0), float2(-0.05, -0.62)) - 0.12, 0.25);
                float body = smin(hood, tail, 0.2);
                float stick = sdSeg(q, float2(-0.5, 0.55), float2(0.75, -0.75)) - 0.07;
                float2 bq = q - float2(0.75, -0.75);
                float blade = max(sdCircle(bq - float2(-0.35, 0.0), 0.62), -sdCircle(bq - float2(-0.42, 0.22), 0.6));
                blade = max(blade, bq.y - 0.05);
                float tool = min(stick, blade);
                c = over(c, float3(0.03, 0.03, 0.05), fill(min(body, tool) - 0.12) * 0.9);
                float3 mr = float3(0.55, 0.62, 0.8);
                c = over(c, rpLit(float3(0.6, 0.42, 0.24), normalize(float3(0.0, 0.6, 0.8)), L, 0.4, mr * 0.2), fill(stick));
                float3 bn = normalize(float3(-bq.x * 0.4, -0.3 - bq.y * 0.6, 0.8));
                c = over(c, rpLit(float3(0.78, 0.82, 0.9), bn, L, 1.2, mr * 0.4), fill(blade));
                // Cloak: the hood a soft ball, the trailing cloth rolled across its width and rippling along it.
                float2 he = (q - float2(0.5, 0.0)) / 0.56;
                float3 hn = normalize(float3(he, sqrt(max(1.0 - dot(he, he), 0.0)) + 0.1));
                float yn = clamp(tq.y / max(hwid, 0.1), -1.0, 1.0);
                float slope = 0.5 * cos(q.x * 5.0 - t * TAU * 2.0) * clamp(-q.x, 0.0, 1.5);
                float3 tn = normalize(float3(-slope * 0.6, yn * 0.8, sqrt(max(1.0 - yn * yn, 0.0)) + 0.3));
                float3 n = normalize(mix(tn, hn, clamp((tail - hood) * 3.0 + 0.5, 0.0, 1.0)));
                float3 cl = mix(float3(0.14, 0.13, 0.2), float3(0.3, 0.28, 0.4), clamp(q.x * 0.4 + 0.6, 0.0, 1.0));
                c = over(c, clamp(rpLit(cl, n, L, 0.25, mr * 0.55), 0.0, 1.0), fill(body));
                // Face: a dark opening at the front of the hood with two round white eyes.
                c = over(c, float3(0.02, 0.02, 0.03), fill(sdEllipse(q - float2(0.72, 0.04), float2(0.24, 0.28))));
                float blink = step(0.05, abs(fract(t / 3.0) - 0.4));
                c = over(c, float3(0.86, 0.89, 0.94), fill(sdEllipse(q - float2(0.8, -0.07), float2(0.08 * blink + 0.01, 0.08))));
                c = over(c, float3(0.86, 0.89, 0.94), fill(sdEllipse(q - float2(0.8, 0.15), float2(0.08 * blink + 0.01, 0.08))));
                float2 hq = (q - float2(0.12, -0.12)) / 0.15;
                float3 hhn = normalize(float3(hq, sqrt(max(1.0 - dot(hq, hq), 0.0)) + 0.1));
                c = over(c, rpLit(float3(0.26, 0.24, 0.34), hhn, L, 0.3, mr * 0.3), fill(sdCircle(q - float2(0.12, -0.12), 0.15)));
                return c;
            }
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                if (v < -2.6 || v > 1.4) return float4(0.0);
                float4 c = float4(0.0);
                // Moonlit mist as a soft tube: brighter on the side facing the key light, fog drifting in it.
                float m = sin((a * fit(6.0) - uT / 12.0) * TAU + v * 1.2) * 0.5 + sin((a * fit(3.5) + uT / 8.0) * TAU) * 0.5;
                float s = clamp(v / 0.5, -1.0, 1.0);
                float2 rd = p / max(length(p), 1.0);
                float3 bn = float3(rd * s * 0.8, sqrt(max(1.0 - s * s * 0.64, 0.0)));
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float3 mist = mix(float3(0.16, 0.19, 0.27), float3(0.34, 0.39, 0.5), clamp(dot(bn, Lk), 0.0, 1.0));
                mist = mix(mist, float3(0.62, 0.67, 0.75), smoothstep(-0.2, 1.0, m) * 0.5 * (1.0 - 0.5 * abs(s)));
                mist += float3(0.7, 0.75, 0.85) * pow(max(dot(bn, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.25;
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
                float2 qr = at(p, pos - gap);
                qr.y = -qr.y;
                if (abs(qg.x) > 2.0 && abs(qr.x) > 2.6) return c;
                // Soft shadows of both on the mist, down from the light.
                float2 lg = rpL(pos), lr = rpL(pos - gap);
                float sg = sdEllipse(qg + lg * 0.35 - float2(0.0, 0.85), float2(0.7, 0.85));
                float sr = sdEllipse(qr + lr * 0.35 - float2(-0.3, 0.3), float2(1.6, 0.7));
                c = over(c, float3(0.02, 0.02, 0.05), clamp(0.5 - min(sg, sr) * 2.0, 0.0, 1.0) * band(p) * 0.35);
                float k24 = uT / 24.0;
                float flip = smoothstep(0.92, 1.0, k24);
                float f = 1.0 - smoothstep(0.0, 0.9, k24);
                float2 gq = qg / 1.15 - float2(0.0, 0.75 - 0.05 * sin(uT * TAU / 1.5));
                gq = rot(gq, flip * 3.14159265);
                gq.y = gq.y + 0.75;
                c = rpGlass(c, gq, f, normalize(float3(lg, 0.75)));
                c = rpReaper(c, qr / 1.25 - float2(0.0, 0.25 + 0.1 * sin(uT * TAU / 1.5)), uT, normalize(float3(lr, 0.75)));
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
                // Moon and its halo, top right; it is the key light for everything below.
                float2 mo = float2(0.76, 0.24);
                float md = length(uv - mo);
                c += float3(0.1, 0.11, 0.12) * exp(-md * 7.0);
                float2 mq = (uv - mo) / 0.06;
                float ml = 0.8 + 0.2 * max(dot(float3(mq, sqrt(max(1.0 - dot(mq, mq), 0.0))), normalize(float3(-0.3, -0.3, 0.9))), 0.0);
                c = mix(c, float3(0.93, 0.92, 0.84) * ml, fillp(md - 0.06, 1.5));
                // Hills: two dark layers, their crests rimmed by the moon, a mist band drifting between them.
                float h1 = H * 0.72 + 0.04 * sin(uv.x * 4.0 + 1.0) + 0.02 * sin(uv.x * 9.0);
                float h2 = H * 0.8 + 0.03 * sin(uv.x * 3.0 + 3.5) + 0.015 * sin(uv.x * 11.0 + 1.0);
                float3 hill1 = mix(float3(0.2, 0.23, 0.3), float3(0.14, 0.17, 0.22), smoothstep(0.0, 0.08, uv.y - h1));
                c = mix(c, hill1, fillp(h1 - uv.y, 2.0));
                float fog = fbm(float2(uv.x * 3.0 + t / 60.0, uv.y * 6.0));
                c = mix(c, float3(0.42, 0.45, 0.52), smoothstep(0.1, 0.0, abs(uv.y - H * 0.76)) * (0.3 + 0.4 * fog));
                float3 hill2 = mix(float3(0.2, 0.23, 0.29), float3(0.08, 0.1, 0.14), smoothstep(0.0, 0.05, uv.y - h2));
                c = mix(c, hill2, fillp(h2 - uv.y, 2.0));
                // Grass tufts along the near hill's crest.
                float gr = abs(fract(uv.x * 90.0) - 0.5) * 0.011 + (uv.y - h2);
                c = mix(c, float3(0.1, 0.13, 0.17), fillp(-gr - 0.006 * vnoise(float2(uv.x * 40.0, 1.0)), 1.0) * 0.8 * step(uv.y, h2 + 0.01));
                // The hourglass on the near hill: wood frame, glass and sand, lit from the moon (up right),
                // its shadow stretching left on the grass.
                float2 hc = float2(0.2, H * 0.8 + 0.03 * sin(4.1) + 0.015 * sin(3.2) - 0.12);
                float2 sq = (uv - hc - float2(-0.07, 0.125)) / float2(0.12, 0.016);
                c *= 1.0 - 0.45 * clamp(1.0 - length(sq), 0.0, 1.0) * step(h2 - 0.003, uv.y);
                float k = fract(t / 120.0);
                float flip = smoothstep(0.95, 1.0, k);
                float f = 1.0 - smoothstep(0.0, 0.93, k);
                float2 q = rot(uv - hc, flip * 3.14159265);
                float ay = abs(q.y);
                float hw = 0.008 + 0.06 * smoothstep(0.0, 0.085, ay);
                float gl = max(abs(q.x) - hw, ay - 0.1);
                float caps = sdBox(float2(q.x, ay - 0.112), float2(0.085, 0.012)) - 0.004;
                float posts = sdBox(float2(abs(q.x) - 0.074, q.y), float2(0.006, 0.11));
                float xn = clamp(q.x / max(hw, 0.01), -1.0, 1.0);
                float3 gn = float3(xn, 0.0, sqrt(max(1.0 - xn * xn, 0.0)));
                float3 Lm = normalize(float3(0.55, -0.5, 0.65));
                // Glass: the hills seen through it, darker, with bright Fresnel edges and the moon's streak.
                c = mix(c, c * 0.75 + float3(0.04, 0.05, 0.07), fillp(gl, 1.5));
                c += float3(0.6, 0.65, 0.75) * pow(clamp(1.0 - gn.z, 0.0, 1.0), 2.0) * 0.35 * fillp(gl, 1.5);
                c += float3(0.9, 0.9, 0.85) * fillp(abs(xn - 0.5) * hw - 0.0025, 1.0) * fillp(gl + 0.006, 1.0) * 0.5;
                float top = max(gl, max(q.y, -q.y - 0.09 * f));
                float bot = max(gl, (0.1 - 0.09 * (1.0 - f)) - q.y);
                float stream = max(abs(q.x) - 0.002, q.y > 0.0 ? q.y - 0.1 : -q.y) + step(f, 0.01) * 9.0;
                float3 sand = float3(0.93, 0.76, 0.42) * (0.65 + 0.45 * max(dot(gn, Lm), 0.0));
                c = mix(c, sand, fillp(min(min(top, bot), stream), 2.0) * 0.9);
                // Wood: posts as round rods, caps as rounded slabs with a lit top edge.
                float px = clamp((abs(q.x) - 0.074) / 0.007, -1.0, 1.0);
                float cy = clamp((ay - 0.112) / 0.016, -1.0, 1.0) * sign(q.y);
                float3 wn = posts < caps ? normalize(float3(px * sign(q.x), 0.0, 0.8)) : normalize(float3(0.0, cy, 0.8));
                float3 wood = float3(0.55, 0.38, 0.2) * (0.45 + 0.8 * max(dot(wn, Lm), 0.0));
                wood += float3(0.9, 0.85, 0.7) * pow(max(dot(wn, normalize(Lm + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.4;
                c = mix(c, float3(0.04, 0.04, 0.06), fillp(min(caps, posts) - 0.002, 1.5) * 0.8);
                c = mix(c, wood, fillp(min(caps, posts), 1.5));
                // Low mist in front, drifting, so the bottom stays soft.
                c = mix(c, float3(0.36, 0.4, 0.48), smoothstep(H * 0.85, H, uv.y) * fbm(float2(uv.x * 4.0 - t / 40.0, uv.y * 8.0)) * 0.5);
                // The little reaper floats across once a loop, high under the moon, rimmed by its light.
                float s = fract(t / 120.0 + 0.35);
                float2 ro = float2(-0.15 + s * 4.0, 0.36 + 0.015 * sin(t * TAU / 4.0));
                float2 r = uv - ro;
                if (abs(r.x) > 0.1 || abs(r.y) > 0.08) return c;
                float hood = sdCircle(r - float2(0.012, 0.0), 0.022);
                float wv = 0.006 * sin(r.x * 120.0 - t * TAU) * clamp(-r.x * 30.0, 0.0, 1.0);
                float tail = max(abs(r.y - wv) - (0.02 + 0.3 * r.x), max(r.x - 0.012, -r.x - 0.06));
                float rp = smin(hood, tail, 0.008);
                float sc = sdSeg(r, float2(-0.02, 0.02), float2(0.03, -0.035)) - 0.002;
                float bl = max(max(sdCircle(r - float2(0.015, -0.035), 0.025), -sdCircle(r - float2(0.012, -0.027), 0.024)), r.y + 0.03);
                float2 hn = (r - float2(0.012, 0.0)) / 0.024;
                float lit = clamp(0.5 + 0.5 * dot(hn, normalize(mo - ro)), 0.0, 1.0);
                c = mix(c, mix(float3(0.06, 0.06, 0.09), float3(0.2, 0.2, 0.28), lit), fillp(min(rp, sc), 1.2));
                c = mix(c, float3(0.55, 0.6, 0.72), fillp(abs(rp + 0.002) - 0.0015, 1.0) * lit * 0.7);
                c = mix(c, float3(0.75, 0.78, 0.84), fillp(bl, 1.2));
                c = mix(c, float3(0.9), fillp(min(sdCircle(r - float2(0.024, -0.006), 0.0035), sdCircle(r - float2(0.024, 0.006), 0.0035)), 1.0));
                return c;
            }
            """;

    // Stretch: the ring is a coral rubber band. Every 3 s an unseen finger hooks it at a new spot,
    // pulls it in towards the photo and lets go: it boings, the wobble spreading round and dying out.
    static final String STRETCH_RING = """
            // Stretch: a round coral rubber tube lit from the top left of the screen (satin sheen, a sharp
            // glint, rim light, a soft shadow on the photo). Every 3 s an unseen peg hooks it at a new spot,
            // pulls it into a V that thins as it stretches, and lets go: it boings, the wobble spreading round
            // and dying, and a few little stars and tags flick off the snap.
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                if (v > 1.3 || v < -2.6) return float4(0.0);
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
                float slope = clamp(t < 0.75 ? D * sign(x) / 3.5 : D * (-2.0 * x / 12.0), -1.2, 1.2);
                // Stretched rubber gets thinner (and a little paler).
                float st = clamp(abs(D) / 1.45, 0.0, 1.0);
                float hw = 0.5 * (1.0 - 0.3 * st);
                float sq = sqrt(1.0 + slope * slope);
                float d = (abs(v - D) - hw) / sq;
                float r = clamp((v - D) / hw, -1.0, 1.0);
                float g = a * TAU;
                float2 rn = float2(sin(g), -cos(g)), tn = float2(cos(g), sin(g));
                float4 c = float4(0.0);
                // Soft shadow cast down-right onto the photo edge and the gap.
                float vs = v - dot(rn, float2(0.45, 0.75)) * 0.45;
                float sd = max(abs(vs - D) - hw, 0.0);
                c = over(c, float3(0.12, 0.03, 0.02), exp(-sd * sd * 5.0) * 0.32 * step(v, D));
                // Thin dark outline, then the lit tube.
                c = over(c, float3(0.28, 0.07, 0.05), fill(d - 0.1) * 0.9);
                float2 nd = normalize(rn - tn * slope);
                float3 N = normalize(float3(nd * r, sqrt(max(1.0 - r * r, 0.0)) + 0.05));
                float3 Lk = normalize(float3(-0.45, -0.75, 0.65));
                float nl = dot(N, Lk);
                float dif = max(nl, 0.0), wrap = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float3 H = normalize(Lk + float3(0.0, 0.0, 1.0));
                float nh = max(dot(N, H), 0.0);
                float rim = pow(clamp(1.0 - N.z, 0.0, 1.0), 3.0);
                float3 alb = mix(float3(0.88, 0.3, 0.24), float3(0.98, 0.52, 0.42), st * 0.5);
                alb *= 0.94 + 0.08 * hash2(floor(p * 0.7));
                float3 col = alb * (0.3 + 0.8 * dif) + float3(0.55, 0.12, 0.1) * wrap * 0.22;
                col += float3(1.0, 0.82, 0.74) * pow(nh, 14.0) * 0.28 + float3(1.0, 0.97, 0.94) * pow(nh, 90.0) * 0.55;
                col += float3(1.0, 0.72, 0.62) * rim * 0.3 * uDark + float3(0.3, 0.08, 0.06) * rim * 0.4 * (1.0 - uDark);
                c = over(c, clamp(col, 0.0, 1.0), fill(d));
                // The peg that hooks it: a lit wooden ball on the inside of the V, there only while it pulls.
                float2 pq = float2(x, v - D + hw + 0.55);
                float pg = sdCircle(pq, 0.62);
                float pa = smoothstep(0.0, 0.1, t) * (1.0 - smoothstep(0.72, 0.8, t));
                float2 pe = clamp(pq / 0.62, -1.0, 1.0);
                float3 pn = normalize(float3(pe.x * tn + pe.y * rn, sqrt(max(1.0 - dot(pe, pe), 0.0)) + 0.1));
                float pd = max(dot(pn, Lk), 0.0);
                float3 wood = float3(0.8, 0.6, 0.36) * (0.4 + 0.75 * pd) + float3(1.0, 0.95, 0.85) * pow(max(dot(pn, H), 0.0), 40.0) * 0.6;
                c = over(c, float3(0.16, 0.09, 0.05), fill(pg - 0.1) * pa * 0.9);
                c = over(c, clamp(wood, 0.0, 1.0), fill(pg) * pa);
                // The snap flicks off two little stars and a tag, flying out and fading.
                float sk = clamp(age / 1.2, 0.0, 1.0);
                float sa = step(0.001, age) * (1.0 - smoothstep(0.55, 1.0, sk));
                if (sa > 0.0 && ax < 6.0) {
                    float2 q = float2(x, -(v - D));
                    for (int i = 0; i < 3; i++) {
                        float fi = float(i), sg = fi == 1.0 ? -1.0 : 1.0;
                        float2 o = float2(sg * (0.8 + 3.4 * sk) * (1.0 + 0.3 * fi), 0.2 + 0.9 * sin(sk * 2.6) - 0.5 * fi);
                        float2 s = rot(q - o, sk * 5.0 * sg);
                        float an = atan(s.y, s.x);
                        float sh = fi == 2.0 ? sdBox(s, float2(0.5, 0.28)) - 0.08
                                             : length(s) - 0.66 * (0.45 + 0.55 * pow(abs(cos(2.5 * an)), 2.0));
                        float3 sc = fi == 2.0 ? float3(1.0, 0.93, 0.86) : float3(1.0, 0.84, 0.36);
                        c = over(c, float3(0.28, 0.07, 0.05), fill(sh - 0.1) * sa);
                        c = over(c, sc * (0.85 + 0.3 * clamp(-s.y - s.x, -0.5, 0.5)), fill(sh) * sa);
                    }
                }
                return c;
            }
            """;

    // Stretch: an elastic grid of soft coral lines on cream, slowly breathing; every 30 s something
    // drops onto it somewhere near an edge and the grid boings out in rings.
    static final String STRETCH_CHAT = """
            float stGrid(float2 w, out float2 gq) {
                gq = abs(fract(w / 0.1) - 0.5) * 0.1;
                return min(gq.x, gq.y);
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.98, 0.91, 0.85), float3(0.95, 0.83, 0.77), uv.y / H);
                c *= 1.0 - 0.08 * length((uv - float2(0.5, H * 0.5)) / float2(0.8, H));
                float2 w = uv;
                w += 0.012 * float2(sin(uv.y * 4.0 + t * TAU / 30.0), sin(uv.x * 5.0 + t * TAU / 40.0));
                // Every 30 s a coral ball drops near an edge, bounces, and the grid boings out in rings.
                float k = fract(t / 30.0), n = floor(t / 30.0);
                float2 o = float2(hash(n + 3.0) < 0.5 ? 0.1 : 0.9, H * (0.15 + 0.7 * hash(n * 1.7 + 1.0)));
                float age = k * 30.0;
                float land = max(age - 0.9, 0.0);
                float2 dv = uv - o;
                float r = length(dv);
                float wave = sin(r * 40.0 - land * 6.0) * exp(-land * 0.35) * exp(-r * 4.0) * step(r, land * 0.15 + 0.02) * step(0.0, age - 0.9);
                w += normalize(dv + 0.0001) * wave * 0.012;
                float mid = 1.0 - 0.8 * exp(-pow(abs(uv.x - 0.5) * 2.6, 4.0));
                // Soft shadow of the cords, cast down and right by the light from the top left.
                float2 gs;
                float sl = stGrid(w - float2(0.004, 0.006), gs);
                c *= 1.0 - 0.1 * mid * mid * exp(-sl * sl / 0.000016);
                // The cords: round and raised, lit, with a sheen along the top.
                float2 gq;
                float gl = stGrid(w, gq);
                float rc = 0.0018 + 0.0018 * mid;
                float2 f = fract(w / 0.1) - 0.5;
                float2 nx = gq.x < gq.y ? float2(sign(f.x), 0.0) : float2(0.0, sign(f.y));
                float e = clamp(gl / rc, 0.0, 1.0);
                float3 N = normalize(float3(nx * e, sqrt(max(1.0 - e * e, 0.0)) + 0.05));
                float3 Lk = normalize(float3(-0.5, -0.7, 0.6));
                float dif = max(dot(N, Lk), 0.0);
                float sp = pow(max(dot(N, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 20.0);
                float3 cord = float3(0.96, 0.58, 0.48) * (0.55 + 0.55 * dif) + float3(1.0, 0.86, 0.8) * sp * 0.45;
                c = mix(c, cord, fillp(gl - rc, 1.2) * 0.7 * mid);
                // Knots where the cords cross: little lit beads.
                float kd = length(gq);
                float2 kn2 = (fract(w / 0.1 + 0.5) - 0.5) * 0.1 / 0.0065;
                float3 kn = normalize(float3(kn2, sqrt(max(1.0 - dot(kn2, kn2), 0.0)) + 0.05));
                float3 knot = float3(0.9, 0.46, 0.38) * (0.4 + 0.7 * max(dot(kn, Lk), 0.0)) + 0.5 * pow(max(dot(kn, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 30.0);
                c = mix(c, knot, fillp(kd - 0.0065 * mid, 1.2) * 0.8 * mid);
                // The ball: falls in, bounces twice smaller, then rests and fades out before the next drop.
                float y = age < 0.9 ? -(1.0 - age / 0.9) * (1.0 - age / 0.9) * 0.6
                        : -0.12 * abs(sin(land * 4.0)) * exp(-land * 1.4);
                float ba = smoothstep(0.0, 0.2, age) * (1.0 - smoothstep(20.0, 26.0, age));
                float br = 0.032;
                float2 bc = o + float2(0.0, y - br * 0.6);
                float shd = exp(-dot((uv - o - float2(0.012, 0.004)) / float2(0.05, 0.016), (uv - o - float2(0.012, 0.004)) / float2(0.05, 0.016)));
                c *= 1.0 - 0.3 * shd * ba * clamp(1.0 + y * 4.0, 0.2, 1.0);
                float2 bq = (uv - bc) / br;
                float bd = length(bq);
                if (bd < 1.2) {
                    float3 bn = normalize(float3(bq, sqrt(max(1.0 - bq.x * bq.x - bq.y * bq.y, 0.0))));
                    bn.y = -bn.y;
                    float3 Lb = float3(Lk.x, -Lk.y, Lk.z);
                    float bdf = max(dot(bn, Lb), 0.0);
                    float3 bcol = float3(0.93, 0.38, 0.36) * (0.3 + 0.8 * bdf) + float3(0.5, 0.2, 0.2) * pow(1.0 - bn.z, 2.0) * 0.4;
                    bcol += pow(max(dot(bn, normalize(Lb + float3(0.0, 0.0, 1.0))), 0.0), 40.0) * 0.7;
                    c = mix(c, float3(0.35, 0.1, 0.08), fillp((bd - 1.0) * br - 0.0015, 1.2) * ba);
                    c = mix(c, bcol, fillp((bd - 1.0) * br, 1.2) * ba);
                }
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
            float chgBolt(float2 b) {
                return min(chgTri(b, float2(0.35, 1.65), float2(-0.45, 0.6), float2(0.2, 0.62)),
                           chgTri(b, float2(-0.2, 0.78), float2(0.45, 0.8), float2(-0.35, -0.3)));
            }
            // Charge: a glossy bevelled black casing holding inset glass cells. They light one by one round
            // the ring, glowing from inside; an extruded gold bolt with a hot core rides the charge front with
            // a flickering spark ahead; full, the whole battery flashes. Lit from the top left of the screen.
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                if (v > 1.2 || v < -2.8) return float4(0.0);
                float u = fract(uT / 6.0);
                float lvl = clamp(u / 0.75, 0.0, 1.0);
                float full = step(0.75, u);
                float fl = full * (1.0 - smoothstep(0.75, 0.9, u));
                float n = fit(2.0), id;
                float2 q = cells(p, n, 0.0, id);
                float g = a * TAU;
                float2 rn = float2(sin(g), -cos(g)), tn = float2(cos(g), sin(g)), ls = normalize(float2(-0.45, -0.75));
                float3 Lk = normalize(float3(-0.45, -0.75, 0.65)), Hk = normalize(Lk + float3(0.0, 0.0, 1.0));
                float4 c = float4(0.0);
                c = over(c, float3(0.02, 0.02, 0.03), fill(abs(v) - 0.68));
                // Casing: a rounded glossy tube with a sharp window reflection.
                float r = clamp(v / 0.62, -1.0, 1.0);
                float3 N = normalize(float3(rn * r, sqrt(max(1.0 - r * r, 0.0)) + 0.05));
                float dif = max(dot(N, Lk), 0.0), nh = max(dot(N, Hk), 0.0);
                float3 cas = float3(0.1, 0.105, 0.12) * (0.4 + 0.9 * dif) + float3(0.9, 0.93, 1.0) * (pow(nh, 60.0) * 0.6 + smoothstep(0.96, 0.985, nh) * 0.25);
                cas += float3(0.5, 0.55, 0.7) * pow(1.0 - N.z, 3.0) * 0.25;
                c = over(c, cas, fill(abs(v) - 0.62));
                // Inset glass cells: inner shadow on the lit side, a bright lip opposite, glow when charged.
                float2 lc = float2(dot(ls, tn), dot(ls, rn));
                float2 hb = float2(L / n * 0.5 - 0.24, 0.27);
                float seg = sdBox(q, hb) - 0.06;
                float segS = sdBox(q + lc * 0.14, hb) - 0.06;
                float lit = step((id + 1.0) / n, lvl + 0.001);
                float front = step(id / n, lvl) * (1.0 - lit);
                float blink = step(0.5, fract(uT * 4.0));
                float on = max(lit, front * blink * 0.7);
                float3 hot = mix(float3(1.0, 0.72, 0.12), float3(1.0, 0.96, 0.72), fl);
                float glow = clamp(1.0 + seg * 2.5, 0.0, 1.0);
                float3 glass = mix(float3(0.16, 0.16, 0.18), mix(hot, float3(1.0, 0.95, 0.7), glow * 0.5), on);
                glass *= 1.0 - 0.45 * fill(-segS) * (1.0 - on * 0.6);
                c = over(c, glass, fill(seg));
                c = over(c, float3(1.0, 0.98, 0.9), fill(abs(q.y - 0.14) - 0.04) * fill(seg + 0.1) * (0.18 + 0.4 * on));
                c = over(c, float3(0.7, 0.72, 0.8), fill(abs(seg + 0.02) - 0.025) * step(0.0, -dot(q, lc)) * 0.5);
                // Charged cells throw a warm glow onto the casing round them.
                c.rgb += hot * c.a * on * exp(-max(seg, 0.0) * 5.0) * 0.25 * step(0.0, seg);
                // The bolt at the charge front, standing inward over the gap.
                float2 b = at(p, lvl * (1.0 - full));
                b.y = -b.y;
                float sh = 0.06 * (hash(floor(uT * 12.0)) - 0.5);
                b -= float2(sh, 0.2 + 0.05 * sin(uT * TAU * 2.0));
                b /= 1.35 + 0.3 * fl;
                b.x /= 1.3;
                if (abs(b.x) < 1.4 && b.y > -0.9 && b.y < 2.3) {
                    float bolt = chgBolt(b);
                    float2 bl = float2(lc.x, -lc.y);
                    c = over(c, float3(0.0), fill(chgBolt(b + bl * 0.3) - 0.05) * 0.45);
                    c = over(c, float3(0.07, 0.05, 0.02), fill(bolt - 0.12));
                    // Extruded: bevelled sides from the shape's gradient, flat lit face, hot glowing core.
                    float2 gr = float2(chgBolt(b + float2(0.04, 0.0)) - bolt, chgBolt(b + float2(0.0, 0.04)) - bolt) / 0.04;
                    float bev = clamp(-bolt / 0.13, 0.0, 1.0);
                    float3 bn = normalize(float3(-gr * (1.0 - bev) * 1.4, 0.35 + bev));
                    float3 bL = float3(bl * 0.75, 0.65);
                    float bd = max(dot(bn, normalize(bL)), 0.0);
                    float3 gold = float3(1.0, 0.76, 0.16) * (0.45 + 0.7 * bd) + float3(1.0, 0.97, 0.85) * pow(max(dot(bn, normalize(normalize(bL) + float3(0.0, 0.0, 1.0))), 0.0), 30.0) * 0.6;
                    gold = mix(gold, float3(1.0, 0.98, 0.86), fill(bolt + 0.2) * (0.5 + 0.3 * sin(uT * TAU * 4.0)));
                    c = over(c, clamp(gold, 0.0, 1.0), fill(bolt));
                }
                // A spark arcing along the casing just ahead of the front.
                float2 f = at(p, lvl);
                float i0 = floor(f.x * 2.5), fr = fract(f.x * 2.5), fk = floor(uT * 12.0);
                float j = mix(hash(i0 + fk * 7.1), hash(i0 + 1.0 + fk * 7.1), fr) - 0.5;
                float ad = abs(-f.y - j * 0.8);
                float am = step(0.4, f.x) * step(f.x, 2.4) * (1.0 - full);
                c = over(c, float3(1.0, 0.85, 0.4), fill(ad - 0.16) * am * 0.35);
                c = over(c, float3(1.0, 0.98, 0.88), fill(ad - 0.05) * am);
                return c;
            }
            """;

    // Charge: a dark green circuit board. Copper traces run along the edges and a few pulses of
    // current flow along them; the middle stays quiet.
    static final String CHARGE_CHAT = """
            // One trace cell: d = distance to the copper in width units (big when the cell is empty),
            // nd = which way is "across" the trace (for its rounded profile), h = the cell's kind.
            float cgTrace(float2 uv, out float2 nd, out float h, out float2 g) {
                float gs = 0.06;
                g = uv / gs;
                float2 gi = floor(g), gf = fract(g) - 0.5;
                h = hash2(gi);
                float a1 = max(abs(gf.y), -gf.x), a2 = max(abs(gf.x), -gf.y);
                float d = h < 0.4 ? abs(gf.y) : (h < 0.7 ? abs(gf.x) : min(a1, a2));
                nd = h < 0.4 || (h >= 0.7 && a1 < a2) ? float2(0.0, sign(gf.y)) : float2(sign(gf.x), 0.0);
                return step(0.25, hash2(gi + 17.0)) > 0.5 ? d * gs : 1.0;
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.05, 0.2, 0.15), float3(0.03, 0.13, 0.1), uv.y / H);
                c += (vnoise(uv * 40.0) - 0.5) * 0.015;
                c *= 1.0 - 0.25 * length((uv - float2(0.5, H * 0.5)) / float2(0.9, H));
                float edge = max(max(smoothstep(0.3, 0.02, uv.x), smoothstep(0.7, 0.98, uv.x)), max(smoothstep(0.35, 0.0, uv.y), smoothstep(H - 0.45, H, uv.y)));
                float m = mix(0.03, 1.0, edge * edge);
                float3 Lk = normalize(float3(-0.5, -0.7, 0.6)), Hk = normalize(Lk + float3(0.0, 0.0, 1.0));
                float2 nd, g, nd2, g2;
                float h, h2;
                // Raised copper traces: soft shadow down-right, rounded lit profile, a sharp copper glint.
                float ds = cgTrace(uv - float2(0.0025, 0.0035), nd2, h2, g2);
                c *= 1.0 - 0.35 * m * fillp(ds - 0.004, 3.0);
                float d = cgTrace(uv, nd, h, g);
                float w = 0.003;
                float e = clamp(d / w, 0.0, 1.0);
                float3 N = normalize(float3(nd * e, sqrt(max(1.0 - e * e, 0.0)) + 0.1));
                float dif = max(dot(N, Lk), 0.0);
                float3 cu = float3(0.66, 0.52, 0.27) * (0.3 + 0.65 * dif) + float3(1.0, 0.9, 0.7) * pow(max(dot(N, Hk), 0.0), 24.0) * 0.6;
                float tr = fillp(d - w, 1.2);
                c = mix(c, cu, tr * 0.75 * m);
                // Tinned pads at some cell corners: little lit domes with a dark drill hole.
                float2 pc = fract(g + 0.5) - 0.5;
                float pad = length(pc) * 0.06;
                float ph = step(0.82, hash2(floor(g + 0.5) + 5.0));
                float2 pe = pc * 0.06 / 0.008;
                float3 pn = normalize(float3(pe, sqrt(max(1.0 - dot(pe, pe), 0.0)) + 0.2));
                float3 tin = float3(0.75, 0.74, 0.7) * (0.35 + 0.75 * max(dot(pn, Lk), 0.0)) + pow(max(dot(pn, Hk), 0.0), 40.0) * 0.8;
                c = mix(c, tin, fillp(pad - 0.008, 1.2) * ph * m);
                c = mix(c, float3(0.02, 0.04, 0.03), fillp(pad - 0.0028, 1.2) * ph * m);
                // Current: bright pulses running along the traces.
                float2 gi = floor(g);
                float row = h < 0.4 ? g.x : g.y;
                float sp = h < 0.4 ? 1.0 : -1.0;
                float per = 10.0 + 10.0 * floor(hash(gi.y * 3.1) * 3.0);
                float pulse = fract((row * 0.08) * sp - t / per + hash(h < 0.4 ? gi.y : gi.x));
                float pl = smoothstep(0.9, 1.0, pulse) * step(pulse, 0.995);
                c = mix(c, float3(1.0, 0.92, 0.6), tr * pl * m * 0.85);
                c += float3(1.0, 0.8, 0.3) * pl * m * 0.12 * exp(-d * d / 0.00006) * step(d, 0.5);
                // Three chips at the edges: black epoxy blocks with a bevel, silver legs, soft shadows.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 o = fi < 0.5 ? float2(0.72, H - 0.16) : (fi < 1.5 ? float2(0.075, H * 0.3) : float2(0.93, H * 0.62));
                    float2 bs = fi < 0.5 ? float2(0.12, 0.055) : float2(0.04, 0.09);
                    float2 q = uv - o;
                    if (abs(q.x) > bs.x + 0.04 || abs(q.y) > bs.y + 0.04) continue;
                    float cs = sdBox(q - float2(0.006, 0.008), bs) - 0.006;
                    c *= 1.0 - 0.5 * clamp(1.0 - cs / 0.012, 0.0, 1.0) * step(0.0, cs + 0.012);
                    float2 lq = fi < 0.5 ? float2(fract(q.x / 0.02) - 0.5, abs(q.y) - bs.y - 0.008) : float2(abs(q.x) - bs.x - 0.008, fract(q.y / 0.02) - 0.5);
                    float leg = fi < 0.5 ? max(abs(lq.x) * 0.02 - 0.004, abs(lq.y) - 0.009) : max(abs(lq.y) * 0.02 - 0.004, abs(lq.x) - 0.009);
                    leg = max(leg, fi < 0.5 ? abs(q.x) - bs.x + 0.008 : abs(q.y) - bs.y + 0.008);
                    float lg = 0.65 + 0.35 * clamp(-(fi < 0.5 ? lq.y * sign(q.y) : lq.x * sign(q.x)) * 60.0, -1.0, 1.0);
                    c = mix(c, float3(0.78, 0.78, 0.76) * lg, fillp(leg, 1.2));
                    float cd = sdBox(q, bs) - 0.006;
                    float2 bn2 = abs(q.x) / bs.x > abs(q.y) / bs.y ? float2(sign(q.x), 0.0) : float2(0.0, sign(q.y));
                    float bv = clamp(1.0 + cd / 0.007, 0.0, 1.0);
                    float3 bn = normalize(float3(bn2 * bv, 1.0));
                    float3 ep = float3(0.07, 0.075, 0.08) * (0.45 + 0.9 * max(dot(bn, Lk), 0.0)) + float3(0.9) * pow(max(dot(bn, Hk), 0.0), 30.0) * 0.25 * bv;
                    ep += 0.04 * fillp(length(q + bs * 0.6) - 0.006, 1.2);
                    c = mix(c, ep, fillp(cd, 1.5));
                }
                return c;
            }
            """;

    // Ninja: a dark indigo band wrapped like cloth. A little ninja (masked head, red headband tails
    // flying) dashes round, a spinning shuriken ahead of it and puffs of smoke behind.
    static final String NINJA_RING = """
            // Lit part helpers: a capsule (normal from the closest point on its bone) and a ball, both
            // rounded towards the viewer; njLit shades a colour with the key light L (top left of the screen).
            float njCap(float2 q, float2 a, float2 b, float r, out float3 n) {
                float2 pa = q - a, ba = b - a;
                float2 e = (pa - ba * clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0)) / r;
                n = normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) + 0.1));
                return length(e) * r - r;
            }
            float3 njBall(float2 q, float2 c, float2 r) {
                float2 e = (q - c) / r;
                return normalize(float3(e, sqrt(max(1.0 - dot(e, e), 0.0)) * 1.1 + 0.05));
            }
            float3 njLit(float3 alb, float3 n, float3 L, float sp) {
                float nl = dot(n, L);
                float3 h = normalize(L + float3(0.0, 0.0, 1.0));
                float3 c = alb * (0.4 + 0.8 * max(nl, 0.0)) + float3(0.35, 0.4, 0.6) * alb * clamp(n.y, 0.0, 1.0) * 0.3;
                c += float3(1.0, 0.98, 0.94) * pow(max(dot(n, h), 0.0), 30.0) * sp;
                return clamp(c + float3(0.55, 0.6, 0.85) * pow(1.0 - n.z, 3.0) * 0.35, 0.0, 1.0);
            }
            // Ninja: a dark indigo cloth band wound round in overlapping wraps (each wrap a lit fold). Our
            // round-hooded ninja dashes round it, red headband tails streaming, a steel throwing star
            // spinning ahead and soft smoke puffs left behind.
            float4 ring(float2 p) {
                float v = rv(p), a = turns(p), L = ringLen();
                if (v > 1.2 || v < -2.6) return float4(0.0);
                float g0 = a * TAU;
                float2 rn = float2(sin(g0), -cos(g0)), tn = float2(cos(g0), sin(g0)), Ls = normalize(float2(-0.55, -0.83));
                float3 Lk = normalize(float3(-0.45, -0.75, 0.65));
                float4 c = float4(0.0);
                c = over(c, float3(0.03, 0.03, 0.06), fill(abs(v) - 0.66));
                float wr = fract(a * fit(1.8) + v * 0.4);
                float r = clamp(v / 0.6, -1.0, 1.0);
                float2 wd = normalize(tn * 0.55 + rn * 0.4);
                float3 N = normalize(float3(rn * r * 0.8 - wd * cos(wr * PI) * 0.55, sqrt(max(1.0 - r * r, 0.0)) + 0.35));
                float dif = max(dot(N, Lk), 0.0);
                float3 cloth = float3(0.15, 0.17, 0.29) * (0.35 + 0.95 * dif) + float3(0.5, 0.55, 0.8) * pow(max(dot(N, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 12.0) * 0.12;
                cloth *= 1.0 - 0.45 * smoothstep(0.12, 0.0, wr) - 0.2 * smoothstep(0.85, 1.0, wr);
                cloth *= 0.95 + 0.1 * vnoise(float2(a * L * 6.0, v * 6.0));
                c = over(c, cloth, band(p));
                float pos = uT / 6.0;
                // Smoke puffs left behind: soft lit balls that swell and fade.
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float k = fract(uT / 1.5 + fi / 3.0);
                    float2 s = at(p, pos - (1.8 + k * 3.6) / L);
                    s.y = -s.y;
                    float rr = 0.35 + 0.5 * k;
                    float2 sc0 = float2(0.0, 0.45);
                    float pd = sdCircle(s - sc0, rr);
                    if (pd > 0.3) continue;
                    float3 sn = njBall(s, sc0 - float2(0.0, 0.0), float2(rr));
                    float g = (pos - (1.8 + k * 3.6) / L) * TAU;
                    float3 Lp = normalize(float3(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))), 0.75));
                    float3 sm = mix(float3(0.9, 0.9, 0.93), float3(0.6, 0.62, 0.68), k) * (0.6 + 0.45 * max(dot(sn, Lp), 0.0));
                    c = over(c, sm, fill(pd) * (1.0 - k) * 0.8);
                }
                // The ninja, in its own frame: x forward, y up towards the photo.
                float2 q = at(p, pos);
                q.y = -q.y;
                float g = pos * TAU;
                float3 Lt = normalize(float3(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))), 0.75));
                c = over(c, float3(0.0, 0.0, 0.03), exp(-dot((q - float2(-0.2, -0.1)) / float2(1.5, 0.35), (q - float2(-0.2, -0.1)) / float2(1.5, 0.35))) * 0.45 * band(p));
                q.y -= 0.1 * abs(sin(uT * TAU * 2.0));
                q /= 1.6;
                if (abs(q.x) < 1.8 && q.y > -0.4 && q.y < 1.5) {
                    float ph = uT * TAU * 4.0, s1 = sin(ph), c1 = cos(ph);
                    float fl = sin(uT * TAU * 3.0 - q.x * 3.0);
                    float3 nt, nl1, nl2, na, nd;
                    float t1 = njCap(q, float2(-0.35, 1.02), float2(-1.3, 1.12 + 0.15 * fl), 0.08, nt);
                    float t2 = njCap(q, float2(-0.35, 0.95), float2(-1.15, 0.78 + 0.15 * fl), 0.07, nd);
                    if (t2 < t1) { t1 = t2; nt = nd; }
                    float l1 = njCap(q, float2(-0.02, 0.32), float2(0.32 * s1, max(0.0, c1) * 0.12 - 0.05), 0.1, nl1);
                    float l2 = njCap(q, float2(-0.02, 0.32), float2(-0.32 * s1, max(0.0, -c1) * 0.12 - 0.05), 0.1, nl2);
                    float ar = njCap(q, float2(0.04, 0.56), float2(-0.3 - 0.1 * s1, 0.42), 0.085, na);
                    float body = sdEllipse(q - float2(-0.02, 0.45), float2(0.25, 0.24));
                    float head = sdCircle(q - float2(0.05, 0.9), 0.45);
                    float all = min(min(min(t1, l1), min(l2, ar)), min(body, head));
                    c = over(c, float3(0.02, 0.02, 0.04), fill(all * 1.6 - 0.12) * 0.95);
                    float3 suit = float3(0.24, 0.27, 0.44);
                    c = over(c, njLit(float3(0.8, 0.14, 0.12), nt, Lt, 0.3), fill(t1 * 1.6));
                    c = over(c, njLit(suit * 0.75, nl2, Lt, 0.15), fill(l2 * 1.6));
                    c = over(c, njLit(suit, njBall(q, float2(-0.02, 0.45), float2(0.25, 0.24)), Lt, 0.2), fill(body * 1.6));
                    c = over(c, njLit(float3(0.75, 0.13, 0.11), njBall(q, float2(-0.02, 0.45), float2(0.25, 0.24)), Lt, 0.2), fill(max(body, abs(q.y - 0.36) - 0.04) * 1.6));
                    c = over(c, njLit(suit, nl1, Lt, 0.15), fill(l1 * 1.6));
                    c = over(c, njLit(suit * 0.9, na, Lt, 0.15), fill(ar * 1.6));
                    float3 hn = njBall(q, float2(0.05, 0.9), float2(0.45));
                    c = over(c, njLit(suit, hn, Lt, 0.45), fill(head * 1.6));
                    float hb = max(head, abs(q.y - 1.08 + 0.1 * q.x) - 0.07);
                    c = over(c, njLit(float3(0.8, 0.14, 0.12), hn, Lt, 0.4), fill(hb * 1.6));
                    float pl = max(hb, max(abs(q.x - 0.36) - 0.09, abs(q.y - 1.06 + 0.1 * q.x) - 0.06));
                    c = over(c, njLit(float3(0.6, 0.62, 0.7), hn, Lt, 1.2), fill(pl * 1.6));
                    float slit = max(head + 0.05, max(abs(q.y - 0.88) - 0.1, -q.x + 0.02));
                    c = over(c, njLit(float3(0.98, 0.79, 0.64), hn, Lt, 0.2), fill(slit * 1.6));
                    c = over(c, float3(0.05), fill(sdEllipse(q - float2(0.36, 0.89), float2(0.045, 0.06)) * 1.6));
                    c = over(c, float3(0.05), fill(sdEllipse(q - float2(0.17, 0.89), float2(0.04, 0.06)) * 1.6));
                }
                // The throwing star ahead: bevelled steel blades, each with two facets that flash as it spins.
                float2 sq = at(p, pos + 3.2 / L);
                sq.y = -sq.y;
                if (dot(sq, sq) < 4.0) {
                    sq = rot(sq - float2(0.0, 0.6), uT * TAU * 2.0) / 1.35;
                    float an = atan(sq.y, sq.x);
                    float bl = pow(abs(cos(2.0 * an)), 6.0);
                    float star = length(sq) - (0.24 + 0.5 * bl);
                    float ba = floor(an / (PI * 0.5) + 0.5) * PI * 0.5;
                    float sd = sign(sin(an - ba));
                    float3 fn = normalize(float3(rot(float2(0.0, sd), ba + uT * TAU * 2.0) * 0.9, 1.0));
                    float3 Lf = Lt;
                    float fd = max(dot(fn, Lf), 0.0);
                    float3 steel = float3(0.55, 0.58, 0.64) * (0.35 + 0.8 * fd) + float3(1.0) * pow(max(dot(fn, normalize(Lf + float3(0.0, 0.0, 1.0))), 0.0), 40.0) * 0.9;
                    c = over(c, float3(0.03, 0.03, 0.05), fill(star - 0.12));
                    c = over(c, clamp(steel, 0.0, 1.0), fill(star));
                    c = over(c, float3(0.04, 0.04, 0.06), fill(length(sq) - 0.09));
                }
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
            // One row of houses: a tiled roof lit by the moon (rounded tile ridges, courses, an eave shadow)
            // over a dark wooden wall with warm paper windows; far rows sink into the blue haze.
            float3 njRow(float3 c, float2 uv, float w, float y0, float sd, float far, float t) {
                float rl = njRoof(uv.x, w, y0, sd);
                if (uv.y < rl - 0.004) return c;
                float3 Lm = normalize(float3(-0.45, -0.6, 0.65));
                float id = floor(uv.x / w), xn = fract(uv.x / w) - 0.5;
                float top = y0 - 0.06 * hash(id + sd);
                float ax = max(abs(xn) * 2.0 - 0.12, 0.0) / 0.78;
                // The roof face runs from the ridge line down to the eave, whose tips turn up.
                float eave = top + 0.085 - 0.03 * smoothstep(0.6, 1.0, ax);
                float ry = clamp((uv.y - rl) / max(eave - rl, 0.004), 0.0, 1.0);
                float sl = (njRoof(uv.x + 0.004, w, y0, sd) - njRoof(uv.x - 0.004, w, y0, sd)) / 0.008;
                // Tiles: round ridges running down the slope, with a step at each course.
                float tx = fract(uv.x / (0.02 * (1.0 - 0.35 * far))) * 2.0 - 1.0;
                float course = fract((uv.y - rl) / 0.014);
                float3 N = normalize(float3(tx * 0.7 + clamp(sl, -2.0, 2.0) * 0.3, -0.8 + 0.5 * ry, 0.6 - 0.3 * course));
                float dif = max(dot(N, Lm), 0.0);
                float3 tile = float3(0.17, 0.19, 0.29) * (0.35 + 1.15 * dif);
                tile += float3(0.75, 0.8, 0.95) * pow(max(dot(N, normalize(Lm + float3(0.0, 0.0, 1.0))), 0.0), 18.0) * 0.4;
                tile *= 1.0 - 0.3 * smoothstep(0.75, 1.0, course);
                tile = mix(tile, float3(0.55, 0.6, 0.78), fillp(abs(uv.y - rl) - 0.0012, 1.2) * 0.45);
                tile = mix(tile, float3(0.03, 0.03, 0.06), fillp(abs(uv.y - eave) - 0.0015, 1.2) * 0.8);
                // Wall and paper windows under the eave, in the eave's shadow at the top.
                float hw = w * 0.4;
                float3 wall = float3(0.05, 0.055, 0.09) * (abs(xn * w) < hw ? 1.0 : 0.55);
                wall *= 1.0 - 0.6 * exp(-(uv.y - eave) * 60.0);
                float wy = eave + 0.05;
                float wn = sdBox(float2(abs(abs(xn * w) - w * 0.17), uv.y - wy), float2(0.028, 0.024));
                float lit = step(0.35, hash(id * 1.3 + sd));
                float fl = 0.92 + 0.08 * sin(t * TAU / 12.0 + id * 2.0);
                float2 lat = abs(fract(float2(xn * w, uv.y - wy) / 0.012) - 0.5);
                float3 paper = float3(0.95, 0.68, 0.38) * fl * (1.0 - 0.6 * step(0.4, max(lat.x, lat.y)));
                wall = mix(wall, paper, fillp(wn, 1.2) * lit);
                wall += float3(0.9, 0.55, 0.25) * lit * exp(-max(wn, 0.0) * 50.0) * 0.12;
                float3 h = uv.y < eave && ax <= 1.0 ? tile : wall;
                float3 haze = mix(float3(0.2, 0.24, 0.36), float3(0.3, 0.34, 0.46), far);
                h = mix(h, haze, far * 0.55);
                return mix(c, h, fillp(rl - uv.y, 1.5));
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT;
                float3 c = mix(float3(0.05, 0.07, 0.15), float3(0.26, 0.3, 0.42), smoothstep(0.1, H - 0.3, uv.y));
                float st = step(0.996, hash2(floor(uv * 300.0))) * smoothstep(H * 0.5, 0.0, uv.y);
                c += st * (0.5 + 0.5 * sin(t * TAU / 10.0 + hash2(floor(uv * 300.0)) * 30.0)) * 0.6;
                // The moon: a lit ball (limb darkening, soft maria) with a wide glow.
                float2 mo = float2(0.28, 0.24);
                float2 me = (uv - mo) / 0.11;
                float md = length(me);
                c += float3(0.5, 0.55, 0.7) * exp(-md * 1.2) * 0.25;
                float3 mn = normalize(float3(me, sqrt(max(1.0 - md * md, 0.0))));
                float3 mcol = float3(0.95, 0.92, 0.82) * (0.55 + 0.45 * mn.z) * (1.0 - 0.12 * smoothstep(0.45, 0.7, fbm(me * 2.0 + 3.0)));
                c = mix(c, mcol, fillp((md - 1.0) * 0.11, 2.0));
                float cl = fbm(float2(uv.x * 2.5 - t / 120.0 * 2.5, uv.y * 7.0));
                float cm = smoothstep(0.5, 0.8, cl) * smoothstep(0.4, 0.2, abs(uv.y - 0.3));
                c = mix(c, float3(0.22, 0.26, 0.37) + float3(0.25, 0.25, 0.22) * exp(-md * 0.8), cm * 0.75);
                // Three rows of roofs, far to near, with mist pooling between them.
                c = njRow(c, uv + float2(0.21, 0.0), 0.26, H - 0.62, 3.0, 1.0, t);
                c = mix(c, float3(0.26, 0.3, 0.42), smoothstep(0.1, 0.0, abs(uv.y - (H - 0.5))) * 0.35);
                c = njRow(c, uv + float2(0.13, 0.0), 0.33, H - 0.46, 1.0, 0.5, t);
                c = mix(c, float3(0.22, 0.26, 0.38), smoothstep(0.08, 0.0, abs(uv.y - (H - 0.33))) * 0.35);
                c = njRow(c, uv, 0.42, H - 0.3, 7.0, 0.0, t);
                // The shadow leaping across the near roofs once a minute.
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
                float3 deep = float3(0.04, 0.24, 0.34);
                float3 c = mix(float3(0.2, 0.58, 0.64), deep, smoothstep(0.0, H, uv.y));
                // Light rays from the surface, slow.
                float ray = sin((uv.x + uv.y * 0.35) * 14.0 + sin(t * TAU / 40.0) * 1.5) * sin((uv.x - uv.y * 0.2) * 9.0 - t * TAU / 60.0);
                c += float3(0.1, 0.14, 0.12) * smoothstep(0.2, 1.0, ray) * smoothstep(H * 0.7, 0.0, uv.y);
                float3 Ld = normalize(float3(-0.3, -0.9, 0.4));
                // Kelp at both sides: ribbons lit from above across their width, a gas bladder at each leaf,
                // the far ones lost in the blue haze.
                for (int i = 0; i < 5; i++) {
                    float fi = float(i);
                    float far = (fi == 1.0 || fi == 3.0) ? 1.0 : 0.0;
                    float kx = fi < 3.0 ? 0.03 + fi * 0.06 : 0.9 + (fi - 3.0) * 0.07;
                    float sw = sin(uv.y * 6.0 + t * TAU / 20.0 + fi * 2.0) * 0.02 * (H - uv.y);
                    float w = (far > 0.5 ? 0.008 : 0.013) * (1.0 + 0.3 * sin(uv.y * 40.0 + fi));
                    float xn = clamp((uv.x - kx - sw) / w, -1.0, 1.0);
                    float d = abs(uv.x - kx - sw) - w;
                    d = max(d, (H * (0.3 + 0.2 * hash(fi))) - uv.y);
                    float3 kn = normalize(float3(xn, -0.4, sqrt(max(1.0 - xn * xn, 0.0))));
                    float3 kc = float3(0.16, 0.44, 0.26) * (0.45 + 0.8 * max(dot(kn, Ld), 0.0)) + float3(0.25, 0.35, 0.2) * pow(max(dot(kn, normalize(Ld + float3(0.0, 0.0, 1.0))), 0.0), 20.0) * 0.4;
                    kc = mix(kc, c, far * 0.5);
                    c = mix(c, kc, fillp(d, 1.5) * 0.95);
                    float by = (fract(uv.y / 0.16 + hash(fi * 3.0)) - 0.5) * 0.16;
                    float2 bq = float2(uv.x - kx - sw - w * 1.2, by);
                    c = mix(c, mix(float3(0.5, 0.55, 0.25), c, far * 0.5), fillp(length(bq) - 0.007, 1.5) * step(H * (0.3 + 0.2 * hash(fi)) + 0.02, uv.y));
                }
                // Sand with soft ripples lit from above and caustics dancing on it.
                float sd = H - 0.13 - 0.03 * sin(uv.x * 5.0 + 1.0);
                float sl = 0.15 * cos(uv.x * 5.0 + 1.0);
                float3 sand = float3(0.86, 0.76, 0.56) * (0.82 + 0.18 * sin(uv.x * 60.0 + uv.y * 20.0) * 0.5 + sl);
                float ca = sin(uv.x * 40.0 + sin(uv.y * 30.0 + t * TAU / 12.0) * 1.5 + t * TAU / 30.0) * sin(uv.y * 34.0 - uv.x * 12.0 + t * TAU / 20.0);
                sand += float3(0.18, 0.2, 0.15) * smoothstep(0.5, 0.95, ca);
                sand = mix(sand, deep * 1.4, 0.2);
                c = mix(c, sand, fillp(sd - uv.y, 2.0));
                // Two rounded rocks in the corners, lit from above, caustics on their tops.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float2 ro = float2(fi < 0.5 ? 0.06 : 0.95, H - 0.11);
                    float2 rr = float2(0.11 - 0.02 * fi, 0.07);
                    float2 re = (uv - ro) / rr;
                    float rd = sdEllipse(uv - ro, rr) + (vnoise(uv * 50.0) - 0.5) * 0.006;
                    float3 rn = normalize(float3(re, sqrt(max(1.0 - dot(re, re), 0.0)) + 0.1));
                    float3 rc = float3(0.55, 0.56, 0.54) * (0.5 + 0.75 * max(dot(rn, Ld), 0.0)) + float3(0.15, 0.17, 0.12) * smoothstep(0.5, 0.95, ca) * clamp(-rn.y, 0.0, 1.0);
                    c = mix(c, c * 0.6, fillp(sdEllipse(uv - ro - float2(0.02, 0.05), rr * float2(1.1, 0.4)), 10.0) * 0.6);
                    c = mix(c, mix(rc, deep, 0.18), fillp(rd, 1.5));
                }
                // Coral fans and lumps along the bottom, rounded and lit from above, shadowed under.
                float n = vnoise(uv * 18.0);
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float2 o = float2(0.2 + 0.2 * fi + 0.06 * hash(fi), H - 0.14);
                    float r = 0.06 + 0.035 * hash(fi * 3.1);
                    float2 cq = uv - o;
                    float ang = atan(cq.x, -cq.y);
                    float fing = pow(abs(cos(ang * 3.5 + fi)), 0.6);
                    float d = length(cq * float2(1.0, 0.8)) - r * (0.45 + 0.55 * fing) + (n - 0.5) * 0.02;
                    d = max(d, uv.y - o.y - 0.02);
                    float3 cc = fi == 1.0 || fi == 3.0 ? float3(0.98, 0.52, 0.42) : float3(0.98, 0.7, 0.5);
                    float lit = clamp(0.55 - cq.y / r * 0.5 + (fing - 0.5) * 0.3, 0.0, 1.0);
                    float3 cl = cc * (0.45 + 0.65 * lit) + float3(1.0, 0.9, 0.8) * smoothstep(0.004, 0.0, abs(d + 0.006)) * step(cq.y, -r * 0.3) * 0.25;
                    c = mix(c, c * 0.65, fillp(d - 0.012, 8.0) * 0.5 * step(-0.01, cq.y));
                    c = mix(c, mix(cl, deep, 0.15), fillp(d, 2.0));
                }
                // Bubbles rising by the kelp: clear spheres with a bright rim and a highlight.
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float per = fi < 2.0 ? 20.0 : 30.0;
                    float k = fract(t / per + hash(fi * 5.1));
                    float2 o = float2((fi < 2.0 ? 0.08 : 0.9) + 0.015 * sin(k * 30.0) + fi * 0.01, (H - 0.2) * (1.0 - k));
                    float br = 0.008 + 0.003 * hash(fi);
                    float bd = length(uv - o);
                    c = mix(c, c * 1.1 + float3(0.04, 0.06, 0.06), fillp(bd - br, 1.0));
                    c = mix(c, float3(0.85, 0.97, 1.0), fillp(abs(bd - br) - 0.0012, 1.0) * 0.6);
                    c = mix(c, float3(1.0), fillp(length(uv - o + float2(0.35, 0.4) * br) - br * 0.25, 1.0) * 0.9);
                }
                // The octopus drifts across every 60 s, mantle lit from above, arms trailing and rippling.
                float k = fract(t / 60.0);
                float2 o = float2(1.2 - k * 1.4, H * 0.55 + 0.04 * sin(t * TAU / 10.0));
                float2 q = (uv - o) / 1.6;
                if (abs(q.x) > 0.1 || abs(q.y) > 0.06) return c;
                float head = sdEllipse(q - float2(-0.005, -0.015), float2(0.03, 0.026));
                float yy = (q.y + 0.004 + 0.003 * sin(q.x * 110.0 - t * TAU / 2.0)) / 0.009;
                float ai = floor(yy);
                float arms = abs(fract(yy) - 0.5) * 0.009 - 0.0036 * (1.0 - smoothstep(0.0, 0.06 + 0.015 * hash(ai + 3.0), q.x)) + 0.0004;
                arms = max(arms, max(-q.x, q.x - 0.06 - 0.015 * hash(ai + 3.0)));
                arms = max(arms, max(-0.006 - q.y, q.y - 0.03));
                float od = smin(head, arms, 0.006);
                float2 he = (q - float2(-0.005, -0.015)) / float2(0.03, 0.026);
                float3 hn = normalize(float3(he, sqrt(max(1.0 - dot(he, he), 0.0)) + 0.1));
                float ol = head < arms ? 0.35 + 0.65 * max(dot(hn, normalize(float3(-0.3, -0.6, 0.75))), 0.0) : 0.5 + 0.3 * clamp(-(q.y - 0.012) / 0.016, 0.0, 1.0);
                float3 oc = float3(0.98, 0.5, 0.4) * (0.6 + 0.6 * ol) + float3(1.0, 0.9, 0.85) * pow(max(dot(hn, normalize(Ld + float3(0.0, 0.0, 1.0))), 0.0), 24.0) * 0.4 * step(head, arms);
                c = mix(c, c * 0.7, fillp(od * 1.6 - 0.003, 1.5));
                c = mix(c, mix(oc, deep, 0.1), fillp(od * 1.6, 1.5));
                c = mix(c, float3(1.0), fillp((length(q - float2(-0.02, -0.01)) - 0.006) * 1.6, 1.0));
                c = mix(c, float3(0.07, 0.06, 0.12), fillp((length(q - float2(-0.022, -0.01)) - 0.0035) * 1.6, 1.0));
                return c;
            }
            """;
}
