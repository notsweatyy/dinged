package dinged.fabric;

import dinged.Dinged;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;

public final class MappingCheck implements PreLaunchEntrypoint {
    private static final String MESSAGE = "For some reason, 1.7.9 has incorrect mappings, so no ding ding ding :(\n"
            + "Why are you on 1.7.9 anyway?";

    @Override
    public void onPreLaunch() {
        boolean affected = FabricLoader.getInstance().getModContainer("minecraft")
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.7.9"))
                .orElse(false);
        if (!affected || getClass().getClassLoader().getResource("net/minecraft/class_1600.class") != null) return;
        Dinged.disable();
        Dinged.LOG.warning(MESSAGE);
        try {
            if (!GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null, MESSAGE, "Dinged", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException | LinkageError | java.awt.AWTError error) {
            Dinged.LOG.fine(error.toString());
        }
    }
}
