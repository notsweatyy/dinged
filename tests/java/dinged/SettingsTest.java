package dinged;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {
    @TempDir Path directory;

    @Test
    void createsDefaultsAndReadsEditsOnTheNextEvent() throws Exception {
        Settings initial = Settings.load(directory);
        assertTrue(Files.isRegularFile(initial.file()));
        assertTrue(Files.isDirectory(directory.resolve("sounds")));
        assertEquals(100, initial.volume);
        for (Notification event : Notification.values()) assertTrue(initial.enabled(event));
        initial.volume = 45;
        initial.sound = "bells.ogg";
        initial.set(Notification.SAVE, false);
        initial.save();
        Settings next = Settings.load(directory);
        assertEquals(45, next.volume);
        assertEquals(initial.sound, next.sound);
        for (Notification event : Notification.values()) assertEquals(event != Notification.SAVE, next.enabled(event));
        Files.write(initial.file(), Arrays.asList("volume=-1"));
        assertFalse(Settings.load(directory).enabled(Notification.GAME));
        Files.write(initial.file(), Arrays.asList("volume=900"));
        assertEquals(100, Settings.load(directory).volume);
    }

    @Test
    void onlySelectsLocalClips() throws Exception {
        Settings config = Settings.load(directory);
        assertNull(config.customSound());
        Path wav = Files.createFile(directory.resolve("sounds/ding.wav"));
        assertEquals(wav, config.customSound());
        Path ogg = Files.createFile(directory.resolve("sounds/ding.ogg"));
        assertEquals(ogg, config.customSound());
        config.sound = "ding.wav";
        assertEquals(wav, config.customSound());
        Files.createFile(directory.resolve("other.wav"));
        for (String name : Arrays.asList("../other.wav", "..\\other.wav", "missing.ogg", "test.mp3")) {
            config.sound = name;
            assertNull(config.customSound());
        }
    }
}
