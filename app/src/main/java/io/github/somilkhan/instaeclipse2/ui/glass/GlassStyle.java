package io.github.somilkhan.instaeclipse2.ui.glass;

import android.content.Context;

import androidx.annotation.NonNull;

import io.github.somilkhan.instaeclipse2.BuildConfig;
import io.github.somilkhan.instaeclipse2.utils.core.CompanionPrefs;
import io.github.somilkhan.instaeclipse2.utils.feature.FeatureFlags;

/**
 * The optional Glass design: one UI, rendered with translucent glass surfaces instead of the
 * stock Material look. Off by default.
 *
 * <p>The switch is a normal Eclipse 2 setting ({@code glassDesign}). The companion reads its
 * cached copy, Instagram reads the loaded {@link FeatureFlags}; both processes see the same
 * value after the companion pushes a change.</p>
 */
public final class GlassStyle {

    /** Settings key, shared by the companion cache and the module's preferences. */
    public static final String KEY = "glassDesign";

    private GlassStyle() { }

    public static boolean enabled(@NonNull Context ctx) {
        if (BuildConfig.APPLICATION_ID.equals(ctx.getPackageName())) {
            return CompanionPrefs.get(ctx).getBoolean(KEY, false);
        }
        return FeatureFlags.glassDesign;
    }

    /** Turns the design on or off from the companion, telling a running Instagram too. */
    public static void setEnabled(@NonNull Context ctx, boolean on) {
        CompanionPrefs.setFeature(ctx, KEY, on);
    }
}
