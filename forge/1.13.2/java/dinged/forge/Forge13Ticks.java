package dinged.forge;

import dinged.Dinged;
import net.minecraftforge.client.event.sound.SoundLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.lang.reflect.Method;
import java.util.logging.Level;

public final class Forge13Ticks {
    private final Method instance;
    private final Forge13Menu menu = new Forge13Menu();
    private boolean reloaded;

    private Forge13Ticks(Class<?> client) throws NoSuchMethodException {
        instance = client.getMethod("func_71410_x");
    }

    static void register(Class<?> client) throws NoSuchMethodException {
        MinecraftForge.EVENT_BUS.register(new Forge13Ticks(client));
    }

    @SubscribeEvent
    public void resources(SoundLoadEvent event) {
        reloaded = true;
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        try {
            Object client = instance.invoke(null);
            Dinged.tick(client, reloaded);
            menu.tick(client);
            reloaded = false;
        } catch (ReflectiveOperationException ex) {
            MinecraftForge.EVENT_BUS.unregister(this);
            Dinged.LOG.log(Level.WARNING, "Failed to get the Minecraft client", ex);
        }
    }

}
