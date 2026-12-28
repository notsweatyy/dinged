package dinged.config;

import dinged.Dinged;
import dinged.Settings;

import java.lang.reflect.Proxy;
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
        return open(parent, false);
    }

    public static Object open(Object parent, boolean keepSoundFields) {
        Settings settings = Settings.load(Dinged.CONFIG);
        try {
            return ClothScreen.create(parent, settings, keepSoundFields);
        } catch (ClassNotFoundException ignored) {
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not build the Cloth Config screen", ex);
        }
        ConfigEditor.open(settings);
        return parent;
    }
}
