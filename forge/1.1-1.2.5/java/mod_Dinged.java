import dinged.Dinged;
import net.minecraft.client.Minecraft;

public final class mod_Dinged extends BaseMod {
    public String getVersion() {
        return "1.1-1.2.5";
    }

    public void load() {
        try {
            ModLoader.setInGameHook(this, true, true);
            ModLoader.setInGUIHook(this, true, false);
        } catch (NoSuchMethodError older) {
            ModLoader.SetInGameHook(this, true, true);
            ModLoader.SetInGUIHook(this, true, false);
        }
    }

    public boolean OnTickInGame(float partial, Minecraft client) {
        return onTickInGame(partial, client);
    }

    public boolean OnTickInGUI(float partial, Minecraft client, ug screen) {
        return onTickInGame(partial, client);
    }

    public boolean onTickInGame(float partial, Minecraft client) {
        Dinged.tick(client);
        return true;
    }

    public boolean onTickInGUI(float partial, Minecraft client, ug screen) {
        return onTickInGame(partial, client);
    }

    public boolean onTickInGUI(float partial, Minecraft client, vl screen) {
        return onTickInGame(partial, client);
    }

    public boolean onTickInGUI(float partial, Minecraft client, vp screen) {
        return onTickInGame(partial, client);
    }
}
