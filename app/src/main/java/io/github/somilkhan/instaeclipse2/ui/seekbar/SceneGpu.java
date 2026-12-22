package io.github.somilkhan.instaeclipse2.ui.seekbar;

import android.graphics.RuntimeShader;
import android.os.Build;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;

import io.github.somilkhan.instaeclipse2.utils.log.ModuleLog;

/**
 * Compiles the character ring and chat programs from {@link SceneShaders}. A program that fails
 * to compile is remembered and the place falls back to the shared look.
 */
public final class SceneGpu {

    private static final String TAG = "(Eclipse 2 | Scenes): ";
    private static final android.util.SparseArray<Object> RINGS = new android.util.SparseArray<>();
    private static final Set<String> FAILED = new HashSet<>();

    private SceneGpu() {}

    /** Whether a style has its own ring on this phone (the user's own picture keeps the shared one). */
    public static boolean hasRing(int style) {
        return Build.VERSION.SDK_INT >= 33 && style > 0 && style != CustomCharacter.STYLE
                && !FAILED.contains("r" + style) && SceneShaders.ring(style) != null;
    }

    public static boolean hasChat(int style) {
        return Build.VERSION.SDK_INT >= 33 && style > 0 && style != CustomCharacter.STYLE
                && !FAILED.contains("c" + style) && SceneShaders.chat(style) != null;
    }

    /**
     * The ring program for a style, shared by every ring of that style: setting a uniform makes a
     * new native shader, so draws already recorded keep their own values.
     */
    @Nullable
    static synchronized RuntimeShader ring(int style) {
        if (!hasRing(style)) return null;
        Object s = RINGS.get(style);
        if (s == null) {
            s = make("r" + style, SceneShaders.ring(style));
            if (s == null) return null;
            RINGS.put(style, s);
        }
        return (RuntimeShader) s;
    }

    private static final android.util.SparseArray<Object> SMALL = new android.util.SparseArray<>();

    /**
     * The simplified ring for small avatars (feed, under about 48 dp): one bold hero and a plain
     * band, so it still reads at that size. Null when the style has none or it failed; the caller
     * then uses the full ring.
     */
    @Nullable
    static synchronized RuntimeShader ringSmall(int style) {
        if (!hasRing(style) || FAILED.contains("s" + style)) return null;
        Object s = SMALL.get(style);
        if (s == null) {
            String src = SceneShaders.ringSmall(style);
            if (src == null) return null;
            s = make("s" + style, src);
            if (s == null) return null;
            SMALL.put(style, s);
        }
        return (RuntimeShader) s;
    }

    /** A new chat program for a style, or null. */
    @Nullable
    public static synchronized RuntimeShader chat(int style) {
        if (!hasChat(style)) return null;
        return make("c" + style, SceneShaders.chat(style));
    }

    @Nullable
    private static RuntimeShader make(String key, String src) {
        if (Build.VERSION.SDK_INT < 33) return null;
        try {
            return new RuntimeShader(src);
        } catch (Throwable t) {
            FAILED.add(key);
            ModuleLog.line(TAG + "⚠️ " + key + " did not compile, using the shared look: " + t.getMessage());
            return null;
        }
    }
}
