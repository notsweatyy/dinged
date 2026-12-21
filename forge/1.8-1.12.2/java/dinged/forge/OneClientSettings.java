package dinged.forge;

import dinged.Notification;
import dinged.Settings;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

final class OneClientSettings {
    private static final String API = "org.polyfrost.oneconfig.api.config.v1.";
    private static final String ID = "dinged";
    private final Class<?> tree = Class.forName(API + "Tree");
    private final Class<?> property = Class.forName(API + "Property");
    private final Class<?> node = Class.forName(API + "Node");
    private final Method metadata = node.getMethod("addMetadata", String.class, Object.class);
    private final Method simple = Class.forName(API + "Properties").getMethod("simple",
            String.class, String.class, String.class, Object.class);
    private final Object menu = tree.getMethod("tree", String.class).invoke(null, ID);
    private final Path directory;

    private OneClientSettings(Path directory) throws ReflectiveOperationException {
        this.directory = directory;
        node.getMethod("setTitle", Object.class).invoke(menu, "Dinged");
        metadata.invoke(menu, "icon_path", "/dinged.png");
        metadata.invoke(menu, "ui_only", true);
    }

    static void register(Path directory) throws ReflectiveOperationException {
        new OneClientSettings(directory).build(Settings.load(directory));
    }

    private void build(Settings settings) throws ReflectiveOperationException {
        option("help", Settings.HELP, "Info", false, null);
        Object volume = option("volume", "Volume", "Slider", settings.volume,
                (config, value) -> config.volume = ((Number) value).intValue());
        metadata.invoke(volume, "min", 0f);
        metadata.invoke(volume, "max", 100f);
        metadata.invoke(volume, "step", 1f);
        for (Notification event : Notification.values()) {
            Object toggle = option(event.key, event.label, "Switch", settings.selected(event),
                    (config, value) -> config.set(event, (Boolean) value));
            Object sound = option(event.key + "Sound", event.soundLabel, "Text", settings.sound(event),
                    (config, value) -> config.setSound(event, (String) value));
            property.getMethod("addDisplayCondition", property, boolean.class).invoke(sound, toggle, false);
        }
        Class<?> manager = Class.forName(API + "ConfigManager");
        manager.getMethod("register", tree).invoke(manager.getMethod("active").invoke(null), menu);
    }

    private Object option(String key, String label, String type, Object initial, BiConsumer<Settings, Object> update)
            throws ReflectiveOperationException {
        Object field = simple.invoke(null, key, label, null, initial);
        metadata.invoke(field, "visualizer", Class.forName(API + "Visualizer$" + type + "Visualizer"));
        if (update != null) property.getMethod("addCallback", Predicate.class).invoke(field, (Predicate<Object>) value -> {
            Settings config = Settings.load(directory);
            update.accept(config, value);
            config.save();
            return false;
        });
        tree.getMethod("put", node).invoke(menu, field);
        return field;
    }

    static void open() {
        try {
            String ui = "org.polyfrost.oneconfig.api.ui.v1.";
            Object page = Class.forName(ui + "page.OneConfigPages").getMethod("modConfig", String.class).invoke(null, ID);
            Class.forName(ui + "OneConfigUI").getMethod("open", Object.class).invoke(null, page);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
