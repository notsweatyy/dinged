package net.minecraftforge.fml.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import java.util.Set;

public interface IModGuiFactory {
    class RuntimeOptionCategoryElement {}
    interface RuntimeOptionGuiHandler {}
    void initialize(Minecraft client);
    Class<? extends GuiScreen> mainConfigGuiClass();
    Set<RuntimeOptionCategoryElement> runtimeGuiCategories();
    RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element);
}
