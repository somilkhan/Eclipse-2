package io.github.somilkhan.instaeclipse2.ui.seekbar;

import androidx.annotation.Nullable;

/**
 * Small-size rings (feed avatars, under about 48 dp): the same character as the full ring in
 * {@code ScenesA..F}, drawn as one bold sticker hero with a thick dark outline on a plain two
 * colour band. Fine details (patterns, faces, small props) are left out so the silhouette reads.
 */
final class ScenesSmall {

    private ScenesSmall() {}

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 21: return JORDAN;
            default:
                String r = ScenesSmallA.ring(style);
                if (r == null) r = ScenesSmallB.ring(style);
                if (r == null) r = ScenesSmallC.ring(style);
                return r;
        }
    }

    /** Helpers for the small rings, on top of {@code RING_LIB}. Units: strokes. */
    static final String LIB = """
            const float3 INK = float3(0.06, 0.05, 0.07);
            // Plain band: alternating a/b cells (n of them round the ring, or 1 for one colour),
            // with a dark rim so it holds on any photo and page.
            float4 sBand(float2 p, float3 a, float3 b, float n) {
                float id;
                float2 g = cells(p, n, 0.0, id);
                float4 c = over(float4(0.0), INK, fill(abs(rv(p)) - 0.72) * 0.9);
                return over(c, mod(id, 2.0) < 0.5 ? a : b, band(p));
            }
            // The frame of the hero riding the ring at turn a: x forward, y up towards the photo,
            // in units of k strokes; y = 0 is the band's centre line.
            float2 sAt(float2 p, float a, float k) {
                float2 q = at(p, a);
                return float2(q.x, -q.y) / k;
            }
            // A sticker part: thick outline then the flat colour. d is in hero units, k = hero scale.
            float4 sInk(float4 c, float d, float k) { return over(c, INK, fill(d * k - 0.38)); }
            float4 sCol(float4 c, float d, float k, float3 col) { return over(c, col, fill(d * k)); }
            // Outline and colour in one go, for a single-colour shape.
            float4 sPart(float4 c, float d, float k, float3 col) { return sCol(sInk(c, d, k), d, k, col); }
            """;

    // Jordan: one big camel on a rose sandstone band.
    static final String JORDAN = """
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.86, 0.5, 0.4), float3(0.72, 0.36, 0.3), fit(3.0));
                float k = 2.5;
                float2 q = sAt(p, uT / 24.0, k);
                float s = sin(uT * TAU * 0.5);
                float d = smin(sdEllipse(q - float2(-0.05, 0.62), float2(0.62, 0.26)),
                        sdEllipse(q - float2(-0.12, 0.84), float2(0.32, 0.26)), 0.12);
                d = smin(d, sdSeg(q, float2(0.45, 0.66), float2(0.72, 1.08)) - 0.12, 0.08);
                d = min(d, sdEllipse(q - float2(0.84, 1.1), float2(0.22, 0.12)));
                d = min(d, sdSeg(q, float2(0.36, 0.6), float2(0.36 + 0.1 * s, 0.22)) - 0.09);
                d = min(d, sdSeg(q, float2(-0.44, 0.6), float2(-0.44 - 0.1 * s, 0.22)) - 0.09);
                c = sPart(c, d, k, float3(0.8, 0.56, 0.32));
                // Red saddle cloth, the one detail kept.
                c = sCol(c, sdBox(q - float2(-0.1, 0.7), float2(0.2, 0.13)), k, float3(0.8, 0.12, 0.14));
                return c;
            }
            """;
}
