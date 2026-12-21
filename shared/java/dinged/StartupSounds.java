package dinged;

import java.lang.reflect.Field;

final class StartupSounds {
    static String enabledMod() {
        if (dingEnabled() || legacyDingEnabled()) return "Ding";
        if (modernUiEnabled("icyllis.modernui.mc.UIManager")
                || modernUiEnabled("icyllis.modernui.mc.forge.UIManager")) return "Modern UI";
        return null;
    }

    private static Class<?> find(String name) throws ClassNotFoundException {
        return Class.forName(name, false, StartupSounds.class.getClassLoader());
    }

    private static boolean dingEnabled() {
        try {
            Object config = find("me.ichun.mods.ding.common.Ding").getField("config").get(null);
            if (config == null) return false;
            Object enabled = config.getClass().getField("playOnLoad").get(config);
            if (!(enabled instanceof Boolean)) {
                enabled = enabled.getClass().getMethod("get").invoke(enabled);
            }
            return Boolean.TRUE.equals(enabled) && audible(config.getClass(), config, "volume");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static boolean legacyDingEnabled() {
        try {
            Class<?> ding = find("me.ichun.mods.ding.common.core.Ding");
            if (!ding.getField("postInit").getBoolean(null)) return false;
            int mode = ding.getField("playOn").getInt(null);
            return mode == 1 || mode == 3;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static boolean modernUiEnabled(String name) {
        try {
            Class<?> manager = find(name);
            Field enabled = manager.getDeclaredField("sDingEnabled");
            enabled.setAccessible(true);
            return enabled.getBoolean(null) && audible(manager, null, "sDingVolume");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static boolean audible(Class<?> type, Object owner, String name) throws IllegalAccessException {
        try {
            Field volume = type.getDeclaredField(name);
            volume.setAccessible(true);
            return volume.getDouble(owner) > 0;
        } catch (NoSuchFieldException fixedVolume) {
            return true;
        }
    }
}
