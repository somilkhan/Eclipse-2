package ps.reso.instaeclipse.utils.core;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Removed settings are cleared from old prefs once, and nothing else is touched. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, application = android.app.Application.class)
public class DeadPrefsTest {

    private SharedPreferences prefs() {
        Context c = ApplicationProvider.getApplicationContext();
        SharedPreferences p = c.getSharedPreferences("dead_prefs_test", Context.MODE_PRIVATE);
        p.edit().clear()
                .putBoolean("externalDownloader", true)
                .putString("externalDownloaderPackage", "com.example.dl")
                .putLong("__igts_externalDownloader", 1L)
                .putLong("__ts_externalDownloaderPackage", 1L)
                .putString("com.example.ig|externalDownloaderPackage", "x")
                .putLong("com.example.ig|__igts_externalDownloader", 1L)
                .putBoolean("enablePostDownload", true)
                .putLong("__igts_enablePostDownload", 1L)
                .commit();
        return p;
    }

    @Test public void externalDownloaderIsCleared() {
        SharedPreferences p = prefs();
        assertTrue(SettingsManager.dropDeadPrefs(p));
        assertFalse(p.contains("externalDownloader"));
        assertFalse(p.contains("externalDownloaderPackage"));
        assertFalse(p.contains("__igts_externalDownloader"));
        assertFalse(p.contains("__ts_externalDownloaderPackage"));
        assertFalse(p.contains("com.example.ig|externalDownloaderPackage"));
        assertFalse(p.contains("com.example.ig|__igts_externalDownloader"));
        assertTrue(p.getBoolean("enablePostDownload", false));
        assertTrue(p.contains("__igts_enablePostDownload"));
    }

    @Test public void runsOnlyOnce() {
        SharedPreferences p = prefs();
        SettingsManager.dropDeadPrefs(p);
        p.edit().putBoolean("externalDownloader", true).commit();
        assertFalse(SettingsManager.dropDeadPrefs(p));
    }
}
