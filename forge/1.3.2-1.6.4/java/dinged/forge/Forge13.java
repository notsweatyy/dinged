package dinged.forge;

import cpw.mods.fml.common.ITickHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.TickType;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.registry.TickRegistry;
import dinged.Dinged;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.event.sound.SoundLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeSubscribe;

import java.util.EnumSet;
import java.util.logging.Level;

@Mod(modid = "dinged", name = "Dinged", useMetadata = true, acceptedMinecraftVersions = "[1.3.2,1.7)")
public final class Forge13 implements ITickHandler {
    private Object client;

    @Mod.Init
    public void init(FMLInitializationEvent event) {
        try {
            Object side = event.getClass().getMethod("getSide").invoke(event);
            if (!"CLIENT".equals(side.toString())) return;
            Class<?> handler = Class.forName("cpw.mods.fml.client.FMLClientHandler");
            client = handler.getMethod("getClient").invoke(handler.getMethod("instance").invoke(null));
            TickRegistry.class.getMethod("registerTickHandler", ITickHandler.class, side.getClass()).invoke(null, this, side);
            MinecraftForge.EVENT_BUS.register(this);
            if (hasTextureStitchEvent()) MinecraftForge.EVENT_BUS.register(new TextureListener());
        } catch (ReflectiveOperationException | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Could not register the Forge client tick", ex);
        }
    }

    private static boolean hasTextureStitchEvent() {
        try {
            Class.forName("net.minecraftforge.client.event.TextureStitchEvent$Post");
            return true;
        } catch (ClassNotFoundException earlier) {
            return false;
        }
    }

    public static final class TextureListener {
        @ForgeSubscribe
        public void texturesReady(TextureStitchEvent.Post event) {
            Dinged.reload();
        }
    }

    @ForgeSubscribe
    public void reload(SoundLoadEvent event) {
        Dinged.reload();
    }

    public EnumSet<TickType> ticks() {
        return EnumSet.of(TickType.CLIENT);
    }

    public String getLabel() {
        return "Dinged";
    }

    public void tickStart(EnumSet<TickType> types, Object... data) {
    }

    public void tickEnd(EnumSet<TickType> types, Object... data) {
        Dinged.tick(client);
    }
}
