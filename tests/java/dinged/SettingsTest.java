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
        for (Notification event : Notification.values()) {
            assertTrue(initial.enabled(event));
            assertEquals(Settings.DEFAULT, initial.sound(event));
        }
        initial.volume = 45;
        initial.setSound(Notification.GAME, "bells.ogg");
        initial.setSound(Notification.WORLD, "modid:music.intro");
        initial.setSound(Notification.RESOURCES, "minecraft:block.note_block.pling");
        initial.set(Notification.SAVE, false);
        initial.save();
        Settings next = Settings.load(directory);
        assertEquals(45, next.volume);
        for (Notification event : Notification.values()) {
            assertEquals(initial.sound(event), next.sound(event));
            assertEquals(event != Notification.SAVE, next.enabled(event));
        }
        Files.write(initial.file(), Arrays.asList("volume=-1"));
        assertFalse(Settings.load(directory).enabled(Notification.GAME));
        Files.write(initial.file(), Arrays.asList("volume=900"));
        assertEquals(100, Settings.load(directory).volume);
    }

    @Test
    void savesVolumeThenEachEventAndItsSoundAndEscapesProperties() throws Exception {
        Settings config = Settings.load(directory);
        config.setSound(Notification.GAME, "bell\\test\nworldSaved=false");
        config.save();
        assertEquals(config.sound(Notification.GAME), Settings.load(directory).sound(Notification.GAME));
        assertTrue(Settings.load(directory).selected(Notification.SAVE));
        String[] keys = Files.readAllLines(config.file()).stream().filter(line -> !line.startsWith("#"))
                .map(line -> line.split("=")[0]).toArray(String[]::new);
        assertArrayEquals(new String[]{"volume", "gameLoaded", "gameLoadedSound", "worldLoaded", "worldLoadedSound",
                "worldSaved", "worldSavedSound", "resourcesLoaded", "resourcesLoadedSound"}, keys);
    }

    @Test
    void migratesOnlyGeneratedAlphabeticalFiles() throws Exception {
        Settings config = Settings.load(directory);
        config.volume = 38;
        config.setSound(Notification.WORLD, "bells.ogg");
        config.save();
        java.util.List<String> ordered = Files.readAllLines(config.file());
        java.util.List<String> old = Files.readAllLines(config.file());
        java.util.Collections.sort(old.subList(3, old.size()));
        Files.write(config.file(), old);
        Settings.load(directory);
        assertEquals(ordered, Files.readAllLines(config.file()));
        old.add("# personal note");
        Files.write(config.file(), old);
        Settings.load(directory);
        assertEquals(old, Files.readAllLines(config.file()));
    }

    @Test
    void onlySelectsLocalClips() throws Exception {
        Settings config = Settings.load(directory);
        assertNull(config.findSound("Default"));
        Path wav = Files.createFile(directory.resolve("sounds/ding.wav"));
        Path ogg = Files.createFile(directory.resolve("sounds/ding.ogg"));
        assertEquals(ogg, config.findSound("ding.ogg"));
        assertEquals(wav, config.findSound("ding.wav"));
        Files.createFile(directory.resolve("other.wav"));
        Files.createFile(directory.resolve("sounds/test.mp3"));
        for (String name : Arrays.asList("../other.wav", "..\\other.wav", "missing.ogg", "test.mp3")) {
            assertNull(config.findSound(name));
        }
        assertEquals(Arrays.asList("Default", "ding.ogg", "ding.wav", "a:first", "mod:bell"),
                new java.util.ArrayList<>(config.choices(Arrays.asList("mod:bell", "a:first", "mod:bell"))));
    }

    @Test
    void migratesOldSharedSoundIncludingAutomaticSelection() throws Exception {
        Path file = directory.resolve("dinged.properties");
        Files.write(file, Arrays.asList("sound=shared.wav", "gameLoaded=false", "volume=25"));
        Settings config = Settings.load(directory);
        assertEquals(25, config.volume);
        assertFalse(config.selected(Notification.GAME));
        for (Notification event : Notification.values()) assertEquals("shared.wav", config.sound(event));
        Files.createFile(directory.resolve("sounds/ding.ogg"));
        Files.write(file, Arrays.asList("sound=", "worldLoadedSound=mod:bell"));
        Settings updated = Settings.load(directory);
        assertEquals("ding.ogg", updated.sound(Notification.GAME));
        assertEquals("mod:bell", updated.sound(Notification.WORLD));
        assertTrue(Files.readAllLines(file).stream().anyMatch(line -> line.contains("config/dinged/sounds/")));
        updated.setSound(Notification.WORLD, "");
        assertEquals(Settings.DEFAULT, updated.sound(Notification.WORLD));
    }
}
