package ps.reso.instaeclipse.ui.seekbar;

import androidx.annotation.Nullable;

/** Small rings for the music vibes 42-45, see {@link ScenesSmall}. */
final class ScenesSmallD {

    private ScenesSmallD() {}

    static final String LOWRIDER = """
            // Lowrider: sunset gold/purple band; the dog head in shades and a bucket hat sits at the
            // bottom right, nodding to the beat.
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.98, 0.72, 0.36), float3(0.62, 0.3, 0.62), fit(3.0));
                float k = 4.4;
                float g = 0.375 * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 1.5 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q = rot(q + float2(0.0, 0.4), 0.08 * sin(uT * TAU / 1.5)) - float2(0.0, 0.4);
                float2 m = float2(abs(q.x), q.y);
                float head = sdEllipse(q, float2(0.5, 0.43));
                float ear = sdEllipse(rot(m - float2(0.46, -0.14), 0.3), float2(0.15, 0.32));
                float crown = max(sdEllipse(q - float2(0.0, 0.3), float2(0.4, 0.25)), 0.25 - q.y);
                float brim = sdBox(q - float2(0.0, 0.28), float2(0.52, 0.015)) - 0.07;
                c = sInk(c, min(min(head, ear), min(crown, brim)), k);
                float3 nn = normalize(float3(q / 0.55, sqrt(max(1.0 - dot(q, q) / 0.3, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                c = sCol(c, ear, k, float3(0.5, 0.29, 0.14) * (0.7 + 0.4 * lit));
                c = sCol(c, head, k, float3(0.86, 0.62, 0.34) * (0.62 + 0.5 * lit));
                c = sCol(c, sdEllipse(q - float2(0.0, -0.19), float2(0.28, 0.19)), k, float3(0.98, 0.9, 0.76) * (0.8 + 0.25 * lit));
                c = sCol(c, sdEllipse(q - float2(0.0, -0.1), float2(0.09, 0.06)), k, INK);
                // Square shades with one bright highlight.
                float sh = min(sdBox(m - float2(0.19, 0.05), float2(0.15, 0.09)), sdBox(q - float2(0.0, 0.08), float2(0.08, 0.02)));
                c = sCol(c, sh, k, float3(0.05, 0.04, 0.06));
                c = over(c, float3(0.75, 0.95, 0.9), fill(sdSeg(q, float2(-0.3, 0.02), float2(-0.2, 0.12)) * k - 0.12) * 0.9);
                c = sCol(c, brim, k, float3(0.32, 0.66, 0.6) * (0.75 + 0.3 * lit));
                c = sCol(c, crown, k, float3(0.4, 0.78, 0.72) * (0.7 + 0.4 * lit));
                c = sCol(c, max(crown, abs(q.y - 0.37) - 0.04), k, float3(0.16, 0.16, 0.18));
                c = over(c, float3(1.0), fill((length((q - float2(-0.18, 0.44)) / float2(1.6, 1.0)) - 0.045) * k) * 0.7);
                return c;
            }
            """;


    static final String CAIRO_ROCK = """
            // Cairo Rock: Nile gold/blue band; the sand cat head (wide, low black-tipped ears, big eyes
            // ringed white) sits at the bottom right, nodding to the beat.
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.95, 0.66, 0.25), float3(0.2, 0.3, 0.6), fit(3.0));
                float k = 4.4;
                float g = 0.375 * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 1.5 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q = rot(q + float2(0.0, 0.4), 0.08 * sin(uT * TAU / 1.5)) - float2(0.0, 0.4);
                float2 m = float2(abs(q.x), q.y);
                float head = sdEllipse(q, float2(0.56, 0.42));
                float2 ea = rot(m - float2(0.48, 0.17), -0.55);
                float ear = max(-ea.x - 0.06, abs(ea.y) * 0.85 + ea.x * 0.62 - 0.1) - 0.03;
                c = sInk(c, min(head, ear), k);
                float3 nn = normalize(float3(q / 0.6, sqrt(max(1.0 - dot(q, q) / 0.34, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                c = sCol(c, ear, k, float3(0.88, 0.72, 0.48) * (0.7 + 0.4 * lit));
                c = sCol(c, max(ear, -ea.x + 0.11), k, INK);
                c = sCol(c, head, k, float3(0.88, 0.72, 0.48) * (0.62 + 0.5 * lit));
                c = sCol(c, sdEllipse(m - float2(0.08, -0.2), float2(0.13, 0.1)), k, float3(0.99, 0.95, 0.88));
                c = sCol(c, max(max(head, abs(fract(q.x * 6.0 + 0.5) - 0.5) / 6.0 - 0.025), max(0.24 - q.y, abs(q.x) - 0.2)), k, float3(0.4, 0.25, 0.14));
                // Big eyes ringed white, one shine.
                c = sCol(c, sdCircle(m - float2(0.2, 0.04), 0.14), k, float3(0.99, 0.97, 0.92));
                c = sCol(c, sdCircle(m - float2(0.2, 0.04), 0.095), k, float3(0.55, 0.65, 0.2));
                c = sCol(c, sdEllipse(m - float2(0.2, 0.04), float2(0.03, 0.08)), k, INK);
                c = sCol(c, sdEllipse(q - float2(0.0, -0.12), float2(0.05, 0.035)), k, float3(0.85, 0.45, 0.45));
                c = over(c, float3(1.0), fill((length((q - float2(-0.24, 0.24)) / float2(1.6, 1.0)) - 0.045) * k) * 0.7);
                return c;
            }
            """;

    static final String BLACK_ROSE = """
            // Black Rose: black/crimson band; a deep crimson rose bloom sticker at the bottom right,
            // swaying a little.
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.1, 0.08, 0.1), float3(0.5, 0.04, 0.12), fit(3.0));
                float k = 4.2;
                float g = 0.4 * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 1.3 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q = rot(q, 0.1 * sin(uT * TAU / 3.0));
                float r = length(q), an = atan(q.y, q.x);
                float leaf = sdEllipse(rot(q - float2(0.4, -0.3), 0.6), float2(0.24, 0.1));
                float bloom = r - 0.46 * (0.88 + 0.12 * cos(an * 5.0));
                c = sInk(c, min(bloom, leaf), k);
                c = sCol(c, leaf, k, float3(0.16, 0.32, 0.14));
                float3 nn = normalize(float3(q / 0.5, sqrt(max(1.0 - dot(q, q) / 0.25, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                c = sCol(c, bloom, k, float3(0.5, 0.04, 0.12) * (0.55 + 0.6 * lit));
                // Inner petals: a darker cup and the spiral heart.
                float inner = r - 0.3 * (0.88 + 0.12 * cos(an * 4.0 + 0.6));
                c = over(c, float3(0.1, 0.0, 0.03), fill(abs(inner) * k - 0.12));
                c = sCol(c, inner, k, float3(0.62, 0.06, 0.16) * (0.6 + 0.55 * lit));
                float sp = abs(fract(an / TAU + r * 4.0) - 0.5);
                c = over(c, float3(0.15, 0.0, 0.04), fill((sp - 0.12) * 1.0) * fill(r * k - 0.6 * k * 0.25) * 0.8);
                c = over(c, float3(1.0, 0.9, 0.92), fill((length((q - float2(-0.18, 0.2)) / float2(1.6, 1.0)) - 0.045) * k) * 0.7);
                return c;
            }
            """;

    static final String PHOENIX = """
            // Phoenix: red/gold band; the firebird head sticker with a flame crest at the bottom right.
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.95, 0.25, 0.1), float3(1.0, 0.75, 0.3), fit(3.0));
                float k = 4.2;
                float g = 0.375 * TAU;
                float2 ctr = float2(sin(g), -cos(g)) * (uR - 1.4 * uW);
                float2 q = (p - ctr) / (k * uW);
                q.y = -q.y;
                q.y -= 0.03 * sin(uT * TAU / 1.5);
                float t = uT * TAU * 2.0;
                float crest = 1e3;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float2 f = rot(q - float2(-0.1 + fi * 0.13, 0.3), (fi - 1.0) * 0.55 + 0.1);
                    float h = 0.42 - abs(fi - 1.0) * 0.1 + 0.03 * sin(t + fi * 2.0);
                    float y = clamp(f.y / h, 0.0, 1.0);
                    crest = min(crest, max(max(abs(f.x - 0.02 * sin(y * 5.0 + t) * y) - 0.13 * (1.0 - y) * sqrt(y + 0.15), -f.y), f.y - h));
                }
                float head = sdEllipse(q, float2(0.42, 0.4));
                float beak = max(sdEllipse(q - float2(-0.42, -0.02), float2(0.17, 0.08)), q.x + 0.3);
                c = sInk(c, min(min(head, crest), beak), k);
                c = sCol(c, crest, k, float3(1.0, 0.55, 0.12));
                c = sCol(c, crest + 0.035, k, float3(1.0, 0.9, 0.45));
                float3 nn = normalize(float3(q / 0.45, sqrt(max(1.0 - dot(q, q) / 0.2, 0.05))));
                float lit = clamp(dot(nn, normalize(float3(-0.5, 0.6, 0.65))), 0.0, 1.0);
                c = sCol(c, head, k, float3(0.95, 0.3, 0.1) * (0.62 + 0.5 * lit));
                c = sCol(c, max(head, sdEllipse(q - float2(-0.16, 0.04), float2(0.22, 0.2))), k, float3(1.0, 0.78, 0.35) * (0.75 + 0.3 * lit));
                c = sCol(c, beak, k, float3(1.0, 0.8, 0.25));
                c = sCol(c, sdCircle(q - float2(-0.2, 0.08), 0.06), k, INK);
                c = over(c, float3(1.0), fill((length((q - float2(-0.06, 0.24)) / float2(1.6, 1.0)) - 0.045) * k) * 0.7);
                return c;
            }
            """;

    @Nullable
    static String ring(int style) {
        switch (style) {
            case 42: return LOWRIDER;
            case 43: return CAIRO_ROCK;
            case 44: return BLACK_ROSE;
            case 45: return PHOENIX;
            default: return null;
        }
    }
}
