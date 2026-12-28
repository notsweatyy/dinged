package dinged.forge;

import dinged.Dinged;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.event.sound.SoundLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = "dinged", name = "Dinged", useMetadata = true, acceptedMinecraftVersions = "[1.8,1.13)",
        acceptableRemoteVersions = "*", clientSideOnly = true, dependencies = "after:oneconfig",
        guiFactory = "dinged.forge.GuiFactory")
public final class Forge18 {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (!event.getSide().isClient()) return;
        FMLCommonHandler.instance().bus().register(this);
        if (FMLCommonHandler.instance().bus() != MinecraftForge.EVENT_BUS) MinecraftForge.EVENT_BUS.register(this);
        try {
            Class.forName("net.minecraftforge.client.event.sound.SoundLoadEvent");
            MinecraftForge.EVENT_BUS.register(new SoundListener());
        } catch (ClassNotFoundException ignored) {
        }
        ConfigMenu.register();
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) ForgeClient.tick();
    }

    @SubscribeEvent
    public void texturesReady(TextureStitchEvent.Post event) {
        Dinged.reload();
    }

    public static final class SoundListener {
        @SubscribeEvent
        public void reload(SoundLoadEvent event) {
            Dinged.reload();
        }
    }
}
