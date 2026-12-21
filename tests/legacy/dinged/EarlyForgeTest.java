package dinged;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EarlyForgeTest {
    @TempDir Path directory;

    @Test
    void findsTheOrbInTheLaunchersAssetsDirectory() throws Exception {
        Client game = new Client();
        game.field_110446_Y = directory.resolve("virtual/legacy").toFile();
        Dinged dinged = new Dinged(game, directory.resolve("config"));
        assertNull(dinged.startupOrb());
        Path folder = Files.createDirectories(game.field_110446_Y.toPath().resolve("sound/random"));
        Path orb = Files.createFile(folder.resolve("orb.ogg"));
        assertEquals(orb, dinged.startupOrb());
    }

    @Test
    void respectsBothSoundVolumeNames() throws Exception {
        Client game = new Client();
        game.A.b = 0.5f;
        game.field_71474_y.field_74340_b = 0.25f;
        assertEquals(40, LegacySound.startupVolume(game, Client.class.getDeclaredField("A"), 80));
        assertEquals(20, LegacySound.startupVolume(game, Client.class.getDeclaredField("field_71474_y"), 80));
    }

    @Test
    void mutedStartupDoesNotQueueALateDingOrDisableReloadSounds() throws Exception {
        Client game = new Client();
        Dinged dinged = new Dinged(game, directory);
        dinged.update(false);
        game.field_71474_y.field_74340_b = 1;
        dinged.update(false);
        assertEquals(0, game.field_71416_A.plays);
        dinged.update(true);
        dinged.update(false);
        assertEquals(1, game.field_71416_A.plays);
    }

    static class Client {
        Object field_71462_r = new Object();
        Object field_71441_e;
        Object field_71439_g;
        File field_110446_Y;
        Options A = new Options();
        Options field_71474_y = new Options();
        public Engine field_71416_A = new Engine();
    }

    static class Options {
        public float b;
        public float field_74340_b;
    }

    static class Engine {
        int plays;

        public void func_77366_a(String key, float volume, float pitch) {
            assertEquals("random.orb", key);
            plays++;
        }
    }
}
