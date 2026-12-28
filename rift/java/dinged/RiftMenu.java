package dinged;

import me.shedaniel.listener.OpenModConfigListener;
import org.dimdev.riftloader.RiftLoader;

final class RiftMenu implements OpenModConfigListener {
    private final Runnable open;

    RiftMenu(Runnable open) {
        this.open = open;
    }

    static void register() {
        RiftLoader.instance.addListener(OpenModConfigListener.class, new RiftMenu(Dinged::openConfig));
    }

    @Override
    public boolean hasConfigGui(String modid) {
        return "dinged".equals(modid);
    }

    @Override
    public void openConfigGui(String modid) {
        if (hasConfigGui(modid)) open.run();
    }
}
