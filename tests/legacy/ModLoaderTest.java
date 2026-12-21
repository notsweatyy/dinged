import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModLoaderTest {
    @Test
    void registersBothMinecraft11HooksAndKeepsThemActive() {
        mod_Dinged mod = new mod_Dinged();
        mod.load();
        assertSame(mod, ModLoader.game);
        assertSame(mod, ModLoader.gui);
        assertTrue(mod.OnTickInGame(0, null));
        assertTrue(mod.OnTickInGUI(0, null, null));
    }
}

class ModLoader {
    static BaseMod game;
    static BaseMod gui;

    public static void SetInGameHook(BaseMod mod, boolean enable, boolean clock) {
        assertTrue(enable);
        assertTrue(clock);
        game = mod;
    }

    public static void SetInGUIHook(BaseMod mod, boolean enable, boolean clock) {
        assertTrue(enable);
        assertFalse(clock);
        gui = mod;
    }
}
