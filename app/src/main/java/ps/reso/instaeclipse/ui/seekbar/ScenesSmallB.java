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
