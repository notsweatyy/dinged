package dinged.forge;

import dinged.Dinged;
import net.minecraft.client.gui.GuiScreen;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;

public final class ConfigMenu extends GuiScreen {
    private static final Path DIRECTORY = Paths.get("config", "dinged");
    private static Runnable open;
    private final GuiScreen parent;

    public ConfigMenu(GuiScreen parent) {
        this.parent = parent;
    }

    static void register() {
        if (open != null) return;
        try {
            if (present("org.polyfrost.forgecompat.LegacyOneConfig")) {
                OneClientSettings.register(DIRECTORY);
                open = OneClientSettings::open;
            } else if (present("cc.polyfrost.oneconfig.config.Config")) {
                OneSettings.register(DIRECTORY);
                open = OneSettings::open;
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Using Forge settings because OneConfig registration failed", ex);
        }
    }

    private static boolean present(String name) {
        try {
            Class.forName(name, false, ConfigMenu.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException missing) {
            return false;
        }
    }

    static boolean available() {
        return open != null;
    }

    @Override
    public void func_73876_c() {
        field_146297_k.func_147108_a(parent);
        try {
            open.run();
        } catch (RuntimeException | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Could not open OneConfig", ex);
            field_146297_k.func_147108_a(new SettingsScreen(parent));
        }
    }
}
