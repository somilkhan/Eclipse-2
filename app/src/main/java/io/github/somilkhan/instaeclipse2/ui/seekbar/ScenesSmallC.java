package io.github.somilkhan.instaeclipse2.ui.seekbar;

import androidx.annotation.Nullable;

/** Small-size rings for characters 30-37, see {@link ScenesSmall}. */
final class ScenesSmallC {

    private ScenesSmallC() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 30: return EMINEM;
            case 31: return NF;
            case 32: return LOGIC;
            case 33: return CORDAE;
            case 34: return SNOOP;
            case 35: return CAIRO;
            case 36: return JOSH;
            case 37: return REVIVE;
            default: return null;
        }
    }

    // Eminem: one big tilted handheld mic on a notebook-paper band.
    static final String EMINEM = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.96, 0.94, 0.87), float3(0.55, 0.7, 0.9), fit(3.0));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.06 * sin(uT * TAU / 2.0);
                float hd = sdCircle(q - float2(0.3, 0.9), 0.34);
                float hn = sdSeg(q, float2(0.2, 0.75), float2(-0.2, 0.2)) - 0.14;
                c = sInk(c, min(hd, hn), k);
                c = sCol(c, hn, k, float3(0.18, 0.18, 0.21));
                c = sCol(c, hd, k, float3(0.8, 0.82, 0.86));
                // Dark collar under the grille, the one detail kept.
                c = sCol(c, max(hd, abs(dot(q - float2(0.3, 0.9), float2(0.62, 0.78)) + 0.22) - 0.08), k, float3(0.32, 0.33, 0.37));
                return c;
            }
            """;

    // NF: one grey rain cloud dripping on an ivory and black key band.
    static final String NF = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.94, 0.93, 0.9), float3(0.17, 0.17, 0.19), fit(1.6));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k);
                q.y -= 0.05 * sin(uT * TAU / 3.0);
                float f = fract(uT);
                float dr = sdSeg(q, float2(-0.22, 0.62 - f * 0.4), float2(-0.22, 0.5 - f * 0.4)) - 0.1;
                dr = min(dr, sdSeg(q, float2(0.2, 0.62 - fract(f + 0.5) * 0.4), float2(0.2, 0.5 - fract(f + 0.5) * 0.4)) - 0.1);
                c = sPart(c, dr, k, float3(0.6, 0.76, 0.95));
                float cl = smin(smin(sdCircle(q - float2(-0.34, 0.9), 0.26), sdCircle(q - float2(0.05, 1.04), 0.34), 0.12),
                        sdCircle(q - float2(0.4, 0.9), 0.24), 0.12);
                cl = max(cl, 0.72 - q.y);
                c = sPart(c, cl, k, float3(0.7, 0.71, 0.75));
                return c;
            }
            """;

    // Logic: one lilac ringed planet riding a deep-space band.
    static final String LOGIC = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.09, 0.09, 0.24), float3(0.22, 0.18, 0.44), fit(3.0));
                float k = 2.7;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.75);
                q.y -= 0.05 * sin(uT * TAU / 4.0);
                float2 rq = rot(q, 0.35);
                // Ellipse distance by its gradient, so the ring keeps one thickness all round.
                float2 er = rq / float2(0.88, 0.24);
                float rg = abs((length(er) - 1.0) * length(er) / length(er / float2(0.88, 0.24))) - 0.08;
                float pl = sdCircle(q, 0.52);
                c = sInk(c, min(pl, rg), k);
                c = sCol(c, rg, k, float3(0.94, 0.88, 0.74));
                c = sCol(c, pl, k, float3(0.62, 0.56, 0.88));
                // Front half of the ring crosses over the planet.
                float fr = max(rg, rq.y);
                c = sPart(c, fr, k, float3(0.94, 0.88, 0.74));
                return c;
            }
            """;

    // Cordae: one white paper plane swooping round a sunshine band.
    static final String CORDAE = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(1.0, 0.82, 0.34), float3(0.98, 0.58, 0.16), fit(3.0));
                float k = 2.7;
                float2 q = sAt(p, uT / 24.0, k);
                float sw = sin(uT * TAU / 4.0);
                q = rot(q - float2(0.0, 0.75 + 0.12 * sw), -0.25 * cos(uT * TAU / 4.0));
                float e1 = dot(q - float2(0.7, 0.0), normalize(float2(0.45, 1.3)));
                float e2 = dot(q - float2(0.7, 0.0), normalize(float2(0.45, -1.3)));
                float tri = max(max(e1, e2), -0.6 - q.x);
                c = sInk(c, tri, k);
                c = sCol(c, tri, k, float3(0.99, 0.98, 0.95));
                // Shaded lower wing, the fold.
                c = sCol(c, max(tri, q.y), k, float3(0.78, 0.78, 0.82));
                return c;
            }
            """;

    // Snoop Dogg: one teal lowrider hopping on its hydraulics round a sunset band.
    static final String SNOOP = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(1.0, 0.72, 0.3), float3(0.9, 0.36, 0.22), fit(3.0));
                float k = 2.9;
                float2 q = sAt(p, uT / 24.0, k);
                float hop = max(0.0, sin(uT * TAU / 1.5));
                hop *= hop;
                q = rot(q - float2(-0.5, 0.2), -0.3 * hop) + float2(-0.5, 0.2);
                q.y -= 0.08 * hop;
                float bd = sdBox(q - float2(0.0, 0.46), float2(0.78, 0.11)) - 0.06;
                bd = min(bd, sdBox(q - float2(-0.12, 0.7), float2(0.32, 0.1)) - 0.05);
                float wh = min(sdCircle(q - float2(0.48, 0.3), 0.17), sdCircle(q - float2(-0.48, 0.3), 0.17));
                c = sInk(c, min(bd, wh), k);
                c = sCol(c, bd, k, float3(0.1, 0.5, 0.58));
                c = sCol(c, wh, k, INK);
                // Cream window, the one detail kept.
                c = sCol(c, sdBox(q - float2(-0.12, 0.71), float2(0.22, 0.05)), k, float3(0.99, 0.88, 0.62));
                return c;
            }
            """;

    // Cairokee: one felucca with a big cream sail rocking round a Nile-blue band.
    static final String CAIRO = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.18, 0.34, 0.5), float3(0.08, 0.17, 0.3), fit(3.0));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k);
                q = rot(q - float2(0.0, 0.25), 0.08 * sin(uT * TAU / 3.0));
                float hl = max(sdEllipse(q - float2(0.05, 0.16), float2(0.72, 0.22)), q.y - 0.16);
                // Lateen sail: a long slanted yard up and back, the foot along the deck.
                float e1 = dot(q - float2(0.62, 0.3), normalize(float2(0.83, 0.97)));
                float e2 = dot(q - float2(-0.45, 0.3), normalize(float2(-0.85, 0.1)));
                float sl = max(max(e1, e2), 0.3 - q.y);
                c = sInk(c, min(hl, sl), k);
                c = sCol(c, sl, k, float3(0.98, 0.9, 0.74));
                c = sCol(c, hl, k, float3(0.74, 0.44, 0.2));
                return c;
            }
            """;

    // Josh A: one dark red rose with two leaves on a black-rose stem band.
    static final String JOSH = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.18, 0.3, 0.18), float3(0.22, 0.07, 0.1), fit(3.0));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.7);
                q = rot(q, 0.15 * sin(uT * TAU / 4.0));
                float an = atan(q.y, q.x), r = length(q);
                float rs = r - 0.4 * (0.84 + 0.16 * abs(cos(an * 2.5)));
                float lf = min(sdEllipse(rot(q - float2(-0.42, -0.3), 0.5), float2(0.26, 0.11)),
                        sdEllipse(rot(q - float2(0.42, -0.3), -0.5), float2(0.26, 0.11)));
                c = sInk(c, min(rs, lf), k);
                c = sCol(c, lf, k, float3(0.2, 0.42, 0.2));
                c = sCol(c, rs, k, float3(0.58, 0.07, 0.14));
                // A lighter curled petal round the heart, the one detail kept.
                c = sCol(c, max(abs(sdCircle(q - float2(0.03, 0.03), 0.17)) - 0.06, q.y - 0.12), k, float3(0.86, 0.22, 0.28));
                return c;
            }
            """;

    // Lil Revive: one fire-red phoenix feather riding the beat round a charcoal band.
    static final String REVIVE = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.2, 0.11, 0.08), float3(0.5, 0.08, 0.05), fit(3.0));
                float k = 2.8;
                float2 q = sAt(p, uT / 24.0, k);
                float bt = exp(-fract(uT) * 6.0);
                q = rot(q - float2(0.0, 0.7 + 0.12 * bt), 0.5 + 0.1 * sin(uT * TAU / 2.0));
                float fe = sdEllipse(q, float2(0.7, 0.25));
                // Pointed tip, a notch cut in the vane and a short quill at the base.
                fe = max(fe, max(dot(q - float2(0.72, 0.0), float2(0.4, 0.92)), dot(q - float2(0.72, 0.0), float2(0.4, -0.92))));
                fe = max(fe, -sdEllipse(q - float2(-0.1, 0.27), float2(0.12, 0.08)));
                fe = min(fe, sdSeg(q, float2(-0.6, 0.0), float2(-0.9, -0.04)) - 0.08);
                c = sInk(c, fe, k);
                c = sCol(c, fe, k, float3(0.86, 0.12, 0.05));
                c = sCol(c, max(fe, -q.x), k, float3(1.0, 0.6, 0.16));
                // Gold quill down the middle, the one detail kept.
                c = sCol(c, max(abs(q.y) - 0.05, abs(q.x + 0.05) - 0.5), k, float3(1.0, 0.88, 0.55));
                return c;
            }
            """;
}
