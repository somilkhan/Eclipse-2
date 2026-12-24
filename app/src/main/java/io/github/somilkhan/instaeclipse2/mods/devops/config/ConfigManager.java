package io.github.somilkhan.instaeclipse2.mods.devops.config;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import io.github.somilkhan.instaeclipse2.compat.XposedBridge;
import io.github.somilkhan.instaeclipse2.R;
import io.github.somilkhan.instaeclipse2.utils.i18n.I18n;
import io.github.somilkhan.instaeclipse2.utils.ipc.HostCommands;
import io.github.somilkhan.instaeclipse2.utils.log.ModuleLog;

public class ConfigManager {

    /** On the companion's config import: restore the defaults bundled with the module code running in Instagram. */
    public static final String EXTRA_RESTORE_DEFAULT = "restore_default";

    /** Always restores the bundled default config. */
    public static void restoreDefaultConfig(Context context, String moduleApkPath) {
        restoreDefaultConfig(context, moduleApkPath, null);
    }

    /**
     * Same, answering the companion's {@code request} (if it waits for one) instead of showing
     * this process's own message.
     */
    public static void restoreDefaultConfig(Context context, String moduleApkPath, Intent request) {
        new Thread(() -> {
            try {
                String json = readAssetFromApk(moduleApkPath, "assets/default_mc_overrides.json");
                if (json == null || json.isEmpty()) throw new IllegalStateException("no bundled default config");
                writeConfigJson(context, json);
                if (HostCommands.answerConfig(request, true)) {
                    ModuleLog.line("Eclipse 2 | ✅ Default config restored (answered the app).");
                    return;
                }
                new Handler(Looper.getMainLooper()).post(() ->
                        io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(context.getApplicationContext(),
                                I18n.t(context, R.string.ig_toast_default_config_restored), Toast.LENGTH_SHORT).show()
                );
                ModuleLog.line("Eclipse 2 | ✅ Default config restored.");
            } catch (Exception e) {
                ModuleLog.error("Eclipse 2 | ❌ Default config restore failed: " + e.getMessage());
                if (HostCommands.answerConfig(request, false)) return;
                new Handler(Looper.getMainLooper()).post(() ->
                        io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(context.getApplicationContext(),
                                I18n.t(context, R.string.ig_toast_config_import_failed), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    public static void importConfigFromJson(Context context, String json) {
        importConfigFromJson(context, json, null);
    }

    /** Same, answering the companion's {@code request} (if it waits for one) instead of a toast here. */
    public static void importConfigFromJson(Context context, String json, Intent request) {
        new Thread(() -> {
            try {
                writeConfigJson(context, json);
                if (HostCommands.answerConfig(request, true)) {
                    ModuleLog.line("Eclipse 2 | ✅ JSON imported into mc_overrides.json (answered the app)");
                    return;
                }
                new Handler(Looper.getMainLooper()).post(() -> {
                    io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(context.getApplicationContext(), I18n.t(context, R.string.ig_toast_config_imported), Toast.LENGTH_LONG).show();
                    ModuleLog.line("Eclipse 2 | ✅ JSON imported into mc_overrides.json");
                });
            } catch (Exception e) {
                ModuleLog.error("Eclipse 2 | ❌ Import failed: " + e.getMessage());
                if (HostCommands.answerConfig(request, false)) return;
                new Handler(Looper.getMainLooper()).post(() ->
                        io.github.somilkhan.instaeclipse2.utils.toast.IeToast.makeText(context.getApplicationContext(), I18n.t(context, R.string.ig_toast_config_import_failed), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    /** Reads an asset entry from the module APK (accessed as a zip). */
    private static String readAssetFromApk(String apkPath, String assetEntry) throws Exception {
        try (ZipFile zip = new ZipFile(apkPath)) {
            ZipEntry entry = zip.getEntry(assetEntry);
            if (entry == null) return null;
            try (InputStream is = zip.getInputStream(entry);
                 Scanner sc = new Scanner(is, StandardCharsets.UTF_8.name()).useDelimiter("\\A")) {
                return sc.hasNext() ? sc.next() : null;
            }
        }
    }

    /** Validates and writes JSON to Instagram's mc_overrides.json file. */
    private static void writeConfigJson(Context context, String json) throws Exception {
        if (json == null || json.isEmpty()) throw new IllegalArgumentException("Empty JSON");
        // Parse for real: a truncated/garbled file must never replace Instagram's overrides.
        new org.json.JSONObject(json);

        File dest = new File(context.getFilesDir(), "mobileconfig/mc_overrides.json");
        File parent = dest.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        // Temp file + rename, so a crash mid-write can't leave a half file behind.
        io.github.somilkhan.instaeclipse2.utils.core.AtomicFiles.write(dest, json);
    }
}
