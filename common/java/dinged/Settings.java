package dinged;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Properties;
import java.util.logging.Level;

public final class Settings {
    private final Path directory;
    private final EnumSet<Notification> enabled = EnumSet.allOf(Notification.class);
    public int volume = 100;
    public String sound = "";

    private Settings(Path directory) {
        this.directory = directory;
    }

    public static Settings load(Path directory) {
        Settings config = new Settings(directory);
        try {
            Files.createDirectories(directory.resolve("sounds"));
            if (Files.notExists(config.file())) {
                config.save();
                return config;
            }
            Properties values = new Properties();
            try (Reader reader = Files.newBufferedReader(config.file(), StandardCharsets.UTF_8)) {
                values.load(reader);
            }
            for (Notification event : Notification.values()) {
                config.set(event, !"false".equalsIgnoreCase(values.getProperty(event.key, "").trim()));
            }
            config.sound = values.getProperty("sound", "").trim();
            int volume = Integer.parseInt(values.getProperty("volume", "100").trim());
            config.volume = Math.max(0, Math.min(100, volume));
        } catch (IOException | IllegalArgumentException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not read all Dinged settings", ex);
        }
        return config;
    }

    public Path file() {
        return directory.resolve("dinged.properties");
    }

    public boolean enabled(Notification event) {
        return enabled.contains(event) && volume > 0;
    }

    public boolean selected(Notification event) {
        return enabled.contains(event);
    }

    public void set(Notification event, boolean value) {
        if (value) enabled.add(event);
        else enabled.remove(event);
    }

    Path customSound() {
        if (sound.isEmpty()) {
            Path ogg = findSound("ding.ogg");
            return ogg != null ? ogg : findSound("ding.wav");
        }
        return findSound(sound);
    }

    private Path findSound(String sound) {
        String name = sound.toLowerCase(Locale.ROOT);
        if (!name.endsWith(".wav") && !name.endsWith(".ogg")) return null;
        if (name.contains("/") || name.contains("\\") || name.contains(":") || name.indexOf(0) >= 0) return null;
        Path folder = directory.resolve("sounds");
        try {
            Path path = folder.resolve(sound);
            return Files.isRegularFile(path) && !Files.isSymbolicLink(path) ? path : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public void save() {
        Properties values = new Properties();
        values.setProperty("sound", sound);
        values.setProperty("volume", Integer.toString(volume));
        for (Notification event : Notification.values()) {
            values.setProperty(event.key, Boolean.toString(selected(event)));
        }
        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            values.store(writer, null);
        } catch (IOException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not save Dinged settings", ex);
        }
    }
}
