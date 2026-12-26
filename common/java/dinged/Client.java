package dinged;

import dinged.config.ConfigScreen;

import java.lang.reflect.Field;

final class Client {
    final Object minecraft;
    private final Object gui;
    private final Field world;
    private final Field player;
    private final Field server;
    private final Field screen;
    private final Field overlay;
    private final Notifications notifications;

    Client(Object minecraft) throws ReflectiveOperationException {
        this.minecraft = minecraft;
        Class<?> type = minecraft.getClass();
        world = field(type, "level", "world", "field_1687", "f_91073_", "field_71441_e");
        player = field(type, "player", "field_1724", "f_91074_", "field_71439_g");
        server = field(type, "singleplayerServer", "server", "integratedServer", "field_1766", "f_91007_", "field_71437_Z");
        gui = gui(minecraft);
        screen = field(gui.getClass(), "screen", "currentScreen", "field_1755", "f_91080_", "field_71462_r");
        overlay = optionalField(gui.getClass(), "overlay", "loadingGui", "field_18175", "f_91081_", "field_213279_p");
        notifications = new Notifications(event -> Dinged.play(minecraft, event));
    }

    void tick(boolean reloaded) throws IllegalAccessException {
        Object current = overlay == null ? null : overlay.get(gui);
        if (current != null && !isReload(current.getClass())) return;
        boolean blocked = Notifications.blocksJoin(screen.get(gui), "net.minecraft.class_433");
        notifications.tick(reloaded || current != null, blocked, world.get(minecraft) != null,
                player.get(minecraft) != null, server.get(minecraft) != null);
    }

    void openConfig() throws ReflectiveOperationException {
        Object parent = screen.get(gui);
        Object config = ConfigScreen.open(parent, true);
        if (config == parent) return;
        String setter = screen.getType().getName().equals("net.minecraft.class_437") ? "method_1507" : "setScreen";
        gui.getClass().getMethod(setter, screen.getType()).invoke(gui, config);
    }

    private static boolean isReload(Class<?> type) {
        while (type != null) {
            switch (type.getSimpleName()) {
                case "LoadingOverlay":
                case "SplashScreen":
                case "SplashOverlay":
                case "class_425":
                case "ResourceLoadProgressGui":
                    return true;
            }
            type = type.getSuperclass();
        }
        return false;
    }

    private static Object gui(Object minecraft) throws ReflectiveOperationException {
        try {
            Object gui = minecraft.getClass().getField("gui").get(minecraft);
            gui.getClass().getDeclaredField("overlay");
            return gui;
        } catch (NoSuchFieldException ignored) {
            return minecraft;
        }
    }

    private static Field field(Class<?> type, String... names) throws NoSuchFieldException {
        Field field = optionalField(type, names);
        if (field == null) throw new NoSuchFieldException(type.getName() + "." + names[0]);
        return field;
    }

    private static Field optionalField(Class<?> type, String... names) {
        for (String name : names) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
