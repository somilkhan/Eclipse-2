package io.github.somilkhan.instaeclipse2.ui.seekbar;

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
            case 22: return PALESTINE;
            case 23: return FRANCE;
            case 24: return UK;
            case 25: return ENGLAND;
            case 26: return RUSSIA;
            case 27: return INDIA;
            case 28: return NINJA;
            case 29: return SEA;
            default: return null;
        }
    }

    // Black ooze: one glossy goo blob with big white eyes, wobbling round a black goo band.
    static final String OOZE = """
            float4 ring(float2 p) {
                float3 rim = uDark > 0.5 ? float3(0.5, 0.48, 0.62) : INK;
                float4 c = over(float4(0.0), rim, fill(abs(rv(p)) - 0.72));
                c = over(c, float3(0.1, 0.09, 0.13), band(p));
                float k = 2.7;
                float2 q = sAt(p, uT / 24.0, k);
                float w = sin(uT * TAU * 0.5);
                float d = smin(sdEllipse(q - float2(0.0, 0.5), float2(0.55 + 0.05 * w, 0.4 - 0.05 * w)),
                        sdCircle(q - float2(-0.5, 0.2), 0.16), 0.2);
                c = over(c, rim, fill(d * k - 0.38));
                c = sCol(c, d, k, float3(0.12, 0.11, 0.17));
                c = sCol(c, sdEllipse(q - float2(-0.22, 0.72), float2(0.16, 0.07)), k, float3(0.6, 0.6, 0.78));
                float2 e = float2(abs(q.x - 0.18) - 0.17, q.y - 0.55);
                c = sCol(c, sdEllipse(e, float2(0.15, 0.18)), k, float3(1.0));
                c = sCol(c, sdCircle(e - float2(0.04, 0.0), 0.08), k, float3(0.02));
                return c;
            }
            """;

    // Katana: the ring is the sword, one bold curved steel blade with an oval guard and a dark hilt.
    static final String KATANA = """
            float4 ring(float2 p) {
                float v = rv(p), L = ringLen();
                float s = fract(turns(p) - uT / 24.0) * L;
                float x = s > L - 9.0 ? s - L : s;
                float tip = L * 0.62;
                float tp = sqrt(clamp((tip - x) / 2.5, 0.0, 1.0));
                float blade = max(max(-0.6 - v, v - (-0.6 + 1.2 * tp)), max(0.3 - x, x - tip));
                float guard = sdEllipse(float2(x, v), float2(0.6, 1.35));
                float grip = sdBox(float2(x + 3.4, v), float2(3.0, 0.6)) - 0.08;
                float all = min(blade, min(guard, grip));
                float4 c = over(float4(0.0), INK, fill(all - 0.38));
                float3 st = mix(float3(0.5, 0.54, 0.6), float3(0.95, 0.96, 0.97), step(0.0, v));
                c = over(c, st, fill(blade));
                c = over(c, float3(0.15, 0.13, 0.24), fill(grip));
                c = over(c, float3(0.93, 0.9, 0.82), fill(abs(abs(fract(x / 1.5) - 0.5) * 1.5 - abs(v) * 0.9) - 0.15) * fill(grip + 0.12));
                c = over(c, float3(0.85, 0.66, 0.28), fill(guard));
                c = over(c, float3(0.14, 0.12, 0.12), fill(guard + 0.22));
                return c;
            }
            """;

    // Reaper: one bold hooded reaper in a dark cloak with his scythe, floating round the mist band.
    static final String REAPER = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.24, 0.28, 0.38), float3(0.34, 0.39, 0.5), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.06 * sin(uT * TAU / 3.0);
                float hood = smin(sdCircle(q - float2(0.0, 0.92), 0.27), sdSeg(q, float2(-0.1, 1.0), float2(-0.3, 1.28)) - 0.05, 0.12);
                float body = smin(hood, max(sdEllipse(q - float2(-0.05, 0.5), float2(0.34, 0.46)), 0.2 - q.y), 0.1);
                float staff = sdSeg(q, float2(0.42, 0.15), float2(0.42, 1.25)) - 0.07;
                float blade = max(max(sdCircle(q - float2(0.02, 1.0), 0.48), -sdCircle(q - float2(0.08, 0.82), 0.46)),
                        max(q.x - 0.46, 1.0 - q.y));
                c = sInk(c, min(body, min(staff, blade)), k);
                c = sCol(c, staff, k, float3(0.6, 0.42, 0.24));
                c = sCol(c, blade, k, float3(0.9, 0.92, 0.97));
                c = sCol(c, body, k, float3(0.3, 0.28, 0.42));
                c = sCol(c, sdEllipse(q - float2(0.09, 0.9), float2(0.15, 0.17)), k, float3(0.02, 0.02, 0.03));
                c = sCol(c, sdCircle(float2(abs(q.x - 0.13) - 0.06, q.y - 0.92), 0.04), k, float3(1.0));
                return c;
            }
            """;

    // Stretch: the coral rubber band itself, hooked by a fingertip, pulled in and let go with a boing.
    static final String STRETCH = """
            float4 ring(float2 p) {
                float u = fract(uT / 3.0);
                float a = floor(uT / 3.0) * 0.375;
                float2 q = at(p, a);
                float h = u < 0.6 ? 3.2 * smoothstep(0.0, 0.6, u)
                        : 3.2 * exp(-(u - 0.6) * 9.0) * cos((u - 0.6) * 40.0);
                float dip = h * clamp(1.0 - abs(q.x) / 6.0, 0.0, 1.0) * step(-8.0, q.y);
                float v = rv(p) + dip;
                float4 c = over(float4(0.0), float3(0.28, 0.07, 0.05), fill(abs(v) - 0.75) * 0.95);
                c = over(c, float3(0.9, 0.38, 0.3), fill(abs(v) - 0.5));
                c = over(c, float3(1.0, 0.75, 0.66), fill(abs(v - 0.18) - 0.12) * 0.7);
                float on = u < 0.62 ? 1.0 : 0.0;
                float f = smin(sdEllipse(float2(q.x, q.y + dip + 1.0), float2(0.65, 0.65)),
                        sdBox(float2(q.x, q.y + dip + 2.1), float2(0.6, 1.1)), 0.2);
                c = over(c, INK, fill(f - 0.38) * on);
                c = over(c, float3(0.92, 0.75, 0.55), fill(f) * on);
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
                float4 c = over(float4(0.0), INK, fill(abs(rv(p)) - 0.72));
                float seg = fill(abs(g.x) - (ringLen() / n * 0.5 - 0.3));
                float3 sc = mix(float3(0.36, 0.37, 0.4), float3(1.0, 0.8, 0.18), lit);
                c = over(c, mix(float3(0.14, 0.14, 0.16), sc, seg), band(p));
                float k = 2.5;
                float2 q = sAt(p, a, k);
                q.y -= 0.05 * sin(uT * TAU * 2.0);
                float b = min(min(sdSeg(q, float2(0.3, 1.3), float2(-0.12, 0.76)),
                        sdSeg(q, float2(-0.12, 0.76), float2(0.18, 0.72))),
                        sdSeg(q, float2(0.18, 0.72), float2(-0.18, 0.2))) - 0.13;
                c = sPart(c, b, k, float3(1.0, 0.86, 0.25));
                return c;
            }
            """;

    // Palestine: keffiyeh band, one big watermelon slice rocking round it.
    static final String PALESTINE = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.97, 0.96, 0.93), float3(0.12, 0.12, 0.12), fit(2.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.25);
                float r = 0.18 * sin(uT * TAU / 4.0), cr = cos(r), sr = sin(r);
                q = float2(cr * q.x + sr * q.y, -sr * q.x + cr * q.y);
                float2 m = q - float2(0.0, 0.7);
                float disc = max(sdCircle(m, 0.68), m.y);
                c = sPart(c, disc, k, float3(0.13, 0.48, 0.2));
                c = sCol(c, max(sdCircle(m, 0.55), m.y), k, float3(0.95, 0.96, 0.86));
                c = sCol(c, max(sdCircle(m, 0.47), m.y), k, float3(0.86, 0.15, 0.17));
                c = sCol(c, sdEllipse(float2(abs(m.x) - 0.2, m.y + 0.2), float2(0.06, 0.09)), k, float3(0.08, 0.05, 0.05));
                return c;
            }
            """;

    // France: iron rail band, one big gilded fleur-de-lis riding round it.
    static final String FRANCE = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.16, 0.17, 0.21), float3(0.5, 0.52, 0.58), fit(3.0));
                float k = 2.6;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.05 * sin(uT * TAU / 3.0);
                float2 s = float2(abs(q.x), q.y);
                float d = min(sdEllipse(q - float2(0.0, 0.88), float2(0.17, 0.46)),
                        max(sdCircle(s - float2(0.3, 0.74), 0.27), -sdCircle(s - float2(0.47, 0.9), 0.24)));
                d = min(d, sdBox(q - float2(0.0, 0.52), float2(0.4, 0.08)));
                d = min(d, sdEllipse(q - float2(0.0, 0.3), float2(0.13, 0.13)));
                float gl = fract(uT / 4.0);
                float3 gold = mix(float3(0.85, 0.64, 0.26), float3(1.0, 0.92, 0.65), exp(-pow((q.x + q.y - 3.0 * gl * 2.0 + 1.0) * 3.0, 2.0)));
                c = sPart(c, d, k, gold);
                return c;
            }
            """;

    // UK: dark wet road with a dashed white line, one big red double-decker driving round.
    static final String UK = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.22, 0.23, 0.26), float3(0.22, 0.23, 0.26), 1.0);
                float id;
                float2 g = cells(p, fit(3.0), 0.0, id);
                c = over(c, float3(0.92, 0.92, 0.88), fill(max(abs(g.x) - 0.7, abs(g.y) - 0.15)));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k);
                float body = sdBox(q - float2(0.0, 0.78), float2(0.72, 0.46)) - 0.06;
                float wh = min(sdCircle(q - float2(-0.42, 0.3), 0.15), sdCircle(q - float2(0.42, 0.3), 0.15));
                c = sInk(c, min(body, wh), k);
                c = sCol(c, body, k, float3(0.82, 0.1, 0.1));
                float win = max(abs(q.x) - 0.6, min(abs(q.y - 1.0) - 0.09, abs(q.y - 0.64) - 0.08));
                c = sCol(c, win, k, float3(0.98, 0.9, 0.62));
                c = sCol(c, wh, k, float3(0.08));
                return c;
            }
            """;

    // England: navy and gold band, one Queen's Guard in a red tunic and a tall black bearskin.
    static final String ENGLAND = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.1, 0.14, 0.34), float3(0.9, 0.72, 0.3), fit(3.0));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU);
                float legs = min(sdSeg(q, float2(-0.1, 0.45), float2(-0.1 - 0.1 * s, 0.2)),
                        sdSeg(q, float2(0.1, 0.45), float2(0.1 + 0.1 * s, 0.2))) - 0.09;
                float tunic = sdBox(q - float2(0.0, 0.66), float2(0.25, 0.22)) - 0.05;
                float gun = sdSeg(q, float2(0.28, 0.6), float2(0.28, 1.25)) - 0.06;
                float head = sdCircle(q - float2(0.05, 1.0), 0.17);
                float cap = sdEllipse(q - float2(-0.02, 1.3), float2(0.22, 0.28));
                c = sInk(c, min(min(legs, min(tunic, gun)), min(head, cap)), k);
                c = sCol(c, legs, k, float3(0.22, 0.24, 0.34));
                c = sCol(c, gun, k, float3(0.7, 0.72, 0.76));
                c = sCol(c, tunic, k, float3(0.9, 0.1, 0.12));
                c = sCol(c, max(tunic, abs(q.y - 0.55) - 0.06), k, float3(0.97, 0.96, 0.94));
                c = sCol(c, head, k, float3(0.95, 0.76, 0.62));
                c = sCol(c, cap, k, float3(0.07, 0.07, 0.08));
                return c;
            }
            """;

    // Russia: black and gold khokhloma band, one big red matryoshka rocking round it.
    static final String RUSSIA = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.08, 0.06, 0.05), float3(0.92, 0.7, 0.24), fit(3.0));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.22);
                float r = 0.2 * sin(uT * TAU / 2.0), cr = cos(r), sr = sin(r);
                q = float2(cr * q.x + sr * q.y, -sr * q.x + cr * q.y);
                float d = smin(sdEllipse(q - float2(0.0, 0.38), float2(0.42, 0.4)), sdCircle(q - float2(0.0, 0.88), 0.28), 0.1);
                c = sPart(c, d, k, float3(0.84, 0.12, 0.1));
                c = sCol(c, sdEllipse(q - float2(0.0, 0.32), float2(0.24, 0.24)), k, float3(0.98, 0.84, 0.5));
                c = sCol(c, sdCircle(q - float2(0.0, 0.88), 0.17), k, float3(0.98, 0.88, 0.76));
                return c;
            }
            """;

    // India: marigold garland band, one big clay diya with a flame bending as it rides.
    static final String INDIA = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(1.0, 0.55, 0.08), float3(1.0, 0.78, 0.16), fit(2.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float bowl = max(sdEllipse(q - float2(-0.05, 0.62), float2(0.5, 0.42)), q.y - 0.62);
                bowl = smin(bowl, sdSeg(q, float2(0.2, 0.55), float2(0.6, 0.66)) - 0.08, 0.08);
                float w = 0.08 * sin(uT * TAU * 2.0);
                float2 f = q - float2(0.52, 0.7);
                f.x += f.y * f.y * (0.35 + w * 2.0);
                float flame = sdEllipse(f - float2(0.0, 0.34), float2(0.2, 0.34 + w));
                c = sInk(c, min(bowl, flame), k);
                c = sCol(c, bowl, k, float3(0.72, 0.34, 0.16));
                c = sCol(c, max(bowl, abs(q.y - 0.5) - 0.05), k, float3(0.95, 0.72, 0.3));
                c = sCol(c, flame, k, float3(1.0, 0.78, 0.18));
                c = sCol(c, sdEllipse(f - float2(0.0, 0.26), float2(0.09, 0.16)), k, float3(1.0, 0.95, 0.7));
                return c;
            }
            """;

    // Ninja: indigo cloth band, one dashing ninja with the eye slit and red headband tails flying.
    static final String NINJA = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.13, 0.15, 0.25), float3(0.22, 0.25, 0.38), fit(3.0));
                float k = 2.7;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU * 2.0);
                q.y -= 0.04 * abs(s);
                float body = smin(sdCircle(q - float2(0.12, 0.9), 0.3),
                        sdEllipse(q - float2(-0.02, 0.48), float2(0.22, 0.26)), 0.1);
                body = min(body, min(sdSeg(q, float2(0.0, 0.35), float2(0.2 * s, 0.2)),
                        sdSeg(q, float2(0.0, 0.35), float2(-0.2 * s, 0.2))) - 0.08);
                float tail = sdSeg(q, float2(-0.12, 1.0), float2(-0.62, 1.08 + 0.1 * s)) - 0.08;
                c = sInk(c, min(body, tail), k);
                c = sCol(c, tail, k, float3(0.85, 0.16, 0.13));
                c = sCol(c, body, k, float3(0.24, 0.26, 0.42));
                c = sCol(c, max(sdCircle(q - float2(0.12, 0.9), 0.3), abs(q.y - 1.08) - 0.06), k, float3(0.85, 0.16, 0.13));
                c = sCol(c, sdBox(q - float2(0.26, 0.88), float2(0.18, 0.08)) - 0.02, k, float3(0.96, 0.8, 0.64));
                return c;
            }
            """;

    // Sea: teal sea band with a cream crest, one big coral octopus swimming round, arms trailing.
    static final String SEA = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.08, 0.42, 0.5), float3(0.2, 0.6, 0.64), fit(3.0));
                c = over(c, float3(0.97, 0.93, 0.82), fill(abs(rv(p) - 0.36) - 0.14) * band(p));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU);
                q.y -= 0.06 * s;
                float head = sdEllipse(q - float2(0.22, 0.8), float2(0.38, 0.32));
                float arms = min(sdSeg(q, float2(0.0, 0.7), float2(-0.62, 0.78 + 0.14 * s)),
                        sdSeg(q, float2(0.0, 0.55), float2(-0.58, 0.4 - 0.14 * s))) - 0.1;
                float d = smin(head, arms, 0.12);
                c = sPart(c, d, k, float3(0.94, 0.42, 0.34));
                c = sCol(c, sdCircle(q - float2(0.36, 0.84), 0.11), k, float3(1.0));
                c = sCol(c, sdCircle(q - float2(0.39, 0.84), 0.06), k, float3(0.05));
                return c;
            }
            """;
}
