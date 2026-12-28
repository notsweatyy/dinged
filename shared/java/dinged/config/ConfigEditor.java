package dinged.config;

import dinged.Dinged;
import dinged.Settings;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.logging.Level;

public final class ConfigEditor {
    public static void open(Settings settings) {
        File file = settings.file().toFile().getAbsoluteFile();
        try {
            edit(file);
        } catch (Exception | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Open settings at " + file, ex);
        }
    }

    private static void edit(File file) throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        try {
            if (os.startsWith("windows")) new ProcessBuilder("notepad.exe", file.getPath()).start();
            else if (os.startsWith("mac")) new ProcessBuilder("open", "-t", file.getPath()).start();
            else new ProcessBuilder("xdg-open", file.getPath()).start();
        } catch (IOException unavailable) {
            if (!Desktop.isDesktopSupported()) throw unavailable;
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.EDIT)) desktop.edit(file);
            else desktop.open(file);
        }
    }
}
