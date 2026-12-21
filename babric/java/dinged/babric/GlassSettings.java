package dinged.babric;

import com.google.gson.Gson;
import dinged.Dinged;
import dinged.Notification;
import dinged.Settings;
import net.glasslauncher.mods.gcapi3.api.ConfigEntry;
import net.glasslauncher.mods.gcapi3.api.ConfigRoot;
import net.glasslauncher.mods.gcapi3.api.GCAPI;
import net.glasslauncher.mods.gcapi3.api.PostConfigLoadedListener;
import net.glasslauncher.mods.gcapi3.api.PreConfigSavedListener;
import net.glasslauncher.mods.gcapi3.impl.GlassYamlFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;

public final class GlassSettings implements PostConfigLoadedListener, PreConfigSavedListener {
    private static final Path DIRECTORY = Paths.get("config", "dinged");
    private static boolean ready;

    @ConfigRoot(value = "dinged", visibleName = "Dinged")
    public static final Options OPTIONS = new Options();

    public static final class Options {
        @ConfigEntry(name = "Volume", minValue = 0, maxValue = 100)
        public Integer volume = 100;

        @ConfigEntry(name = "Game loaded")
        public Boolean gameLoaded = true;
        @ConfigEntry(name = "Game sound", description = Settings.HELP)
        public String gameLoadedSound = Settings.DEFAULT;

        @ConfigEntry(name = "World loaded")
        public Boolean worldLoaded = true;
        @ConfigEntry(name = "World sound", description = Settings.HELP)
        public String worldLoadedSound = Settings.DEFAULT;

        @ConfigEntry(name = "World saved")
        public Boolean worldSaved = true;
        @ConfigEntry(name = "Save sound", description = Settings.HELP)
        public String worldSavedSound = Settings.DEFAULT;

        @ConfigEntry(name = "Resources reloaded")
        public Boolean resourcesLoaded = true;
        @ConfigEntry(name = "Reload sound", description = Settings.HELP)
        public String resourcesLoadedSound = Settings.DEFAULT;
    }

    @Override
    public void PostConfigLoaded(int index) {
        Settings settings = Settings.load(DIRECTORY);
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("volume", settings.volume);
        for (Notification event : Notification.values()) {
            values.put(event.key, settings.selected(event));
            values.put(event.key + "Sound", settings.sound(event));
        }
        try {
            GCAPI.reloadConfig("dinged:dinged", new Gson().toJson(values));
            ready = true;
        } catch (IOException | RuntimeException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not load Dinged settings into Glass Config", ex);
        }
    }

    @Override
    public void onPreConfigSaved(int index, GlassYamlFile previous, GlassYamlFile next) {
        if (!ready) return;
        Settings settings = Settings.load(DIRECTORY);
        settings.volume = OPTIONS.volume;
        settings.set(Notification.GAME, OPTIONS.gameLoaded);
        settings.setSound(Notification.GAME, OPTIONS.gameLoadedSound);
        settings.set(Notification.WORLD, OPTIONS.worldLoaded);
        settings.setSound(Notification.WORLD, OPTIONS.worldLoadedSound);
        settings.set(Notification.SAVE, OPTIONS.worldSaved);
        settings.setSound(Notification.SAVE, OPTIONS.worldSavedSound);
        settings.set(Notification.RESOURCES, OPTIONS.resourcesLoaded);
        settings.setSound(Notification.RESOURCES, OPTIONS.resourcesLoadedSound);
        settings.save();
    }
}
