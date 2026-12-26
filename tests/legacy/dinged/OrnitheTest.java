package dinged;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static dinged.Notification.*;
import static org.junit.jupiter.api.Assertions.*;

class OrnitheTest {
    private final List<Notification> events = new ArrayList<>();

    @Test
    void waitsForOverlayAndIgnoresMultiplayerExit() throws Exception {
        Release client = new Release();
        Ornithe adapter = new Ornithe(client, events::add);
        adapter.update();
        assertTrue(events.isEmpty());
        client.f_28635024 = null;
        adapter.update();
        client.f_28635024 = new Object();
        adapter.update();
        adapter.update();
        client.f_28635024 = null;
        adapter.update();
        for (boolean local : new boolean[]{true, false, true}) {
            client.f_70816363 = null;
            client.f_54883745 = local ? new Object() : null;
            client.f_26407825 = client.f_28396371 = new Object();
            adapter.update();
            adapter.update();
            client.f_70816363 = new Object();
            client.f_26407825 = client.f_28396371 = null;
            adapter.update();
            client.f_54883745 = null;
            adapter.update();
        }
        assertEquals(Arrays.asList(GAME, RESOURCES, WORLD, SAVE, WORLD, WORLD, SAVE), events);
    }

    @Test
    void pauseMenuDoesNotHoldWorldDingUntilResume() throws Exception {
        Release client = new Release();
        client.f_28635024 = null;
        Ornithe adapter = new Ornithe(client, events::add);
        adapter.update();
        client.f_26407825 = client.f_28396371 = new Object();
        adapter.update();
        assertEquals(Arrays.asList(GAME), events);
        client.f_70816363 = new net.minecraft.unmapped.C_55401126();
        adapter.update();
        assertEquals(Arrays.asList(GAME, WORLD), events);
        client.f_70816363 = null;
        adapter.update();
        assertEquals(Arrays.asList(GAME, WORLD), events);
    }

    @Test
    void findsLegacyAssetsOnlyUnderRecognizedPrismInstances(@TempDir Path root) throws Exception {
        Path game = Files.createDirectories(root.resolve("instances/beta/minecraft"));
        Path assets = root.resolve("assets");
        Path legacy = assets.resolve("virtual/legacy");
        Path orb = Files.createDirectories(legacy.resolve("sound/random")).resolve("orb.ogg");
        assertNull(OrnitheSound.assetOrb(assets));
        Files.createFile(orb);
        assertEquals(orb, OrnitheSound.assetOrb(legacy));
        assertEquals(orb, OrnitheSound.assetOrb(assets));
        assertNull(OrnitheSound.prismOrb(game));
        Files.createFile(game.getParent().resolve("instance.cfg"));
        assertEquals(orb, OrnitheSound.prismOrb(game));
    }

    @Test
    void cachedOrbRespectsAlphaToggleAndBetaVolume() {
        class Alpha { boolean f_00260881; }
        class BetaOptions { float f_00260881 = 0.25f; }
        class Game { Object f_58088711 = new Alpha(); }
        Game game = new Game();
        assertEquals(0, OrnitheSound.fallbackVolume(game, 80));
        game.f_58088711 = new BetaOptions();
        assertEquals(20, OrnitheSound.fallbackVolume(game, 80));
    }

    @Test
    void classicCanStartDirectlyInAWorldWithoutAScreenOrAudio() throws Exception {
        Classic client = new Classic();
        Ornithe adapter = new Ornithe(client, events::add);
        adapter.update();
        client.f_26407825 = new Object();
        adapter.update();
        client.f_28396371 = new Object();
        adapter.update();
        adapter.update();
        assertEquals(Collections.singletonList(GAME), events);
    }

    @Test
    void genOneChecksRemoteWorldBeforePlayerLeaves() throws Exception {
        Beta client = new Beta();
        Ornithe adapter = new Ornithe(client, events::add);
        adapter.update();
        for (boolean remote : new boolean[]{false, true}) {
            client.remote = remote;
            client.f_0723335 = null;
            client.f_5854988 = client.f_6058446 = new Object();
            adapter.update();
            client.f_0723335 = new Object();
            client.f_5854988 = client.f_6058446 = null;
            adapter.update();
        }
        assertEquals(Arrays.asList(GAME, WORLD, SAVE, WORLD), events);
    }

    @Test
    void waitsForEngineAndHonorsVolumeAndSoundSelection(@TempDir Path directory) throws Exception {
        Release client = new Release();
        OrnitheSound sound = new OrnitheSound(client, directory);
        Settings config = Settings.load(directory);
        config.setSound(GAME, "minecraft:random.click");
        config.volume = 40;
        config.save();
        Engine engine = client.f_52467463;
        sound.accept(GAME);
        sound.flush();
        assertNull(engine.played);
        engine.f_13691464 = true;
        sound.flush();
        assertEquals("random.click", engine.played);
        assertEquals(0.4f, engine.volume);
        assertFalse(sound.playGameSound(engine, "Default", 1));
        engine.played = null;
        config.volume = 0;
        config.save();
        sound.accept(GAME);
        sound.flush();
        assertNull(engine.played);
    }

    static class Classic {
        Object f_26407825, f_28396371;
    }

    static class Release extends Classic {
        Object f_70816363 = new Object(), f_28635024 = new Object(), f_54883745;
        Engine f_52467463 = new Engine();
    }

    static class Beta {
        Object f_0723335 = new Object(), f_5854988, f_6058446;
        boolean remote;
        public boolean m_2812472() { return remote; }
    }

    static class Engine {
        boolean f_13691464;
        Engine f_00841376 = this;
        Map<String, String> f_95201927 = Collections.singletonMap("random.click", "click");
        String played;
        float volume;

        public void m_61706856(String name, float gain, float pitch) {
            played = name;
            volume = gain;
        }
    }
}
