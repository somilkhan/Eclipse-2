package hookverify;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Instagram's static initialisers never run offline (every body is a stub), so a class's own
 * singleton ({@code static final X INSTANCE}, set in {@code <clinit>} on the phone) stays null.
 * Hooks that read such a singleton (bio links' "no links" state) then fail only here. The
 * synthesised {@code <clinit>} calls {@link #init}, which puts an instance (no constructor run)
 * into every static field whose type is the class itself.
 */
public final class SingletonSupport {
    private static final sun.misc.Unsafe U;
    static {
        try {
            Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            U = (sun.misc.Unsafe) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private SingletonSupport() {}

    @SuppressWarnings("deprecation")
    public static void init(Class<?> c) {
        if (c.isInterface() || Modifier.isAbstract(c.getModifiers())) return;
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) || f.getType() != c) continue;
            try {
                U.putObject(U.staticFieldBase(f), U.staticFieldOffset(f), U.allocateInstance(c));
            } catch (Throwable t) {
                System.err.println("[hook-verify] singleton " + c.getName() + "." + f.getName() + ": " + t);
            }
        }
    }
}
