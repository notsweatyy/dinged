package dinged.forge;

import dinged.Dinged;

import java.lang.reflect.Field;
import java.util.logging.Level;

final class Forge13Menu {
    private Field currentScreen;
    private boolean failed;

    void tick(Object client) {
        if (failed) return;
        try {
            if (currentScreen == null) currentScreen = client.getClass().getField("field_71462_r");
            Object screen = currentScreen.get(client);
            if (screen != null && screen.getClass().getName().equals("net.minecraftforge.fml.client.gui.GuiModList")) {
                enableConfig(screen);
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            failed = true;
            Dinged.LOG.log(Level.WARNING, "Could not enable the Forge 1.13 config button", ex);
        }
    }

    static void enableConfig(Object screen) throws ReflectiveOperationException {
        Object mod = read(screen, "selectedMod");
        if (mod == null || !"dinged".equals(mod.getClass().getMethod("getModId").invoke(mod))) return;
        Object button = read(screen, "configButton");
        if (button != null) button.getClass().getField("field_146124_l").setBoolean(button, true);
    }

    private static Object read(Object screen, String name) throws ReflectiveOperationException {
        Field field = screen.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(screen);
    }
}
