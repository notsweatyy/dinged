package dinged;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.sound.sampled.AudioInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BabricTest {
    @TempDir Path directory;

    @Test
    void firstLaunchUsesTheChimeUntilResourcesArrive() throws Exception {
        Path resources = directory.resolve("resources");
        assertNull(LegacySound.betaDing(resources));
        try (AudioInputStream chime = Audio.open(LegacySound.betaDing(resources))) {
            assertTrue(chime.getFrameLength() > 0);
        }
        Path older = installOrb(resources, "sound3");
        assertEquals(older, LegacySound.betaDing(resources));
        Path newer = installOrb(resources, "newsound");
        assertEquals(newer, LegacySound.betaDing(resources));
    }

    private Path installOrb(Path resources, String folder) throws IOException {
        Path random = Files.createDirectories(resources.resolve(folder).resolve("random"));
        return Files.createFile(random.resolve("orb.ogg"));
    }

    @Test
    void mappedClientPlaysEachEventOnceAndSkipsRemoteSaves() throws ReflectiveOperationException {
        Settings config = Settings.load(directory);
        config.setSound(Notification.GAME, "minecraft:random.click");
        config.setSound(Notification.WORLD, "minecraft:random.pop");
        config.setSound(Notification.SAVE, "minecraft:random.door_close");
        config.setSound(Notification.RESOURCES, "minecraft:random.splash");
        config.volume = 45;
        config.save();
        Client game = new Client();
        Dinged dinged = new Dinged(game, directory);
        dinged.update(false);
        dinged.update(false);
        dinged.update(true);
        dinged.update(false);
        game.field_2816 = null;
        for (boolean remote : new boolean[]{false, true}) {
            game.remote = remote;
            game.field_2804 = game.field_2806 = new Object();
            dinged.update(false);
            game.field_2804 = game.field_2806 = null;
            dinged.update(false);
        }
        assertEquals(Arrays.asList("random.click", "random.splash", "random.pop", "random.door_close", "random.pop"),
                game.field_2766.played);
        assertEquals(0.45f, game.field_2766.volume);
        config.volume = 0;
        config.save();
        dinged.update(true);
        dinged.update(false);
        assertEquals(5, game.field_2766.played.size());
    }

    static class Client {
        Object field_2816 = new Object();
        Object field_2804;
        Object field_2806;
        boolean remote;
        public final Engine field_2766 = new Engine();

        public boolean method_2138() {
            return remote;
        }
    }

    static class Engine {
        final List<String> played = new ArrayList<>();
        float volume;

        public void method_2009(String id, float volume, float pitch) {
            played.add(id);
            this.volume = volume;
        }
    }
}
