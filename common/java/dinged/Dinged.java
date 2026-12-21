package dinged;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Dinged {
    public static final Logger LOG = Logger.getLogger("Dinged");
    public static final Path CONFIG = Paths.get("config", "dinged");
    private static Client client;
    private static boolean disabled;

    public static void tick(Object minecraft) {
        tick(minecraft, false);
    }

    public static void tick(Object minecraft, boolean reloaded) {
        if (disabled || minecraft == null) return;
        try {
            if (client == null) {
                Settings.load(CONFIG);
                client = new Client(minecraft);
            }
            client.tick(reloaded);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            disabled = true;
            LOG.log(Level.WARNING, "Unsupported Minecraft client! Notifications disabled.", ex);
        }
    }

    public static void openConfig() {
        try {
            if (client != null) client.openConfig();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            LOG.log(Level.WARNING, "Could not open Dinged settings", ex);
        }
    }

    public static List<String> availableSounds() {
        if (client == null) return Collections.emptyList();
        try {
            return GameSounds.forClient(client.minecraft).choices(client.minecraft);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LOG.log(Level.WARNING, "Could not list game sounds", ex);
            return Collections.emptyList();
        }
    }

    static void play(Object minecraft, Notification event) {
        Settings config = Settings.load(CONFIG);
        if (!config.enabled(event)) return;
        String choice = config.sound(event);
        Path sound = config.findSound(choice);
        if (sound == null) {
            try {
                GameSounds.forClient(minecraft).play(minecraft, choice, config.volume / 100f);
                return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LOG.log(Level.FINE, "Using the built-in chime", ex);
            }
        }
        Audio.play(sound, config.volume);
    }
}
