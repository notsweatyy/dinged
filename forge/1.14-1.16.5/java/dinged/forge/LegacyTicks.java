package dinged.forge;

import dinged.Dinged;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.logging.Level;

public final class LegacyTicks {
    private final Method instance;

    private LegacyTicks(Method instance) {
        this.instance = instance;
    }

    static void register(Class<?> client) throws NoSuchMethodException {
        Method instance;
        try {
            instance = client.getMethod("func_71410_x");
        } catch (NoSuchMethodException ignored) {
            instance = client.getMethod("getInstance");
        }
        MinecraftForge.EVENT_BUS.register(new LegacyTicks(instance));
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        try {
            Dinged.tick(instance.invoke(null));
        } catch (ReflectiveOperationException ex) {
            MinecraftForge.EVENT_BUS.unregister(this);
            Dinged.LOG.log(Level.WARNING, "Failed to get the Minecraft client", ex);
        }
    }
}
