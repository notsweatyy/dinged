package dinged.fabric;

import dinged.Dinged;

import java.lang.reflect.Method;
import java.util.logging.Level;

public final class ConfigKey {
    private static Method key;
    private static int f8;
    private static boolean disabled;

    public static void pressed(Object event) {
        if (disabled) return;
        boolean intermediary = event.getClass().getName().equals("net.minecraft.class_11908");
        try {
            if (key == null) {
                key = event.getClass().getMethod(intermediary ? "comp_4795" : "key");
                f8 = intermediary ? 297 : Class.forName("com.mojang.blaze3d.platform.InputConstants")
                        .getField("KEY_F8").getInt(null);
            }
            if ((int) key.invoke(event) == f8) Dinged.openFromTitle();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            disabled = true;
            Dinged.LOG.log(Level.WARNING, "Dinged shortcut unavailable", ex);
        }
    }
}
