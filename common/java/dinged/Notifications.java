package dinged;

import java.util.function.Consumer;

final class Notifications {
    private final Consumer<Notification> play;
    private boolean started;
    private boolean reloading;
    private boolean joined;
    private boolean local;

    Notifications(Consumer<Notification> play) {
        this.play = play;
    }

    void tick(boolean loading, boolean screenOpen, boolean world, boolean player, boolean server) {
        if (loading) {
            reloading = started;
            return;
        }
        if (!started) {
            if (!screenOpen && !world) return;
            started = true;
            play.accept(Notification.GAME);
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
