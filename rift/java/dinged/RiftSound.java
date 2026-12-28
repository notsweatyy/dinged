package dinged;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.Collection;
import java.util.logging.Level;

final class RiftSound implements Notifications.Listener {
    private final Object minecraft;
    private final RiftClient.Version version;
    private final Path directory;
    private Notification pending;
    private Startup startup;

    RiftSound(Object minecraft, RiftClient.Version version, Path directory) {
        this.minecraft = minecraft;
        this.version = version;
        this.directory = directory;
        Settings.load(directory);
    }

    @Override
    public void accept(Notification event) {
        if (event == Notification.GAME || event == Notification.RESOURCES) {
            if (pending == Notification.GAME) return;
            pending = event;
            startup = new Startup();
        } else {
            play(event);
        }
    }

    private Object handler() throws ReflectiveOperationException {
        return minecraft.getClass().getMethod("N").invoke(minecraft);
    }

    private boolean ready() {
        try {
            Object handler = handler();
            if (handler == null) return false;
            Field manager = handler.getClass().getDeclaredField("f");
            manager.setAccessible(true);
            Object engine = manager.get(handler);
            if (engine == null) return false;
            Field started = engine.getClass().getDeclaredField("g");
            started.setAccessible(true);
            return started.getBoolean(engine);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return true;
        }
    }

    void flush(boolean loading) {
        if (pending != null && startup.advance(System.nanoTime(), loading, ready())) {
            play(pending);
            pending = null;
        }
    }

    private void play(Notification event) {
        Settings settings = Settings.load(directory);
        if (!settings.enabled(event)) return;
        String choice = settings.sound(event);
        Path clip = settings.findSound(choice);
        if (clip == null) {
            try {
                Object handler = handler();
                Object sound = create(handler, choice, settings.volume / 100f);
                handler.getClass().getMethod("a", Class.forName(version.soundType)).invoke(handler, sound);
                return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                Dinged.LOG.log(Level.FINE, "Using the built-in chime", ex);
            }
        }
        Audio.play(clip, settings.volume);
    }

    Object create(Object handler, String choice, float volume) throws ReflectiveOperationException {
        Object event = Class.forName(version.events).getField("cv").get(null);
        if (choice.contains(":")) {
            Collection<?> keys = (Collection<?>) handler.getClass().getMethod("a").invoke(handler);
            for (Object key : keys) {
                if (choice.equals(key.toString())) {
                    event = event.getClass().getConstructor(key.getClass()).newInstance(key);
                    break;
                }
            }
        }
        return Class.forName(version.sound).getMethod("a", event.getClass(), float.class, float.class)
                .invoke(null, event, 1f, volume);
    }
}
