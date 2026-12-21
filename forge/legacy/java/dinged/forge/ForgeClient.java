package dinged.forge;

import dinged.Dinged;

import java.lang.reflect.Method;
import java.util.logging.Level;

final class ForgeClient {
    private static Method instance;
    private static boolean failed;

    static void tick() {
        if (failed) return;
        try {
            if (instance == null) instance = Class.forName("net.minecraft.client.Minecraft").getMethod("func_71410_x");
            Dinged.tick(instance.invoke(null));
        } catch (ReflectiveOperationException | LinkageError ex) {
            failed = true;
            Dinged.LOG.log(Level.WARNING, "Minecraft client unavailable", ex);
        }
    }
}
