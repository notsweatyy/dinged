package dinged;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

enum GameSounds {
    MOJANG("net.minecraft.sounds.SoundEvents", "EXPERIENCE_ORB_PICKUP",
            "net.minecraft.client.resources.sounds.SimpleSoundInstance", "forUI", "getSoundManager", "getAvailableSounds", "play"),
    FABRIC("net.minecraft.class_3417", "field_14627",
            "net.minecraft.class_1109", "method_4757", "method_1483", "method_4864", "method_4873"),
    FORGE("net.minecraft.sounds.SoundEvents", "f_11871_",
            "net.minecraft.client.resources.sounds.SimpleSoundInstance", "m_119755_", "m_91106_", "m_120354_", "m_120367_"),
    LEGACY_FORGE("net.minecraft.util.SoundEvents", "field_187604_bf",
            "net.minecraft.client.audio.SimpleSound", "func_194007_a", "func_147118_V", "func_195477_a", "func_147682_a"),
    FORGE_13("net.minecraft.init.SoundEvents", "field_187604_bf",
            "net.minecraft.client.audio.SimpleSound", "func_194007_a", "func_147118_V", "func_195477_a", "func_147682_a"),
    YARN("net.minecraft.sound.SoundEvents", "ENTITY_EXPERIENCE_ORB_PICKUP",
            "net.minecraft.client.sound.PositionedSoundInstance", "ui", "getSoundManager", "getKeys", "play");

    private final String events;
    private final String orb;
    private final String instance;
    private final String factory;
    private final String manager;
    private final String available;
    private final String play;

    GameSounds(String events, String orb, String instance, String factory, String manager, String available, String play) {
        this.events = events;
        this.orb = orb;
        this.instance = instance;
        this.factory = factory;
        this.manager = manager;
        this.available = available;
        this.play = play;
    }

    static GameSounds forClient(Object minecraft) throws ReflectiveOperationException {
        for (GameSounds mapping : values()) {
            try {
                minecraft.getClass().getMethod(mapping.manager);
                Class.forName(mapping.events).getField(mapping.orb);
                return mapping;
            } catch (NoSuchMethodException | ClassNotFoundException | NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchMethodException("No compatible sound manager");
    }

    private Collection<?> identifiers(Object manager) throws ReflectiveOperationException {
        return (Collection<?>) manager.getClass().getMethod(available).invoke(manager);
    }

    List<String> choices(Object minecraft) throws ReflectiveOperationException {
        Object manager = minecraft.getClass().getMethod(this.manager).invoke(minecraft);
        List<String> names = new ArrayList<>();
        for (Object id : identifiers(manager)) names.add(id.toString());
        return names;
    }

    void play(Object minecraft, String choice, float volume) throws ReflectiveOperationException {
        Method getter = minecraft.getClass().getMethod(manager);
        Object manager = getter.invoke(minecraft);
        Object event = Class.forName(events).getField(orb).get(null);
        if (choice.contains(":")) {
            try {
                for (Object id : identifiers(manager)) {
                    if (choice.equals(id.toString())) {
                        event = eventFor(event.getClass(), id);
                        break;
                    }
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        Object sound = create(event, volume);
        for (Method method : getter.getReturnType().getMethods()) {
            if (method.getName().equals(play) && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isInstance(sound)) {
                method.invoke(manager, sound);
                return;
            }
        }
        throw new NoSuchMethodException(play);
    }

    static Object eventFor(Class<?> eventType, Object id) throws ReflectiveOperationException {
        for (Method method : eventType.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) && method.getReturnType() == eventType
                    && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(id)) {
                return method.invoke(null, id);
            }
        }
        return eventType.getConstructor(id.getClass()).newInstance(id);
    }

    private Object create(Object event, float volume) throws ReflectiveOperationException {
        Class<?> sound = Class.forName(instance);
        try {
            return sound.getMethod(factory, event.getClass(), float.class, float.class)
                    .invoke(null, event, 1f, volume);
        } catch (NoSuchMethodException ex) {
            if (this != MOJANG) throw ex;
            Class<?> holder = Class.forName("net.minecraft.core.Holder");
            Object wrapped = holder.getMethod("direct", Object.class).invoke(null, event);
            return sound.getMethod(factory, holder, float.class, float.class)
                    .invoke(null, wrapped, 1f, volume);
        }
    }
}
