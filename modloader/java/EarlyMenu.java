import dinged.Dinged;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Level;

final class EarlyMenu extends Thread {
    private static volatile Object client;
    private final Thread game;

    private EarlyMenu() {
        super("Dinged menu watcher");
        setDaemon(true);
        game = Thread.currentThread();
    }

    static void startWatching() {
        new EarlyMenu().start();
    }

    static void observe(Object minecraft) {
        client = minecraft;
    }

    private Object findClient() throws ReflectiveOperationException {
        try {
            Method getter = ModLoader.class.getMethod("getMinecraftInstance");
            Object instance = getter.invoke(null);
            if (instance != null) return instance;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
        }
        Field target = Thread.class.getDeclaredField("target");
        target.setAccessible(true);
        Object task = target.get(game);
        return Class.forName("net.minecraft.client.Minecraft").isInstance(task) ? task : null;
    }

    @Override
    public void run() {
        try {
            Object found = findClient();
            if (found != null) client = found;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Dinged.LOG.log(Level.FINE, "Waiting for ModLoader's HUD callback", ex);
        }
        try {
            while (game.isAlive()) {
                if (client != null) Dinged.tick(client);
                Thread.sleep(50);
            }
        } catch (InterruptedException stopped) {
            interrupt();
        }
    }
}
