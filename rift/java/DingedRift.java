import dinged.RiftClient;
import org.dimdev.rift.listener.client.ClientTickable;

public final class DingedRift implements ClientTickable {
    private final RiftClient client = new RiftClient();

    @Override
    public void clientTick() {
        client.tick(cfi.s());
    }

    public void clientTick(cfs minecraft) {
        client.tick(minecraft);
    }

    public void clientTick(cft minecraft) {
        client.tick(minecraft);
    }
}
