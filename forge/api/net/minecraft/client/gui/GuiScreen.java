package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;

public abstract class GuiScreen {
    protected Minecraft field_146297_k;
    protected FontRenderer field_146289_q;
    protected List<GuiButton> field_146292_n = new ArrayList<>();
    public int field_146294_l;
    public int field_146295_m;
    public void func_73876_c() {}
    public void func_73866_w_() {}
    public void func_73863_a(int x, int y, float partial) {}
    protected void func_73864_a(int x, int y, int button) {}
    protected void func_73869_a(char key, int code) {}
    protected void func_146284_a(GuiButton button) {}
    public void func_146276_q_() {}
    public void func_73732_a(FontRenderer font, String text, int x, int y, int color) {}
}
