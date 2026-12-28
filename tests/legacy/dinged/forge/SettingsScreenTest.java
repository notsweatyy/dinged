package dinged.forge;

import dinged.Notification;
import dinged.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SettingsScreenTest {
    @TempDir Path directory;
    private final GuiScreen parent = new GuiScreen() {};
    private GuiScreen current;

    private SettingsScreen open() throws Exception {
        SettingsScreen screen = new SettingsScreen(parent, Settings.load(directory));
        Field client = GuiScreen.class.getDeclaredField("field_146297_k");
        client.setAccessible(true);
        client.set(screen, new Minecraft() {
            public void func_147108_a(GuiScreen next) { current = next; }
        });
        current = screen;
        screen.func_73866_w_();
        return screen;
    }

    private GuiTextField[] sounds(SettingsScreen screen) throws Exception {
        Field fields = SettingsScreen.class.getDeclaredField("sounds");
        fields.setAccessible(true);
        return (GuiTextField[]) fields.get(screen);
    }

    @Test
    void missingOneConfigLeavesTheNativeMenuAvailable() {
        ConfigMenu.register();
        assertFalse(ConfigMenu.available());
    }

    @Test
    void disabledChoiceSurvivesResizeAndSave() throws Exception {
        SettingsScreen screen = open();
        int id = Notification.RESOURCES.ordinal();
        sounds(screen)[id].func_146180_a("bell.ogg");
        screen.func_146284_a(new GuiButton(id, 0, 0, 0, 0, ""));
        assertFalse(sounds(screen)[id].enabled);
        screen.func_73866_w_();
        assertFalse(sounds(screen)[id].enabled);
        screen.func_73869_a('\n', 28);
        assertSame(parent, current);
        Settings saved = Settings.load(directory);
        assertFalse(saved.selected(Notification.RESOURCES));
        assertEquals("bell.ogg", saved.sound(Notification.RESOURCES));
    }

    @Test
    void invalidVolumeKeepsScreenOpenAndEscapeDiscardsEdits() throws Exception {
        SettingsScreen screen = open();
        Field volume = SettingsScreen.class.getDeclaredField("volume");
        volume.setAccessible(true);
        ((GuiTextField) volume.get(screen)).func_146180_a("101");
        sounds(screen)[0].func_146180_a("bell.ogg");
        screen.func_73869_a('\n', 28);
        assertSame(screen, current);
        screen.func_73869_a(' ', 1);
        assertSame(parent, current);
        assertEquals(Settings.DEFAULT, Settings.load(directory).sound(Notification.GAME));
    }
}
