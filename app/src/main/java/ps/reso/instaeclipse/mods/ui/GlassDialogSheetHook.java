package ps.reso.instaeclipse.mods.ui;

import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowManager;

import ps.reso.instaeclipse.compat.XC_MethodHook;
import ps.reso.instaeclipse.compat.XposedHelpers;
import ps.reso.instaeclipse.mods.ui.theme.IgColorRemapEngine;
import ps.reso.instaeclipse.utils.core.JitGuard;
import ps.reso.instaeclipse.utils.log.ModuleLog;

/**
 * Glass bottom sheets that Instagram opens in their own dialog window (switch {@code glassSheets}),
 * like the account switcher from a long press on the profile tab.
 *
 * <p>{@link GlassSheetHook} styles the sheets the bottom sheet navigator adds inside the activity;
 * these live in a separate window, so like {@link GlassMenuHook} the sheet's fill is swapped for a
 * {@link GlassMenuHook.MenuGlass} with only the top corners round, and the window's own background
 * blur is drawn under it where the phone allows cross-window blur.
 */
public final class GlassDialogSheetHook {
    private static final String TAG = "(InstaEclipse | GlassDialogSheet) ";
    private static volatile boolean installed;
    private static boolean styledLogged;
    private static int skipLogs;

    private GlassDialogSheetHook() {}

    /** Called from {@link GlassSheetHook#watchActivity} while glass sheets are on. */
    static void install() {
        if (installed) return;
        synchronized (GlassDialogSheetHook.class) {
            if (installed) return;
            installed = true;
        }
        try {
            // Every dialog window is added here (Dialog.show and Instagram's own dialog windows).
            XposedHelpers.findAndHookMethod("android.view.WindowManagerImpl", GlassDialogSheetHook.class.getClassLoader(),
                    "addView", View.class, ViewGroup.LayoutParams.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    JitGuard.tick(param.method);
                    if (!GlassSheetHook.on()) return;
                    if (!(param.args[0] instanceof ViewGroup root)
                            || !(param.args[1] instanceof WindowManager.LayoutParams lp)
                            || lp.type != WindowManager.LayoutParams.TYPE_APPLICATION) return;
                    try {
                        watch(root);
                    } catch (Throwable t) {
                        ModuleLog.line(TAG + "⚠️ watch: " + t);
                    }
                }
            });
            ModuleLog.line(TAG + "window hook on");
        } catch (Throwable t) {
            ModuleLog.line(TAG + "⚠️ window hook: " + t);
        }
    }

    private static void watch(ViewGroup root) {
        if (IgColorRemapEngine.isModuleUiView(root)) return;
        if (root.getContext().getClass().getName().startsWith("ps.reso.")) return;
        // Sheets fill content in after the window opens: look on each layout until one is found.
        ViewTreeObserver.OnGlobalLayoutListener[] self = new ViewTreeObserver.OnGlobalLayoutListener[1];
        int[] tries = {0};
        self[0] = () -> {
            if (!GlassSheetHook.on()) return;
            if (style(root) || ++tries[0] > 12) {
                try { root.getViewTreeObserver().removeOnGlobalLayoutListener(self[0]); } catch (Throwable ignored) {}
            }
        };
        root.getViewTreeObserver().addOnGlobalLayoutListener(self[0]);
        root.post(() -> {
            if (GlassSheetHook.on() && style(root)) {
                try { root.getViewTreeObserver().removeOnGlobalLayoutListener(self[0]); } catch (Throwable ignored) {}
            }
        });
        // Still plain once the sheet has settled: note its views once, for the log.
        root.postDelayed(() -> {
            if (GlassSheetHook.on() && root.isAttachedToWindow() && !style(root)) logSkip(root);
        }, 1500);
    }

    /** Finds the sheet (full width, resting on the bottom edge, below the top fifth) and glasses it. */
    private static boolean style(ViewGroup root) {
        int rw = root.getWidth(), rh = root.getHeight();
        if (rw <= 0 || rh <= 0) return false;
        View sheet = find(root, rw, rh, 0);
        if (sheet == null) return false;
        Drawable bg = sheet.getBackground();
        if (bg instanceof GlassMenuHook.MenuGlass) return true;
        if (hasVideo(sheet, 0)) return true; // never put a blur over a video surface
        int color = GlassMenuHook.fillColor(bg);
        if (color == 0 || Color.alpha(color) == 0) color = GlassMenuHook.sampleColor(bg, sheet.getWidth(), sheet.getHeight());
        if (Color.alpha(color) < 200) return false;
        float density = sheet.getResources().getDisplayMetrics().density;
        // Sheets have round top corners; a square bar along the bottom (a composer) is not one.
        float radius = radius(sheet, bg);
        if (radius <= 0) return false;
        GlassMenuHook.MenuGlass g = new GlassMenuHook.MenuGlass(color, radius, bg, density);
        g.topOnly = true;
        sheet.setBackground(g);
        if (sheet.getOutlineProvider() == ViewOutlineProvider.BACKGROUND) sheet.setClipToOutline(true);
        GlassMenuHook.clearInner(sheet, color, sheet.getWidth(), 0);
        final int base = color;
        sheet.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (GlassSheetHook.on() && v.getBackground() == g) GlassMenuHook.clearInner(v, base, v.getWidth(), 0);
        });
        GlassMenuHook.attachBlur(sheet, g);
        if (!styledLogged) {
            styledLogged = true;
            ModuleLog.line(TAG + "✅ glass on dialog sheet " + sheet.getClass().getName());
        }
        return true;
    }

    /** First view (outermost) that is a bottom sheet with a fill of its own. */
    private static View find(View v, int rw, int rh, int depth) {
        if (v.getVisibility() != View.VISIBLE || depth > 12) return null;
        int[] at = new int[2];
        v.getLocationInWindow(at);
        int top = at[1], bottom = at[1] + v.getHeight();
        boolean shape = v.getWidth() >= rw * 0.95f && bottom >= rh - 2 && top >= rh * 0.2f
                && v.getHeight() >= 80 * v.getResources().getDisplayMetrics().density;
        if (shape && v.getBackground() != null && v.getBackground().isVisible()) return v;
        if (!(v instanceof ViewGroup g)) return null;
        for (int i = 0; i < g.getChildCount(); i++) {
            View r = find(g.getChildAt(i), rw, rh, depth + 1);
            if (r != null) return r;
        }
        return null;
    }

    private static boolean hasVideo(View v, int depth) {
        if (v instanceof SurfaceView || v instanceof TextureView) return true;
        if (depth > 10 || !(v instanceof ViewGroup g)) return false;
        for (int i = 0; i < g.getChildCount(); i++) if (hasVideo(g.getChildAt(i), depth + 1)) return true;
        return false;
    }

    /** Top corner radius of the sheet's fill or outline, 0 when it has none. */
    private static float radius(View sheet, Drawable bg) {
        try {
            Outline o = new Outline();
            bg.getOutline(o);
            if (o.getRadius() > 0) return o.getRadius();
            ViewOutlineProvider p = sheet.getOutlineProvider();
            if (p != null && p != ViewOutlineProvider.BACKGROUND) {
                o = new Outline();
                p.getOutline(sheet, o);
                if (o.getRadius() > 0) return o.getRadius();
            }
        } catch (Throwable ignored) {}
        float r = GlassMenuHook.cornerRadius(bg);
        return r > 0 ? r : measuredRadius(sheet, bg);
    }

    /**
     * Instagram's own sheet fill tells nothing about its shape: draw its top row and see where it
     * starts. On the first pixel row a corner of radius r begins about r - sqrt(r) pixels in.
     */
    private static float measuredRadius(View sheet, Drawable bg) {
        if (bg == null) return 0f;
        int w = sheet.getWidth(), h = sheet.getHeight();
        int span = Math.min(w / 2, Math.round(64 * sheet.getResources().getDisplayMetrics().density));
        if (w <= 0 || h <= 0 || span <= 0) return 0f;
        android.graphics.Rect old = new android.graphics.Rect(bg.getBounds());
        android.graphics.Bitmap row = null;
        try {
            row = android.graphics.Bitmap.createBitmap(span, 1, android.graphics.Bitmap.Config.ARGB_8888);
            bg.setBounds(0, 0, w, h);
            bg.draw(new android.graphics.Canvas(row));
            for (int x = 0; x < span; x++) {
                if (Color.alpha(row.getPixel(x, 0)) >= 128) return x >= 2 && x < span - 1 ? (float) (x + Math.sqrt(x) + 0.5) : 0f;
            }
            return 0f;
        } catch (Throwable t) {
            return 0f;
        } finally {
            bg.setBounds(old);
            if (row != null) row.recycle();
        }
    }

    private static void logSkip(ViewGroup root) {
        if (skipLogs >= 2) return;
        skipLogs++;
        StringBuilder sb = new StringBuilder();
        dump(root, sb, 0);
        ModuleLog.line(TAG + "dialog left as is:" + sb);
    }

    private static void dump(View v, StringBuilder sb, int depth) {
        if (depth > 9 || sb.length() > 2500) return;
        int[] at = new int[2];
        v.getLocationInWindow(at);
        Drawable b = v.getBackground();
        sb.append(" | ").append(depth).append(':').append(v.getClass().getSimpleName())
                .append('@').append(at[1]).append('+').append(v.getHeight())
                .append(" bg=").append(b == null ? "-" : b.getClass().getSimpleName()
                        + "/" + Integer.toHexString(GlassMenuHook.fillColor(b)) + "/r" + Math.round(radius(v, b)));
        if (v instanceof ViewGroup g) for (int i = 0; i < Math.min(4, g.getChildCount()); i++) dump(g.getChildAt(i), sb, depth + 1);
    }
}
