package dinged;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.util.logging.Level;

public final class Ornithe {
    private static volatile Ornithe client;
    private static OrnitheSound sound;
    private static boolean disabled;
    private final Object minecraft;
    private final Notifications notifications;
    private final Field screen, world, player, server, network, overlay;
    private final Method multiplayer;
    private final boolean texturePacks;
    private volatile boolean reloaded;
    private boolean firstFrame = true;
    private boolean initialWorld;

    Ornithe(Object minecraft, Notifications.Listener listener) throws ReflectiveOperationException {
        this.minecraft = minecraft;
        screen = field(minecraft, "f_70816363", "f_0723335", "screen");
        world = field(minecraft, "f_26407825", "f_4601986", "f_5854988", "level");
        player = field(minecraft, "f_28396371", "f_7663840", "f_6058446", "player");
        if (world == null || player == null) throw new NoSuchFieldException("Missing Calamus world or player");
        server = field(minecraft, "f_54883745", "f_0964723");
        network = field(minecraft, "f_83604728");
        overlay = field(minecraft, "f_28635024", "f_7584812");
        multiplayer = method(minecraft, "m_38583715", "m_2812472");
        texturePacks = method(minecraft, "m_16950819", "m_5411275") == null;
        notifications = new Notifications(event -> {
            if (event != Notification.WORLD || !initialWorld) listener.accept(event);
        });
    }

    static Field field(Object owner, String... names) {
        if (owner == null) return null;
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (String name : names) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                }
            }
        }
        return null;
    }

    private static Method method(Object owner, String... names) {
        for (String name : names) {
            try {
                return owner.getClass().getMethod(name);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    public static void tick(Object minecraft) {
        if (disabled) return;
        try {
            if (client == null) {
                sound = new OrnitheSound(minecraft, Paths.get("config", "dinged"));
                client = new Ornithe(minecraft, sound);
            }
            client.update();
            sound.flush();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            disabled = true;
            Dinged.LOG.log(Level.WARNING, "Cannot read Ornithe client", ex);
        }
    }

    public static void reload(boolean textures) {
        if (client != null && (!textures || client.texturePacks)) client.reloaded = true;
    }

    void update() throws ReflectiveOperationException {
        boolean loading = reloaded || overlay != null && overlay.get(minecraft) != null;
        reloaded = false;
        Object current = screen == null ? null : screen.get(minecraft);
        boolean menu = current != null;
        boolean inWorld = world.get(minecraft) != null;
        boolean playing = player.get(minecraft) != null;
        if (firstFrame && !loading && (menu || inWorld)) {
            initialWorld = inWorld && !menu;
            firstFrame = false;
        }
        if (!inWorld) initialWorld = false;
        boolean local = server != null ? server.get(minecraft) != null
                : inWorld && (network == null || network.get(minecraft) == null)
                && (multiplayer == null || !Boolean.TRUE.equals(multiplayer.invoke(minecraft)));
        String pause = screen != null && screen.getName().equals("f_0723335")
                ? "net.minecraft.unmapped.C_7077203" : "net.minecraft.unmapped.C_55401126";
        notifications.tick(loading, Notifications.blocksJoin(current, pause), inWorld, playing, local);
    }
}
