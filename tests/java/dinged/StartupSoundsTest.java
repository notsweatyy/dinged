package dinged;

import icyllis.modernui.mc.UIManager;
import me.ichun.mods.ding.common.Ding;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static dinged.Notification.*;
import static org.junit.jupiter.api.Assertions.*;

class StartupSoundsTest {
    @AfterEach
    void reset() {
        Ding.config = null;
        me.ichun.mods.ding.common.core.Ding.postInit = false;
        me.ichun.mods.ding.common.core.Ding.playOn = 0;
        UIManager.sDingEnabled = false;
        UIManager.sDingVolume = 0;
    }

    @Test
    void checksBothModsAndRespectsMute() {
        Ding config = new Ding();
        Ding.config = config;
        UIManager.sDingVolume = 0.25f;
        assertNull(StartupSounds.enabledMod());
        config.playOnLoad = true;
        assertEquals("Ding", StartupSounds.enabledMod());
        config.volume = 0;
        assertNull(StartupSounds.enabledMod());
        UIManager.sDingEnabled = true;
        assertEquals("Modern UI", StartupSounds.enabledMod());
        UIManager.sDingVolume = 0;
        assertNull(StartupSounds.enabledMod());
    }

    @Test
    void unknownConfigDoesNotSilenceDinged() {
        Ding.config = new Object();
        assertNull(StartupSounds.enabledMod());
        Ding.config = new ForgeConfig();
        assertEquals("Ding", StartupSounds.enabledMod());
    }

    public static class ForgeConfig {
        public final ForgeConfig playOnLoad = this;

        public boolean get() {
            return true;
        }
    }

    @Test
    void checksOnlyLegacyModesThatIncludeStartup() {
        me.ichun.mods.ding.common.core.Ding.playOn = 1;
        assertNull(StartupSounds.enabledMod());
        me.ichun.mods.ding.common.core.Ding.postInit = true;
        assertEquals("Ding", StartupSounds.enabledMod());
        me.ichun.mods.ding.common.core.Ding.playOn = 2;
        assertNull(StartupSounds.enabledMod());
        me.ichun.mods.ding.common.core.Ding.playOn = 3;
        assertEquals("Ding", StartupSounds.enabledMod());
    }

    @Test
    void skipsStartupOnceAndLeavesOtherEventsAlone() {
        UIManager.sDingEnabled = true;
        UIManager.sDingVolume = 0.5f;
        List<Notification> played = new ArrayList<>();
        Notifications client = new Notifications(played::add);
        client.tick(false, true, false, false, false);
        assertTrue(UIManager.sDingEnabled);
        UIManager.sDingEnabled = false;
        client.tick(false, true, false, false, false);
        client.tick(false, false, true, true, true);
        client.tick(false, true, false, false, false);
        client.tick(true, true, false, false, false);
        client.tick(false, true, false, false, false);
        assertEquals(Arrays.asList(WORLD, SAVE, RESOURCES), played);
    }
}
