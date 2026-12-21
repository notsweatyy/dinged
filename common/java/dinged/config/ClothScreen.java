package dinged.config;

import dinged.Dinged;
import dinged.Notification;
import dinged.Settings;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

final class ClothScreen {
    static Object create(Object parent, Settings config, boolean keepSoundFields) throws ReflectiveOperationException {
        Class<?> api = Class.forName("me.shedaniel.clothconfig2.api.ConfigBuilder");
        Object builder = api.getMethod("create").invoke(null);
        if (parent != null) call(builder, "setParentScreen", parent);
        Object title = text("Dinged");
        call(builder, "setTitle", title);
        Object category = call(builder, "getOrCreateCategory", title);
        Object entries = call(builder, "entryBuilder");

        Object slider = call(entries, "startIntSlider", text("Volume"), config.volume, 0, 100);
        try {
            call(slider, "setTextGetter", (Function<Integer, Object>) ClothScreen::volumeLabel);
        } catch (NoSuchMethodException ignored) {
        }
        add(category, slider, 100, volume -> config.volume = volume);
        description(entries, category, "Notifications", 0xFFFFD681);
        Set<String> sounds = config.choices(Dinged.availableSounds());
        for (Notification event : Notification.values()) {
            Object toggle = add(category, call(entries, "startBooleanToggle", text(event.label), config.selected(event)),
                    true, enabled -> config.set(event, enabled));
            Object label = text("    Sound");
            Object sound;
            try {
                sound = call(entries, "startStringDropdownMenu", label, config.sound(event));
                call(sound, "setSelections", sounds);
                call(sound, "setSuggestionMode", true);
            } catch (NoSuchMethodException ignored) {
                sound = call(entries, "startStrField", label, config.sound(event));
            }
            linkToggle(sound, toggle, keepSoundFields);
            add(category, sound, Settings.DEFAULT, name -> config.setSound(event, name));
        }
        description(entries, category, "Custom sounds", 0xFFFFD681);
        description(entries, category, Settings.HELP + " Reopen this menu to select a file, or search by sound ID.", 0xFFCCCCCC);
        call(builder, "setSavingRunnable", (Runnable) config::save);
        return buildScreen(api, builder);
    }

    static Object buildScreen(Class<?> api, Object builder) throws ReflectiveOperationException {
        Method build = api.getMethod("build");
        try {
            return MethodHandles.lookup().unreflect(build).invoke(builder);
        } catch (Throwable cause) {
            throw new InvocationTargetException(cause);
        }
    }

    private static Object volumeLabel(int value) {
        try {
            return text(value + "%");
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void linkToggle(Object sound, Object toggle, boolean keepSoundFields) throws ReflectiveOperationException {
        try {
            Class<?> requirement = Class.forName("me.shedaniel.clothconfig2.api.Requirement");
            Class<?> holder = Class.forName("me.shedaniel.clothconfig2.api.ValueHolder");
            Object enabled = requirement.getMethod("isTrue", holder).invoke(null, toggle);
            call(sound, keepSoundFields ? "setRequirement" : "setDisplayRequirement", enabled);
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
        }
    }

    private static void description(Object entries, Object category, String label, int color)
            throws ReflectiveOperationException {
        Object row = call(entries, "startTextDescription", text(label));
        try {
            call(row, "setColor", color);
        } catch (NoSuchMethodException ignored) {
        }
        call(category, "addEntry", call(row, "build"));
    }

    private static <T> Object add(Object category, Object entry, T initial, Consumer<T> save)
            throws ReflectiveOperationException {
        call(entry, "setDefaultValue", initial);
        call(entry, "setSaveConsumer", save);
        Object built = call(entry, "build");
        call(category, "addEntry", built);
        return built;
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
