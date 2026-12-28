import dinged.Dinged;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

final class EarlyMenu extends Thread {
    private static volatile EarlyMenu watcher;
    private volatile Object client;
    private volatile Thread game;

    private EarlyMenu(Object minecraft) {
        super("Dinged menu watcher");
        setDaemon(true);
        if (minecraft != null) {
            game = Thread.currentThread();
            client = minecraft;
        }
    }

    static boolean needsWatcher(Class<?> baseMod) {
        for (Method method : baseMod.getDeclaredMethods()) {
            if (!method.getName().equals("onTickInGUI")) continue;
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 3) continue;
            String screen = parameters[2].getName();
            return screen.equals("apn") || screen.equals("asw") || screen.equals("aue")
                    || screen.equals("avv") || screen.equals("awb");
        }
        return false;
    }

    static synchronized void startWatching() {
        if (watcher != null) return;
        Object minecraft = null;
        try {
            minecraft = ModLoader.class.getMethod("getMinecraftInstance").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
        }
        if (minecraft != null) SoundStartup.beforeReload(minecraft);
        watcher = new EarlyMenu(minecraft);
        watcher.start();
    }

    static void observe(Object minecraft) {
        EarlyMenu current = watcher;
        if (current != null && current.client == null && minecraft != null) {
            current.game = Thread.currentThread();
            current.client = minecraft;
        }
    }

    static Thread findGameThread(Field target, Class<?> type) throws IllegalAccessException {
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (thread.isAlive() && type.isInstance(target.get(thread))) return thread;
        }
        return null;
    }

    private void awaitClient() throws InterruptedException {
        if (client != null) return;
        long start = System.nanoTime();
        try {
            Field target = Thread.class.getDeclaredField("target");
            target.setAccessible(true);
            Class<?> type = Class.forName("net.minecraft.client.Minecraft", false, getClass().getClassLoader());
            while (client == null && System.nanoTime() - start < TimeUnit.SECONDS.toNanos(60)) {
                Thread thread = findGameThread(target, type);
                if (thread != null) {
                    game = thread;
                    client = target.get(thread);
                }
                if (client == null) Thread.sleep(100);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            while (client == null && System.nanoTime() - start < TimeUnit.SECONDS.toNanos(60)) Thread.sleep(100);
        }
    }

    @Override
    public void run() {
        try {
            awaitClient();
            if (client == null) {
                Dinged.LOG.warning("Could not find the ModLoader client. Use Java 8 and check the jar mod installation.");
                return;
            }
            while (game.isAlive()) {
                Dinged.tick(client);
                Thread.sleep(50);
            }
        } catch (InterruptedException stopped) {
            interrupt();
        }
    }
}
