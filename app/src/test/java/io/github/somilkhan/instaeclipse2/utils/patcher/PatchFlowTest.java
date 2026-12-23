package io.github.somilkhan.instaeclipse2.utils.patcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Events that end a step wait for the next screen when none is open. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PatchFlowTest {
    @After public void reset() {
        PatchFlow f = PatchFlow.get(ApplicationProvider.getApplicationContext());
        f.worker = null;
        f.installing = false;
        PatchFlow.end();
    }

    private static final class Seen implements PatchFlow.Screen {
        final List<String> events = new ArrayList<>();
        @Override public void changed() { events.add("changed"); }
        @Override public void onProgress(int percent) { events.add("install " + percent); }
        @Override public void onResult(@Nullable InstallProblem problem) { events.add("result " + (problem == null)); }
        @Override public void onProgress(int statusRes, float fraction) { events.add("progress"); }
        @Override public void onSuccess(File apk, String pkg, String v, long code, @Nullable PatchedCopy.Result copy) { events.add("success " + v); }
        @Override public void onFailure(int statusRes, String detail) { events.add("failure"); }
        @Override public void onCancelled() { events.add("cancelled"); }
        @Override public void onMod(String packageName, String signer) { events.add("mod"); }
    }

    @Test public void endingEventsWaitForTheNextScreen() {
        PatchFlow f = PatchFlow.get(ApplicationProvider.getApplicationContext());
        Seen first = new Seen();
        f.attach(first);
        f.detach(first);
        f.onSuccess(new File("x.apks"), "com.instagram.android", "460", 1, null);
        f.onResult(null);
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(first.events.isEmpty());
        assertEquals("460", f.patchedVersion);
        assertNull(f.worker);
        Seen next = new Seen();
        f.attach(next);
        assertEquals(List.of("success 460", "result true"), next.events);
    }

    @Test public void busyFlowIsKept() {
        PatchFlow f = PatchFlow.get(ApplicationProvider.getApplicationContext());
        f.installing = true;
        PatchFlow.end();
        assertTrue(f == PatchFlow.get(ApplicationProvider.getApplicationContext()));
        f.installing = false;
        PatchFlow.end();
        assertTrue(f != PatchFlow.get(ApplicationProvider.getApplicationContext()));
    }
}
