package ps.reso.instaeclipse.utils.patcher;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Where the patcher is, kept outside the screen so a rotation, a theme change or leaving the app
 * mid-patch comes back to the same page with the progress. Patching events reach the screen
 * that is open; the ones that end a step wait for the next screen when none is.
 */
final class PatchFlow implements ApkPatchWorker.Listener, SessionInstaller.Listener {
    enum Stage { SOURCE, OPTIONS, PATCH, INSTALL, DONE }

    /** The open patcher screen: worker and install events, and "something changed, redraw". */
    interface Screen extends ApkPatchWorker.Listener, SessionInstaller.Listener {
        void changed();
    }

    private static final int LOG_LINES = 400;
    @Nullable private static PatchFlow current;

    Stage stage = Stage.SOURCE;
    @Nullable Uri sourceUri;
    @Nullable String sourceName;
    boolean fromPhone;
    @Nullable File patchedApk;
    @Nullable String patchedPackage;
    @Nullable String patchedVersion;
    long patchedCode;
    /** How saving the copy went, null when none was made yet. */
    @Nullable PatchedCopy.Result copy;
    /** Bytes cleared after the install; -1 when nothing was cleared. */
    long freed = -1;
    boolean originalKept;
    @Nullable ApkPatchWorker worker;
    boolean stopping;
    boolean installing, installed, installFailed, wasPatched;
    boolean clearing, saving;
    /** The last percentage, -1 while it can't be told. */
    int percent = -1;
    /** What went wrong on the patch or install page. */
    int problemTitle;
    @Nullable String problemText;
    @Nullable InstallProblem.Next problemNext;
    /** What the worker is doing right now (a bundle repeats its steps, so the list's last line can be older). */
    @Nullable String nowDoing;
    /** The log sheet is open; it opens again after a rotation. */
    boolean showLog;
    /** Finished steps, then the current one on the last line. */
    final List<String> steps = new ArrayList<>();
    /** Every status as it came, with the time. */
    final List<String> log = new ArrayList<>();

    private final Context app;
    @Nullable private Screen screen;
    /** The screen that last showed the flow; only it may end the flow. */
    @Nullable private Screen owner;
    private final List<Consumer<Screen>> missed = new ArrayList<>();
    private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());

    private PatchFlow(Context app) {
        this.app = app;
    }

    @MainThread
    static PatchFlow get(@NonNull Context ctx) {
        if (current == null) current = new PatchFlow(ctx.getApplicationContext());
        return current;
    }

    /** True while there is work that a new screen must come back to. */
    static boolean busy() {
        return current != null && (current.worker != null || current.installing);
    }

    /** The flow now, or null when it ended and none started since. */
    @Nullable
    static PatchFlow peek() {
        return current;
    }

    /**
     * Starts over next time, unless something is still running or another screen took the flow
     * over (a second patcher screen opened on top must not end the one under it).
     */
    @MainThread
    static void end(@NonNull Screen by) {
        if (current != null && (current.owner == null || current.owner == by)) end();
    }

    /** Starts over next time, unless something is still running. */
    @MainThread
    static void end() {
        if (current != null && current.worker == null && !current.installing) {
            SessionInstaller.forget(current);
            current = null;
        }
    }

    /** True when nothing was picked or done yet, so a saved screen state may fill it in. */
    boolean fresh() {
        return stage == Stage.SOURCE && sourceUri == null && !fromPhone && patchedApk == null && worker == null;
    }

    /** The open screen gets the events; the ones it missed come first. */
    @MainThread
    void attach(@NonNull Screen to) {
        screen = to;
        owner = to;
        List<Consumer<Screen>> late = new ArrayList<>(missed);
        missed.clear();
        for (Consumer<Screen> e : late) e.accept(to);
    }

    /** True while {@code s} gets the events. */
    boolean attached(@NonNull Screen s) {
        return screen == s;
    }

    @MainThread
    void detach(@NonNull Screen from) {
        if (screen == from) screen = null;
    }

    private void deliver(Consumer<Screen> event) {
        if (screen != null) event.accept(screen);
        else missed.add(event);
    }

    /** Work that ran off the screen (saving, clearing) finished: the open screen redraws. */
    @MainThread
    void changed() {
        if (screen != null) screen.changed();
    }

    // ------------------------------------------------------------------ install events

    @Override public void onProgress(int percent) {
        main.post(() -> {
            this.percent = percent;
            step(app.getString(ps.reso.instaeclipse.R.string.patch_installing, percent));
            changed();
        });
    }

    @Override public void onResult(@Nullable InstallProblem problem) {
        main.post(() -> deliver(l -> l.onResult(problem)));
    }

    // ------------------------------------------------------------------ steps

    /** Starts the list of steps over; null empties it. */
    void say(@Nullable String line) {
        steps.clear();
        nowDoing = null;
        if (line != null) {
            steps.add(line);
            logLine(line);
        }
    }

    /** Adds a step, or updates the last one when only its percentage moved. */
    void step(String line) {
        String last = steps.isEmpty() ? "" : steps.get(steps.size() - 1);
        if (last.equals(line)) return;
        if (!last.isEmpty() && last.replaceAll("\\d+", "").equals(line.replaceAll("\\d+", ""))) {
            steps.set(steps.size() - 1, line);
        } else {
            steps.add(line);
        }
        logLine(line);
    }

    void logLine(String line) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
        log.add(time + "  " + line);
        while (log.size() > LOG_LINES) log.remove(0);
    }

    void noProblem() {
        problemTitle = 0;
        problemText = null;
        problemNext = null;
    }

    // ------------------------------------------------------------------ worker events

    @Override public void onProgress(int statusRes, float fraction) {
        percent = fraction < 0 ? -1 : Math.round(Math.min(1f, fraction) * 100);
        String line = app.getString(statusRes);
        nowDoing = line;
        // A bundle goes through the same steps for every part; say each one once.
        if (!steps.contains(line)) step(line);
        else if (percent >= 0) logLine(line + " " + percent + "%");
        if (screen != null) screen.onProgress(statusRes, fraction);
    }

    @Override public void onSuccess(File apk, String pkg, String versionName, long versionCode,
                                    @Nullable PatchedCopy.Result saved) {
        worker = null;
        stopping = false;
        patchedApk = apk;
        patchedPackage = pkg;
        patchedVersion = versionName;
        patchedCode = versionCode;
        copy = saved;
        // Kept until it is installed or deleted, even when Android closes the app meanwhile.
        LeftoverPatch.remember(app, apk, pkg, versionName, versionCode);
        deliver(l -> l.onSuccess(apk, pkg, versionName, versionCode, saved));
    }

    @Override public void onFailure(int statusRes, String detail) {
        worker = null;
        stopping = false;
        deliver(l -> l.onFailure(statusRes, detail));
    }

    @Override public void onCancelled() {
        worker = null;
        stopping = false;
        deliver(ApkPatchWorker.Listener::onCancelled);
    }

    @Override public void onMod(String packageName, String signer) {
        worker = null;
        stopping = false;
        deliver(l -> l.onMod(packageName, signer));
    }
}
