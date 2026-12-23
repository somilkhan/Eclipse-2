package ps.reso.instaeclipse.utils.patcher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ps.reso.instaeclipse.R;
import ps.reso.instaeclipse.ui.glass.GlassDialogs;
import ps.reso.instaeclipse.ui.kit.Row;
import ps.reso.instaeclipse.ui.kit.RowGroup;
import ps.reso.instaeclipse.ui.kit.SubScreenActivity;
import ps.reso.instaeclipse.ui.kit.Ui;
import ps.reso.instaeclipse.ui.screens.DefaultLinksActivity;
import ps.reso.instaeclipse.ui.screens.GetInstagramActivity;
import ps.reso.instaeclipse.utils.ipc.CloneTrust;
import ps.reso.instaeclipse.utils.links.AppLinks;
import ps.reso.instaeclipse.utils.log.ModuleLog;

/**
 * Builds InstaEclipse into the Instagram file the user picks and installs the result, for phones
 * without root. Installing starts with a tap here; Android asks too unless root or Shizuku is on.
 * An Instagram that can't be updated is only removed after a warning and Android's own question.
 */
public final class PatcherActivity extends SubScreenActivity implements SessionInstaller.Listener {
    private static final String STATE_SOURCE_URI = "patcher_source_uri";
    private static final String STATE_SOURCE_NAME = "patcher_source_name";
    private static final String STATE_OUTPUT_URI = "patcher_output_uri";
    private static final String STATE_PATCHED_PATH = "patcher_patched_path";
    private static final String STATE_PATCHED_PKG = "patcher_patched_pkg";
    private static final String STATE_PATCHED_CODE = "patcher_patched_code";
    private static final String STATE_FROM_PHONE = "patcher_from_phone";
    /** Starts with the Instagram on this phone picked. */
    public static final String EXTRA_USE_INSTALLED = "use_installed";
    /** With {@link #EXTRA_USE_INSTALLED}: the copy to patch again, when it isn't the one that opens links. */
    public static final String EXTRA_PACKAGE = "package";
    private static final String PREFS = "instaeclipse_patcher";
    private static final String KEY_BACKED_UP = "keyBackedUp";
    /** After install: delete the work files and the patched file. */
    private static final String KEY_CLEAN = "cleanAfterInstall";
    /** After install: delete the Instagram file the user picked. */
    private static final String KEY_DELETE_ORIGINAL = "deleteOriginal";
    /** The folder a copy of the patched file goes to; none means no copy. */
    private static final String KEY_KEEP_FOLDER = "keepFolder";
    private static final long PILL_RESULT_MS = 6000;

    private Row fileRow, phoneRow, keepRow, problemRow, saveRow, allowRow, keyRow, restoreRow;
    private Row cleanRow, originalRow, clearRow;
    private MaterialButton pickButton, phoneButton, goButton, problemButton, saveButton, keyButton, restoreButton;
    private MaterialButton clearButton;
    private RowGroup progressGroup;
    /** Floats at the bottom while the progress is scrolled away; a tap scrolls back to it. */
    private MaterialButton pill;
    /** The page keeps the progress in view until the user scrolls it away. */
    private boolean following;
    private int lastPercent = -1;
    /** The pill shows how it ended, not the progress. */
    private boolean pillResult;
    private final Runnable hidePill = () -> {
        pillResult = false;
        if (pill != null) pill.setVisibility(View.GONE);
    };
    /** Bytes the patcher files take; -1 until read. */
    private long filesSize = -1;
    private boolean clearing;
    /** Android refused the last install: its files stay so the user can try again. */
    private boolean installFailed;
    /** The page is moving by itself towards this y; -1 when the user is in charge. */
    private int autoY = -1;
    private LinearProgressIndicator bar;
    private TextView steps;

    private Uri sourceUri;
    private String sourceName;
    private Uri outputFolder;
    private File patchedApk;
    private String patchedPackage;
    private long patchedCode;
    /** The Instagram on this phone; null until it was read. */
    @Nullable private InstalledInstagram phone;
    private boolean phoneUsable;
    /** Patch the installed one instead of a picked file. */
    private boolean fromPhone;
    private boolean wasPatched;
    private boolean saving;
    @Nullable private String keySha;
    private boolean keyBroken;
    @Nullable private char[] keyPassword;
    private ApkPatchWorker worker;
    private boolean installing;
    private boolean waitingForRemoval;
    private boolean installed;
    /** Finished steps, then the current one on the last line. */
    private final List<String> log = new ArrayList<>();

    private final ActivityResultLauncher<String[]> sourcePicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                if (!ps.reso.instaeclipse.utils.core.FilePick.accepts(this, uri, ps.reso.instaeclipse.utils.core.FilePick.APP_EXTS)) {
                    ps.reso.instaeclipse.utils.core.FilePick.wrongFile(this, ".apk / .apkm / .apks / .xapk");
                    return;
                }
                sourceUri = uri;
                sourceName = nameOf(uri);
                fromPhone = false;
                forgetPatched();
            });

    private final InstallPermission permission = new InstallPermission(this);

    private final ActivityResultLauncher<String> copySaver = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/octet-stream"), this::saveCopy);

    private final ActivityResultLauncher<String> keySaver = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/x-pkcs12"), this::writeKey);

    private final ActivityResultLauncher<String[]> keyPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null && !ps.reso.instaeclipse.utils.core.FilePick.accepts(this, uri, ps.reso.instaeclipse.utils.core.FilePick.KEY_EXTS)) {
                    ps.reso.instaeclipse.utils.core.FilePick.wrongFile(this, ".p12");
                    return;
                }
                if (uri != null) askPassword(R.string.key_restore, R.string.key_password_old, 1, pw -> readKey(uri, pw));
            });

    private final ActivityResultLauncher<Uri> folderPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocumentTree(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    } catch (RuntimeException ignored) { }
                    outputFolder = uri;
                    prefs().edit().putString(KEY_KEEP_FOLDER, uri.toString()).apply();
                }
                refresh();
            });

    private final ApkPatchWorker.Listener patching = new ApkPatchWorker.Listener() {
        @Override public void onProgress(int statusRes, float fraction) {
            showBar(fraction < 0 ? -1 : Math.round(Math.min(1f, fraction) * 100));
            // A bundle goes through the same steps for every part; say each one once.
            String line = getString(statusRes);
            if (!log.contains(line)) step(line);
        }

        @Override public void onSuccess(File apk, String packageName, String versionName, long versionCode,
                                        boolean saved) {
            patchedApk = apk;
            patchedPackage = packageName;
            patchedCode = versionCode;
            worker = null;
            step(getString(R.string.patch_ready, versionName));
            if (!saved) step(getString(R.string.patch_not_saved));
            readPhone(null);
            refresh();
            installPatched();
        }

        @Override public void onFailure(int statusRes, String detail) {
            worker = null;
            step(getString(R.string.patch_stopped));
            boolean space = statusRes == R.string.patcher_err_space;
            problem(R.string.patch_stopped, space ? getString(statusRes, detail)
                            : detail == null || detail.isEmpty() ? getString(statusRes)
                            : getString(R.string.patcher_status_failed_detail, getString(statusRes), detail),
                    space ? InstallProblem.Next.FREE_SPACE
                            : statusRes == R.string.patcher_status_failed
                            || statusRes == R.string.patcher_status_verify_failed ? InstallProblem.Next.TRY_AGAIN
                            : statusRes == R.string.patcher_status_module_missing ? InstallProblem.Next.NONE
                            : InstallProblem.Next.OTHER_FILE);
            refresh();
            showResult(getString(R.string.patch_stopped));
        }

        @Override public void onMod(String packageName, String signer) {
            worker = null;
            following = false;
            step(getString(R.string.patch_stopped));
            refresh();
            GlassDialogs.builder(PatcherActivity.this).setTitle(R.string.patch_mod_title)
                    .setMessage(getString(R.string.patch_mod, packageName, CloneTrust.pretty(signer)))
                    .setPositiveButton(R.string.patch_mod_ok, (d, w) -> startPatching(signer))
                    .setNegativeButton(R.string.ui_cancel, null).show();
        }

        @Override public void onCancelled() {
            worker = null;
            step(getString(R.string.patcher_status_cancelled));
            refresh();
            showResult(getString(R.string.patcher_status_cancelled));
        }
    };

    @NonNull @Override protected CharSequence title() { return getString(R.string.patch_title); }

    @Override protected CharSequence note() { return getString(R.string.patch_note); }

    @Override
    protected void build(@NonNull LinearLayout screen, @Nullable Bundle state) {
        if (state != null) restore(state);

        RowGroup top = Ui.section(screen, null);
        fileRow = new Row(this).title(R.string.patch_file);
        pickButton = fileRow.button("", false, this::pickFile);
        top.addView(fileRow);
        phoneRow = new Row(this).title(R.string.patch_use_phone);
        phoneButton = phoneRow.button(getString(R.string.patch_use), false, () -> {
            fromPhone = true;
            forgetPatched();
        });
        phoneRow.setVisibility(View.GONE);
        top.addView(phoneRow);
        Row get = new Row(this).title(R.string.patch_no_file).support(R.string.patch_no_file_sub);
        get.button(getString(R.string.patch_get), false,
                () -> startActivity(new Intent(this, GetInstagramActivity.class)));
        top.addView(get);

        if (state == null) outputFolder = savedFolder();
        // Read before patching: what changes the first time (sign-in, links).
        RowGroup before = Ui.section(screen, getString(R.string.patch_before));
        Ui.note(before, getString(R.string.patch_before_body));
        before.addView(new Row(this).title(R.string.links_title)
                .opens(() -> startActivity(new Intent(this, DefaultLinksActivity.class))));

        RowGroup after = Ui.section(screen, getString(R.string.patch_after));
        cleanRow = new Row(this).title(R.string.patch_clean).support(R.string.patch_clean_sub)
                .toggle(prefs().getBoolean(KEY_CLEAN, true), on -> prefs().edit().putBoolean(KEY_CLEAN, on).apply());
        after.addView(cleanRow);
        originalRow = new Row(this).title(R.string.patch_delete_original).support(R.string.patch_delete_original_sub)
                .toggle(prefs().getBoolean(KEY_DELETE_ORIGINAL, true),
                        on -> prefs().edit().putBoolean(KEY_DELETE_ORIGINAL, on).apply());
        after.addView(originalRow);
        keepRow = new Row(this).title(R.string.patch_keep_copy).toggle(outputFolder != null, on -> {
            if (!on) {
                outputFolder = null;
                prefs().edit().remove(KEY_KEEP_FOLDER).apply();
                refresh();
            } else {
                try {
                    folderPicker.launch(null);
                } catch (android.content.ActivityNotFoundException e) {
                    Ui.toast(this, R.string.ig_toast_no_app_to_open);
                    refresh();
                }
            }
        });
        after.addView(keepRow);
        clearRow = new Row(this).title(R.string.patch_clear_files);
        clearButton = clearRow.button(getString(R.string.patch_clear), false, this::clearFiles);
        after.addView(clearRow);

        goButton = Ui.mainAction(screen, "", this::go);

        RowGroup progress = Ui.section(screen, getString(R.string.patch_progress));
        progressGroup = progress;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, p);
        bar = new LinearProgressIndicator(this);
        bar.setVisibility(View.GONE);
        LinearLayout.LayoutParams blp = Ui.matchWrap();
        blp.bottomMargin = Ui.dp(this, 12);
        box.addView(bar, blp);
        steps = Ui.text(this, R.style.TextAppearance_IE_M3_Note, "");
        steps.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        box.addView(steps, Ui.matchWrap());
        progress.addView(box, Ui.matchWrap());
        problemRow = new Row(this);
        problemRow.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        problemButton = problemRow.button("", true, () -> { });
        problemRow.setVisibility(View.GONE);
        progress.addView(problemRow);
        saveRow = new Row(this).title(R.string.patch_save_copy);
        saveButton = saveRow.button(getString(R.string.patch_save), false, () -> {
            if (patchedApk != null) launch(copySaver, patchedApk.getName());
        });
        progress.addView(saveRow);
        allowRow = new Row(this).title(R.string.patch_allow).support(R.string.patch_allow_sub);
        allowRow.button(getString(R.string.patch_allow_button), true, this::allow);
        progress.addView(allowRow);

        RowGroup keys = Ui.section(screen, getString(R.string.key_section));
        keyRow = new Row(this).title(R.string.key_title);
        keyButton = keyRow.button(getString(R.string.key_back_up), false, () ->
                askPassword(R.string.key_title, R.string.key_password_new, PatchKey.MIN_PASSWORD, pw -> {
                    keyPassword = pw;
                    launch(keySaver, "InstaEclipse-key.p12");
                }));
        keys.addView(keyRow);
        restoreRow = new Row(this).title(R.string.key_restore).support(R.string.key_restore_sub);
        restoreButton = restoreRow.button(getString(R.string.ui_choose), false,
                () -> launch(keyPicker, ps.reso.instaeclipse.utils.core.FilePick.KEY_MIMES));
        keys.addView(restoreRow);

        if (state == null) fromPhone = getIntent().getBooleanExtra(EXTRA_USE_INSTALLED, false);
        if (patchedApk != null) say(getString(R.string.patch_ready_earlier));
        buildPill();
        refresh();
    }

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    /** The folder chosen on an earlier run, while Android still lets us write there. */
    @Nullable
    private Uri savedFolder() {
        String saved = prefs().getString(KEY_KEEP_FOLDER, null);
        if (saved == null) return null;
        Uri uri = Uri.parse(saved);
        for (android.content.UriPermission p : getContentResolver().getPersistedUriPermissions()) {
            if (p.getUri().equals(uri) && p.isWritePermission()) return uri;
        }
        prefs().edit().remove(KEY_KEEP_FOLDER).apply();
        return null;
    }

    private void restore(Bundle state) {
        String uri = state.getString(STATE_SOURCE_URI);
        sourceUri = uri == null ? null : Uri.parse(uri);
        sourceName = state.getString(STATE_SOURCE_NAME);
        String out = state.getString(STATE_OUTPUT_URI);
        outputFolder = out == null ? null : Uri.parse(out);
        String path = state.getString(STATE_PATCHED_PATH);
        patchedApk = path == null ? null : new File(path);
        if (patchedApk != null && !patchedApk.isFile()) patchedApk = null;
        patchedPackage = state.getString(STATE_PATCHED_PKG);
        patchedCode = state.getLong(STATE_PATCHED_CODE);
        fromPhone = state.getBoolean(STATE_FROM_PHONE);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_SOURCE_URI, sourceUri == null ? null : sourceUri.toString());
        out.putString(STATE_SOURCE_NAME, sourceName);
        out.putString(STATE_OUTPUT_URI, outputFolder == null ? null : outputFolder.toString());
        out.putString(STATE_PATCHED_PATH, patchedApk == null ? null : patchedApk.getAbsolutePath());
        out.putString(STATE_PATCHED_PKG, patchedPackage);
        out.putLong(STATE_PATCHED_CODE, patchedCode);
        out.putBoolean(STATE_FROM_PHONE, fromPhone);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        readFilesSize();
        boolean removed = waitingForRemoval;
        waitingForRemoval = false;
        readPhone(null);
        if (installing) {
            SessionInstaller.ifUnanswered(this, () -> {
                if (isFinishing() || isDestroyed()) return;
                installing = false;
                following = false;
                step(getString(R.string.patch_not_installed));
                refresh();
            });
        }
        // The button may have been used meanwhile, so never start a second install.
        if (removed) Removal.await(this, patchedPackage, () -> { if (!installing && !installed) installPatched(); });
    }

    /** Reads the installed Instagram and the signing key off the main thread, then redraws. */
    private void readPhone(@Nullable Runnable then) {
        android.content.Context app = getApplicationContext();
        String patched = patchedPackage;
        String asked = getIntent().getStringExtra(EXTRA_PACKAGE);
        String requested = asked != null && ps.reso.instaeclipse.utils.core.CommonUtils.SUPPORTED_PACKAGES.contains(asked) ? asked : null;
        new Thread(() -> {
            String pkg = patched != null ? patched : requested != null ? requested : AppLinks.instagram(app);
            InstalledInstagram ig = InstalledInstagram.read(app, pkg == null ? InstagramSignature.PACKAGE : pkg);
            boolean usable = InstalledInstagram.usable(app, ig);
            String sha = null;
            boolean broken = false;
            try {
                PatchKey key = PatchKey.load(InstalledInstagram.keyDir(app));
                if (key != null) sha = key.sha256();
            } catch (IOException e) {
                broken = true;
            }
            String mine = sha;
            boolean bad = broken;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                phone = ig;
                phoneUsable = usable;
                keySha = mine;
                keyBroken = bad;
                if (fromPhone && !usable) fromPhone = false;
                refresh();
                if (then != null) then.run();
            });
        }, "ie-patch-phone").start();
    }

    private void forgetPatched() {
        patchedApk = null;
        patchedPackage = null;
        installed = false;
        noProblem();
        say(null);
        refresh();
    }

    private void pickFile() {
        launch(sourcePicker, ps.reso.instaeclipse.utils.core.FilePick.APP_MIMES);
    }

    private <T> void launch(ActivityResultLauncher<T> launcher, T input) {
        try {
            launcher.launch(input);
        } catch (android.content.ActivityNotFoundException e) {
            Ui.toast(this, R.string.ig_toast_no_app_to_open);
        }
    }

    @Override
    protected void onDestroy() {
        // Leaving the patcher: the patched file (several hundred MB) isn't needed any more.
        if (isFinishing() && !installing && !saving && worker == null && patchedApk != null
                && !installFailed && prefs().getBoolean(KEY_CLEAN, true)) {
            //noinspection ResultOfMethodCallIgnored
            patchedApk.delete();
        }
        SessionInstaller.forget(this);
        if (worker != null) worker.shutdown();
        worker = null;
        super.onDestroy();
    }

    // ------------------------------------------------------------------ steps

    private void go() {
        if (clearing) return;
        if (worker != null) {
            worker.cancel();
            step(getString(R.string.patcher_status_cancelling));
            goButton.setEnabled(false);
        } else if (installed) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(patchedPackage);
            if (launch != null) Ui.start(this, launch);
        } else if (patchedApk != null) {
            followProgress();
            installPatched();
        } else if (sourceUri != null || fromPhone) {
            startPatching(null);
        }
    }

    /** @param allowed signer of a mod the user accepted after the warning, else null */
    private void startPatching(@Nullable String allowed) {
        if (worker != null || clearing || isFinishing()) return;
        patchedPackage = null;
        installed = false;
        noProblem();
        say(getString(R.string.patcher_status_copying));
        worker = new ApkPatchWorker(this, patching).allow(allowed);
        refresh();
        showBar(-1);
        followProgress();
        scroller().announceForAccessibility(getString(R.string.patch_started));
        if (fromPhone && phone != null) worker.startInstalled(phone.pkg, phone.version, outputFolder);
        else worker.start(sourceUri, sourceName, outputFolder);
    }

    private void installPatched() {
        if (patchedApk == null || !patchedApk.isFile()) {
            patchedApk = null;
            say(getString(R.string.patcher_err_no_output));
            refresh();
            return;
        }
        noProblem();
        permission.then(this::checkAndInstall);
    }

    private void checkAndInstall() {
        // Read again: the user may have changed something since the screen opened.
        readPhone(() -> {
            InstalledInstagram.Fit fit = phone.fit(patchedCode);
            if (fit == InstalledInstagram.Fit.OK) install();
            else askToRemove(fit == InstalledInstagram.Fit.NEWER ? R.string.get_remove_newer
                    : phone.maker == InstalledInstagram.Maker.META ? R.string.patch_remove_body
                    : R.string.patch_remove_other);
        });
    }

    /** Android won't replace it, and only the user may remove it: here first, then Android asks again. */
    private void askToRemove(int why) {
        GlassDialogs.builder(this).setTitle(R.string.get_remove_title).setMessage(why)
                .setPositiveButton(R.string.get_remove, (d, w) -> {
                    waitingForRemoval = true;
                    Ui.start(this, new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + patchedPackage)));
                })
                .setNegativeButton(R.string.ui_cancel, null).show();
    }

    private void install() {
        if (patchedApk == null || installing) return;
        installing = true;
        wasPatched = phone != null && phone.patched();
        step(getString(R.string.patch_installing_now));
        refresh();
        showBar(-1);
        File source = patchedApk;
        File parts = new File(getCacheDir(), "patcher-install");
        new Thread(() -> {
            try {
                if (SessionInstaller.install(this, unpack(source, parts), this)) {
                    runOnUiThread(() -> { if (installing) step(getString(R.string.patch_confirm)); });
                }
            } catch (IOException | RuntimeException e) {
                ModuleLog.line("[patcher] could not hand the patched Instagram to Android", e);
                runOnUiThread(() -> onResult(new InstallProblem(InstallProblem.Kind.NO_SPACE, e.getMessage())));
            }
            InstagramFile.clear(parts);
        }, "ie-patch-install").start();
    }

    /** A patched bundle is installed as its parts; a single apk as it is. */
    private static List<File> unpack(File patched, File parts) throws IOException {
        if (!PatchTargetValidator.isBundleFileName(patched.getName())) return Collections.singletonList(patched);
        InstagramFile.clear(parts);
        if (!parts.isDirectory() && !parts.mkdirs()) throw new IOException("no work folder");
        List<File> out = new ArrayList<>();
        Set<String> used = new HashSet<>();
        List<String> entries = PatchInputInspector.bundleApkEntries(PatchInputInspector.entryNames(patched));
        String base = PatchInputInspector.pickBaseEntry(entries);
        for (String entry : InstagramFile.entriesFor(entries, base, android.os.Build.SUPPORTED_ABIS)) {
            File part = new File(parts, PatchInputInspector.stagedPatcherFileName(entry, entry.equals(base), used));
            PatchInputInspector.extractEntry(patched, entry, part);
            out.add(part);
        }
        return out;
    }

    @Override
    public void onProgress(int percent) {
        runOnUiThread(() -> {
            showBar(percent);
            step(getString(R.string.patch_installing, percent));
            updatePill();
        });
    }

    @Override
    public void onResult(@Nullable InstallProblem problem) {
        if (isFinishing() || isDestroyed()) return;
        installing = false;
        installed = problem == null;
        installFailed = problem != null;
        if (problem == null) {
            String done = getString(wasPatched ? R.string.patch_updated : R.string.patch_installed);
            step(done);
            showResult(done);
            afterInstall();
        } else {
            step(getString(R.string.patch_not_installed));
            problem(R.string.patch_not_installed, problem.text(this), problem.kind.next);
            showResult(getString(R.string.patch_not_installed));
        }
        readPhone(() -> {
            // Only this phone has the key it is signed with, so there is nothing to ask.
            if (installed && phone.maker == InstalledInstagram.Maker.THIS_PHONE
                    && CloneTrust.trust(this, phone.pkg)) refresh();
        });
        refresh();
    }

    /** What went wrong, and one button for what to do about it. */
    private void problem(int title, String text, InstallProblem.Next next) {
        problemRow.title(title).support(text);
        problemRow.setVisibility(View.VISIBLE);
        problemButton.setVisibility(next == InstallProblem.Next.NONE ? View.GONE : View.VISIBLE);
        switch (next) {
            case REMOVE_OLD:
                problemButton.setText(R.string.get_remove);
                problemButton.setOnClickListener(v -> askToRemove(phone != null
                        && phone.fit(patchedCode) == InstalledInstagram.Fit.NEWER ? R.string.get_remove_newer
                        : phone != null && phone.maker == InstalledInstagram.Maker.META ? R.string.patch_remove_body
                        : R.string.patch_remove_other));
                break;
            case OTHER_FILE:
                problemButton.setText(R.string.patch_next_file);
                problemButton.setOnClickListener(v -> pickFile());
                break;
            case FREE_SPACE:
                problemButton.setText(R.string.patch_next_space);
                problemButton.setOnClickListener(v -> Ui.start(this,
                        new Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
                break;
            default:
                problemButton.setText(R.string.ui_try_again);
                problemButton.setOnClickListener(v -> go());
        }
    }

    private void noProblem() {
        if (problemRow != null) problemRow.setVisibility(View.GONE);
    }

    // ------------------------------------------------------------------ saving

    private void saveCopy(@Nullable Uri to) {
        File from = patchedApk;
        if (to == null || from == null) return;
        saving = true;
        refresh();
        new Thread(() -> {
            boolean ok = false;
            try (java.io.InputStream in = new java.io.FileInputStream(from);
                 java.io.OutputStream out = getContentResolver().openOutputStream(to)) {
                if (out == null) throw new IOException("no output");
                PatchInputInspector.copyStream(in, out);
                out.flush();
                ok = true;
            } catch (IOException | RuntimeException e) {
                ModuleLog.line("[patcher] could not save a copy", e);
            }
            if (ok) {
                // Never say saved for an empty or cut copy.
                DocumentFile saved = DocumentFile.fromSingleUri(this, to);
                long size = saved == null ? -1 : saved.length();
                if (size != from.length()) {
                    ModuleLog.line("[patcher] saved copy has " + size + " of " + from.length() + " bytes");
                    ok = false;
                }
            }
            if (!ok) {
                // Leave no empty or cut file behind in the user's folder.
                try {
                    android.provider.DocumentsContract.deleteDocument(getContentResolver(), to);
                } catch (Exception ignored) { }
            }
            boolean done = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                saving = false;
                step(getString(done ? R.string.patch_saved : R.string.get_err_space));
                refresh();
            });
        }, "ie-patch-save").start();
    }

    private interface OnPassword { void use(char[] password); }

    private void askPassword(int title, int message, int shortest, OnPassword then) {
        TextInputLayout field = new TextInputLayout(this);
        field.setHint(getString(R.string.key_password));
        field.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        TextInputEditText text = new TextInputEditText(field.getContext());
        text.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        field.addView(text);
        android.widget.FrameLayout box = new android.widget.FrameLayout(this);
        int side = Ui.dp(this, 24);
        box.setPadding(side, Ui.dp(this, 8), side, 0);
        box.addView(field);
        androidx.appcompat.app.AlertDialog dialog = GlassDialogs.builder(this).setTitle(title).setMessage(message)
                .setView(box).setPositiveButton(android.R.string.ok, null)
                .setNegativeButton(R.string.ui_cancel, null).show();
        // Set here so a short password keeps the dialog open.
        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            CharSequence typed = text.getText() == null ? "" : text.getText();
            if (typed.length() < shortest) {
                field.setError(getString(R.string.key_password_short, shortest));
                return;
            }
            char[] password = new char[typed.length()];
            for (int i = 0; i < password.length; i++) password[i] = typed.charAt(i);
            dialog.dismiss();
            then.use(password);
        });
    }

    private void writeKey(@Nullable Uri to) {
        char[] password = keyPassword;
        keyPassword = null;
        if (to == null || password == null) return;
        new Thread(() -> {
            boolean ok = false;
            try (java.io.OutputStream out = getContentResolver().openOutputStream(to)) {
                PatchKey key = PatchKey.load(InstalledInstagram.keyDir(this));
                key.write(out, password);
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_BACKED_UP, key.sha256()).apply();
                ok = true;
            } catch (IOException | RuntimeException e) {
                ModuleLog.line("[patcher] could not back up the key", e);
            }
            boolean done = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                Ui.toast(this, done ? R.string.key_saved : R.string.key_failed);
                refresh();
            });
        }, "ie-key-save").start();
    }

    private void readKey(Uri from, char[] password) {
        new Thread(() -> {
            PatchKey key = null;
            try (java.io.InputStream in = getContentResolver().openInputStream(from)) {
                key = PatchKey.read(in, password);
                if (PatchKey.SHARED_SHA256.equals(key.sha256())) throw new IOException("this key is public");
            } catch (IOException | RuntimeException e) {
                ModuleLog.line("[patcher] could not read the key backup", e);
            }
            PatchKey read = key;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (read == null) {
                    Ui.toast(this, R.string.key_wrong);
                } else if (phone != null && phone.maker == InstalledInstagram.Maker.THIS_PHONE
                        && !read.sha256().equals(keySha)) {
                    GlassDialogs.builder(this).setTitle(R.string.key_replace_title).setMessage(R.string.key_replace)
                            .setPositiveButton(R.string.key_replace_ok, (d, w) -> useKey(read))
                            .setNegativeButton(R.string.ui_cancel, null).show();
                } else {
                    useKey(read);
                }
            });
        }, "ie-key-read").start();
    }

    private void useKey(PatchKey key) {
        try {
            key.save(InstalledInstagram.keyDir(this));
        } catch (IOException e) {
            ModuleLog.line("[patcher] could not keep the restored key", e);
            Ui.toast(this, R.string.key_failed);
            return;
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_BACKED_UP, key.sha256()).apply();
        Ui.toast(this, R.string.key_restored);
        // Anything patched before carries the other key.
        if (!key.sha256().equals(keySha)) forgetPatched();
        readPhone(null);
    }

    private void allow() {
        if (patchedPackage == null) return;
        step(getString(CloneTrust.trust(this, patchedPackage)
                ? R.string.patcher_trust_done : R.string.patcher_trust_failed));
        refresh();
    }

    // ------------------------------------------------------------------ view

    /** Starts the list of steps over; null empties it. */
    private void say(@Nullable String line) {
        log.clear();
        if (line != null) log.add(line);
        showSteps();
    }

    /** Adds a step, or updates the last one when only its percentage moved. */
    private void step(String line) {
        String last = log.isEmpty() ? "" : log.get(log.size() - 1);
        if (last.equals(line)) return;
        if (!last.isEmpty() && last.replaceAll("\\d+", "").equals(line.replaceAll("\\d+", ""))) {
            log.set(log.size() - 1, line);
        } else {
            log.add(line);
        }
        showSteps();
    }

    private void showSteps() {
        if (steps == null) return;
        steps.setText(log.isEmpty() ? getString(R.string.patch_idle) : String.join("\n", log));
    }

    private void showBar(int percent) {
        if (percent < 0 != bar.isIndeterminate()) {
            // The indicator refuses to change mode while it is shown.
            bar.setVisibility(View.GONE);
            bar.setIndeterminate(percent < 0);
        }
        if (percent >= 0) bar.setProgressCompat(percent, true);
        bar.setVisibility(View.VISIBLE);
        lastPercent = percent;
        updatePill();
    }

    private void refresh() {
        if (fileRow == null) return;
        // Android may have removed it to make room (it used to live in the cache): never offer a missing file.
        if (patchedApk != null && worker == null && !installing && !saving && !patchedApk.isFile()) patchedApk = null;
        boolean running = worker != null, busy = running || installing;
        fileRow.support(fromPhone && phone != null ? getString(R.string.patch_file_phone, phone.version)
                : sourceUri == null ? getString(phone != null && phone.maker == InstalledInstagram.Maker.SHARED_KEY
                ? R.string.patch_old_key : R.string.patch_file_none)
                : sourceName == null ? sourceUri.getLastPathSegment() : sourceName);
        pickButton.setText(sourceUri == null ? R.string.ui_choose : R.string.ui_change);
        pickButton.setEnabled(!busy && !clearing);
        phoneRow.setVisibility(phoneUsable && !fromPhone ? View.VISIBLE : View.GONE);
        if (phone != null) {
            phoneRow.support(getString(phone.maker == InstalledInstagram.Maker.META
                    ? R.string.patch_use_phone_meta : R.string.patch_use_phone_again, phone.version));
        }
        phoneButton.setEnabled(!busy && !clearing);
        saveRow.setVisibility(patchedApk != null && !running ? View.VISIBLE : View.GONE);
        if (patchedApk != null) {
            saveRow.support(getString(R.string.patch_save_copy_sub,
                    android.text.format.Formatter.formatShortFileSize(this, patchedApk.length())));
        }
        saveButton.setEnabled(!busy && !saving && !clearing);
        keyRow.support(keyBroken ? R.string.key_broken : keySha == null ? R.string.key_none
                : keySha.equals(getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_BACKED_UP, null))
                ? R.string.key_saved : R.string.key_not_saved);
        keyButton.setEnabled(keySha != null && !busy);
        restoreButton.setEnabled(!busy);
        keepRow.setChecked(outputFolder != null);
        keepRow.setEnabled(!busy);
        String folder = folderName();
        keepRow.support(folder == null ? getString(R.string.patch_keep_copy_sub) : getString(R.string.patch_keep_in, folder));
        cleanRow.setEnabled(!busy);
        originalRow.setEnabled(!busy);
        clearRow.support(filesSize < 0 ? null : filesSize == 0 ? getString(R.string.patch_clear_none)
                : getString(R.string.patch_clear_size, android.text.format.Formatter.formatShortFileSize(this, filesSize)));
        clearButton.setEnabled(!busy && !saving && !clearing && filesSize > 0);
        goButton.setText(running ? R.string.patch_cancel
                : installed ? R.string.home_open_instagram
                : patchedApk != null ? R.string.patch_install_again : R.string.patch_go);
        goButton.setEnabled(!installing && !saving && !clearing && (running || sourceUri != null || patchedApk != null
                || fromPhone && phone != null));
        if (!busy) bar.setVisibility(View.GONE);
        allowRow.setVisibility(!busy && patchedPackage != null && !CloneTrust.hasSharedKey(this, patchedPackage)
                && CloneTrust.installedClones(this).contains(patchedPackage)
                && !CloneTrust.isTrusted(this, patchedPackage) ? View.VISIBLE : View.GONE);
        if (busy) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        showSteps();
        updatePill();
    }

    // ------------------------------------------------------------------ clean-up

    /** Installed: removes what the user asked to remove, then says how much room it gave back. */
    private void afterInstall() {
        boolean clean = prefs().getBoolean(KEY_CLEAN, true);
        Uri original = prefs().getBoolean(KEY_DELETE_ORIGINAL, true) && !fromPhone ? sourceUri : null;
        if (!clean && original == null) {
            readFilesSize();
            return;
        }
        if (clean) patchedApk = null;
        clearing = true;
        refresh();
        android.content.Context app = getApplicationContext();
        new Thread(() -> {
            long freed = clean ? PatcherFiles.clear(app, null) : 0;
            long gone = original == null ? 0 : PatcherFiles.deleteOriginal(app, original);
            if (gone > 0) freed += gone;
            long total = freed;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                clearing = false;
                if (original != null && gone >= 0 && original.equals(sourceUri)) {
                    sourceUri = null;
                    sourceName = null;
                }
                if (original != null && gone < 0) step(getString(R.string.patch_original_kept));
                if (total > 0) {
                    String cleared = getString(R.string.patch_cleared,
                            android.text.format.Formatter.formatShortFileSize(this, total));
                    step(cleared);
                    if (pill.getVisibility() == View.VISIBLE) showResult(pill.getText() + "\n" + cleared);
                }
                readFilesSize();
            });
        }, "ie-patch-clean").start();
    }

    /** The manual button: deletes every patcher file now. */
    private void clearFiles() {
        if (worker != null || installing || saving || clearing) return;
        clearing = true;
        refresh();
        android.content.Context app = getApplicationContext();
        new Thread(() -> {
            long freed = PatcherFiles.clear(app, null);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                clearing = false;
                if (patchedApk != null && !patchedApk.isFile()) patchedApk = null;
                ps.reso.instaeclipse.utils.toast.IeToast.makeText(this, freed > 0
                        ? getString(R.string.patch_cleared, android.text.format.Formatter.formatShortFileSize(this, freed))
                        : getString(R.string.patch_clear_none), android.widget.Toast.LENGTH_LONG).show();
                readFilesSize();
            });
        }, "ie-patch-clear").start();
    }

    private void readFilesSize() {
        android.content.Context app = getApplicationContext();
        new Thread(() -> {
            long size = PatcherFiles.size(app);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                filesSize = size;
                refresh();
            });
        }, "ie-patch-size").start();
    }

    // ------------------------------------------------------------------ following the progress

    private void buildPill() {
        pill = Ui.button(this, "", true, () -> {
            pill.removeCallbacks(hidePill);
            following = worker != null || installing;
            if (!following) pill.setVisibility(View.GONE);
            scrollToProgress(true);
        });
        pill.setCornerRadius(Ui.dp(this, 24));
        pill.setElevation(Ui.dp(this, 6));
        pill.setMinHeight(Ui.dp(this, 48));
        int side = Ui.dp(this, 20);
        pill.setPadding(side, pill.getPaddingTop(), side, pill.getPaddingBottom());
        pill.setVisibility(View.GONE);
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = Ui.dp(this, 16);
        lp.leftMargin = lp.rightMargin = Ui.dp(this, 24);
        overlay().addView(pill, lp);

        int slop = android.view.ViewConfiguration.get(this).getScaledTouchSlop();
        float[] down = {Float.NaN};
        // A drag by the user ends the following; taps on buttons don't. A drag that starts on a
        // button reaches the page without its first touch, so the first move counts as the start.
        scroller().setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                down[0] = Float.NaN;
            } else if (action == android.view.MotionEvent.ACTION_DOWN || Float.isNaN(down[0])) {
                down[0] = e.getY();
            } else if (action == android.view.MotionEvent.ACTION_MOVE && Math.abs(e.getY() - down[0]) > slop) {
                following = false;
                autoY = -1;
            }
            return false;
        });
        // Any scroll we didn't start (keyboard, TalkBack, mouse) also hands the page back to the user.
        scroller().setOnScrollChangeListener((androidx.core.widget.NestedScrollView.OnScrollChangeListener)
                (v, x, y, ox, oy) -> {
                    if (autoY >= 0) {
                        boolean towards = Math.abs(autoY - y) <= Math.abs(autoY - oy);
                        if (y == autoY) autoY = -1;
                        else if (!towards) { autoY = -1; following = false; }
                    } else {
                        following = false;
                    }
                    updatePill();
                });
        progressGroup.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (following && (worker != null || installing) && b - t != ob - ot) scrollToProgress(true);
        });
    }

    /** Patch was tapped: bring the progress into view and keep it there. */
    private void followProgress() {
        following = true;
        pill.removeCallbacks(hidePill);
        pill.setVisibility(View.GONE);
        scroller().post(() -> scrollToProgress(true));
    }

    /** Shows the whole progress card, or its newest lines when it is taller than the screen. */
    private void scrollToProgress(boolean smooth) {
        androidx.core.widget.NestedScrollView scroll = scroller();
        int top = offsetIn(progressLabel(), scroll), bottom = offsetIn(progressGroup, scroll) + progressGroup.getHeight();
        int view = scroll.getHeight() - scroll.getPaddingTop() - scroll.getPaddingBottom();
        int gap = Ui.dp(this, 16);
        int most = scroll.getChildCount() == 0 ? 0 : Math.max(0, scroll.getChildAt(0).getHeight() - view);
        int y = Math.min(most, Math.max(0, Math.max(top - gap, bottom + gap - view)));
        if (y == scroll.getScrollY()) return;
        autoY = y;
        if (smooth) scroll.smoothScrollTo(0, y);
        else scroll.scrollTo(0, y);
    }

    private View progressLabel() {
        android.view.ViewGroup parent = (android.view.ViewGroup) progressGroup.getParent();
        int i = parent.indexOfChild(progressGroup);
        return i > 0 ? parent.getChildAt(i - 1) : progressGroup;
    }

    private static int offsetIn(View child, View ancestor) {
        int y = 0;
        View v = child;
        while (v != null && v != ancestor) {
            y += v.getTop();
            v = v.getParent() instanceof View p ? p : null;
        }
        return y;
    }

    /** True while some of the bar and steps are on screen. */
    private boolean progressOnScreen() {
        androidx.core.widget.NestedScrollView scroll = scroller();
        if (progressGroup.getHeight() == 0) return true;
        int top = offsetIn(progressGroup, scroll), bottom = top + Math.max(bar.getBottom(), steps.getBottom());
        int y = scroll.getScrollY(), view = scroll.getHeight() - scroll.getPaddingTop() - scroll.getPaddingBottom();
        return bottom > y && top < y + view;
    }

    private void updatePill() {
        if (pill == null) return;
        boolean busy = worker != null || installing;
        if (following) {
            pill.setVisibility(View.GONE);
            return;
        }
        if (!busy) {
            // A result stays until it times out; a progress pill goes with the work.
            if (!pillResult) pill.setVisibility(View.GONE);
            return;
        }
        if (progressOnScreen()) {
            pill.setVisibility(View.GONE);
            return;
        }
        pill.removeCallbacks(hidePill);
        pillResult = false;
        pill.setText(installing
                ? lastPercent < 0 ? getString(R.string.patch_pill_installing_wait) : getString(R.string.patch_pill_installing, lastPercent)
                : lastPercent < 0 ? getString(R.string.patch_pill_wait) : getString(R.string.patch_pill, lastPercent));
        pill.setVisibility(View.VISIBLE);
    }

    /** Finished or stopped: says so where the user is, when the progress is scrolled away. */
    private void showResult(String text) {
        if (pill == null) return;
        boolean followed = following;
        following = false;
        pill.removeCallbacks(hidePill);
        if (followed || progressOnScreen() && pill.getVisibility() != View.VISIBLE) {
            pill.setVisibility(View.GONE);
            if (followed) scroller().post(() -> scrollToProgress(true));
            return;
        }
        pillResult = true;
        pill.setText(text);
        pill.setVisibility(View.VISIBLE);
        pill.postDelayed(hidePill, PILL_RESULT_MS);
    }

    @Nullable
    private String folderName() {
        if (outputFolder == null) return null;
        try {
            DocumentFile doc = DocumentFile.fromTreeUri(this, outputFolder);
            return doc == null ? null : doc.getName();
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Nullable
    private String nameOf(Uri uri) {
        try (android.database.Cursor c = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (RuntimeException ignored) { }
        return uri.getLastPathSegment();
    }
}
