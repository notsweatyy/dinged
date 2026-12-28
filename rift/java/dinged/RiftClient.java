package dinged;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Paths;
import java.util.logging.Level;

public final class RiftClient {
    enum Version {
        MC_1_13("cfi", "cjo", "vf", "wi", "dfi", "dfm"),
        MC_1_13_1("cfs", "cjy", "vg", "wj", "dfr", "dfv"),
        MC_1_13_2("cft", "cjz", "vg", "wj", "dfs", "dfw");

        final String client, pause, reload, events, sound, soundType;

        Version(String client, String pause, String reload, String events, String sound, String soundType) {
            this.client = client;
            this.pause = pause;
            this.reload = reload;
            this.events = events;
            this.sound = sound;
            this.soundType = soundType;
        }

        static Version of(Class<?> type) {
            for (Version version : values()) {
                if (version.client.equals(type.getName())) return version;
            }
            throw new IllegalArgumentException("Unknown Rift client " + type.getName());
        }
    }

    private Version version;
    private Field screen, player, world, server;
    private Notifications notifications;
    private RiftSound sound;
    private boolean disabled;
    private volatile boolean reloaded;

    public void tick(Object minecraft) {
        if (disabled || minecraft == null) return;
        try {
            if (notifications == null) initialize(minecraft);
            boolean loading = takeReload();
            notifications.tick(loading, Notifications.blocksJoin(screen.get(minecraft), version.pause),
                    world.get(minecraft) != null, player.get(minecraft) != null, server.get(minecraft) != null);
            sound.flush(loading);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            disabled = true;
            Dinged.LOG.log(Level.WARNING, "Could not read the Rift client", ex);
        }
    }

    private void initialize(Object minecraft) throws ReflectiveOperationException {
        Class<?> type = minecraft.getClass();
        version = Version.of(type);
        screen = type.getField("m");
        world = type.getField("g");
        player = type.getField("i");
        server = type.getDeclaredField("ac");
        server.setAccessible(true);
        sound = new RiftSound(minecraft, version, Paths.get("config", "dinged"));
        notifications = new Notifications(sound);
        try {
            RiftMenu.register();
        } catch (NoClassDefFoundError missingMenu) {
            Dinged.LOG.fine("Rift Mod List config API unavailable");
        } catch (RuntimeException | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Could not register the Rift Mod List button", ex);
        }
        try {
            Object resources = type.getMethod("F").invoke(minecraft);
            watch(resources, Class.forName(version.reload));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Rift resource notifications unavailable", ex);
        }
    }

    boolean takeReload() {
        boolean result = reloaded;
        reloaded = false;
        return result;
    }

    void watch(Object manager, Class<?> listener) throws ReflectiveOperationException {
        Object proxy = Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[]{listener},
                (self, method, args) -> {
                    switch (method.getName()) {
                        case "toString": return "Dinged";
                        case "hashCode": return System.identityHashCode(self);
                        case "equals": return self == args[0];
                        case "a": reloaded = true;
                    }
                    return null;
                });
        manager.getClass().getMethod("a", listener).invoke(manager, proxy);
        reloaded = false;
    }
}
