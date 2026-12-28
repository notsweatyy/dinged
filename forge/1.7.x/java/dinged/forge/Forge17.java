package dinged.forge;

import dinged.Dinged;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.event.sound.SoundLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

@Mod(modid = "dinged", name = "Dinged", useMetadata = true, acceptedMinecraftVersions = "[1.7.2,1.8)",
        acceptableRemoteVersions = "*", guiFactory = "dinged.forge.GuiFactory")
public final class Forge17 {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (!event.getSide().isClient()) return;
        FMLCommonHandler.instance().bus().register(this);
        if (FMLCommonHandler.instance().bus() != MinecraftForge.EVENT_BUS) MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) ForgeClient.tick();
    }

    @SubscribeEvent
    public void reload(SoundLoadEvent event) {
        Dinged.reload();
    }

    @SubscribeEvent
    public void texturesReady(TextureStitchEvent.Post event) {
        Dinged.reload();
    }
}
