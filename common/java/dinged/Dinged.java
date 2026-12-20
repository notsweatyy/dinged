package dinged;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Dinged {
    public static final Logger LOG = Logger.getLogger("Dinged");
    public static final Path CONFIG = Paths.get("config", "dinged");
    private static Client client;
    private static boolean disabled;

    public static void tick(Object minecraft) {
        if (disabled || minecraft == null) return;
        try {
            if (client == null) {
                Settings.load(CONFIG);
                client = new Client(minecraft);
            }
            client.tick();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            disabled = true;
            LOG.log(Level.WARNING, "Unsupported Minecraft client, notifications disabled", ex);
        }
    }

    public static void openFromTitle() {
        try {
            if (client != null) client.openFromTitle();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            LOG.log(Level.WARNING, "Could not open Dinged settings", ex);
        }
    }

    static void play(Object minecraft, Notification event) {
        Settings config = Settings.load(CONFIG);
        if (!config.enabled(event)) return;
        Path sound = config.customSound();
        if (sound == null) {
            try {
                OrbSound.play(minecraft, config.volume / 100f);
                return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LOG.log(Level.FINE, "Using the built-in chime", ex);
            }
        }
        Audio.play(sound, config.volume);
    }
}
