package dinged;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

final class OrnitheSound implements Notifications.Listener {
    private final Object minecraft;
    private final Path directory;
    private final Field manager;
    private final boolean gen1;
    private final boolean early;
    private Path orb;
    private Startup startup;
    private Notification pending;

    OrnitheSound(Object minecraft, Path directory) {
        this.minecraft = minecraft;
        this.directory = directory;
        manager = Ornithe.field(minecraft, "f_52467463", "f_3843367");
        gen1 = manager != null && manager.getName().equals("f_3843367");
        early = manager != null && manager.getType().getSimpleName().equals(gen1 ? "C_1872000" : "C_03111506");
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

    void flush() {
        if (pending == null) return;
        boolean ready = true;
        try {
            if (manager != null) {
                Object engine = manager.get(minecraft);
                Field nested = Ornithe.field(engine, "f_90086216", "f_0532950");
                if (nested != null) engine = nested.get(engine);
                Field started = Ornithe.field(engine, "f_13691464", "f_4350060");
                ready = engine != null && (started == null || started.getBoolean(engine));
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            Dinged.LOG.fine("Cannot check Ornithe sound readiness");
        }
        if (startup.advance(System.nanoTime(), false, ready)) {
            play(pending);
            pending = null;
        }
    }

    private void play(Notification event) {
        Settings settings = Settings.load(directory);
        if (!settings.enabled(event)) return;
        String choice = settings.sound(event);
        Path clip = settings.findSound(choice);
        int volume = settings.volume;
        if (clip == null && manager != null) {
            try {
                Object handler = manager.get(minecraft);
                if (handler != null && playGameSound(handler, choice, settings.volume / 100f)) return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                Dinged.LOG.log(Level.FINE, "Using the built-in chime", ex);
            }
        }
        if (early && clip == null && (Settings.DEFAULT.equals(choice) || "minecraft:random.orb".equals(choice))) {
            volume = fallbackVolume(minecraft, volume);
            if (volume == 0) return;
            if (orb == null) orb = findOrb();
            clip = orb;
        }
        if (clip != null && clip.toString().toLowerCase(Locale.ROOT).endsWith(".ogg")) {
            Audio.play(clip, volume, path -> {
                try {
                    return Vorbis.open(path);
                } catch (NoClassDefFoundError missingPaulscode) {
                    return StbVorbis.open(path);
                }
            });
        } else {
            Audio.play(clip, volume);
        }
    }

    static int fallbackVolume(Object minecraft, int volume) {
        try {
            Field options = Ornithe.field(minecraft, "f_58088711", "f_9967940");
            if (options == null) return volume;
            Object settings = options.get(minecraft);
            Field sound = Ornithe.field(settings, "f_00260881", "f_4742872");
            if (sound == null) return volume;
            if (sound.getType() == boolean.class) return sound.getBoolean(settings) ? volume : 0;
            return Math.round(volume * Math.max(0f, Math.min(1f, sound.getFloat(settings))));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return volume;
        }
    }

    private Path findOrb() {
        Path game = Paths.get("").toAbsolutePath();
        Path local = LegacySound.orb(game.resolve("resources"), "newsound", "sound3", "sound");
        if (local != null) return local;
        try {
            Field assets = Ornithe.field(minecraft, "f_80731241", "f_2517439");
            if (assets != null && assets.get(minecraft) instanceof File) {
                local = assetOrb(((File) assets.get(minecraft)).toPath());
                if (local != null) return local;
            }
            String[] args = FabricLoader.getInstance().getLaunchArguments(true);
            for (int i = 0; i + 1 < args.length; i++) {
                if ("--assetsDir".equals(args[i])) {
                    local = assetOrb(Paths.get(args[i + 1]));
                    if (local != null) return local;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            Dinged.LOG.fine("Could not locate the launcher's sound assets");
        }
        return prismOrb(game);
    }

    static Path prismOrb(Path game) {
        Path instance = game.getParent();
        if (instance == null || !Files.isRegularFile(instance.resolve("instance.cfg"))) return null;
        Path instances = instance.getParent();
        if (instances == null || instances.getParent() == null || !"instances".equals(instances.getFileName().toString())) {
            return null;
        }
        return assetOrb(instances.getParent().resolve("assets"));
    }

    static Path assetOrb(Path assets) {
        Path file = LegacySound.orb(assets, "sound", "sounds", "newsound", "sound3");
        return file != null ? file : LegacySound.orb(assets.resolve("virtual/legacy"), "sound", "sounds");
    }

    private Class<?> mapped(String current, String old) throws ClassNotFoundException {
        return Class.forName("net.minecraft.unmapped.C_" + (gen1 ? old : current), false, minecraft.getClass().getClassLoader());
    }

    boolean playGameSound(Object handler, String choice, float volume) throws ReflectiveOperationException {
        Field pool = Ornithe.field(handler, "f_00841376", "f_2393180");
        if (pool != null) {
            String key = choice.contains(":") ? choice.substring(choice.indexOf(':') + 1) : "random.orb";
            Object sounds = pool.get(handler);
            Field entries = Ornithe.field(sounds, "f_95201927", "f_0583945");
            if (entries == null || !((Map<?, ?>) entries.get(sounds)).containsKey(key)) return false;
            handler.getClass().getMethod(gen1 ? "m_7271958" : "m_61706856", String.class, float.class, float.class)
                    .invoke(handler, key, volume, 1f);
            return true;
        }

        Class<?> record = mapped("70106630", "0631682");
        Class<?> id = mapped("22168528", "0561170");
        String factory = gen1 ? "m_6944555" : "m_45291123";
        Method create;
        Object value;
        try {
            create = record.getMethod(factory, id, float.class);
            value = id.getConstructor(String.class).newInstance(choice.contains(":") ? choice : "random.orb");
        } catch (NoSuchMethodException withSoundEvents) {
            Class<?> event = mapped("13152511", "7721249");
            create = record.getMethod(factory, event, float.class);
            value = choice.contains(":")
                    ? event.getConstructor(id).newInstance(id.getConstructor(String.class).newInstance(choice))
                    : mapped("44325438", "9221482").getField(gen1 ? "f_0969762" : "f_81333765").get(null);
        }
        Object sound = create.invoke(null, value, 1f);
        Field gain = Ornithe.field(sound, "f_63212442", "f_5358343");
        if (gain == null) return false;
        gain.setFloat(sound, volume);
        handler.getClass().getMethod(gen1 ? "m_3137170" : "m_76360080", mapped("53396390", "9588086"))
                .invoke(handler, sound);
        return true;
    }
}
