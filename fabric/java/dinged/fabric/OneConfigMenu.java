package dinged.fabric;

import dinged.Dinged;

import java.lang.reflect.Method;

public final class
OneConfigMenu {
    public static void register(Object context) throws ReflectiveOperationException {
        Class<?> tree = Class.forName("org.polyfrost.oneconfig.api.config.v1.Tree");
        Class<?> manager = Class.forName("org.polyfrost.oneconfig.api.config.v1.ConfigManager");
        Object card = tree.getMethod("tree", String.class).invoke(null, "dinged");
        tree.getMethod("setTitle", Object.class).invoke(card, "Dinged");
        Method metadata = tree.getMethod("addMetadata", String.class, Object.class);
        metadata.invoke(card, "icon_path", "/dinged.png");
        metadata.invoke(card, "ui_only", true);
        metadata.invoke(card, "on_click", (Runnable) Dinged::openConfig);
        Object active = manager.getMethod("active").invoke(null);
        manager.getMethod("register", tree).invoke(active, card);
    }
}
