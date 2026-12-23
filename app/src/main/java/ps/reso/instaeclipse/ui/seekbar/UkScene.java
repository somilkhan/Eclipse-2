package ps.reso.instaeclipse.ui.seekbar;

/**
 * United Kingdom: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/uk.md
 */
final class UkScene {

    private UkScene() {}

    // UK: the band is honey limestone carved with narrow pointed Gothic panels and a gilt fillet,
    // like the Elizabeth Tower's own skin. A raymarched red double-decker drives round it once a loop.
    static final String RING = """
            float ukBox(float3 p, float3 b, float r) {
                float3 q = abs(p) - b + r;
                return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0) - r;
            }
            // The bus in strokes: x forward, y up from the road, z towards the viewer.
            float ukMap(float3 p) {
                float b = ukBox(p - float3(0.0, 1.34, 0.0), float3(2.3, 1.06, 0.62), 0.3);
                float3 f = float3(p.x - 1.5, p.y - 0.36, abs(p.z) - 0.5);
                float3 r = float3(p.x + 1.05, p.y - 0.36, abs(p.z) - 0.5);
                float arch = min(length(f.xy), length(r.xy)) - 0.44;
                b = max(b, -max(arch, -0.12 - f.z));
                float wh = max(min(length(f.xy), length(r.xy)) - 0.36, abs(f.z) - 0.12);
                return min(b, wh);
            }
            float4 ukMat(float3 p) {
                float az = abs(p.z);
                float2 f = float2(p.x - 1.5, p.y - 0.36), r = float2(p.x + 1.05, p.y - 0.36);
                float2 w = length(f) < length(r) ? f : r;
                if (length(w) < 0.4 && az > 0.36) {
                    if (length(w) > 0.22) return float4(0.07, 0.07, 0.08, 0.15);
                    float a = atan(w.y, w.x) + uT * TAU * 1.5;
                    return float4(float3(0.72, 0.73, 0.76) * (0.7 + 0.3 * step(0.5, fract(a * 0.95))), 0.9);
                }
                bool side = az > 0.5;
                bool front = p.x > 2.18;
                if (front && az > 0.28 && az < 0.5 && abs(p.y - 0.62) < 0.1) return float4(1.6, 1.45, 1.1, 0.0);
                if (p.y < 0.4) return float4(0.12, 0.05, 0.05, 0.3);
                if (abs(p.y - 1.45) < 0.08 && (side || front)) return float4(0.93, 0.86, 0.68, 0.5);
                bool up = abs(p.y - 1.86) < 0.26, low = abs(p.y - 1.08) < 0.25;
                if (side && (up || low) && abs(p.x) < 2.05 && fract((p.x + 2.05) / 0.68) > 0.12) return float4(0.16, 0.2, 0.27, 1.0);
                if (front && az < 0.48 && (up || (low && p.z > -0.05))) return float4(0.16, 0.2, 0.27, 1.0);
                if (p.x < -2.18 && up && az < 0.48) return float4(0.16, 0.2, 0.27, 1.0);
                return float4(0.8, 0.07, 0.08, 0.6);
            }
            float3 ukView(float3 v) {
                v.yz = rot(v.yz, -0.24);
                v.xz = rot(v.xz, -0.6);
                return v;
            }
            float4 ukBus(float4 c, float2 s) {
                if (abs(s.x) > 3.0 || s.y < -0.4 || s.y > 3.2) return c;
                // Soft shadow on the stone under the bus.
                c = over(c, float3(0.0), 0.32 * exp(-s.x * s.x * 0.28 - (s.y - 0.15) * (s.y - 0.15) * 7.0));
                float2 sv = rot(s - float2(0.0, 1.3), -0.17);
                float3 ro = ukView(float3(sv, 4.0)) + float3(0.0, 1.3, 0.0);
                float3 rd = ukView(float3(0.0, 0.0, -1.0));
                float t = 0.0, md = 1e3, mt = 0.0;
                for (int i = 0; i < 32; i++) {
                    float d = ukMap(ro + rd * t);
                    if (d < md) { md = d; mt = t; }
                    if (d < 0.005 || t > 8.0) break;
                    t += d * 0.9;
                }
                if (md > 0.3) return c;
                c = over(c, float3(0.05, 0.03, 0.04), fill(md - 0.14));
                float3 p = ro + rd * mt;
                float2 e = float2(0.03, -0.03);
                float3 n = normalize(e.xyy * ukMap(p + e.xyy) + e.yyx * ukMap(p + e.yyx) + e.yxy * ukMap(p + e.yxy) + e.xxx * ukMap(p + e.xxx));
                float4 m = ukMat(p);
                float3 alb = m.rgb * m.rgb;
                float3 L = normalize(float3(-0.35, 0.85, 0.45));
                float3 V = -rd;
                float dif = clamp(dot(n, L), 0.0, 1.0);
                float ao = clamp(0.55 + 0.45 * n.y + 0.4 * (p.y - 0.4), 0.35, 1.0);
                float3 col = alb * (float3(2.3, 2.15, 1.95) * dif + float3(0.45, 0.52, 0.66) * (0.6 + 0.4 * n.y) * ao);
                float3 h = normalize(L + V);
                col += m.a * pow(clamp(dot(n, h), 0.0, 1.0), 40.0) * 1.6;
                float fr = pow(1.0 - clamp(dot(n, V), 0.0, 1.0), 3.0);
                col += m.a * fr * float3(0.55, 0.62, 0.75) * 0.6;
                if (m.r > 1.0) col = float3(1.0, 0.93, 0.7);
                col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);
                return over(c, sqrt(clamp(col, 0.0, 1.0)), fill(md - 0.01));
            }
            float ukArch(float2 q) {
                float hw = 0.26, h0 = 0.3;
                float a = max(max(length(q - float2(-0.6 * hw, h0)) - 1.6 * hw, length(q - float2(0.6 * hw, h0)) - 1.6 * hw), h0 - q.y);
                return min(sdBox(q - float2(0.0, h0 * 0.5), float2(hw, h0 * 0.5)), a);
            }
            float ukPanel(float2 p, float n) {
                float id;
                float2 g = cells(p, n, 0.0, id);
                float d = ukArch(float2(g.x, 0.3 - g.y));
                return max(d, -(abs(g.x) - 0.025));
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                if (v < -2.4 || v > 1.2) return c;
                float2 ur = normalize(p);
                float2 Lp = normalize(float2(-0.55, -0.83));
                float lr = dot(ur, Lp);
                c = over(c, float3(0.06, 0.05, 0.04), fill(abs(v) - 0.64) * 0.85);
                // Limestone with a rounded profile lit from the top left.
                float grain = hash2(floor(p * 0.7)) * 0.05;
                float3 st = float3(0.82, 0.7, 0.49) * (0.86 + 0.34 * lr * clamp(2.0 * v, -1.0, 1.0) + grain);
                float n = fit(1.05);
                float d = ukPanel(p, n), d2 = ukPanel(p - Lp * uW * 0.12, n);
                float ins = fill(d);
                // The recess: darker, its edge towards the light in shadow, the far edge caught.
                st = mix(st, st * float3(0.66, 0.6, 0.55) * (1.0 + 0.9 * clamp((d - d2) * 4.0, -0.6, 0.6)), ins * step(abs(v), 0.5));
                c = over(c, st, band(p));
                // Gilt fillet on the outer edge.
                float gf = fill(abs(v - 0.44) - 0.06);
                float3 gilt = float3(0.89, 0.69, 0.29) * (0.8 + 0.5 * max(lr, 0.0)) + float3(0.4, 0.3, 0.1) * pow(max(lr, 0.0), 8.0);
                c = over(c, gilt, gf);
                float2 q = at(p, uT / 24.0);
                float bob = 0.03 * sin(uT * TAU * 2.0);
                return ukBus(c, float2(q.x, q.y + 1.66 + bob));
            }
            """;

    // UK: a rainy evening street. Terraced houses with warm windows, a clock tower in the mist,
    // a red phone box under a street lamp, puddle reflections; a red bus passes once a loop.
    static final String CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.34, 0.38, 0.45), float3(0.55, 0.57, 0.6), smoothstep(0.0, 0.8, y));
                // Clock tower in the mist: shaft, lit clock face, belfry, spire.
                float2 q = float2(x - 0.24, H * 0.82 - uv.y);
                float tw = sdBox(q - float2(0.0, 0.2), float2(0.035, 0.2));
                tw = min(tw, sdBox(q - float2(0.0, 0.43), float2(0.042, 0.035)));
                tw = min(tw, max(abs(q.x) * 2.6 + (q.y - 0.56), 0.465 - q.y));
                tw = min(tw, sdBox(q - float2(0.0, 0.48), float2(0.03, 0.02)));
                c = mix(c, float3(0.42, 0.44, 0.5), fillp(tw, 1.5));
                float fc = sdCircle(q - float2(0.0, 0.43), 0.024);
                c = mix(c, float3(0.98, 0.88, 0.62), fillp(fc, 1.5) * 0.85);
                float hand = min(sdSeg(q, float2(0.0, 0.43), float2(0.0, 0.448)), sdSeg(q, float2(0.0, 0.43), float2(0.012, 0.43)));
                c = mix(c, float3(0.3, 0.26, 0.2), fillp(hand - 0.0015, 1.0) * fillp(fc, 1.0));
                // Terraced houses: pitched roofs, chimneys, warm windows.
                float cw = 0.16;
                float ci = floor(x / cw);
                float lx = (fract(x / cw) - 0.5) * cw;
                float top = H * 0.8;
                float hs = max(max(abs(lx) * 0.6 + top - 0.02 - uv.y, abs(lx) - cw * 0.5), 0.0 - 1.0);
                hs = min(hs, sdBox(float2(lx - 0.045, uv.y - top + 0.025), float2(0.01, 0.02)));
                c = mix(c, float3(0.36, 0.3, 0.3), fillp(hs, 1.5));
                float2 wv = float2(fract(lx / 0.05 + 0.5) - 0.5, fract((uv.y - top) / 0.06) - 0.5);
                float win = step(abs(wv.x), 0.2) * step(abs(wv.y), 0.25) * step(top + 0.02, uv.y) * step(uv.y, H * 0.92);
                float lit = step(fract(hash(floor(x / 0.05) + floor(uv.y / 0.06) * 9.0) + t / 120.0), 0.4);
                c = mix(c, mix(float3(0.25, 0.24, 0.27), float3(0.95, 0.75, 0.45), lit), win * 0.8);
                // Wet street with blurred reflections of the windows.
                float st = H * 0.93;
                float3 wet = mix(float3(0.24, 0.25, 0.28), float3(0.32, 0.31, 0.3), 0.5 + 0.5 * sin(x * 30.0 + sin(uv.y * 80.0 + t * TAU / 10.0) * 0.6));
                c = mix(c, wet, step(st, uv.y));
                // Red phone box under a lamp.
                float2 pb = float2(x - 0.82, st - uv.y);
                float box = sdBox(pb - float2(0.0, 0.065), float2(0.024, 0.065));
                box = min(box, sdEllipse(pb - float2(0.0, 0.13), float2(0.024, 0.008)));
                c = mix(c, float3(0.78, 0.12, 0.1), fillp(box, 1.5));
                float2 pg = float2(fract((pb.x + 0.018) / 0.012) - 0.5, fract(pb.y / 0.014) - 0.5);
                float glass = step(abs(pg.x), 0.3) * step(abs(pg.y), 0.3) * step(abs(pb.x), 0.017) * step(0.03, pb.y) * step(pb.y, 0.106);
                c = mix(c, float3(0.95, 0.85, 0.6), glass * 0.7);
                c = mix(c, float3(0.95, 0.92, 0.85), fillp(sdBox(pb - float2(0.0, 0.114), float2(0.016, 0.004)), 1.0) * 0.8);
                float2 lp = float2(x - 0.92, st - uv.y);
                c = mix(c, float3(0.2, 0.2, 0.22), fillp(sdBox(lp - float2(0.0, 0.1), float2(0.003, 0.1)), 1.0));
                c += float3(0.35, 0.28, 0.15) * exp(-length(lp - float2(0.0, 0.2)) * 18.0);
                c = mix(c, float3(1.0, 0.9, 0.65), fillp(sdCircle(lp - float2(0.0, 0.2), 0.008), 1.5));
                // The bus passes once a loop.
                float k = fract(t / 120.0);
                float2 bq = float2(x - (1.3 - k * 1.8), st + 0.005 - uv.y);
                float bus = sdBox(bq - float2(0.0, 0.06), float2(0.11, 0.055)) - 0.006;
                c = mix(c, float3(0.75, 0.1, 0.1), fillp(bus, 1.5));
                float bw = max(abs(fract(bq.x / 0.03) - 0.5) * 0.03 - 0.009, abs(abs(bq.y - 0.065) - 0.025) - 0.01);
                c = mix(c, float3(0.9, 0.78, 0.5), fillp(max(bw, abs(bq.x) - 0.1), 1.0) * 0.8);
                c = mix(c, float3(0.08), fillp(min(sdCircle(bq - float2(0.07, 0.006), 0.012), sdCircle(bq - float2(-0.07, 0.006), 0.012)), 1.0));
                // Rain: soft slanted streaks.
                float2 rr = float2(x + uv.y * 0.12, uv.y);
                float cl = floor(rr.x / 0.012);
                float fy = fract(rr.y / 0.25 - t / 2.0 + hash(cl));
                float rain = step(abs(fract(rr.x / 0.012) - 0.5), 0.08) * step(fy, 0.15) * step(0.6, hash(cl * 1.3));
                c = mix(c, float3(0.8, 0.85, 0.92), rain * 0.18);
                return c;
            }
            """;

    // UK small: two-tone limestone blocks, one bold red double-decker sticker driving round.
    static final String SMALL = """
            float4 ring(float2 p) {
                float n = 2.0 * floor(fit(2.2) / 2.0);
                float4 c = sBand(p, float3(0.86, 0.74, 0.52), float3(0.72, 0.6, 0.42), n);
                float k = 2.0;
                float2 q = at(p, uT / 24.0) / k;
                q.y += 0.02 * sin(uT * TAU * 2.0);
                float2 b = q - float2(0.0, -0.18);
                float body = sdBox(b, float2(0.92, 0.38)) - 0.1;
                float2 f = q - float2(0.56, -0.66), r = q - float2(-0.42, -0.66);
                float wh = min(length(f), length(r)) - 0.17;
                c = sInk(c, min(body, wh), k);
                // Red body lit from above, darker skirt, one specular streak along the roof.
                float g = clamp(b.y / 0.48 * 0.5 + 0.5, 0.0, 1.0);
                float3 red = mix(float3(0.5, 0.03, 0.05), float3(0.92, 0.14, 0.13), g);
                c = sCol(c, body, k, red);
                c = sCol(c, max(body, abs(b.y - 0.34) - 0.05), k, float3(1.0, 0.62, 0.55));
                float rows = min(abs(b.y - 0.14) - 0.1, abs(b.y + 0.2) - 0.09);
                float win = max(rows, abs(b.x - 0.04) - 0.8);
                c = sCol(c, win, k, mix(float3(0.12, 0.15, 0.22), float3(0.35, 0.45, 0.6), clamp(b.y + 0.4, 0.0, 1.0)));
                c = sCol(c, max(abs(b.y + 0.02) - 0.035, abs(b.x) - 0.95), k, float3(0.95, 0.88, 0.68));
                c = sCol(c, wh, k, float3(0.08));
                c = sCol(c, min(length(f), length(r)) - 0.07, k, float3(0.7, 0.72, 0.76));
                c = sCol(c, length(b - float2(0.98, -0.36)) - 0.06, k, float3(1.0, 0.92, 0.6));
                return c;
            }
            """;
}
