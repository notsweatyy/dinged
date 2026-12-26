package dinged;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static dinged.Notification.*;
import static org.junit.jupiter.api.Assertions.*;

class NotificationsTest {
    private final List<Notification> sounds = new ArrayList<>();
    private final Notifications client = new Notifications(sounds::add);

    @Test
    void startupIsNotAResourceReload() {
        client.tick(false, false, false, false, false);
        client.tick(true, true, false, false, false);
        assertTrue(sounds.isEmpty());
        menu();
        menu();
        assertEquals(Arrays.asList(GAME), sounds);
        client.tick(true, true, false, false, false);
        client.tick(true, true, false, false, false);
        menu();
        menu();
        assertEquals(Arrays.asList(GAME, RESOURCES), sounds);
    }

    @Test
    void singleplayerWaitsForTheLoadingScreenAndServerShutdown() {
        menu();
        client.tick(false, true, true, true, true);
        assertEquals(Arrays.asList(GAME), sounds);
        client.tick(false, false, true, true, true);
        client.tick(false, true, true, true, true);
        client.tick(false, false, true, true, true);
        client.tick(false, true, false, false, true);
        assertEquals(Arrays.asList(GAME, WORLD), sounds);
        menu();
        menu();
        assertEquals(Arrays.asList(GAME, WORLD, SAVE), sounds);
    }

    @Test
    void pauseMenuAllowsOneWorldDingWhileLoadingAndOtherScreensStillBlock() {
        menu();
        Object pause = new Object();
        String pauseName = pause.getClass().getName();
        boolean blocked = Notifications.blocksJoin(pause, pauseName);
        assertFalse(blocked);
        assertFalse(Notifications.blocksJoin(null, pauseName));
        assertTrue(Notifications.blocksJoin("loading", pauseName));
        assertTrue(Notifications.blocksJoin(pause, null));
        client.tick(false, true, true, true, true);
        client.tick(false, blocked, true, false, true);
        assertEquals(Arrays.asList(GAME), sounds);
        client.tick(false, blocked, true, true, true);
        assertEquals(Arrays.asList(GAME, WORLD), sounds);
        client.tick(false, blocked, true, true, true);
        client.tick(false, false, true, true, true);
        assertEquals(Arrays.asList(GAME, WORLD), sounds);
    }

    @Test
    void multiplayerReconnectsAndReloadsWithoutSaveDings() {
        menu();
        client.tick(false, false, true, false, false);
        client.tick(false, false, true, true, false);
        client.tick(true, false, true, true, false);
        client.tick(false, false, true, true, false);
        menu();
        client.tick(false, false, true, true, false);
        menu();
        assertEquals(Arrays.asList(GAME, WORLD, RESOURCES, WORLD), sounds);
    }

    private void menu() {
        client.tick(false, true, false, false, false);
    }
}
