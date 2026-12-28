import dinged.Dinged;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

final class SoundStartup {
    static void beforeReload(Object minecraft) {
        String type = minecraft.getClass().getName();
        if (!type.equals("atn") && !type.equals("ats")) return;
        try {
            Field sound = minecraft.getClass().getDeclaredField(type.equals("atn") ? "u" : "v");
            sound.setAccessible(true);
            Object manager = sound.get(minecraft);
            if (manager != null && !awaitReady(manager, 2000)) {
                Dinged.LOG.warning("Minecraft audio still starting before ModLoader reload");
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            Dinged.LOG.fine("Could not check Minecraft sound startup");
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    static boolean awaitReady(Object manager, long timeoutMillis) throws ReflectiveOperationException, InterruptedException {
        Field ready = manager.getClass().getDeclaredField("c");
        ready.setAccessible(true);
        long start = System.nanoTime();
        while (!ready.getBoolean(manager)) {
            if (System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(timeoutMillis)) return false;
            Thread.sleep(10);
        }
        return true;
    }
}
