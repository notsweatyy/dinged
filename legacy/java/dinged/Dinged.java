package dinged;

import dinged.config.ConfigEditor;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Dinged implements Notifications.Listener {
    public static final Logger LOG = Logger.getLogger("Dinged");
    private static final Path CONFIG = Paths.get("config", "dinged");
    private static Dinged client;
    private static boolean disabled;
    private static volatile boolean reloaded;

    private final Notifications notifications = new Notifications(this);
    private final boolean legacyFabric;
    private final boolean beta;
    private final boolean waitForEngine;
    private Startup startup;
    private Notification pending;
    private final Object minecraft;
    private final Path directory;
    private final Field screen;
    private final Field world;
    private final Field player;
    private final Field server;
    private final Field earlySettings;
    private final EarlyReload earlyReload;
    private final Method remote;

    Dinged(Object minecraft, Path directory) throws ReflectiveOperationException {
        this.minecraft = minecraft;
        this.directory = directory;
        Field gui = field("field_71462_r", "field_3816", "field_2816", "currentScreen");
        String type = minecraft.getClass().getName();
        if (gui == null && (type.equals("atn") || type.equals("ats"))) {
            boolean first = type.equals("atn");
            earlySettings = field(first ? "t" : "u");
            screen = field(first ? "m" : "n");
            world = field(first ? "e" : "f");
            player = field(first ? "g" : "h");
            server = field(first ? "Y" : "Z");
        } else if (gui == null && applet("B")) {
            earlySettings = field("A");
            screen = field("s");
            world = field("f");
            player = field("h");
            server = null;
        } else if (gui == null && (clientField("P") || clientField("R"))) {
            boolean before15 = applet("z");
            earlySettings = field(before15 ? "y" : "z");
            screen = field(before15 ? "r" : "s");
            world = field("e");
            player = field("g");
            server = field(before15 ? "Z" : "ab");
        } else if (gui == null && (applet("y") || applet("z") || applet("A"))) {
            boolean later = applet("A");
            earlySettings = field(later ? "z" : applet("y") ? "x" : "y");
            screen = field(later ? "r" : clientField("a") ? "q" : "p");
            world = field(later ? "f" : "e");
            player = field(later ? "h" : "g");
            server = null;
        } else {
            earlySettings = field("field_71416_A") != null ? field("field_71474_y") : null;
            screen = gui;
            world = field("field_71441_e", "field_3803", "field_2804", "theWorld", "world", "currentWorld");
            player = field("field_71439_g", "field_10310", "field_3805", "field_2806", "thePlayer", "player");
            server = field("field_71437_Z", "field_3784", "theIntegratedServer", "integratedServer");
        }
        earlyReload = gui == null && earlySettings != null ? EarlyReload.create(earlySettings) : null;
        if (screen == null || world == null || player == null) throw new NoSuchFieldException("Unknown Minecraft fields");
        remote = server == null ? remoteCheck() : null;
        legacyFabric = screen.getName().equals("field_3816");
        beta = screen.getName().equals("field_2816") || screen.getName().equals("currentScreen");
        waitForEngine = screen.getName().equals("field_71462_r") && earlySettings == null;
        Settings.load(directory);
    }

    private boolean applet(String name) {
        Field candidate = field(name);
        return candidate != null && candidate.getType().getName().equals("net.minecraft.client.MinecraftApplet");
    }

    private boolean clientField(String name) {
        for (Class<?> type = minecraft.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("net.minecraft.client.Minecraft")) continue;
            try {
                return type.getDeclaredField(name).getType() == type;
            } catch (NoSuchFieldException ignored) {
                return false;
            }
        }
        return false;
    }

    private Method remoteCheck() {
        String check = "p".equals(screen.getName()) ? "j" : "q".equals(screen.getName()) ? "k" : "l";
        for (String name : new String[]{"method_2138", "isWorldRemote", "isMultiplayerWorld", check}) {
            try {
                return minecraft.getClass().getMethod(name);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private Field field(String... names) {
        for (Class<?> type = minecraft.getClass(); type != null; type = type.getSuperclass()) {
            for (String name : names) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                }
            }
        }
        return null;
    }

    public static void disable() {
        disabled = true;
    }

    public static void reload() {
        if (!disabled && client != null) reloaded = true;
    }

    public static void tick(Object minecraft) {
        if (disabled || minecraft == null) return;
        try {
            if (client == null) client = new Dinged(minecraft, CONFIG);
            boolean reload = reloaded;
            reloaded = false;
            client.update(reload);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            disabled = true;
            LOG.log(Level.WARNING, "Dinged could not read this client", ex);
        }
    }

    void update(boolean reload) throws ReflectiveOperationException {
        Object current = screen.get(minecraft);
        boolean inWorld = world.get(minecraft) != null;
        if (earlyReload != null) reload |= earlyReload.poll(earlySettings.get(minecraft), inWorld && current == null);
        boolean local = server != null ? server.get(minecraft) != null
                : inWorld && remote != null && Boolean.FALSE.equals(remote.invoke(minecraft));
        String pause = legacyFabric ? "net.minecraft.class_385" : beta ? "net.minecraft.class_525" : null;
        notifications.tick(reload, Notifications.blocksJoin(current, pause), inWorld, player.get(minecraft) != null, local);
        if (pending != null) {
            boolean ready = legacyFabric ? LegacySound.fabricReady(minecraft) : LegacySound.ready(minecraft);
            if (startup.advance(System.nanoTime(), reload, ready)) {
                Notification event = pending;
                pending = null;
                if (!ready) LOG.warning("Sound engine still unavailable after 8 seconds");
                if (event == Notification.GAME && startup.reloads() > 0) {
                    LOG.info("Waited for " + startup.reloads() + " startup sound reload(s)");
                }
                play(event, false);
            }
        }
    }

    public static void openConfig() {
        if (disabled) return;
        ConfigEditor.open(Settings.load(CONFIG));
    }

    @Override
    public void accept(Notification event) {
        if (pending != null && event == Notification.RESOURCES) return;
        if (waitForEngine && (event == Notification.GAME || event == Notification.RESOURCES)) {
            waitForSound(event);
            return;
        }
        play(event, legacyFabric && (event == Notification.GAME || event == Notification.RESOURCES));
    }

    private void waitForSound(Notification event) {
        startup = new Startup();
        pending = event;
    }

    private void play(Notification event, boolean canWait) {
        Settings config = Settings.load(directory);
        if (!config.enabled(event)) {
            if (event == Notification.GAME) LOG.info("Startup ding disabled or Dinged volume is zero");
            return;
        }
        String choice = config.sound(event);
        Path clip = config.findSound(choice);
        int volume = config.volume;
        if ((event == Notification.GAME || event == Notification.RESOURCES || earlyReload != null) && earlySettings != null
                && (Settings.DEFAULT.equals(choice) || "minecraft:random.orb".equals(choice))) {
            volume = LegacySound.startupVolume(minecraft, earlySettings, volume);
            if (volume == 0) {
                LOG.info("Ding muted by Minecraft sound volume");
                return;
            }
            clip = startupOrb();
            if (clip == null) LOG.info("Orb sound unavailable, using the built-in chime");
        } else if (beta && !choice.contains(":")) {
            if (clip == null) clip = LegacySound.betaDing(Paths.get("resources"));
        } else if (clip == null) {
            if (canWait && !LegacySound.fabricReady(minecraft)) {
                waitForSound(event);
                return;
            }
            try {
                float gain = volume / 100f;
                if (beta) LegacySound.playBeta(minecraft, choice, gain);
                else LegacySound.play(minecraft, choice, gain, event == Notification.GAME);
                return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LOG.log(event == Notification.GAME ? Level.INFO : Level.FINE, "Using the built-in chime", ex);
            }
        }
        if (event == Notification.GAME && clip != null) LOG.info("Startup sound file: " + clip.getFileName());
        Audio.play(clip, volume);
    }

    Path startupOrb() {
        String type = minecraft.getClass().getName();
        Field assets = field(type.equals("atn") ? "Z" : type.equals("ats") ? "aa" : "field_110446_Y");
        if (assets != null) {
            try {
                Object path = assets.get(minecraft);
                if (path instanceof File) return LegacySound.orb(((File) path).toPath(), "sound", "sounds");
            } catch (IllegalAccessException ignored) {
            }
        }
        return LegacySound.orb(Paths.get("resources"), "newsound", "sound3", "sound");
    }
}
