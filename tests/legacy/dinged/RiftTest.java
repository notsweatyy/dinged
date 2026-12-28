package dinged;

import org.dimdev.rift.listener.client.ClientTickable;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class RiftTest {
    @Test
    void onlyOpensTheFileForAnExplicitDingedClick() {
        AtomicInteger opens = new AtomicInteger();
        RiftMenu menu = new RiftMenu(opens::incrementAndGet);
        assertTrue(menu.hasConfigGui("dinged"));
        assertFalse(menu.hasConfigGui("other"));
        menu.openConfigGui("other");
        assertEquals(0, opens.get());
        menu.openConfigGui("dinged");
        assertEquals(1, opens.get());
    }

    @Test
    void hasAListenerForEachProductionSignature() throws Exception {
        Class<?> listener = Class.forName("DingedRift");
        assertTrue(ClientTickable.class.isAssignableFrom(listener));
        assertNotNull(listener.getConstructor().newInstance());
        for (RiftClient.Version version : RiftClient.Version.values()) {
            Class<?> client = Class.forName(version.client);
            assertSame(version, RiftClient.Version.of(client));
            Class<?>[] parameters = version == RiftClient.Version.MC_1_13
                    ? new Class<?>[0] : new Class<?>[]{client};
            assertEquals(void.class, listener.getMethod("clientTick", parameters).getReturnType());
        }
        assertThrows(IllegalArgumentException.class, () -> RiftClient.Version.of(Object.class));
    }

    @Test
    void registrationIsSilentAndReloadIsConsumedOnce() throws Exception {
        RiftClient client = new RiftClient();
        Manager resources = new Manager();
        client.watch(resources, Listener.class);
        assertEquals("Dinged", resources.listener.toString());
        assertEquals(resources.listener, resources.listener);
        assertFalse(client.takeReload());
        resources.listener.a(resources);
        resources.listener.a(resources);
        assertTrue(client.takeReload());
        assertFalse(client.takeReload());
        resources.listener.a(resources);
        assertTrue(client.takeReload());
    }

    interface Listener {
        void a(Manager resources);
    }

    static class Manager {
        Listener listener;

        public void a(Listener listener) {
            this.listener = listener;
            listener.a(this);
        }
    }
}
