package dinged.forge;

import dinged.Dinged;
import net.minecraft.client.gui.GuiScreen;

public final class SettingsScreen extends GuiScreen {
    private final GuiScreen parent;

    public SettingsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void func_73876_c() {
        field_146297_k.func_147108_a(parent);
        Dinged.openConfig();
    }
}
