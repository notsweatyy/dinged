package dinged;

import java.lang.reflect.Method;

enum OrbSound {
    MOJANG("net.minecraft.sounds.SoundEvents", "EXPERIENCE_ORB_PICKUP",
            "net.minecraft.client.resources.sounds.SimpleSoundInstance", "forUI", "getSoundManager", "play"),
    FABRIC("net.minecraft.class_3417", "field_14627",
            "net.minecraft.class_1109", "method_4757", "method_1483", "method_4873"),
    FORGE("net.minecraft.sounds.SoundEvents", "f_11871_",
            "net.minecraft.client.resources.sounds.SimpleSoundInstance", "m_119755_", "m_91106_", "m_120367_"),
    LEGACY_FORGE("net.minecraft.util.SoundEvents", "field_187604_bf",
            "net.minecraft.client.audio.SimpleSound", "func_194007_a", "func_147118_V", "func_147682_a"),
    YARN("net.minecraft.sound.SoundEvents", "ENTITY_EXPERIENCE_ORB_PICKUP",
            "net.minecraft.client.sound.PositionedSoundInstance", "ui", "getSoundManager", "play");

    private final String events;
    private final String orb;
    private final String instance;
    private final String factory;
    private final String manager;
    private final String play;

    OrbSound(String events, String orb, String instance, String factory, String manager, String play) {
        this.events = events;
        this.orb = orb;
        this.instance = instance;
        this.factory = factory;
        this.manager = manager;
        this.play = play;
    }

    static void play(Object minecraft, float volume) throws ReflectiveOperationException {
        for (OrbSound mapping : values()) {
            try {
                Method getter = minecraft.getClass().getMethod(mapping.manager);
                Object manager = getter.invoke(minecraft);
                Object sound = mapping.create(volume);
                for (Method method : getter.getReturnType().getMethods()) {
                    if (method.getName().equals(mapping.play) && method.getParameterCount() == 1
                            && method.getParameterTypes()[0].isInstance(sound)) {
                        method.invoke(manager, sound);
                        return;
                    }
                }
            } catch (NoSuchMethodException | ClassNotFoundException | NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchMethodException("No compatible sound manager");
    }

    private Object create(float volume) throws ReflectiveOperationException {
        Object event = Class.forName(events).getField(orb).get(null);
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
