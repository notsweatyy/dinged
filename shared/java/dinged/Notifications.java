package dinged;

final class Notifications {
    interface Listener {
        void accept(Notification event);
    }

    private final Listener play;
    private boolean started;
    private boolean reloading;
    private boolean joined;
    private boolean local;

    Notifications(Listener play) {
        this.play = play;
    }

    static boolean blocksJoin(Object screen, String mappedPause) {
        if (screen == null) return false;
        String name = screen.getClass().getName();
        return !name.equals(mappedPause)
                && !name.equals("net.minecraft.client.gui.screens.PauseScreen")
                && !name.equals("net.minecraft.client.gui.screen.GameMenuScreen")
                && !name.equals("net.minecraft.client.gui.screen.IngameMenuScreen")
                && !name.equals("net.minecraft.client.gui.screen.InGameMenuScreen")
                && !name.equals("net.minecraft.client.gui.GuiIngameMenu");
    }

    void tick(boolean loading, boolean screenOpen, boolean world, boolean player, boolean server) {
        if (loading) {
            reloading = started;
            return;
        }
        if (!started) {
            if (!screenOpen && !world) return;
            started = true;
            String other = StartupSounds.enabledMod();
            if (other == null) play.accept(Notification.GAME);
            else Dinged.LOG.info("Skipping startup ding because " + other + " has its startup sound enabled");
        }
        if (reloading) {
            reloading = false;
            play.accept(Notification.RESOURCES);
        }
        if (world && player && !screenOpen && !joined) {
            joined = true;
            local = server;
            play.accept(Notification.WORLD);
        }
        if (joined && !world && !server) {
            joined = false;
            if (local) play.accept(Notification.SAVE);
            local = false;
        }
    }
}
