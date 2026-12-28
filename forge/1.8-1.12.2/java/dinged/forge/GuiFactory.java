package dinged.forge;

import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import java.util.Collections;
import java.util.Set;

public final class GuiFactory implements IModGuiFactory {
    public void initialize(Minecraft client) {
    }

    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigMenu.available() ? ConfigMenu.class : SettingsScreen.class;
    }

    public boolean hasConfigGui() {
        return true;
    }

    public GuiScreen createConfigGui(GuiScreen parent) {
        return ConfigMenu.available() ? new ConfigMenu(parent) : new SettingsScreen(parent);
    }

    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return Collections.emptySet();
    }

    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }
}
