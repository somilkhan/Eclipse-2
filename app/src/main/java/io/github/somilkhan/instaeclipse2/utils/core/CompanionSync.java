package io.github.somilkhan.instaeclipse2.utils.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.somilkhan.instaeclipse2.compat.XSharedPreferences;
import io.github.somilkhan.instaeclipse2.utils.feature.FeatureManager;
import io.github.somilkhan.instaeclipse2.utils.log.ModuleLog;

/**
 * Instagram side of the settings sync. Instagram -> companion: {@link #pushAsync}. The rest of
 * this class is the companion -> Instagram half, for changes the live broadcast
 * missed: Instagram was not running, or was frozen in the background when the companion sent
 * them.
 *
 * <p>The companion stamps every setting it sends with {@code __ts_<key>} in its
 * {@code instaeclipse_cache} prefs (see {@link CommonUtils#broadcastToInstagram}), which the
 * hooked app can read through XSharedPreferences. On startup and whenever an activity resumes,
 * a companion value is applied when its stamp is newer than both the last companion value
 * applied for that key ({@code __applied_<key>}) and the last change made to that key from
 * inside Instagram ({@code __igts_<key>}, written by {@link SettingsManager#saveAllFlags}), so an
 * older companion value never overwrites a newer in-app change.
 */
public final class CompanionSync {

    static final String TS = "__ts_";
    static final String APPLIED = "__applied_";
    static final String IG_TS = "__igts_";
    private static final long MIN_INTERVAL_MS = 1500;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Eclipse 2-Sync");
        t.setDaemon(true);
        return t;
    });

    private static XSharedPreferences companion;
    private static long lastPull;

    private CompanionSync() {}

    /** Pull on a background thread (activity resume). */
    public static void pullAsync(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        WORKER.execute(() -> pull(app));
    }

    /** Applies newer companion settings; returns true when something changed. */
    public static synchronized boolean pull(Context context) {
        long now = SystemClock.elapsedRealtime();
        if (lastPull != 0 && now - lastPull < MIN_INTERVAL_MS) return false;
        lastPull = now;
        try {
            // Small file, throttled, off the main thread: always re-read (hasFileChanged() missed
            // same-size rewrites).
            Map<String, ?> all = readCompanion(context);
            if (all == null || all.isEmpty()) return false;

            SharedPreferences ig = context.getSharedPreferences(io.github.somilkhan.instaeclipse2.utils.core.SettingsManager.PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor e = ig.edit();
            int applied = 0;
            boolean stampsOnly = false;
            boolean airplaneChanged = false;
            boolean themeChanged = false;
            boolean glassChanged = false;
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                String tsKey = entry.getKey();
                if (!tsKey.startsWith(TS) || !(entry.getValue() instanceof Long)) continue;
                String key = tsKey.substring(TS.length());
                long ts = (Long) entry.getValue();
                // Never taken from the app: Instagram derives it from its own passcode.
                if (LockGuard.PASSCODE_SET.equals(key)) continue;
                if (LockGuard.ASK_KEY.equals(key)) {
                    // The app asked to turn a lock off while this Instagram wasn't listening.
                    if (ts <= ig.getLong(APPLIED + key, 0)) continue;
                    e.putLong(APPLIED + key, ts);
                    stampsOnly = true;
                    Object v = all.get(key);
                    if (v instanceof String && LockGuard.isFresh(ts, System.currentTimeMillis()))
                        io.github.somilkhan.instaeclipse2.mods.ui.LockOffPrompt.request(context, (String) v);
                    continue;
                }
                if (io.github.somilkhan.instaeclipse2.utils.feature.NewSeen.KEY.equals(key)) {
                    // Seen "New" pills: always a union, never replaced (see NewSeen).
                    Object v = all.get(key);
                    String have = ig.getString(key, "");
                    String merged = io.github.somilkhan.instaeclipse2.utils.feature.NewSeen.merge(have, v instanceof String ? (String) v : "");
                    if (!merged.equals(have)) { e.putString(key, merged); applied++; }
                    e.putLong(APPLIED + key, ts);
                    continue;
                }
                if (ts <= ig.getLong(APPLIED + key, 0) || ts <= ig.getLong(IG_TS + key, 0)) continue;
                Object v = all.get(key);
                // A lock switched off in the app only goes off after the passcode here.
                if (!io.github.somilkhan.instaeclipse2.mods.ui.LockOffPrompt.allowFromCompanion(context, key, v, ts)) {
                    e.putLong(APPLIED + key, ts);
                    stampsOnly = true;
                    continue;
                }
                if (v instanceof Boolean) e.putBoolean(key, (Boolean) v);
                else if (v instanceof Integer) e.putInt(key, (Integer) v);
                else if (v instanceof String) e.putString(key, (String) v);
                else continue;
                e.putLong(APPLIED + key, ts);
                if ("airplaneMode".equals(key)) airplaneChanged = true;
                if ("customThemeEnabled".equals(key) || key.startsWith("theme")) themeChanged = true;
                if (io.github.somilkhan.instaeclipse2.mods.ui.GlassLive.isGlassKey(key)) glassChanged = true;
                applied++;
            }
            if (applied == 0) {
                if (stampsOnly) e.commit();
                return false;
            }
            e.commit();
            SettingsManager.loadAllFlags(context);
            FeatureManager.refreshFeatureStatus();
            // Airplane mode stops / restarts the live connection right away, as in the menu.
            if (airplaneChanged) io.github.somilkhan.instaeclipse2.mods.extras.AirplaneModeHook.apply();
            if (glassChanged) io.github.somilkhan.instaeclipse2.mods.ui.GlassLive.notifyChanged();
            // A theme change the live broadcast missed: apply it the same way the broadcast does,
            // or Instagram keeps the old (or stock) colours until the theme is set again.
            if (themeChanged) {
                ModuleLog.line("(Eclipse 2 | Theme): theme setting synced from the app, applying it");
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    try {
                        io.github.somilkhan.instaeclipse2.mods.ui.theme.IgThemeHook.ensureInstalled();
                        io.github.somilkhan.instaeclipse2.mods.ui.theme.IgThemeEngine.invalidate();
                        io.github.somilkhan.instaeclipse2.mods.ui.theme.IgThemeHook.refreshCurrentActivity();
                    } catch (Throwable t) {
                        ModuleLog.error("(Eclipse 2) Sync: theme refresh failed: " + t);
                    }
                });
            }
            ModuleLog.line("(Eclipse 2) Sync: applied " + applied + " setting(s) changed in the companion app");
            return true;
        } catch (Throwable t) {
            ModuleLog.error("(Eclipse 2) Sync: companion pull failed: " + t);
            return false;
        }
    }

    /**
     * Reads the companion's settings. Primary: the companion's {@link PrefsSyncProvider} pull,
     * which works on every framework. Fallback: framework remote preferences (API 102, only
     * when the framework reports PROP_CAP_REMOTE). Fails closed: an empty map leaves
     * Instagram's own stored settings untouched.
     */
    /**
     * One companion string setting, read live through the same trusted pull as {@link #pull}
     * (provider first, remote prefs fallback, fails closed to {@code def}). For cold-start /
     * missed-broadcast fallbacks such as the download folder. Does IPC: call off the main thread.
     */
    public static String readCompanionString(Context context, String key, String def) {
        try {
            Map<String, ?> all = readCompanion(context);
            Object v = all == null ? null : all.get(key);
            return v instanceof String ? (String) v : def;
        } catch (Throwable t) {
            return def;
        }
    }

    static Map<String, ?> readCompanion(Context context) {
        Map<String, Object> viaProvider = pullFromProvider(context);
        if (viaProvider != null) return viaProvider;
        try {
            if (companion == null) {
                companion = new XSharedPreferences(CommonUtils.MY_PACKAGE_NAME, "instaeclipse_cache");
            }
            companion.reload();
            Map<String, ?> remote = companion.getAll();
            return remote == null ? java.util.Collections.emptyMap() : filterCompanion(PrefsMerge.readableBy(context.getPackageName(), remote));
        } catch (Throwable t) {
            return java.util.Collections.emptyMap();
        }
    }

    /** Provider pull, or null when the companion provider is missing, foreign or refuses. */
    private static Map<String, Object> pullFromProvider(Context context) {
        try {
            if (!genuineProvider(context)) return null;
            android.os.Bundle r = context.getContentResolver()
                    .call(PrefsSyncProvider.URI, PrefsSyncProvider.METHOD_PULL, null, null);
            if (r == null) return null;
            Map<String, Object> raw = new java.util.HashMap<>();
            for (String k : r.keySet()) raw.put(k, r.get(k));
            return filterCompanion(raw);
        } catch (SecurityException denied) {
            refused(context, denied, "read settings from");
            return null;
        } catch (Throwable t) {
            ModuleLog.error("(Eclipse 2) Sync: companion pull via provider unavailable: " + t.getClass().getSimpleName());
            return null;
        }
    }

    /** A patched Instagram also runs without the companion, so the owner of the authority has to be checked. */
    private static boolean genuineProvider(Context context) {
        android.content.pm.ProviderInfo pi = context.getPackageManager().resolveContentProvider(PrefsSyncProvider.AUTHORITY, 0);
        return pi != null && CommonUtils.MY_PACKAGE_NAME.equals(pi.packageName)
                && io.github.somilkhan.instaeclipse2.utils.ipc.CompanionTrust.isGenuine(context);
    }

    /** Re-applies the export rules on the receiving side (secrets never accepted, size capped). */
    static Map<String, Object> filterCompanion(Map<String, ?> raw) {
        return PrefsMerge.exportForInstagram(raw);
    }

    /**
     * Instagram -> companion: pushes Instagram's settings (with their __igts_ / __applied_
     * stamps) to the companion's {@link PrefsSyncProvider}, which keeps any newer companion
     * change (see {@link PrefsMerge}). Called at startup and after every in-app change, so the
     * companion shows the same values without having to reach a live Instagram process.
     * Back-to-back requests are coalesced into one push.
     */
    public static void pushAsync(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!PUSH_PENDING.compareAndSet(false, true)) return;
        WORKER.execute(() -> {
            PUSH_PENDING.set(false);
            push(app);
        });
    }

    private static final java.util.concurrent.atomic.AtomicBoolean PUSH_PENDING =
            new java.util.concurrent.atomic.AtomicBoolean();

    private static volatile boolean repatch;

    /**
     * The InstaEclipse app said this Instagram carries an older InstaEclipse than the app: it is a
     * patched copy that should be patched again. Known after the first push of this start.
     */
    public static boolean repatchSuggested() {
        return repatch;
    }

    private static void push(Context context) {
        try {
            if (!genuineProvider(context)) return;
            Map<String, ?> all = context.getSharedPreferences(io.github.somilkhan.instaeclipse2.utils.core.SettingsManager.PREF_NAME, Context.MODE_PRIVATE).getAll();
            android.os.Bundle b = new android.os.Bundle();
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                String k = entry.getKey();
                Object v = entry.getValue();
                if (PrefsMerge.isSharedStamp(k, v)) b.putLong(k, (Long) v);
                else if (!PrefsMerge.isSharedSetting(k, v)) continue;
                else if (v instanceof Boolean) b.putBoolean(k, (Boolean) v);
                else if (v instanceof Integer) b.putInt(k, (Integer) v);
                else b.putString(k, (String) v);
            }
            SupportMemory.describe(context, b);
            android.os.Bundle r = context.getContentResolver()
                    .call(PrefsSyncProvider.URI, PrefsSyncProvider.METHOD_PUSH, null, b);
            int n = r != null ? r.getInt(PrefsSyncProvider.RESULT_UPDATED, 0) : 0;
            repatch = r != null && r.getBoolean(io.github.somilkhan.instaeclipse2.utils.patcher.OutdatedCopies.RESULT_REPATCH, false);
            if (n > 0) ModuleLog.line("(Eclipse 2) Sync: updated " + n + " setting(s) in the companion app");
        } catch (SecurityException denied) {
            refused(context, denied, "send settings to");
        } catch (Throwable t) {
            // Companion not installed / too old (no provider): the ACTION_REQUEST_PREFS reply
            // still syncs when the companion is opened while Instagram is running.
            ModuleLog.error("(Eclipse 2) Sync: companion push failed: " + t);
        }
    }

    private static final java.util.concurrent.atomic.AtomicBoolean NOTICE_SHOWN =
            new java.util.concurrent.atomic.AtomicBoolean();

    /**
     * The companion refused this Instagram: a clone not approved yet, or one patched with the
     * public key. Says so in plain words in the log, and once per Instagram start on screen.
     */
    private static void refused(Context context, SecurityException e, String what) {
        String msg = String.valueOf(e.getMessage());
        boolean sharedKey = msg.contains(IpcSecurity.DENIAL_MARK + "shared_key");
        // Pulls repeat on every screen resume: say it once per Instagram start.
        if (!NOTICE_SHOWN.compareAndSet(false, true)) return;
        ModuleLog.line("(Eclipse 2) Sync: the InstaEclipse app did not let this Instagram (" + context.getPackageName()
                + ") " + what + " it: " + (sharedKey
                ? "it was patched with LSPatch's default key, which anyone can use. Patch it again in the InstaEclipse app."
                : "this copy isn't approved yet. Approve it in the InstaEclipse app (App & account > Instagram copies)."));
        // Startup push runs before the first screen, and Android drops toasts from an app that
        // isn't in front: show it on the next resumed screen (or the one in front now).
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        main.post(() -> {
            java.util.concurrent.atomic.AtomicBoolean shown = new java.util.concurrent.atomic.AtomicBoolean();
            android.app.Activity now = io.github.somilkhan.instaeclipse2.utils.ghost.CurrentConversation.foreground();
            if (now != null) main.postDelayed(() -> showNotice(now, sharedKey, shown), 2500);
            // Early in startup the context may still be the bare base context.
            Context app = context.getApplicationContext();
            if (!(app instanceof android.app.Application)) app = io.github.somilkhan.instaeclipse2.compat.AndroidAppHelper.currentApplication();
            if (!(app instanceof android.app.Application)) {
                ModuleLog.line("(Eclipse 2) Sync: notice skipped, no application yet");
                return;
            }
            android.app.Application application = (android.app.Application) app;
            application.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
                // Instagram starts with a trampoline screen that is covered at once: only a
                // screen that still has the focus a moment later carries the notice.
                @Override public void onActivityResumed(android.app.Activity a) {
                    android.app.Application.ActivityLifecycleCallbacks self = this;
                    main.postDelayed(() -> {
                        if (showNotice(a, sharedKey, shown) || shown.get()) application.unregisterActivityLifecycleCallbacks(self);
                    }, 2500);
                }
                @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) { }
                @Override public void onActivityStarted(android.app.Activity a) { }
                @Override public void onActivityPaused(android.app.Activity a) { }
                @Override public void onActivityStopped(android.app.Activity a) { }
                @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) { }
                @Override public void onActivityDestroyed(android.app.Activity a) { }
            });
        });
    }

    private static boolean showNotice(android.app.Activity screen, boolean sharedKey,
                                      java.util.concurrent.atomic.AtomicBoolean shown) {
        if (shown.get() || screen.isFinishing() || screen.isDestroyed() || !screen.hasWindowFocus()) return false;
        if (!shown.compareAndSet(false, true)) return false;
        try {
            String text = io.github.somilkhan.instaeclipse2.utils.i18n.I18n.t(screen, sharedKey
                    ? io.github.somilkhan.instaeclipse2.R.string.ig_sync_denied_shared_key
                    : io.github.somilkhan.instaeclipse2.R.string.ig_sync_denied_untrusted);
            io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(screen, text, android.widget.Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            ModuleLog.error("(Eclipse 2) Sync: notice not shown: " + t);
        }
        return true;
    }

    /** Live broadcast applied: remember its stamp so the next pull doesn't apply it again. */
    /** {@link #markApplied} into an open editor, for many settings in one write. */
    public static void markApplied(SharedPreferences.Editor editor, String key, long ts) {
        if (key == null || ts <= 0) return;
        editor.putLong(APPLIED + key, ts);
    }

    public static void markApplied(Context context, String key, long ts) {
        if (key == null || ts <= 0) return;
        context.getSharedPreferences(io.github.somilkhan.instaeclipse2.utils.core.SettingsManager.PREF_NAME, Context.MODE_PRIVATE)
                .edit().putLong(APPLIED + key, ts).apply();
    }
}
