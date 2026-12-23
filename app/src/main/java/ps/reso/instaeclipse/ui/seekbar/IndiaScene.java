package ps.reso.instaeclipse.ui.seekbar;

/**
 * India: story ring (full and small) and the living chat background, see {@link SceneShaders}
 * and {@link ScenesSmall}. Art sheet: docs/characters/india.md
 */
final class IndiaScene {

    private IndiaScene() {}

    static final String RING = """
            // India: a Bengal tiger walks round a white marble band inlaid with carnelian flowers
            // on a jade vine (pietra dura). The tiger is an SDF marched only inside its own box.
            float tgEll(float3 p, float3 r) { float k = length(p / r); return k * (k - 1.0) / max(length(p / (r * r)), 1e-4); }
            float tgCap(float3 p, float3 a, float3 b, float ra, float rb) {
                float3 pa = p - a, ba = b - a;
                float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
                return length(pa - ba * h) - mix(ra, rb, h);
            }
            float tgW() { return uT * TAU; }
            float3 tgHead() { return float3(1.95, 1.62 + 0.035 * sin(tgW() * 2.0), 0.0); }
            float tgLeg(float3 p, float3 hip, float ph) {
                float3 ft = float3(hip.x + 0.34 * sin(ph), 0.1 + 0.2 * max(0.0, cos(ph)), hip.z);
                float d = tgCap(p, hip, ft, 0.24, 0.13);
                return min(d, tgEll(p - ft - float3(0.07, 0.0, 0.0), float3(0.2, 0.11, 0.14)));
            }
            float tgMap(float3 p) {
                float w = tgW();
                float b = tgEll(p - float3(-0.1, 1.33, 0.0), float3(1.55, 0.46, 0.44));
                b = smin(b, tgEll(p - float3(0.95, 1.38, 0.0), float3(0.68, 0.55, 0.46)), 0.3);
                b = smin(b, tgEll(p - float3(-1.05, 1.36, 0.0), float3(0.62, 0.5, 0.46)), 0.3);
                float3 h = p - tgHead();
                float hd = tgEll(h, float3(0.48, 0.44, 0.46));
                hd = smin(hd, tgEll(h - float3(0.36, -0.14, 0.0), float3(0.3, 0.22, 0.26)), 0.12);
                hd = smin(hd, tgEll(h - float3(0.02, -0.12, 0.0), float3(0.38, 0.36, 0.56)), 0.12);
                hd = min(hd, tgEll(float3(h.x + 0.1, h.y - 0.4, abs(h.z) - 0.3), float3(0.1, 0.15, 0.12)));
                b = smin(b, hd, 0.2);
                b = smin(b, tgLeg(p, float3(1.05, 1.05, 0.27), w + 1.5708), 0.12);
                b = smin(b, tgLeg(p, float3(0.95, 1.05, -0.27), w + 4.7124), 0.12);
                b = smin(b, tgLeg(p, float3(-1.05, 1.1, 0.27), w), 0.12);
                b = smin(b, tgLeg(p, float3(-1.15, 1.1, -0.27), w + 3.1416), 0.12);
                float sw = 0.18 * sin(w * 0.5);
                float3 t1 = float3(-2.25, 0.95, sw), t2 = float3(-2.85, 1.2 + 0.1 * sin(w * 0.5 + 1.0), sw * 1.8);
                float tl = min(tgCap(p, float3(-1.6, 1.45, 0.0), t1, 0.13, 0.1), tgCap(p, t1, t2, 0.1, 0.1));
                return min(b, tl);
            }
            float3 tgMat(float3 p) {
                float3 org = float3(0.9, 0.38, 0.05), wht = float3(0.97, 0.95, 0.9), blk = float3(0.09, 0.07, 0.06);
                float3 h = p - tgHead();
                float n = vnoise(p.xy * 3.0 + p.z);
                if (length(h - float3(0.05, 0.0, 0.0)) < 0.62 && p.x > 1.45) {
                    float3 e = float3(h.x - 0.33, h.y - 0.08, abs(h.z) - 0.2);
                    if (length(e) < 0.075) return float3(0.85, 0.62, 0.12) * step(0.03, abs(e.y + e.z * 0.3)) + blk * 0.3;
                    if (h.x > 0.6 && h.y > -0.12) return float3(0.55, 0.22, 0.22);
                    if (h.y > 0.3 && abs(h.z) > 0.18) return abs(h.z) > 0.3 && h.x > -0.05 ? wht : blk;
                    if (h.x > 0.2 && h.y < -0.02 || abs(h.z) > 0.36 && h.y < 0.0) return wht;
                    if (abs(h.y - 0.18) < 0.06 && abs(abs(h.z) - 0.2) < 0.1 && h.x > 0.25) return wht;
                    if (h.y > 0.18 && abs(fract(h.z * 4.0 + 0.5) - 0.5) < 0.14 && h.x < 0.35 && abs(h.z) < 0.3) return blk;
                    if (abs(h.z) > 0.3 && abs(sin(h.y * 14.0 + n)) < 0.22) return blk;
                    return org;
                }
                if (p.x < -1.6 && p.y > 0.7) {
                    float al = length(p.xy - float2(-1.6, 1.45));
                    return al > 1.3 ? blk : (abs(sin(al * 9.0)) < 0.35 ? blk : org);
                }
                if (p.y < 0.98 + 0.08 * n && p.y > 0.8 && abs(p.z) < 0.3 || p.x > 1.3 && p.y < 1.32 && p.y > 0.85 && abs(p.z) < 0.32 || p.y < 0.2) return wht;
                float st = abs(sin(p.x * 6.5 + 0.9 * sin(p.y * 3.5 + p.z * 2.0) + n * 1.6));
                if (p.y < 1.0) st = abs(sin(p.y * 9.0 + n * 1.5));
                if (st < (0.26 * smoothstep(0.85, 1.4, p.y) + (p.y < 1.0 ? 0.18 : 0.0)) * (0.55 + 0.45 * smoothstep(5.0, 11.0, uW))) return blk;
                return mix(org, float3(0.96, 0.62, 0.25), smoothstep(1.2, 0.85, p.y) * 0.6);
            }
            float4 tiger(float2 p) {
                float a = uT / 24.0;
                float2 q = at(p, a);
                float2 v = float2(q.x, -q.y);
                if (v.x < -3.4 || v.x > 3.0 || v.y < -0.4 || v.y > 2.5) return float4(0.0);
                // Ray in the view frame: x forward, y up, z to the viewer; then into the model frame.
                float cy = cos(0.42), sy = sin(0.42), cp = cos(0.22), sp = sin(0.22);
                float3 ro = float3(v, 3.0), rd = float3(0.0, 0.0, -1.0);
                ro.yz = float2(cp * ro.y - sp * ro.z, sp * ro.y + cp * ro.z);
                rd.yz = float2(cp * rd.y - sp * rd.z, sp * rd.y + cp * rd.z);
                ro.xz = float2(cy * ro.x + sy * ro.z, -sy * ro.x + cy * ro.z);
                rd.xz = float2(cy * rd.x + sy * rd.z, -sy * rd.x + cy * rd.z);
                float t = 0.0, md = 1e3;
                for (int i = 0; i < 32; i++) {
                    float d = tgMap(ro + rd * t);
                    md = min(md, d);
                    if (d < 0.004 || t > 6.0) break;
                    t += d * 0.9;
                }
                float4 c = over(float4(0.0), float3(0.06, 0.04, 0.03), clamp(1.6 - md * uW, 0.0, 1.0) * 0.9);
                if (md > 0.02) return c;
                float3 pp = ro + rd * t;
                float2 e = float2(0.02, -0.02);
                float3 nn = normalize(e.xyy * tgMap(pp + e.xyy) + e.yyx * tgMap(pp + e.yyx) + e.yxy * tgMap(pp + e.yxy) + e.xxx * tgMap(pp + e.xxx));
                // Key light from the screen's top left, in the model frame.
                float g = a * TAU;
                float2 tt = float2(cos(g), sin(g)), nr = float2(sin(g), -cos(g)), ls = normalize(float2(-0.45, -0.8));
                float3 L = normalize(float3(dot(ls, tt) * 0.75, -dot(ls, nr) * 0.75, 0.65));
                L.yz = float2(cp * L.y - sp * L.z, sp * L.y + cp * L.z);
                L.xz = float2(cy * L.x + sy * L.z, -sy * L.x + cy * L.z);
                float sh = 1.0, st = 0.08;
                for (int i = 0; i < 6; i++) { float d = tgMap(pp + nn * 0.03 + L * st); sh = min(sh, 6.0 * d / st); st += clamp(d, 0.08, 0.4); }
                sh = smoothstep(0.0, 1.0, clamp(sh, 0.0, 1.0));
                float ao = clamp(0.45 + 0.55 * tgMap(pp + nn * 0.25) / 0.25, 0.0, 1.0);
                float3 alb = tgMat(pp);
                alb *= 0.88 + 0.24 * hash2(floor(pp.xy * 26.0 + pp.z * 7.0));
                alb *= alb;
                float nl = dot(nn, L), dif = clamp(nl, 0.0, 1.0) * sh, wrap = clamp(nl * 0.5 + 0.5, 0.0, 1.0);
                float3 V = -rd;
                float fr = pow(1.0 - clamp(dot(nn, V), 0.0, 1.0), 3.0);
                float3 col = alb * (float3(2.3, 2.1, 1.9) * dif + float3(0.45, 0.5, 0.65) * (0.5 + 0.5 * nn.y) * ao);
                col += alb * float3(0.9, 0.45, 0.25) * wrap * (1.0 - dif) * 0.6;
                col += 0.12 * pow(clamp(dot(nn, normalize(L + V)), 0.0, 1.0), 12.0) * sh;
                col += (alb * 0.6 + 0.25) * float3(1.0, 0.92, 0.8) * fr * 0.7 * ao;
                col = col * (2.2 * col + 0.05) / (col * (2.1 * col + 0.62) + 0.14);
                col = sqrt(clamp(col, 0.0, 1.0));
                return over(c, col, clamp((0.02 - md) * uW * 2.0, 0.0, 1.0));
            }
            float4 ring(float2 p) {
                float v = rv(p);
                float4 c = float4(0.0);
                if (v > 1.2 || v < -2.6) return c;
                c = over(c, float3(0.07, 0.06, 0.07), fill(abs(v) - 0.64) * 0.85);
                // Marble tube lit from the top left.
                float2 rn = normalize(p);
                float k = clamp(v * 2.0, -1.0, 1.0);
                float3 N = normalize(float3(rn * k, sqrt(max(1.0 - k * k, 0.0)) + 0.2));
                float3 L = normalize(float3(-0.45, -0.75, 0.65));
                float dif = max(dot(N, L), 0.0);
                float sp = pow(max(dot(N, normalize(L + float3(0.0, 0.0, 1.0))), 0.0), 40.0);
                float s = turns(p) * ringLen();
                float3 alb = float3(0.93, 0.91, 0.87) - 0.06 * smoothstep(0.55, 0.8, vnoise(float2(s * 0.7, v * 2.0 + s * 0.3)));
                float id;
                float n = fit(2.2);
                float2 g = cells(p, n, 0.0, id);
                float cl = ringLen() / n;
                float vine = abs(g.y - 0.12 * sin(g.x / cl * TAU)) - 0.035;
                float2 lf = float2(abs(g.x) - cl * 0.3, g.y - 0.12 * sin(sign(g.x) * 0.3 * TAU) * sign(g.x));
                float leaf = sdEllipse(rot(lf, 0.5 * sign(g.x)), float2(0.2, 0.08));
                float r = length(g), an = atan(g.y, g.x);
                float flw = r - 0.2 * (0.6 + 0.4 * abs(cos(an * 2.5)));
                float3 inl = alb;
                inl = mix(inl, float3(0.15, 0.4, 0.27), fill(min(vine, leaf)));
                inl = mix(inl, float3(0.66, 0.15, 0.11), fill(flw));
                inl = mix(inl, float3(0.92, 0.72, 0.25), fill(r - 0.06));
                inl = mix(inl, float3(0.1, 0.09, 0.1), fill(abs(abs(v) - 0.37) - 0.035));
                float3 col = inl * (0.42 + 0.7 * dif) + float3(1.0, 0.98, 0.94) * sp * 0.35;
                col *= 1.0 - 0.25 * smoothstep(0.35, 0.5, abs(v));
                c = over(c, col, band(p));
                // Soft contact shadow of the tiger on the marble.
                float2 q = at(p, uT / 24.0);
                c = over(c, float3(0.0), 0.35 * exp(-dot((q + float2(0.1, 0.05)) / float2(2.2, 0.45), (q + float2(0.1, 0.05)) / float2(2.2, 0.45))) * band(p));
                float4 tg = tiger(p);
                return tg + c * (1.0 - tg.a);
            }
            """;

    // India: evening aarti on the river. Temple spires and ghat steps at the top against a warm
    // sky, dark water below with a long glow, and leaf-boat diyas with marigolds drifting
    // slowly downstream, each with its trembling reflection.
    static final String CHAT = """
            float3 scene(float2 uv) {
                float H = uH(), t = uT, x = uv.x;
                float hz = H * 0.26;
                // Sky: deep blue at the top to marigold at the horizon.
                float3 c = mix(float3(0.16, 0.22, 0.36), float3(0.98, 0.62, 0.3), smoothstep(0.0, hz, uv.y));
                // Ghat: temple spires with an amalaka and kalash, steps to the water.
                float gt = hz - 0.03;
                float tem = 1.0;
                for (int i = 0; i < 3; i++) {
                    float fi = float(i);
                    float cx = 0.18 + fi * 0.32 + 0.04 * hash(fi);
                    float th = 0.12 + 0.05 * hash(fi * 3.0);
                    float2 q = float2(x - cx, gt - uv.y);
                    float hh = clamp(q.y / th, 0.0, 1.0);
                    float w = 0.04 * sqrt(max(1.0 - hh * hh, 0.0)) + 0.004;
                    float s = max(max(abs(q.x) - w, -q.y), q.y - th);
                    s = min(s, sdEllipse(q - float2(0.0, th), float2(0.014, 0.006)));
                    s = min(s, sdCircle(q - float2(0.0, th + 0.014), 0.006));
                    s = min(s, sdBox(q - float2(0.0, 0.02), float2(0.055, 0.02)));
                    tem = min(tem, s);
                }
                c = mix(c, float3(0.34, 0.2, 0.18), fillp(tem, 1.5));
                float steps = step(gt, uv.y) * step(uv.y, hz);
                c = mix(c, mix(float3(0.5, 0.32, 0.24), float3(0.62, 0.4, 0.28), step(0.5, fract((uv.y - gt) / 0.008))), steps);
                // Lamps lit along the ghat.
                float lx = abs(fract(x / 0.05) - 0.5) * 0.05;
                c = mix(c, float3(1.0, 0.85, 0.5), fillp(length(float2(lx, uv.y - gt + 0.004)) - 0.003, 1.5));
                // Water: dark teal, the sky's glow in a long column, slow ripples.
                if (uv.y > hz) {
                    float d = uv.y - hz;
                    float3 w = mix(float3(0.22, 0.24, 0.3), float3(0.08, 0.16, 0.2), smoothstep(0.0, 0.6, d));
                    float rp = fbm(float2(x * 4.0 + sin(t * TAU / 60.0) * 0.5, d * 40.0 / (0.3 + d)));
                    w += float3(0.5, 0.26, 0.1) * exp(-d * 6.0) * (0.6 + 0.4 * rp);
                    w += float3(0.05, 0.06, 0.06) * smoothstep(0.55, 0.75, rp);
                    c = w;
                    // Leaf-boat diyas drifting left to right, one pass per 120 s, nearer ones bigger.
                    for (int i = 0; i < 5; i++) {
                        float fi = float(i);
                        float dy = 0.15 + fi * 0.35 + 0.1 * hash(fi * 7.0);
                        float sc = 0.9 + dy * 0.5;
                        float px = fract(hash(fi * 3.3) + t / 120.0) * 1.4 - 0.2;
                        float2 q = (float2(x - px, uv.y - hz - dy)) / sc;
                        q.y += 0.002 * sin(t * TAU / 5.0 + fi);
                        float rf = exp(-abs(q.x) * 120.0) * step(0.0, q.y) * exp(-q.y * 14.0) * (0.6 + 0.4 * sin(q.y * 300.0 - t * TAU / 2.0));
                        c += float3(0.6, 0.35, 0.1) * rf * 0.6;
                        float leaf = max(sdEllipse(q - float2(0.0, 0.0), float2(0.05, 0.018)), -q.y - 0.006);
                        c = mix(c, float3(0.2, 0.36, 0.18), fillp(leaf, 1.5));
                        c = mix(c, float3(1.0, 0.6, 0.1), fillp(sdCircle(q - float2(-0.026, -0.01), 0.01), 1.2));
                        c = mix(c, float3(1.0, 0.78, 0.2), fillp(sdCircle(q - float2(0.026, -0.01), 0.009), 1.2));
                        c = mix(c, float3(0.7, 0.34, 0.18), fillp(max(sdEllipse(q - float2(0.0, -0.01), float2(0.014, 0.008)), q.y + 0.01), 1.2));
                        float2 fq = q - float2(0.0, -0.024);
                        float fl = smin(sdCircle(fq, 0.004), sdSeg(fq, float2(0.0), float2(0.0, -0.012)) - 0.001, 0.004);
                        c = mix(c, float3(1.0, 0.85, 0.45), fillp(fl, 1.2));
                        c += float3(0.3, 0.16, 0.04) * exp(-length(fq) * 60.0) * 0.5;
                    }
                }
                return c;
            }
            """;

    // India: marigold garland band, one big clay diya with a flame bending as it rides.
    static final String SMALL = """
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
}
