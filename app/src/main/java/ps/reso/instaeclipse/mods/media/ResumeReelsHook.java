package ps.reso.instaeclipse.mods.media;

import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.query.FindMethod;
import org.luckypray.dexkit.query.matchers.MethodMatcher;
import org.luckypray.dexkit.result.MethodData;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import ps.reso.instaeclipse.compat.XC_MethodHook;
import ps.reso.instaeclipse.compat.XposedBridge;
import ps.reso.instaeclipse.utils.core.DexKitCache;
import ps.reso.instaeclipse.utils.core.DexKitQueryCache;
import ps.reso.instaeclipse.utils.core.JitGuard;
import ps.reso.instaeclipse.utils.feature.FeatureFlags;
import ps.reso.instaeclipse.utils.feature.FeatureStatusTracker;
import ps.reso.instaeclipse.utils.log.ModuleLog;

/**
 * Resume Reels: a reel you watched part of starts where you left it when it is played again
 * (same media id) in this app session.
 *
 * <p>The Reels player (ClipsVideoPlayer; X.0S71 on 459, X.0T8P on 460) prepares a reel in the
 * boolean method logging "ClipsVideoPlayer.prepareVideo autoPlayEnabled=", shape
 * (?, Item, ?, ?, ?, float, int startMs, int, boolean x4); the Item (X.06Cz / X.05h8) has a
 * String getId(). Pausing goes through the player's only instance int(String reason) method
 * (Gfg / GpT), which returns the current position; the player keeps the playing Item in its only
 * field of the Item type. We remember the position on every pause and hand it in as the start
 * position the next time that reel is prepared from 0.
 *
 * <p>Install: {@code new ResumeReelsHook().install(bridge, classLoader)}; status "ResumeReels".
 */
public class ResumeReelsHook {
    private static volatile boolean loggedSave, loggedStart;

    private static final String TAG = "(InstaEclipse | ResumeReels) ";
    private static final String STATUS = "ResumeReels";
    private static final String PREPARE_LOG = "ClipsVideoPlayer.prepareVideo autoPlayEnabled=";
    private static final String CACHE_KEY = "ResumeReels_prepare";
    static final ReelResumeStore STORE = new ReelResumeStore(200);

    public void install(DexKitBridge bridge, ClassLoader cl) {
        try {
            Method prepare = DexKitCache.isCacheValid() ? DexKitCache.loadMethod(CACHE_KEY, cl) : null;
            if (prepare == null) {
                List<MethodData> found = DexKitQueryCache.findMethod(bridge, FindMethod.create().matcher(MethodMatcher.create()
                        .returnType("boolean").usingStrings(PREPARE_LOG)));
                if (found.size() != 1) {
                    FeatureStatusTracker.setMissing(STATUS, "Reels player prepare not found (" + found.size() + " matches)");
                    ModuleLog.line(TAG + "❌ expected 1 prepareVideo, found " + found.size());
                    return;
                }
                prepare = found.get(0).getMethodInstance(cl);
                DexKitCache.saveMethod(CACHE_KEY, prepare);
            }
            Class<?>[] pp = prepare.getParameterTypes();
            if (pp.length < 7 || pp[5] != float.class || pp[6] != int.class) {
                FeatureStatusTracker.setMissing(STATUS, "Reels player prepare has a new shape");
                ModuleLog.line(TAG + "❌ prepareVideo shape changed: " + prepare);
                return;
            }
            Class<?> player = prepare.getDeclaringClass();
            Class<?> itemType = pp[1];
            final Method getId = itemType.getMethod("getId");
            if (getId.getReturnType() != String.class) {
                FeatureStatusTracker.setMissing(STATUS, "reel item has no String getId()");
                return;
            }
            getId.setAccessible(true);

            Method pause = null;
            int np = 0;
            for (Method m : player.getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic() || m.getReturnType() != int.class
                        || p.length != 1 || p[0] != String.class) continue;
                pause = m;
                np++;
            }
            Field item = null;
            int nf = 0;
            for (Field f : player.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == itemType) { item = f; nf++; }
            }
            if (np != 1 || nf != 1) {
                FeatureStatusTracker.setMissing(STATUS, "Reels player pause/item not unique (pause=" + np + ", item=" + nf + ")");
                ModuleLog.line(TAG + "❌ pause/item not unique (pause=" + np + ", item=" + nf + ")");
                return;
            }
            item.setAccessible(true);
            pause.setAccessible(true);
            prepare.setAccessible(true);
            final Field itemField = item;

            XposedBridge.hookMethod(pause, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) { JitGuard.tick(param.method);
                    if (!FeatureFlags.resumeReels) return;
                    Object r = param.getResult();
                    if (!(r instanceof Integer pos)) return;
                    try {
                        Object reel = itemField.get(param.thisObject);
                        if (reel != null) {
                            STORE.save((String) getId.invoke(reel), pos);
                            if (pos >= 1000 && !loggedSave) { loggedSave = true; ModuleLog.line(TAG + "saved a reel position " + pos + " ms"); }
                        }
                    } catch (Throwable ignored) { }
                }
            });
            XposedBridge.hookMethod(prepare, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) { JitGuard.tick(param.method);
                    if (!FeatureFlags.resumeReels || !(param.args[6] instanceof Integer start) || start != 0) return;
                    Object reel = param.args[1];
                    if (reel == null) return;
                    try {
                        int pos = STORE.get((String) getId.invoke(reel));
                        if (pos > 0) {
                            param.args[6] = pos;
                            if (!loggedStart) { loggedStart = true; ModuleLog.line(TAG + "reel resumed at " + pos + " ms"); }
                        }
                    } catch (Throwable ignored) { }
                }
            });
            FeatureStatusTracker.setHooked("ResumeReels");
            ModuleLog.line(TAG + "✅ hooked " + player.getName() + "." + pause.getName() + " / " + prepare.getName());
        } catch (Throwable t) {
            FeatureStatusTracker.setBroken(STATUS, String.valueOf(t));
            ModuleLog.line(TAG + "❌ " + t);
        }
    }
}
