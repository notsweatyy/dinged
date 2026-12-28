package dinged;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

final class LegacySound {
    private static Object read(Object owner, String name) throws ReflectiveOperationException {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    static boolean fabricReady(Object client) {
        try {
            Object engine;
            try {
                engine = read(client, "field_3759");
            } catch (NoSuchFieldException newer) {
                Object handler = read(client, "field_7626");
                if (handler == null) return false;
                engine = read(handler, "field_8217");
            }
            return engine != null && Boolean.TRUE.equals(read(engine, "field_2265"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return true;
        }
    }

    static boolean ready(Object client) {
        try {
            Object handler = client.getClass().getMethod("func_147118_V").invoke(client);
            if (handler == null) return false;
            Object manager = read(handler, "field_147694_f");
            return manager != null && Boolean.TRUE.equals(read(manager, "field_148617_f"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return true;
        }
    }

    private static void checkStartup(Object client, Object handler, Object sound, String choice) {
        try {
            Object manager = read(handler, "field_147694_f");
            Map<?, ?> active = (Map<?, ?>) read(manager, "field_148630_i");
            if (active.containsKey(sound)) {
                Dinged.LOG.info("Startup ding accepted by Minecraft (" + choice + ")");
                return;
            }
            Object settings = client.getClass().getField("field_71474_y").get(client);
            Class<?> category;
            String getter;
            try {
                category = Class.forName("net.minecraft.client.audio.SoundCategory");
                getter = "func_151438_a";
            } catch (ClassNotFoundException newer) {
                category = Class.forName("net.minecraft.util.SoundCategory");
                getter = "func_186711_a";
            }
            Object master = category.getField("MASTER").get(null);
            Method volume = settings.getClass().getMethod(getter, category);
            float gain = (Float) volume.invoke(settings, master);
            if (gain == 0) {
                Dinged.LOG.info("Startup ding muted by Minecraft master volume");
                return;
            }
            if (getter.equals("func_151438_a")) {
                Object id = sound.getClass().getMethod("func_147650_b").invoke(sound);
                Object entry = handler.getClass().getMethod("func_147680_a", id.getClass()).invoke(handler, id);
                if (entry == null) {
                    Dinged.LOG.warning("Startup sound missing from the loaded packs: " + id);
                    return;
                }
                Object group = entry.getClass().getMethod("func_148728_d").invoke(entry);
                if ((Float) volume.invoke(settings, group) == 0) {
                    Dinged.LOG.info("Startup ding muted by Minecraft category " + group);
                    return;
                }
            }
            Dinged.LOG.warning("Startup sound was not queued (" + choice + "). Engine ready=" + ready(client)
                    + ", master=" + gain + ". Check sound categories, missing assets and mods that cancel or replace sounds.");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            Dinged.LOG.fine("Could not inspect startup sound queue");
        }
    }

    static void play(Object client, String choice, float volume, boolean startup) throws ReflectiveOperationException {
        boolean fabric = client.getClass().getName().equals("net.minecraft.class_1600");
        Method getter;
        try {
            getter = client.getClass().getMethod(fabric ? "method_6630" : "func_147118_V");
        } catch (NoSuchMethodException older) {
            playEarly(client, choice, volume);
            return;
        }
        Object handler = getter.invoke(client);
        Class<?> record = Class.forName(fabric ? "net.minecraft.class_1895" : "net.minecraft.client.audio.PositionedSoundRecord");
        Class<?> id = Class.forName(fabric ? "net.minecraft.class_1653" : "net.minecraft.util.ResourceLocation");
        Object sound;
        try {
            Class<?> event = Class.forName(fabric ? "net.minecraft.class_2926" : "net.minecraft.util.SoundEvent");
            Object value = choice.contains(":")
                    ? event.getConstructor(id).newInstance(id.getConstructor(String.class).newInstance(choice))
                    : Class.forName(fabric ? "net.minecraft.class_2927" : "net.minecraft.init.SoundEvents")
                            .getField(fabric ? "field_14022" : "field_187604_bf").get(null);
            sound = record.getMethod(fabric ? "method_12521" : "func_184371_a", event, float.class)
                    .invoke(null, value, 1f);
        } catch (ClassNotFoundException beforeSoundEvents) {
            Object value = id.getConstructor(String.class).newInstance(choice.contains(":") ? choice : "random.orb");
            sound = record.getMethod(fabric ? "method_7052" : "func_147674_a", id, float.class)
                    .invoke(null, value, 1f);
        }
        Field gain = record.getSuperclass().getDeclaredField(fabric ? "field_8136" : "field_147662_b");
        gain.setAccessible(true);
        gain.setFloat(sound, volume);
        Class<?> type = Class.forName(fabric ? "net.minecraft.class_1900" : "net.minecraft.client.audio.ISound");
        handler.getClass().getMethod(fabric ? "method_7121" : "func_147682_a", type).invoke(handler, sound);
        if (startup && !fabric) checkStartup(client, handler, sound, choice);
    }

    static int startupVolume(Object client, Field settings, int volume) {
        try {
            Object options = settings.get(client);
            if (options == null) return volume;
            String sound = settings.getName().equals("field_71474_y") ? "field_74340_b" : "b";
            float gain = options.getClass().getField(sound).getFloat(options);
            return Math.round(volume * Math.max(0f, Math.min(1f, gain)));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return volume;
        }
    }

    static Path betaDing(Path resources) {
        return orb(resources, "newsound", "sound3");
    }

    static Path orb(Path resources, String... folders) {
        for (String folder : folders) {
            Path sound = resources.resolve(folder).resolve("random/orb.ogg");
            if (Files.isRegularFile(sound)) return sound;
        }
        return null;
    }

    static void playBeta(Object client, String choice, float volume) throws ReflectiveOperationException {
        String key = choice.startsWith("minecraft:") ? choice.substring("minecraft:".length()) : choice;
        Object manager;
        try {
            manager = client.getClass().getField("sndManager").get(client);
        } catch (NoSuchFieldException babric) {
            manager = client.getClass().getField("field_2766").get(client);
            manager.getClass().getMethod("method_2009", String.class, float.class, float.class)
                    .invoke(manager, key, volume, 1f);
            return;
        }
        Class<?> category;
        try {
            category = Class.forName("net.minecraft.core.sound.SoundCategory");
        } catch (ClassNotFoundException earlier) {
            category = Class.forName("net.minecraft.core.sound.SoundType");
        }
        manager.getClass().getMethod("playSound", String.class, category, float.class, float.class)
                .invoke(manager, key, category.getField("GUI_SOUNDS").get(null), volume, 1f);
    }

    private static void playEarly(Object client, String choice, float volume) throws ReflectiveOperationException {
        for (String field : new String[]{"field_71416_A", "field_3759", "A", "B", "C", "z", "u", "v"}) {
            try {
                Object manager = client.getClass().getField(field).get(client);
                if (manager == null) continue;
                String play = field.equals("field_3759") ? "method_1710" : field.length() == 1 ? "a" : "func_77366_a";
                String key = choice.contains(":") ? choice.substring(choice.indexOf(':') + 1) : "random.orb";
                manager.getClass().getMethod(play, String.class, float.class, float.class).invoke(manager, key, volume, 1f);
                return;
            } catch (NoSuchFieldException | NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchFieldException("No sound manager");
    }
}
