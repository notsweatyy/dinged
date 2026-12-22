import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EarlyMenuTest {
    static class Gated {
        public void onTickInGUI(float tick, Object client, apn screen) {}
    }

    static class Normal {
        public void onTickInGUI(float tick, Object client, aul screen) {}
    }

    static class Manager {
        private boolean c;
    }

    @Test
    void usesWatcherOnlyForAffectedScreens() {
        assertTrue(EarlyMenu.needsWatcher(Gated.class));
        assertFalse(EarlyMenu.needsWatcher(Normal.class));
        assertFalse(EarlyMenu.needsWatcher(Object.class));
    }

    @Test
    void audioWaitIsBoundedAndInterruptible() throws Exception {
        Manager manager = new Manager();
        assertFalse(SoundStartup.awaitReady(manager, 0));
        Thread.currentThread().interrupt();
        assertThrows(InterruptedException.class, () -> SoundStartup.awaitReady(manager, 2000));
        manager.c = true;
        assertTrue(SoundStartup.awaitReady(manager, 0));
    }
}

class apn {}
class aul {}
