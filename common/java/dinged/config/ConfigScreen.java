package dinged.config;

import dinged.Dinged;
import dinged.Settings;

import java.awt.Desktop;
import java.io.File;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.logging.Level;

public final class ConfigScreen {
    public static <T> T factory(Class<T> type) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "equals": return proxy == args[0];
                        case "hashCode": return System.identityHashCode(proxy);
                        case "toString": return "Dinged config";
                        default: return open(args[args.length - 1]);
                    }
                }));
    }

    public static Object open(Object parent) {
        Settings settings = Settings.load(Dinged.CONFIG);
        try {
            return ClothScreen.create(parent, settings);
        } catch (ClassNotFoundException ignored) {
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not build the Cloth Config screen", ex);
        }
        File file = settings.file().toFile().getAbsoluteFile();
        try {
            if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) {
                new ProcessBuilder("notepad.exe", file.toString()).start();
            } else {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.EDIT)) desktop.edit(file);
                else desktop.open(file);
            }
        } catch (Exception | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Open settings at " + file, ex);
        }
        return parent;
    }
}
