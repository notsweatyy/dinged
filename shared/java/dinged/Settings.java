package dinged;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.logging.Level;

public final class Settings {
    public static final String DEFAULT = "Default";
    public static final String HELP = "Put .ogg or .wav files in config/dinged/sounds/";
    private static final String GUIDE = HELP + "\ne.g. bell.ogg, or use a sound ID such as "
            + "minecraft:block.note_block.pling, or use Default for the normal ding.\nYou can set the volume from 0 to 100, and use true or false to switch them on or off.";

    private static final String HEADER = "#" + GUIDE.replace("\n", "\n#") + "\n";
    private final Path directory;
    private final EnumSet<Notification> enabled = EnumSet.allOf(Notification.class);
    private final EnumMap<Notification, String> sounds = new EnumMap<>(Notification.class);
    public int volume = 100;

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
            String contents = new String(Files.readAllBytes(config.file()), StandardCharsets.UTF_8);
            values.load(new StringReader(contents));
            String legacy = values.getProperty("sound", DEFAULT).trim();
            if (legacy.isEmpty()) {
                if (config.findSound("ding.ogg") != null) legacy = "ding.ogg";
                else if (config.findSound("ding.wav") != null) legacy = "ding.wav";
            }
            for (Notification event : Notification.values()) {
                config.set(event, !"false".equalsIgnoreCase(values.getProperty(event.key, "").trim()));
                config.setSound(event, values.getProperty(event.key + "Sound", legacy));
            }
            int volume = Integer.parseInt(values.getProperty("volume", "100").trim());
            config.volume = Math.max(0, Math.min(100, volume));
            String normalized = contents.replace("\r\n", "\n");
            boolean alphabetical = normalized.startsWith(HEADER + "gameLoaded=")
                    && normalized.equals(format(new TreeMap<>(config.entries())));
            if (values.containsKey("sound") || alphabetical) config.save();
        } catch (IOException | IllegalArgumentException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not read all Dinged settings", ex);
        }
        return config;
    }

    public Path file() {
        return directory.resolve("dinged.properties");
    }

    public boolean enabled(Notification event) {
        return selected(event) && volume > 0;
    }

    public boolean selected(Notification event) {
        return enabled.contains(event);
    }

    public void set(Notification event, boolean value) {
        if (value) enabled.add(event);
        else enabled.remove(event);
    }

    public String sound(Notification event) {
        return sounds.containsKey(event) ? sounds.get(event) : DEFAULT;
    }

    public void setSound(Notification event, String value) {
        String name = value == null ? "" : value.trim();
        sounds.put(event, name.isEmpty() || DEFAULT.equalsIgnoreCase(name) ? DEFAULT : name);
    }

    public Set<String> choices(Collection<String> gameSounds) {
        Set<String> choices = new LinkedHashSet<>();
        choices.add(DEFAULT);
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory.resolve("sounds"))) {
            Set<String> clips = new TreeSet<>();
            for (Path path : files) {
                String name = path.getFileName().toString();
                if (findSound(name) != null) clips.add(name);
            }
            choices.addAll(clips);
        } catch (IOException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not list custom sounds", ex);
        }
        choices.addAll(new TreeSet<>(gameSounds));
        choices.addAll(sounds.values());
        return choices;
    }

    Path findSound(String value) {
        String name = value.toLowerCase(Locale.ROOT);
        if (!name.endsWith(".wav") && !name.endsWith(".ogg")) return null;
        if (name.contains("/") || name.contains("\\") || name.contains(":") || name.indexOf(0) >= 0) return null;
        try {
            Path path = directory.resolve("sounds").resolve(value);
            return Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) ? path : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private Map<String, String> entries() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("volume", Integer.toString(volume));
        for (Notification event : Notification.values()) {
            values.put(event.key, Boolean.toString(selected(event)));
            values.put(event.key + "Sound", sound(event));
        }
        return values;
    }

    private static String format(Map<String, String> values) {
        StringBuilder text = new StringBuilder(HEADER);
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String value = entry.getValue().replace("\\", "\\\\").replace("\r", "\\r").replace("\n", "\\n");
            text.append(entry.getKey()).append('=').append(value).append('\n');
        }
        return text.toString();
    }

    public void save() {
        try {
            Files.write(file(), format(entries()).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not save Dinged settings", ex);
        }
    }
}
