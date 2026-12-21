package dinged;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LegacyFabricTest {
    @TempDir Path directory;
    private final Client game = new Client();
    private final Engine engine = game.field_3759;

    @Test
    void startupAndReloadWaitForAudioAndUseCurrentSettings() throws ReflectiveOperationException {
        Dinged dinged = new Dinged(game, directory);
        dinged.update(false);
        dinged.update(true);
        assertTrue(engine.played.isEmpty());
        engine.field_2265 = true;
        dinged.update(false);
        assertEquals(Arrays.asList("random.orb"), engine.played);

        Settings settings = Settings.load(directory);
        settings.setSound(Notification.RESOURCES, "minecraft:random.click");
        settings.volume = 35;
        settings.save();
        engine.field_2265 = false;
        dinged.update(true);
        dinged.update(false);
        assertEquals(1, engine.played.size());
        engine.field_2265 = true;
        dinged.update(false);
        dinged.update(false);
        assertEquals(Arrays.asList("random.orb", "random.click"), engine.played);
        assertEquals(0.35f, engine.volume);
    }

    @Test
    void savesOnlyAfterTheLocalServerStops() throws ReflectiveOperationException {
        engine.field_2265 = true;
        Settings settings = Settings.load(directory);
        settings.set(Notification.GAME, false);
        settings.setSound(Notification.WORLD, "minecraft:random.click");
        settings.setSound(Notification.SAVE, "minecraft:random.pop");
        settings.save();
        Dinged dinged = new Dinged(game, directory);
        dinged.update(false);
        game.field_3803 = game.field_3805 = game.field_3784 = new Object();
        dinged.update(false);
        assertTrue(engine.played.isEmpty());
        game.field_3816 = null;
        dinged.update(false);
        game.field_3803 = game.field_3805 = null;
        dinged.update(false);
        assertEquals(Arrays.asList("random.click"), engine.played);
        game.field_3784 = null;
        dinged.update(false);
        game.field_3803 = game.field_3805 = new Object();
        dinged.update(false);
        game.field_3803 = game.field_3805 = null;
        dinged.update(false);
        assertEquals(Arrays.asList("random.click", "random.pop", "random.click"), engine.played);
    }

    @Test
    void laterClientsKeepTheirSoundEngineInsideTheManager() {
        Manager manager = new Manager();
        Object client = new Object() {
            final Manager field_7626 = manager;
        };
        assertFalse(LegacySound.fabricReady(client));
        manager.field_8217.field_2265 = true;
        assertTrue(LegacySound.fabricReady(client));
    }

    static class Client {
        Object field_3816 = new Object();
        Object field_3803;
        Object field_3805;
        Object field_3784;
        public final Engine field_3759 = new Engine();
    }

    static class Manager {
        final Engine field_8217 = new Engine();
    }

    static class Engine {
        boolean field_2265;
        final List<String> played = new ArrayList<>();
        float volume;

        public void method_1710(String id, float volume, float pitch) {
            played.add(id);
            this.volume = volume;
        }
    }
}
