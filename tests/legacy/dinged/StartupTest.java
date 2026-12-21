package dinged;

import org.junit.jupiter.api.Test;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class StartupTest {
    private final Startup startup = new Startup();

    private boolean tick(long millis, boolean reload, boolean ready) {
        return startup.advance(TimeUnit.MILLISECONDS.toNanos(millis), reload, ready);
    }

    @Test
    void readyMenuPlaysOnTheFirstTick() {
        assertTrue(tick(0, false, true));
        assertEquals(0, startup.reloads());
    }

    @Test
    void waitsOnlyForRestartAndActiveReloads() {
        assertFalse(tick(0, true, true));
        assertFalse(tick(50, false, false));
        assertFalse(tick(150, true, true));
        assertTrue(tick(200, false, true));
        assertEquals(2, startup.reloads());
        assertTrue(tick(250, true, false));
        assertEquals(2, startup.reloads());
    }

    @Test
    void brokenEngineCannotBlockStartupForever() {
        assertFalse(tick(0, false, false));
        assertFalse(tick(7999, true, false));
        assertTrue(tick(8000, false, false));
    }

    @Test
    void checksForgeReadinessAndAllowsOlderClients() {
        assertTrue(LegacySound.ready(new Object()));
        Client client = new Client();
        assertFalse(LegacySound.ready(client));
        client.handler = new Handler();
        assertFalse(LegacySound.ready(client));
        client.handler.field_147694_f.field_148617_f = true;
        assertTrue(LegacySound.ready(client));
    }

    static class Client {
        Handler handler;
        public Handler func_147118_V() {
            return handler;
        }
    }

    static class Handler {
        private final Manager field_147694_f = new Manager();
    }

    static class Manager {
        private boolean field_148617_f;
    }
}
