package io.github.somilkhan.instaeclipse2.mods.feed;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import io.github.somilkhan.instaeclipse2.compat.XC_MethodHook;
import io.github.somilkhan.instaeclipse2.compat.XposedBridge;
import io.github.somilkhan.instaeclipse2.utils.feature.FeatureFlags;
import io.github.somilkhan.instaeclipse2.utils.feature.FeatureStatusTracker;
import io.github.somilkhan.instaeclipse2.utils.log.ModuleLog;

/**
 * Hide suggestions in stories: the "Suggested for you" page with account cards that Instagram
 * puts between stories.
 *
 * <p>The page is filled by StorySuggestedUsersRepository from StorySuggestedUsersMidcardsApi,
 * which runs two GraphQL queries (IGStorySuggestedUsersMidcardQuery and the typed variant).
 * Both are suspend functions that already return null when there is no data, and the
 * repository then keeps no suggestions, so the page is never built. The class keeps its real
 * name in Instagram 459; its methods are found by shape (one continuation argument, Object
 * result). The netego copy of the page comes with feed/injected_reels_media, which the
 * network interceptor drops while this is on.
 */
public final class HideStorySuggestionsHook {

    private static final String TAG = "(InstaEclipse | HideStorySuggestions) ";
    private static final String API =
            "com.instagram.reels.midcards.suggestedusers.data.StorySuggestedUsersMidcardsApi";
    private static final String KEY = "HideStorySuggestions";

    private static volatile boolean loggedSkip;

    private HideStorySuggestionsHook() {}

    public static void install(ClassLoader cl) {
        Class<?> api;
        try {
            api = Class.forName(API, false, cl);
        } catch (Throwable t) {
            ModuleLog.line(TAG + "❌ midcard API not found");
            FeatureStatusTracker.setMissing(KEY, "the story suggestions loader was not found in this Instagram version");
            return;
        }
        XC_MethodHook skip = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                io.github.somilkhan.instaeclipse2.utils.core.JitGuard.tick(param.method);
                if (!FeatureFlags.hideStorySuggestions) return;
                param.setResult(null);
                if (!loggedSkip) {
                    loggedSkip = true;
                    ModuleLog.line(TAG + "skipped the story suggestions page");
                }
            }
        };
        int hooked = 0;
        for (Method m : api.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != Object.class) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length != 1 || p[0].isPrimitive()) continue;
            try {
                XposedBridge.hookMethod(m, skip);
                hooked++;
            } catch (Throwable t) {
                ModuleLog.line(TAG + "❌ hook " + m.getName() + ": " + t);
            }
        }
        ModuleLog.line(TAG + (hooked > 0 ? "✅" : "❌") + " hooked " + hooked + " midcard queries");
        if (hooked > 0) FeatureStatusTracker.setHooked("HideStorySuggestions");
        else FeatureStatusTracker.setMissing(KEY, "the story suggestions loader was not found in this Instagram version");
    }
}
