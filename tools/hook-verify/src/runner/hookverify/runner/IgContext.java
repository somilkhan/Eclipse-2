package hookverify.runner;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * The Application context handed to installs. The mockable one has no resources, so every
 * {@code getIdentifier} lookup (caption component, like button, repost icon) came out 0 offline.
 * This one answers them from the checked APK's resource table ({@code -Dhookverify.resIds}, written
 * by run.sh with aapt: "type/name hexid" per line). Everything else stays mockable.
 */
final class IgContext extends android.app.Application {
    static final String PKG = "com.instagram.android";
    private static Map<String, Integer> ids;

    private final Res res = new Res();

    static synchronized Map<String, Integer> ids() {
        if (ids != null) return ids;
        ids = new HashMap<>();
        String file = System.getProperty("hookverify.resIds", "");
        if (!file.isEmpty()) {
            try (BufferedReader r = new BufferedReader(new FileReader(file))) {
                for (String line; (line = r.readLine()) != null; ) {
                    int sp = line.lastIndexOf(' ');
                    if (sp <= 0) continue;
                    try {
                        ids.putIfAbsent(line.substring(0, sp).trim(), (int) Long.parseLong(line.substring(sp + 1).trim(), 16));
                    } catch (NumberFormatException ignored) { }
                }
            } catch (IOException e) {
                System.err.println("[hook-verify] resource ids: " + e);
            }
        }
        return ids;
    }

    @Override public android.content.res.Resources getResources() { return res; }
    @Override public String getPackageName() { return PKG; }
    @Override public android.content.Context getApplicationContext() { return this; }

    @SuppressWarnings("deprecation")
    static final class Res extends android.content.res.Resources {
        Res() { super(null, null, null); }

        @Override public int getIdentifier(String name, String defType, String defPackage) {
            if (name == null) return 0;
            String n = name;
            int colon = n.indexOf(':');
            if (colon >= 0) {
                if (!PKG.equals(n.substring(0, colon))) return 0;
                n = n.substring(colon + 1);
            } else if (defPackage != null && !defPackage.isEmpty() && !PKG.equals(defPackage)) {
                return 0;
            }
            if (n.indexOf('/') < 0) {
                if (defType == null) return 0;
                n = defType + "/" + n;
            }
            Integer id = ids().get(n);
            return id == null ? 0 : id;
        }
    }
}
