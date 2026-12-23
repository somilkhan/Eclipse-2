package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Small-size rings for characters 15-19, 22-29, see {@link ScenesSmall}. */
final class ScenesSmallB {

    private ScenesSmallB() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 15: return OOZE;
            case 16: return KATANA;
            case 17: return REAPER;
            case 18: return STRETCH;
            case 19: return CHARGE;
            case 22: return PalestineScene.SMALL;
            case 23: return FranceScene.SMALL;
            case 24: return UkScene.SMALL;
            case 25: return EnglandScene.SMALL;
            case 26: return RussiaScene.SMALL;
            case 27: return IndiaScene.SMALL;
            case 28: return NINJA;
            case 29: return SEA;
            default: return null;
        }
    }

    // Black ooze: one glossy goo blob with big white eyes, wobbling round a black goo band.
    static final String OOZE = """
            float4 ring(float2 p) {
                float v = rv(p);
                float3 rim = uDark > 0.5 ? float3(0.5, 0.48, 0.62) : INK;
                float4 c = over(float4(0.0), rim, fill(abs(v) - 0.72));
                // Goo band shaded as a tube: lit on the side that faces the top-left key light.
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float s = clamp(v / 0.5, -1.0, 1.0);
                float2 rd = p / max(length(p), 1.0);
                float3 bn = float3(rd * s, sqrt(max(1.0 - s * s, 0.0)));
                float bs = pow(max(dot(bn, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 24.0);
                float3 goo = mix(float3(0.05, 0.045, 0.07), float3(0.16, 0.13, 0.24), clamp(dot(bn, Lk), 0.0, 1.0));
                c = over(c, goo + float3(0.75, 0.8, 0.95) * bs * 0.8, band(p));
                // The blob, a glossy bead with big eyes.
                float k = 2.7, pos = uT / 24.0;
                float2 q = sAt(p, pos, k);
                float g = pos * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                float2 Lb = float2(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))));
                float w = sin(uT * TAU * 0.5);
                float2 er = float2(0.55 + 0.05 * w, 0.4 - 0.05 * w);
                float d = smin(sdEllipse(q - float2(0.0, 0.5), er), sdCircle(q - float2(-0.5, 0.2), 0.16), 0.2);
                c = over(c, rim, fill(d * k - 0.38));
                float2 e0 = (q - float2(0.0, 0.5)) / er;
                float lit = clamp(0.5 + 0.5 * dot(e0, Lb), 0.0, 1.0);
                float3 bc = mix(float3(0.05, 0.045, 0.08), float3(0.24, 0.2, 0.34), lit);
                bc += float3(0.35, 0.38, 0.55) * smoothstep(0.75, 1.0, length(e0)) * (1.0 - lit) * (uDark > 0.5 ? 1.0 : 0.4);
                c = sCol(c, d, k, bc);
                c = sCol(c, sdCircle(q - float2(0.0, 0.5) - Lb * float2(0.32, 0.22), 0.09), k, float3(0.88, 0.9, 1.0));
                float2 e = float2(abs(q.x - 0.18) - 0.17, q.y - 0.55);
                c = sCol(c, sdEllipse(e, float2(0.15, 0.18)), k, float3(1.0, 0.97, 0.88));
                c = sCol(c, sdCircle(e - float2(0.04, 0.0), 0.08), k, float3(0.02));
                return c;
            }
            """;

    // Katana: one bold whole katana (steel blade, oval guard, dark hilt) riding a braided indigo cord.
    static final String KATANA = """
            float4 ring(float2 p) {
                // A whole sword in its own rigid frame riding the ring (blade about three times the hilt),
                // not a blade bent round it. x along it from the guard, v across it (+ the edge, outwards).
                float L = ringLen();
                float2 q = at(p, fract(uT / 24.0));
                float x = q.x + 2.0, v = q.y + 0.35 + 0.035 * (x - 2.0) * (x - 2.0);
                float tip = 6.2;
                float tp = sqrt(clamp((tip - x) / 1.4, 0.0, 1.0));
                float edge = -0.38 + 0.76 * tp;
                float blade = max(max(-0.38 - v, v - edge), max(0.25 - x, x - tip));
                float guard = sdEllipse(float2(x, v), float2(0.3, 0.95));
                float grip = sdBox(float2(x + 1.55, v), float2(1.3, 0.42)) - 0.06;
                float all = min(blade, min(guard, grip));
                float4 c = sBand(p, float3(0.17, 0.15, 0.3), float3(0.36, 0.33, 0.56), fit(1.1));
                c = over(c, INK, fill(all - 0.38));
                // Steel shaded across the blade: the flat by the spine and the face to the edge each catch the
                // top-left key light by how the curve turns them; one bright streak where they face it.
                float2 rd = p / max(length(p), 1.0);
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float w = (v + 0.38) / max(edge + 0.38, 0.01);
                float3 n = normalize(float3(rd * (w < 0.45 ? -0.4 : 0.6), 1.0));
                float dl = clamp(0.5 + 0.6 * dot(n, Lk) - 0.3, 0.0, 1.0);
                float3 st = mix(float3(0.42, 0.46, 0.54), float3(0.9, 0.92, 0.95), dl);
                st = mix(st, float3(0.97, 0.98, 1.0), step(0.78, w) * 0.7);
                st += float3(1.0) * pow(max(dot(n, normalize(Lk + float3(0.0, 0.0, 1.0))), 0.0), 40.0) * 0.8;
                c = over(c, clamp(st, 0.0, 1.0), fill(blade));
                float gv = clamp(v / 0.42, -1.0, 1.0);
                float gl = clamp(0.55 - 0.45 * dot(rd * gv, Lk.xy), 0.3, 1.0);
                c = over(c, float3(0.15, 0.13, 0.24) * (0.6 + gl), fill(grip));
                c = over(c, float3(0.93, 0.9, 0.82) * (0.7 + 0.3 * gl), fill(abs(abs(fract(x / 0.9) - 0.5) * 0.9 - abs(v) * 0.8) - 0.1) * fill(grip + 0.12));
                float2 ge = float2(x / 0.3, v / 0.95);
                float gb = clamp(0.6 - 0.5 * dot(rd * ge.y, Lk.xy), 0.3, 1.0);
                c = over(c, float3(0.85, 0.66, 0.28) * (0.55 + 0.6 * gb), fill(guard));
                c = over(c, float3(0.14, 0.12, 0.12), fill(guard + 0.14));
                return c;
            }
            """;

    // Reaper: one bold hooded reaper in a dark cloak with his scythe, drifting along the bottom of the mist band, upright.
    static final String REAPER = """
            float4 ring(float2 p) {
                float v = rv(p);
                // Mist band, two tones, rounded: lighter on the side facing the top-left key light.
                float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72) * 0.9);
                float s = clamp(v / 0.5, -1.0, 1.0);
                float2 rd = p / max(length(p), 1.0);
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float3 bn = float3(rd * s * 0.8, sqrt(max(1.0 - s * s * 0.64, 0.0)));
                float id;
                cells(p, fit(3.0), 0.0, id);
                float3 mist = mod(id, 2.0) < 0.5 ? float3(0.24, 0.28, 0.38) : float3(0.3, 0.35, 0.46);
                c = over(c, mist * (0.6 + 0.65 * clamp(dot(bn, Lk), 0.0, 1.0)), band(p));
                // He drifts along the bottom arc, 5 to 7 o'clock and back, always upright on screen.
                float k = 2.5, g = (0.5 + sin(uT * TAU / 24.0) / 12.0) * TAU;
                float2 d = (p - float2(sin(g), -cos(g)) * uR) / uW;
                float2 q = float2(d.x, -d.y) / k;
                if (abs(q.x) > 0.9 || q.y < -0.5 || q.y > 1.6) return c;
                q.y -= 0.06 * sin(uT * TAU / 3.0);
                float2 Lb = normalize(float2(-0.55, 0.83));
                float hood = smin(sdCircle(q - float2(0.0, 0.92), 0.27), sdSeg(q, float2(-0.1, 1.0), float2(-0.3, 1.28)) - 0.05, 0.12);
                float body = smin(hood, max(sdEllipse(q - float2(-0.05, 0.5), float2(0.34, 0.46)), 0.2 - q.y), 0.1);
                float staff = sdSeg(q, float2(0.42, 0.15), float2(0.42, 1.25)) - 0.07;
                float blade = max(max(sdCircle(q - float2(0.02, 1.0), 0.48), -sdCircle(q - float2(0.08, 0.82), 0.46)),
                        max(q.x - 0.46, 1.0 - q.y));
                c = sInk(c, min(body, min(staff, blade)), k);
                c = sCol(c, staff, k, float3(0.6, 0.42, 0.24));
                c = sCol(c, blade, k, float3(0.78, 0.82, 0.9));
                c = sCol(c, max(blade, -sdCircle(q - float2(0.05, 0.9), 0.44)), k, float3(1.0));
                // Cloak with a key-light gradient across it and a cool moon rim on the far side.
                float2 ce = (q - float2(-0.03, 0.65)) / float2(0.36, 0.55);
                float lit = clamp(0.5 + 0.6 * dot(ce, Lb), 0.0, 1.0);
                float3 cl = mix(float3(0.17, 0.16, 0.25), float3(0.44, 0.41, 0.58), lit);
                cl += float3(0.3, 0.35, 0.5) * smoothstep(0.7, 1.0, length(ce)) * (1.0 - lit);
                c = sCol(c, body, k, cl);
                c = sCol(c, sdCircle(q - float2(-0.03, 0.65) - Lb * float2(0.18, 0.3), 0.07), k, float3(0.62, 0.6, 0.75));
                c = sCol(c, sdEllipse(q - float2(0.09, 0.9), float2(0.15, 0.17)), k, float3(0.02, 0.02, 0.03));
                c = sCol(c, sdCircle(float2(abs(q.x - 0.13) - 0.06, q.y - 0.92), 0.04), k, float3(0.88, 0.91, 0.96));
                return c;
            }
            """;

    // Stretch: the coral rubber band itself, hooked by a fingertip, pulled in and let go with a boing.
    static final String STRETCH = """
            float4 ring(float2 p) {
                float u = fract(uT / 3.0);
                float a = floor(uT / 3.0) * 0.375;
                float2 q = at(p, a);
                float h = u < 0.6 ? 2.6 * smoothstep(0.0, 0.6, u)
                        : 2.6 * exp(-(u - 0.6) * 9.0) * cos((u - 0.6) * 40.0);
                float dip = h * clamp(1.0 - abs(q.x) / 6.0, 0.0, 1.0) * step(-8.0, q.y);
                float v = rv(p) + dip;
                float hw = 0.55 - 0.1 * clamp(h / 2.6, 0.0, 1.0);
                float4 c = over(float4(0.0), INK, fill(abs(v) - hw - 0.25) * 0.95);
                // Round rubber tube: lit from the top left of the screen, one sharp highlight line.
                float r = clamp(v / hw, -1.0, 1.0);
                float2 rn = normalize(p);
                float k = dot(rn, float2(-0.5, -0.85)) * r + sqrt(max(1.0 - r * r, 0.0)) * 0.6;
                float3 rub = mix(float3(0.62, 0.17, 0.13), float3(0.96, 0.46, 0.36), clamp(k * 0.8 + 0.35, 0.0, 1.0));
                c = over(c, rub, fill(abs(v) - hw));
                float hl = -0.4 * sign(dot(rn, float2(-0.5, -0.85)));
                c = over(c, float3(1.0, 0.86, 0.8), fill(abs(r - hl) * hw - 0.07) * fill(abs(v) - hw + 0.1) * 0.85);
                // The peg ball hooking it, there while it pulls.
                float on = u < 0.62 ? 1.0 : 0.0;
                float2 b = float2(q.x, q.y + dip + hw + 0.75);
                float f = sdCircle(b, 0.75);
                c = over(c, INK, fill(f - 0.3) * on);
                float2 bs = b.x * float2(-rn.y, rn.x) + b.y * rn;
                float3 wood = mix(float3(0.6, 0.42, 0.22), float3(0.95, 0.78, 0.52), clamp(0.5 - dot(bs, float2(-0.5, -0.85)) * 0.8, 0.0, 1.0));
                c = over(c, wood, fill(f) * on);
                c = over(c, float3(1.0, 0.97, 0.9), fill(sdCircle(bs - float2(-0.5, -0.85) * 0.32, 0.18)) * on * 0.9);
                return c;
            }
            """;

    // Charge: the ring is a battery charging cell by cell behind one bold yellow lightning bolt.
    static final String CHARGE = """
            float4 ring(float2 p) {
                float a = fract(uT / 24.0);
                float n = fit(3.0), id;
                float2 g = cells(p, n, 0.0, id);
                float lit = step((id + 0.5) / n, a);
                float v = rv(p);
                float4 c = over(float4(0.0), INK, fill(abs(v) - 0.72));
                float seg = fill(abs(g.x) - (ringLen() / n * 0.5 - 0.3));
                // Two-tone band: dark casing, cells charged yellow, a bevel highlight on the outer lip.
                float3 sc = mix(float3(0.34, 0.35, 0.38), float3(1.0, 0.8, 0.18), lit);
                c = over(c, mix(float3(0.13, 0.13, 0.15), sc, seg), band(p));
                c = over(c, float3(1.0, 0.97, 0.88), fill(abs(v - 0.28) - 0.07) * band(p) * (0.25 + 0.4 * lit * seg));
                float k = 2.5;
                float2 q = sAt(p, a, k);
                q.y -= 0.05 * sin(uT * TAU * 2.0);
                float b = min(min(sdSeg(q, float2(0.3, 1.3), float2(-0.12, 0.76)),
                        sdSeg(q, float2(-0.12, 0.76), float2(0.18, 0.72))),
                        sdSeg(q, float2(0.18, 0.72), float2(-0.18, 0.2))) - 0.13;
                // The bolt: thick outline, key-light gradient (screen top left), one specular dot.
                float2 rn = normalize(p);
                float2 qs = (q.x - 0.05) * float2(-rn.y, rn.x) - (q.y - 0.75) * rn;
                float sh = clamp(0.45 - dot(qs, float2(-0.5, -0.85)) * 1.3, 0.0, 1.0);
                c = sInk(c, b, k);
                c = sCol(c, b, k, mix(float3(1.0, 0.95, 0.55), float3(0.92, 0.6, 0.08), sh));
                c = over(c, float3(1.0, 1.0, 0.92), fill(sdCircle(q - float2(0.22, 1.18), 0.08) * k) * 0.95);
                return c;
            }
            """;







    // Ninja: indigo cloth band, one dashing ninja with the eye slit and red headband tails flying.
    static final String NINJA = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.13, 0.15, 0.25), float3(0.22, 0.25, 0.38), fit(3.0));
                c = over(c, float3(0.55, 0.6, 0.85), fill(abs(rv(p) - 0.28) - 0.07) * band(p) * 0.35);
                float k = 2.7;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU * 2.0);
                q.y -= 0.04 * abs(s);
                float body = smin(sdCircle(q - float2(0.12, 0.9), 0.3),
                        sdEllipse(q - float2(-0.02, 0.48), float2(0.22, 0.26)), 0.1);
                body = min(body, min(sdSeg(q, float2(0.0, 0.35), float2(0.2 * s, 0.2)),
                        sdSeg(q, float2(0.0, 0.35), float2(-0.2 * s, 0.2))) - 0.08);
                float tail = sdSeg(q, float2(-0.12, 1.0), float2(-0.62, 1.08 + 0.1 * s)) - 0.09;
                // Key light from the screen's top left, as a gradient across the hero (q is in its frame).
                float2 rn = normalize(p);
                float2 qs = (q.x - 0.08) * float2(-rn.y, rn.x) - (q.y - 0.75) * rn;
                float lk = clamp(0.5 + dot(qs, float2(-0.5, -0.85)) * 1.6, 0.0, 1.0);
                c = sInk(c, min(body, tail), k);
                c = sCol(c, tail, k, mix(float3(0.62, 0.08, 0.07), float3(0.95, 0.24, 0.18), lk));
                c = sCol(c, body, k, mix(float3(0.16, 0.18, 0.3), float3(0.36, 0.4, 0.6), lk));
                float hd = sdCircle(q - float2(0.12, 0.9), 0.3);
                c = sCol(c, max(hd, abs(q.y - 1.08) - 0.06), k, mix(float3(0.62, 0.08, 0.07), float3(0.95, 0.24, 0.18), lk));
                c = sCol(c, sdBox(q - float2(0.26, 0.88), float2(0.18, 0.08)) - 0.02, k, mix(float3(0.85, 0.66, 0.5), float3(1.0, 0.86, 0.7), lk));
                float2 hl = float2(0.12, 0.9) + float2(dot(float2(-0.5, -0.85), float2(-rn.y, rn.x)), -dot(float2(-0.5, -0.85), rn)) * 0.17;
                c = over(c, float3(0.85, 0.9, 1.0), fill(sdCircle(q - hl, 0.06) * k) * 0.9 * step(hd, 0.0));
                return c;
            }
            """;

    // Sea: teal sea band with a cream crest, one big coral octopus swimming round, arms trailing.
    static final String SEA = """
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = sBand(p, float3(0.08, 0.42, 0.5), float3(0.2, 0.6, 0.64), fit(3.0));
                // Water rounded like a tube, a lit bevel on the top-left side, then the cream crest.
                float s = clamp(v / 0.5, -1.0, 1.0);
                float2 rd = p / max(length(p), 1.0);
                float3 Lk = normalize(float3(-0.5, -0.7, 0.75));
                float3 bn = float3(rd * s * 0.8, sqrt(max(1.0 - s * s * 0.64, 0.0)));
                float bl = dot(bn, Lk);
                c.rgb *= 0.75 + 0.4 * clamp(bl, 0.0, 1.0);
                c = over(c, float3(0.97, 0.93, 0.82) * (0.8 + 0.25 * clamp(bl, 0.0, 1.0)), fill(abs(v - 0.36) - 0.14) * band(p));
                float k = 2.5, pos = uT / 24.0;
                float2 q = sAt(p, pos, k);
                float sw = sin(uT * TAU);
                q.y -= 0.06 * sw;
                float g = pos * TAU;
                float2 Ls = normalize(float2(-0.55, -0.83));
                float2 Lb = float2(dot(Ls, float2(cos(g), sin(g))), -dot(Ls, float2(sin(g), -cos(g))));
                // Four curling arms trailing behind the mantle.
                float arms = 9.0;
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float y0 = 0.42 + 0.14 * fi;
                    float ph = sw * (fi - 1.5) * 0.09;
                    float ln = mod(fi, 2.0);
                    float2 a = float2(0.0, y0), b = float2(-0.36 - 0.1 * ln, y0 + (fi - 1.5) * 0.16 + ph), e = float2(-0.5 - 0.14 * ln, b.y + (ln > 0.5 ? 0.14 : -0.14) - ph);
                    arms = min(arms, min(sdSeg(q, a, b), sdSeg(q, b, e)) - 0.085 * clamp(1.0 + q.x * 0.6, 0.5, 1.0));
                }
                float head = sdEllipse(q - float2(0.22, 0.8), float2(0.38, 0.32));
                float d = smin(head, arms, 0.12);
                c = sInk(c, d, k);
                // Mantle as a soft ball: key-light gradient, a warm belly and one highlight.
                float2 he = (q - float2(0.22, 0.8)) / float2(0.38, 0.32);
                float lit = clamp(0.5 + 0.6 * dot(he, Lb), 0.0, 1.0) * step(head, arms + 0.05) + step(arms + 0.05, head) * 0.45;
                c = sCol(c, d, k, mix(float3(0.72, 0.26, 0.22), float3(1.0, 0.6, 0.48), lit));
                c = sCol(c, sdCircle(q - float2(0.22, 0.8) - Lb * float2(0.2, 0.16), 0.07), k, float3(1.0, 0.88, 0.8));
                c = sCol(c, sdCircle(q - float2(0.36, 0.84), 0.11), k, float3(1.0));
                c = sCol(c, sdCircle(q - float2(0.39, 0.84), 0.06), k, float3(0.05));
                return c;
            }
            """;
}
