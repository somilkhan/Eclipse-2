package ps.reso.instaeclipse.mods.extras;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import ps.reso.instaeclipse.compat.XC_MethodHook;
import ps.reso.instaeclipse.compat.XposedBridge;
import ps.reso.instaeclipse.mods.ui.StoryTrayHook;
import ps.reso.instaeclipse.ui.seekbar.RingArt;
import ps.reso.instaeclipse.utils.core.JitGuard;
import ps.reso.instaeclipse.utils.feature.FeatureFlags;
import ps.reso.instaeclipse.utils.log.ModuleLog;

/**
 * Moving story rings: unseen story rings (GradientSpinner in its still, unseen state) are drawn as
 * the Characters design's glossy tube with a pearl riding around it. Many rings show at once, so
 * battery comes first: one shared ticker moves them all at about 20 frames a second, only rings
 * that are on screen right now are moved, and they stand still with phone animations off or
 * battery saver on. Seen rings, the loading spin and Close Friends' green ring stay Instagram's.
 */
public final class StoryRingHook {

    private static final String TAG = "(InstaEclipse | StoryRing): ";
    private static final String SPINNER = "com.instagram.ui.widget.gradientspinner.GradientSpinner";
    private static final long FRAME_MS = 50;
    /** How often rings that can't move right now are checked again (no focus yet, battery saver). */
    private static final long WAIT_MS = 400;

    private static Field stateField, modeField, rectField, gradientField;
    private static Field[] colorFields;
    private static Method strokeWidth;
    private static final Map<View, RingArt> ARTS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<View> LIVE = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Rect TMP = new Rect();
    private static final RectF RING = new RectF();
    private static boolean ticking;
    private static PowerManager pm;
    private static volatile boolean loggedDraw, loggedFailure;

    public void install(ClassLoader cl) {
        try {
            Class<?> spinner = cl.loadClass(SPINNER);
            ArrayList<Field> ints = new ArrayList<>();
            for (Field f : spinner.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> t = f.getType();
                if (t == RectF.class) rectField = f;
                else if (t == int[].class) ints.add(f);
                else if (t == android.graphics.LinearGradient.class) gradientField = f;
                else if (t.isEnum()) {
                    for (Object k : t.getEnumConstants()) {
                        String n = ((Enum<?>) k).name();
                        if (n.equals("INACTIVE")) stateField = f;
                        else if (n.equals("SPINNING")) modeField = f;
                    }
                }
            }
            colorFields = ints.toArray(new Field[0]);
            strokeWidth = spinner.getDeclaredMethod("getActiveStrokeWidth");
            if (stateField == null || modeField == null || rectField == null) {
                ModuleLog.line(TAG + "❌ fields not found: state=" + stateField + " mode=" + modeField + " rect=" + rectField);
                return;
            }
            for (Field f : new Field[]{stateField, modeField, rectField, gradientField}) if (f != null) f.setAccessible(true);
            for (Field f : colorFields) f.setAccessible(true);
            strokeWidth.setAccessible(true);
            RingArt.SPEED = FeatureFlags::ringSpeed;
            Method onDraw = spinner.getDeclaredMethod("onDraw", Canvas.class);
            XposedBridge.hookMethod(onDraw, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    int style = FeatureFlags.seekBarDesign(FeatureFlags.seekBarRing);
                    if (style <= 0 || !(param.args[0] instanceof Canvas c)) return;
                    JitGuard.tick(param.method);
                    View v = (View) param.thisObject;
                    try {
                        if (draw(v, c, style)) param.setResult(null);
                    } catch (Throwable t) {
                        if (!loggedFailure) {
                            loggedFailure = true;
                            ModuleLog.line(TAG + "draw failed, using Instagram's ring: " + t);
                        }
                    }
                }
            });
            ModuleLog.line(TAG + "✅ " + SPINNER + ".onDraw");
            ps.reso.instaeclipse.ui.seekbar.SceneGpu.prewarm(FeatureFlags.seekBarDesign(FeatureFlags.seekBarRing),
                    FeatureFlags.seekBarDesign(FeatureFlags.seekBarChat));
        } catch (Throwable t) {
            ModuleLog.line(TAG + "❌ " + t);
        }
    }

    private static boolean draw(View v, Canvas c, int style) throws Exception {
        boolean ok = ownRing(v);
        RingOverlay over = OVERLAYS.get(v);
        if (!ok) {
            synchronized (LIVE) {
                LIVE.remove(v);
            }
            if (over != null && over.active) {
                over.active = false;
                over.invalidateSelf();
            }
            return false;
        }
        RectF r = (RectF) rectField.get(v);
        float w = (Float) strokeWidth.invoke(v);
        if (r == null || r.width() <= 0f || w <= 0f) return false;
        RING.set(r);
        RingArt art = ARTS.get(v);
        if (art == null || art.style() != style) {
            art = new RingArt(style, System.identityHashCode(v));
            ARTS.put(v, art);
        }
        boolean moving = moving(v.getContext()) && RingArt.speed(style) > 0f;
        // The character's own ring is drawn over the avatar by the parent's overlay, so it can use
        // the gap round the photo; this view then draws nothing.
        if (art.scene() && v.getParent() instanceof ViewGroup parent) {
            if (over == null || over.host != parent) {
                if (over != null && over.host != null) over.host.getOverlay().remove(over);
                over = new RingOverlay(v, parent);
                parent.getOverlay().add(over);
                OVERLAYS.put(v, over);
            }
            over.set(art, r, w);
            if (!loggedDraw) {
                loggedDraw = true;
                ModuleLog.line(TAG + "first ring: own scene " + style + ", size " + v.getWidth() + ", stroke " + w
                        + ", host " + parent.getClass().getSimpleName() + " " + parent.getWidth() + "x" + parent.getHeight());
            }
            if (LIVE.add(v)) startTicker();   // also when still: it starts once speed or battery saver allow
            return true;
        }
        if (over != null && over.active) {
            over.active = false;
            over.invalidateSelf();
        }
        art.draw(c, RING, w, moving ? SystemClock.uptimeMillis() : 0L, moving);
        if (!loggedDraw) {
            loggedDraw = true;
            ModuleLog.line(TAG + "first ring: design " + style + ", size " + v.getWidth() + ", stroke " + w + ", moving " + moving);
        }
        if (LIVE.add(v)) startTicker();   // also when still: it starts once speed or battery saver allow
        return true;
    }

    /** Only the still, unseen ring: seen (grey), error, the loading spin and Close Friends stay Instagram's. */
    private static boolean ownRing(View v) throws Exception {
        Object state = stateField.get(v), mode = modeField.get(v);
        if (state == null || mode == null) return false;
        if (!"ACTIVE".equals(((Enum<?>) state).name()) || !"SOLID".equals(((Enum<?>) mode).name())) return false;
        if (gradientField != null && gradientField.get(v) == null) return false;
        for (Field f : colorFields) {
            int[] cols = (int[]) f.get(v);
            if (cols != null && cols.length > 0 && StoryTrayHook.isCloseFriends(cols)) return false;
        }
        return true;
    }

    private static final Map<View, RingOverlay> OVERLAYS = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Draws one ring's character scene in its parent's overlay, on top of the avatar, at the ring's
     * place. It follows the ring's moves and press animation, and hides as soon as the ring is seen,
     * hidden, recycled away or the design is turned off.
     */
    private static final class RingOverlay extends Drawable {
        final WeakReference<View> ring;
        final ViewGroup host;
        RingArt art;
        final RectF box = new RectF();
        float stroke;
        boolean active;

        RingOverlay(View ring, ViewGroup host) {
            this.ring = new WeakReference<>(ring);
            this.host = host;
        }

        void set(RingArt a, RectF r, float w) {
            boolean changed = !active || art != a || !box.equals(r) || stroke != w;
            art = a;
            box.set(r);
            stroke = w;
            active = true;
            setBounds(0, 0, Math.max(1, host.getWidth()), Math.max(1, host.getHeight()));
            if (changed) invalidateSelf();
        }

        @Override
        public void draw(@NonNull Canvas c) {
            View v = ring.get();
            if (!active || art == null || v == null || v.getParent() != host || !v.isShown() || v.getAlpha() <= 0f) return;
            if (FeatureFlags.seekBarDesign(FeatureFlags.seekBarRing) != art.style()) return;
            setBounds(0, 0, Math.max(1, host.getWidth()), Math.max(1, host.getHeight()));
            boolean moving = moving(v.getContext()) && RingArt.speed(art.style()) > 0f;
            boolean dark = (v.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            int n = c.save();
            c.translate(v.getLeft(), v.getTop());
            if (!v.getMatrix().isIdentity()) c.concat(v.getMatrix());
            float cx = box.centerX(), cy = box.centerY();
            float r = Math.min(box.width(), box.height()) / 2f;
            float outer = r + stroke / 2f;
            float avatar = outer - stroke * 2.25f;
            art.drawScene(c, cx, cy, r, stroke, avatar, moving ? SystemClock.uptimeMillis() : 0L, dark);
            c.restoreToCount(n);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(@Nullable ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static boolean moving(Context ctx) {
        if (!ValueAnimator.areAnimatorsEnabled()) return false;
        if (pm == null) pm = (PowerManager) ctx.getApplicationContext().getSystemService(Context.POWER_SERVICE);
        return pm == null || !pm.isPowerSaveMode();
    }

    /** Whether this ring's design is set to move (its speed can change while Instagram runs). */
    private static boolean speedOn(View v) {
        RingArt a = ARTS.get(v);
        return a != null && RingArt.speed(a.style()) > 0f;
    }

    private static void startTicker() {
        if (ticking) return;
        ticking = true;
        MAIN.postDelayed(TICK, FRAME_MS);
    }

    /**
     * One frame for every ring that is on screen. A ring that scrolled away (detached), went behind
     * another screen or got seen drops out; it joins again the next time Instagram draws it. A ring
     * that is there but can't move yet stays and is checked again a little later: right after a cold
     * start the window gets focus only after the first frames, the speed may be off and then turned
     * on, or battery saver goes off, and Instagram may not draw the tray again until the feed scrolls.
     */
    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            View[] rings;
            synchronized (LIVE) {
                rings = LIVE.toArray(new View[0]);
            }
            boolean any = false, waiting = false;
            boolean moving = rings.length > 0 && moving(rings[0].getContext());
            for (View v : rings) {
                if (v == null) continue;
                if (!v.isAttachedToWindow() || v.getWindowVisibility() != View.VISIBLE) {
                    synchronized (LIVE) {
                        LIVE.remove(v);
                    }
                } else if (moving && speedOn(v) && v.isShown() && v.getGlobalVisibleRect(TMP) && v.hasWindowFocus()) {
                    RingOverlay o = OVERLAYS.get(v);
                    if (o != null && o.active) o.invalidateSelf();
                    else v.invalidate();
                    any = true;
                } else {
                    waiting = true;
                }
            }
            if (any) MAIN.postDelayed(this, FRAME_MS);
            else if (waiting) MAIN.postDelayed(this, WAIT_MS);
            else ticking = false;
        }
    };
}
