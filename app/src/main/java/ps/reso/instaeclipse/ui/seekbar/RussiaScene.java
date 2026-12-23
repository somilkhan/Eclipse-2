package ps.reso.instaeclipse.ui.seekbar;

/**
 * Russia: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/russia.md
 */
final class RussiaScene {

    private RussiaScene() {}

    // Russia: a turned wooden hoop in black Khokhloma lacquer (gold rims, gold travka curls, red
    // berries) and three nesting matryoshka dolls, modelled in 3D, rocking round it in a 24 s lap.
    static final String RING = """
            float ruEll(float3 p, float3 r) { float k = length(p / r); return k * (k - 1.0) / max(length(p / (r * r)), 1e-4); }
            // The doll, in its own units: flat base on y = 0, about 14 tall, front towards +z.
            float ruMap(float3 p) {
                float b = smin(ruEll(p - float3(0.0, 4.9, 0.0), float3(4.3, 4.9, 4.1)), ruEll(p - float3(0.0, 10.9, 0.0), float3(3.0, 3.2, 2.9)), 1.9);
                return max(b, -p.y);
            }
            // Lacquer paint: rgb and gloss. base = sarafan, sc = headscarf.
            float4 ruPaint(float3 p, float3 base, float3 sc) {
                float3 gold = float3(0.92, 0.68, 0.22);
                if (abs(p.y - 7.5) < 0.16) return float4(gold, 0.8);
                if (p.y > 7.6) {
                    float2 ef = float2(p.x, p.y - 10.9);
                    float fo = length(ef / float2(1.75, 1.95));
                    if (p.z > 0.5 && fo < 1.0) {
                        if (ef.y > 1.05) return float4(0.32, 0.16, 0.07, 0.5);
                        if (length(float2(abs(ef.x) - 0.6, ef.y - 0.2)) < 0.24) return float4(0.12, 0.08, 0.1, 1.0);
                        if (length(float2(abs(ef.x) - 0.95, ef.y + 0.45)) < 0.36) return float4(0.98, 0.5, 0.48, 0.6);
                        if (length((ef - float2(0.0, -0.9)) / float2(0.32, 0.16)) < 1.0) return float4(0.82, 0.1, 0.14, 1.0);
                        return float4(0.98, 0.87, 0.77, 0.6);
                    }
                    if (p.z > 0.3 && fo < 1.22) return float4(gold, 0.8);
                    return float4(sc, 0.9);
                }
                float2 ap = float2(p.x, p.y - 4.3);
                if (p.z > 1.2 && length(ap / float2(2.6, 3.1)) < 1.0) {
                    float r = length(ap), an = atan(ap.y, ap.x);
                    if (r < 0.42) return float4(0.98, 0.78, 0.2, 0.9);
                    if (r < 1.15 + 0.32 * cos(an * 5.0)) return float4(0.84, 0.1, 0.1, 0.9);
                    if (length(float2(abs(ap.x) - 1.05, ap.y + 1.65)) < 0.5) return float4(0.2, 0.52, 0.22, 0.9);
                    return float4(0.98, 0.94, 0.84, 0.8);
                }
                float2 dg = float2(atan(p.x, p.z) * 1.6 + 0.5, p.y * 0.42 + 0.2);
                float2 fd = fract(dg) - 0.5;
                if (length(fd) < 0.12 + 0.05 * cos(atan(fd.y, fd.x) * 5.0)) return float4(gold, 0.8);
                return float4(base, 0.9);
            }
            // Marches one doll. q: strokes from the base centre, y up. s: doll units per stroke.
            // L: the key light in the doll's picture frame (x, y up, z to the viewer).
            float4 ruDoll(float2 q, float s, float3 L, float3 base, float3 sc) {
                float2 m = q * s;
                if (abs(m.x) > 5.3 || m.y < -0.6 || m.y > 14.8) return float4(0.0);
                float yw = 0.42, cy = cos(yw), sy = sin(yw), pt = 0.12, cp = cos(pt), sp = sin(pt);
                float3x3 R = float3x3(cy, 0.0, -sy, 0.0, 1.0, 0.0, sy, 0.0, cy) * float3x3(1.0, 0.0, 0.0, 0.0, cp, sp, 0.0, -sp, cp);
                float3 ro = R * float3(m.x, m.y - 7.0, 9.0) + float3(0.0, 7.0, 0.0);
                float3 rd = R * float3(0.0, 0.0, -1.0);
                float t = 0.0, md = 1e3, mt = 0.0;
                for (int i = 0; i < 32; i++) {
                    float d = ruMap(ro + rd * t);
                    if (d < md) { md = d; mt = t; }
                    if (d < 0.02 || t > 18.0) break;
                    t += d;
                }
                float px = s / uW;
                float ol = 1.0 - smoothstep(0.0, px, md - 0.02 - 1.3 * px);
                float a = 1.0 - smoothstep(0.0, px, md - 0.02);
                if (ol <= 0.0) return float4(0.0);
                float3 p = ro + rd * mt;
                float2 e = float2(0.05, -0.05);
                float3 n = normalize(e.xyy * ruMap(p + e.xyy) + e.yyx * ruMap(p + e.yyx) + e.yxy * ruMap(p + e.yxy) + e.xxx * ruMap(p + e.xxx));
                float3 w = n * R;
                float4 mt4 = ruPaint(p, base, sc);
                float3 alb = mt4.rgb * mt4.rgb;
                float ao = clamp(0.4 + 0.6 * ruMap(p + n * 1.4) / 1.4, 0.0, 1.0);
                float sh = clamp(0.55 + 0.45 * ruMap(p + (R * L) * 2.5) / 2.5, 0.35, 1.0);
                float nl = dot(w, L);
                float3 col = alb * (float3(2.3, 2.15, 1.95) * clamp(nl, 0.0, 1.0) * sh + float3(0.45, 0.48, 0.6) * (0.55 + 0.45 * w.y) * ao);
                col += alb * float3(0.9, 0.4, 0.3) * clamp(0.5 - 0.5 * nl, 0.0, 1.0) * 0.25;
                float3 hv = normalize(L + float3(0.0, 0.0, 1.0));
                col += mt4.a * pow(clamp(dot(w, hv), 0.0, 1.0), 60.0) * 2.2 * sh;
                float fr = pow(1.0 - clamp(w.z, 0.0, 1.0), 3.0);
                col += mt4.a * fr * float3(0.55, 0.62, 0.8) * 0.5 * ao;
                col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);
                col = sqrt(clamp(col, 0.0, 1.0));
                return over(float4(float3(0.07, 0.03, 0.03) * ol, ol), col, a);
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = over(float4(0.0), float3(0.0), fill(abs(v) - 0.66) * 0.55);
                // The hoop: a rounded tube of lacquered wood, lit from the top left of the screen.
                float3 L3 = normalize(float3(-0.45, -0.75, 0.75));
                float2 od = p / max(length(p), 1e-3);
                float nv = clamp(v * 1.9, -0.95, 0.95);
                float3 N = normalize(float3(od * nv, sqrt(1.0 - nv * nv)));
                float id;
                float2 g = cells(p, fit(2.4), 0.0, id);
                float L = ringLen() / fit(2.4);
                float wave = 0.13 * sin(g.x / L * TAU);
                float3 gold = float3(0.92, 0.66, 0.2);
                float3 bc = float3(0.085, 0.06, 0.055);
                float gm = smoothstep(0.36, 0.41, abs(v)) * 0.85;
                float st = smoothstep(0.075, 0.035, abs(v - wave));
                float2 cu = float2(g.x - L * 0.25, v + 0.05);
                float curl = max(abs(length(cu) - 0.13) - 0.035, -cu.x);
                float2 lf = rot(float2(g.x + L * 0.05, v - 0.02), 0.7);
                float leaf = length(lf / float2(0.2, 0.07)) - 1.0;
                gm = max(gm, max(st, max(smoothstep(0.02, -0.02, curl), smoothstep(0.1, -0.1, leaf))));
                float3 bq = float3(0.0);
                float ber = 1e3;
                for (int i = 0; i < 3; i++) {
                    float2 bp = float2(g.x + L * 0.25, v + 0.12) - float2(0.13 * float(i) - 0.13, 0.08 * float(i == 1));
                    float bd = length(bp) - 0.1;
                    if (bd < ber) { ber = bd; bq = float3(bp / 0.1, 0.0); }
                }
                float3 alb = mix(bc, gold, gm);
                float gl = mix(0.7, 0.9, gm);
                float bm = smoothstep(0.02, -0.02, ber);
                if (bm > 0.0) {
                    float2 bb = clamp(bq.xy, -0.95, 0.95);
                    float3 bn = normalize(float3(bb, sqrt(max(1.0 - dot(bb, bb), 0.05))));
                    N = normalize(mix(N, bn, bm * 0.8));
                    alb = mix(alb, float3(0.8, 0.08, 0.07), bm);
                }
                float dif = clamp(dot(N, L3), 0.0, 1.0);
                float3 h = normalize(L3 + float3(0.0, 0.0, 1.0));
                float sp = pow(clamp(dot(N, h), 0.0, 1.0), 45.0);
                float3 col = alb * (0.35 + 1.05 * dif) + gl * sp * mix(float3(1.0), float3(1.0, 0.85, 0.55), gm) * 0.9;
                col += alb * 0.25 * clamp(-nv, 0.0, 1.0) * gm;
                c = over(c, col, band(p));
                // The dolls: big, middle, small, one behind the other.
                float a0 = uT / 24.0;
                float2 L2 = float2(-0.45, -0.75);
                float hit = -1.0;
                float2 hq = float2(0.0);
                float hk = 1.0;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float k = 1.0 - 0.2 * fi;
                    float a = a0 - (fi * 1.95 - fi * fi * 0.15) / ringLen();
                    float2 q = at(p, a);
                    q = float2(q.x, 0.4 - q.y);
                    q = rot(q, 0.14 * sin(uT * TAU / 1.5 - fi * 0.35));
                    // soft contact shadow on the band
                    c = over(c, float3(0.0), 0.35 * exp(-pow(q.x / (0.95 * k), 2.0) - pow((q.y - 0.15) / 0.3, 2.0)) * band(p));
                    if (hit < 0.0 && abs(q.x) < 0.92 * k && q.y > -0.25 && q.y < 2.7 * k) { hit = fi; hq = q; hk = k; }
                }
                if (hit >= 0.0) {
                    float a = a0 - (hit * 1.95 - hit * hit * 0.15) / ringLen();
                    float gg = a * TAU;
                    float2 tt = float2(cos(gg), sin(gg)), nn = float2(sin(gg), -cos(gg));
                    float3 L = normalize(float3(dot(L2, tt), dot(L2, -nn), 0.75));
                    float3 base = hit == 0.0 ? float3(0.8, 0.1, 0.1) : (hit == 1.0 ? float3(0.14, 0.5, 0.3) : float3(0.18, 0.36, 0.78));
                    float3 sc = hit == 0.0 ? float3(0.95, 0.72, 0.18) : float3(0.82, 0.1, 0.12);
                    float4 d = ruDoll(hq, 5.5 / hk, L, base, sc);
                    c = d + c * (1.0 - d.a);
                }
                return c;
            }
            """;

    // Russia: a winter evening. Onion domes, gold, green and striped, stand over a snowy town at
    // the bottom, birches at the edge, slow snow falling and window light on the snow.
    static final String CHAT = """
            float ruOnion(float2 q, float r) {
                // Onion bulb with a drawn-out tip, base at q.y = 0, y up.
                float b = sdCircle(q - float2(0.0, r), r);
                float tip = abs(q.x) - r * 0.95 * clamp(1.0 - (q.y - r) / (r * 1.5), 0.0, 1.0) * smoothstep(r * 3.0, r, q.y);
                tip = max(tip, r - q.y);
                return min(b, max(tip, q.y - r * 2.6));
            }
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float y = uv.y / H;
                float3 c = mix(float3(0.3, 0.38, 0.52), float3(0.92, 0.78, 0.66), smoothstep(0.2, 0.85, y));
                // Snowy roofs and the church: drums with onion domes.
                float gy = H * 0.86;
                float town = gy - 0.03 - 0.02 * step(0.5, fract(x * 7.0)) - uv.y;
                c = mix(c, float3(0.5, 0.48, 0.55), fillp(town, 1.5));
                float3 cols = float3(0.0);
                for (int i = 0; i < 4; i++) {
                    float fi = float(i);
                    float cx = 0.5 + fi * 0.14 - (fi == 3.0 ? 0.28 : 0.0);
                    float h = fi == 3.0 ? 0.24 : 0.11 + 0.035 * fi;
                    float r = fi == 3.0 ? 0.06 : 0.044;
                    float2 q = float2(x - cx, gy - h - uv.y);
                    float drum = sdBox(float2(q.x, q.y + h * 0.5), float2(r * 0.8, h * 0.5));
                    c = mix(c, float3(0.86, 0.82, 0.78), fillp(drum, 1.5));
                    float2 wq = float2(fract(q.x / (r * 0.5)) - 0.5, q.y + h * 0.3);
                    c = mix(c, float3(0.98, 0.8, 0.5), step(abs(wq.x), 0.18) * step(abs(wq.y), h * 0.12) * fillp(drum + 0.004, 1.0) * 0.8);
                    float on = ruOnion(q, r);
                    float3 dc = fi == 3.0 ? float3(0.92, 0.72, 0.3) : (fi == 1.0 ? float3(0.2, 0.5, 0.45) : float3(0.3, 0.42, 0.7));
                    dc = mix(dc, float3(0.95, 0.95, 0.92), fi == 0.0 ? step(0.5, fract((q.x + q.y) * 40.0)) * 0.8 : 0.0);
                    c = mix(c, dc * (0.85 + 0.3 * smoothstep(r, -r, q.x)), fillp(on, 1.5));
                    c = mix(c, float3(0.95, 0.97, 1.0), fillp(max(on, r * 1.15 - q.y), 1.0) * 0.6);
                    c = mix(c, float3(0.9, 0.72, 0.32), fillp(sdSeg(q, float2(0.0, r * 2.4), float2(0.0, r * 3.3)) - 0.0018, 1.0));
                }
                // Snow ground with soft drifts and warm window light.
                float sg = gy + 0.012 * sin(x * 9.0);
                c = mix(c, float3(0.93, 0.94, 0.98), fillp(sg - uv.y, 2.0));
                c = mix(c, float3(0.78, 0.82, 0.92), smoothstep(0.0, 0.08, uv.y - sg) * 0.4 * step(sg, uv.y));
                c += float3(0.12, 0.08, 0.0) * exp(-length((uv - float2(0.74, sg + 0.02)) * float2(4.0, 12.0))) * step(sg, uv.y);
                // Birches at the left edge, white with black marks.
                for (int i = 0; i < 2; i++) {
                    float fi = float(i);
                    float bx = 0.05 + fi * 0.09;
                    float w = 0.02 - fi * 0.005;
                    float tr = abs(x - bx - 0.008 * sin(uv.y * 6.0 + fi)) - w;
                    tr = max(tr, H * (0.62 + fi * 0.1) - uv.y);
                    float mk = step(0.8, hash(floor(uv.y / 0.01) + fi * 50.0)) * step(abs(x - bx - w * 0.3), w * 0.6);
                    c = mix(c, mix(float3(0.92, 0.9, 0.86), float3(0.15, 0.14, 0.14), mk), fillp(tr, 1.5));
                }
                // Slow snow: one layer of flakes on a grid, each drifting side to side.
                float2 s = float2(x * 14.0, uv.y * 14.0 - t / 120.0 * 28.0);
                float2 si = floor(s);
                float2 sf = fract(s) - 0.5;
                float hs = hash2(float2(si.x, mod(si.y, 28.0)));
                sf.x += 0.25 * sin(t * TAU / 10.0 + hs * 6.0);
                float flake = smoothstep(0.08, 0.03, length(sf + float2(hs - 0.5, 0.0) * 0.4)) * step(0.5, hs);
                c = mix(c, float3(1.0), flake * 0.35);
                return c;
            }
            """;

    // Russia: black and gold lacquer band, one red matryoshka sticker, lit from the top left,
    // rocking round it.
    static final String SMALL = """
            // A part lit like a ball: n2 is the point relative to the part's centre over its radius.
            float3 ruLit(float3 col, float2 n2) {
                float l = dot(clamp(n2, -1.0, 1.0), float2(-0.55, 0.65));
                return col * (0.78 + 0.42 * l - 0.18 * dot(n2, n2));
            }
            float4 ring(float2 p) {
                float4 c = sBand(p, float3(0.08, 0.06, 0.05), float3(0.88, 0.62, 0.2), fit(3.0));
                float k = 2.4;
                float2 q = sAt(p, uT / 24.0, k) - float2(0.0, 0.22);
                float r = 0.2 * sin(uT * TAU / 2.0), cr = cos(r), sr = sin(r);
                q = float2(cr * q.x + sr * q.y, -sr * q.x + cr * q.y);
                float bd = sdEllipse(q - float2(0.0, 0.38), float2(0.42, 0.4));
                float hd = sdCircle(q - float2(0.0, 0.88), 0.28);
                float d = smin(bd, hd, 0.1);
                c = sInk(c, d, k);
                float2 nb = (q - float2(0.0, 0.38)) / float2(0.42, 0.4);
                float2 nh = (q - float2(0.0, 0.88)) / 0.28;
                c = sCol(c, d, k, ruLit(float3(0.86, 0.12, 0.1), nb));
                c = sCol(c, hd, k, ruLit(float3(0.98, 0.74, 0.2), nh));
                c = sCol(c, sdEllipse(q - float2(0.0, 0.33), float2(0.24, 0.24)), k, ruLit(float3(0.98, 0.92, 0.8), nb));
                c = sCol(c, sdCircle(q - float2(0.0, 0.33), 0.09), k, float3(0.85, 0.12, 0.1));
                c = sCol(c, sdCircle(q - float2(0.0, 0.86), 0.17), k, ruLit(float3(0.99, 0.88, 0.77), nh * 0.6));
                // one gloss highlight on the lacquer
                c = over(c, float3(1.0), 0.85 * smoothstep(0.1, 0.02, length((q - float2(-0.2, 0.5)) / float2(1.0, 1.6))));
                return c;
            }
            """;
}
