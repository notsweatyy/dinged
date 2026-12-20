package dinged.config;

import dinged.Notification;
import dinged.Settings;

import java.lang.reflect.Method;
import java.util.function.Consumer;

final class ClothScreen {
    static Object create(Object parent, Settings config) throws ReflectiveOperationException {
        Class<?> api = Class.forName("me.shedaniel.clothconfig2.api.ConfigBuilder");
        Object builder = api.getMethod("create").invoke(null);
        if (parent != null) call(builder, "setParentScreen", parent);
        Object title = text("Dinged");
        call(builder, "setTitle", title);
        Object category = call(builder, "getOrCreateCategory", title);
        Object entries = call(builder, "entryBuilder");

        add(category, call(entries, "startStrField", text("Sound file"), config.sound),
                "", name -> config.sound = name.trim());
        add(category, call(entries, "startIntSlider", text("Volume"), config.volume, 0, 100),
                100, volume -> config.volume = volume);
        for (Notification event : Notification.values()) {
            add(category, call(entries, "startBooleanToggle", text(event.label), config.selected(event)),
                    true, enabled -> config.set(event, enabled));
        }
        call(builder, "setSavingRunnable", (Runnable) config::save);
        return call(builder, "build");
    }

    private static <T> void add(Object category, Object entry, T initial, Consumer<T> save)
            throws ReflectiveOperationException {
        call(entry, "setDefaultValue", initial);
        call(entry, "setSaveConsumer", save);
        call(category, "addEntry", call(entry, "build"));
    }

    private static Object text(String label) throws ReflectiveOperationException {
        Class<?> type = Class.forName("me.shedaniel.clothconfig2.api.ConfigBuilder")
                .getMethod("getTitle").getReturnType();
        for (String name : new String[]{"literal", "method_43470", "m_237113_"}) {
            try {
                return type.getMethod(name, String.class).invoke(null, label);
            } catch (NoSuchMethodException ignored) {
            }
        }
        for (String name : new String[]{"net.minecraft.class_2585", "net.minecraft.network.chat.TextComponent",
                "net.minecraft.util.text.StringTextComponent", "net.minecraft.text.LiteralText"}) {
            try {
                return Class.forName(name).getConstructor(String.class).newInstance(label);
            } catch (ClassNotFoundException ignored) {
            }
        }
        throw new NoSuchMethodException("Literal text");
    }

    private static Object call(Object target, String name, Object... args) throws ReflectiveOperationException {
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
            try {
                return method.invoke(target, args);
            } catch (IllegalArgumentException ignored) {
            }
        }
        throw new NoSuchMethodException(target.getClass().getName() + "." + name);
    }
}
