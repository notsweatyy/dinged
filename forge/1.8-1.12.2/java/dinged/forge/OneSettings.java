package dinged.forge;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Info;
import cc.polyfrost.oneconfig.config.data.InfoType;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.annotations.Text;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import dinged.Notification;
import dinged.Settings;

import java.nio.file.Path;

public final class OneSettings extends Config {
    private static OneSettings instance;
    private final transient Path directory;
    private transient Settings previous;

    @Info(text = Settings.HELP, type = InfoType.INFO, size = 2)
    public boolean help;

    @Slider(name = "Volume", min = 0, max = 100, step = 1)
    public int volume;

    @Switch(name = "Game loaded")
    public boolean game;
    @Text(name = "Startup sound")
    public String gameSound;

    @Switch(name = "World loaded")
    public boolean world;
    @Text(name = "World sound")
    public String worldSound;

    @Switch(name = "World saved")
    public boolean saveWorld;
    @Text(name = "Save sound")
    public String saveSound;

    @Switch(name = "Resources reloaded")
    public boolean resources;
    @Text(name = "Reload sound")
    public String resourcesSound;

    private OneSettings(Path directory) {
        super(new Mod("Dinged", ModType.UTIL_QOL, "/dinged.png"), "dinged.json", true, false);
        this.directory = directory;
        load();
        initialize();
        addDependency("gameSound", "game");
        addDependency("worldSound", "world");
        addDependency("saveSound", "saveWorld");
        addDependency("resourcesSound", "resources");
    }

    static void register(Path directory) {
        if (instance == null) instance = new OneSettings(directory);
    }

    static void open() {
        instance.load();
        instance.openGui();
    }

    @Override
    public void load() {
        previous = Settings.load(directory);
        volume = previous.volume;
        game = previous.selected(Notification.GAME);
        world = previous.selected(Notification.WORLD);
        saveWorld = previous.selected(Notification.SAVE);
        resources = previous.selected(Notification.RESOURCES);
        gameSound = previous.sound(Notification.GAME);
        worldSound = previous.sound(Notification.WORLD);
        saveSound = previous.sound(Notification.SAVE);
        resourcesSound = previous.sound(Notification.RESOURCES);
    }

    @Override
    public void save() {
        if (previous == null) return;
        Settings config = Settings.load(directory);
        boolean changed = volume != previous.volume;
        if (changed) config.volume = volume;
        changed |= update(config, Notification.GAME, game, gameSound);
        changed |= update(config, Notification.WORLD, world, worldSound);
        changed |= update(config, Notification.SAVE, saveWorld, saveSound);
        changed |= update(config, Notification.RESOURCES, resources, resourcesSound);
        if (changed) {
            config.save();
            load();
        }
    }

    private boolean update(Settings config, Notification event, boolean enabled, String sound) {
        boolean toggleChanged = enabled != previous.selected(event);
        boolean soundChanged = !previous.sound(event).equals(sound);
        if (toggleChanged) config.set(event, enabled);
        if (soundChanged) config.setSound(event, sound);
        return toggleChanged || soundChanged;
    }
}
