package net.minecraft.client.gui;

public class GuiTextField {
    private String text;

    public GuiTextField(FontRenderer font, int x, int y, int width, int height) {}
    public GuiTextField(int id, FontRenderer font, int x, int y, int width, int height) {}
    public void func_146203_f(int length) {}
    public void func_146180_a(String value) { text = value; }
    public String func_146179_b() { return text; }
    public boolean enabled = true;
    public void func_146184_c(boolean enabled) { this.enabled = enabled; }
    public void func_146195_b(boolean focused) {}
    public void func_146178_a() {}
    public void func_146194_f() {}
    public boolean func_146201_a(char key, int code) { return false; }
    public void func_146192_a(int x, int y, int button) {}
}
