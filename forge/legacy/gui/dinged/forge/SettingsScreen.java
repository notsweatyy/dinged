package dinged.forge;

import dinged.Dinged;
import dinged.Notification;
import dinged.Settings;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.util.logging.Level;

public final class SettingsScreen extends GuiScreen {
    private static final Notification[] EVENTS = Notification.values();
    private final GuiScreen parent;
    private final Settings settings;
    private final GuiTextField[] sounds = new GuiTextField[EVENTS.length];
    private GuiTextField volume;
    private Method click;
    private boolean invalidVolume;

    public SettingsScreen(GuiScreen parent) {
        this(parent, Settings.load(Paths.get("config", "dinged")));
    }

    SettingsScreen(GuiScreen parent, Settings settings) {
        this.parent = parent;
        this.settings = settings;
    }

    @Override
    public void func_73866_w_() {
        int x = field_146294_l / 2;
        int y = field_146295_m / 2 - 75;
        field_146292_n.clear();
        volume = input(0, x + 8, y, 48, 3, volume == null ? Integer.toString(settings.volume) : volume.func_146179_b());
        for (Notification event : EVENTS) {
            int i = event.ordinal();
            int row = y + 26 + 24 * i;
            field_146292_n.add(new GuiButton(i, x - 150, row, 146, 20, label(event)));
            String text = sounds[i] == null ? settings.sound(event) : sounds[i].func_146179_b();
            sounds[i] = input(i + 1, x + 8, row, 140, 256, text);
            sounds[i].func_146184_c(settings.selected(event));
        }
        field_146292_n.add(new GuiButton(10, x - 150, y + 146, 146, 20, "Done"));
        field_146292_n.add(new GuiButton(11, x + 4, y + 146, 146, 20, "Cancel"));
    }

    private GuiTextField input(int id, int x, int y, int width, int length, String text) {
        GuiTextField field;
        try {
            field = new GuiTextField(id, field_146289_q, x, y + 2, width, 16);
        } catch (NoSuchMethodError legacy) {
            field = new GuiTextField(field_146289_q, x, y + 2, width, 16);
        }
        field.func_146203_f(length);
        field.func_146180_a(text);
        return field;
    }

    private String label(Notification event) {
        return event.label + (settings.selected(event) ? ": ON" : ": OFF");
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partial) {
        int x = field_146294_l / 2;
        int y = field_146295_m / 2 - 75;
        func_146276_q_();
        func_73732_a(field_146289_q, "Dinged", x, y - 24, 0xffffff);
        func_73732_a(field_146289_q, "Volume (0-100)", x - 77, y + 6, invalidVolume ? 0xff6666 : 0xffffff);
        func_73732_a(field_146289_q, Settings.HELP, x, y + 128, 0xcccccc);
        volume.func_146194_f();
        for (GuiTextField field : sounds) field.func_146194_f();
        super.func_73863_a(mouseX, mouseY, partial);
    }

    @Override
    public void func_73876_c() {
        volume.func_146178_a();
        for (GuiTextField field : sounds) field.func_146178_a();
    }

    @Override
    protected void func_73864_a(int x, int y, int button) {
        try {
            if (click == null) click = GuiTextField.class.getMethod("func_146192_a", int.class, int.class, int.class);
            click.invoke(volume, x, y, button);
            for (Notification event : EVENTS) {
                if (settings.selected(event)) click.invoke(sounds[event.ordinal()], x, y, button);
            }
        } catch (ReflectiveOperationException ex) {
            Dinged.LOG.log(Level.WARNING, "Could not focus Dinged text field", ex);
        }
        super.func_73864_a(x, y, button);
    }

    @Override
    protected void func_73869_a(char key, int code) {
        if (code == 1) field_146297_k.func_147108_a(parent);
        else if (code == 28 || code == 156) save();
        else if (volume.func_146201_a(key, code)) invalidVolume = false;
        else for (GuiTextField field : sounds) if (field.func_146201_a(key, code)) break;
    }

    @Override
    protected void func_146284_a(GuiButton button) {
        int id = button.field_146127_k;
        if (id == 10) save();
        else if (id == 11) field_146297_k.func_147108_a(parent);
        else if (id >= 0 && id < EVENTS.length) {
            Notification event = EVENTS[id];
            settings.set(event, !settings.selected(event));
            button.field_146126_j = label(event);
            sounds[id].func_146195_b(false);
            sounds[id].func_146184_c(settings.selected(event));
        }
    }

    private void save() {
        try {
            int value = Integer.parseInt(volume.func_146179_b().trim());
            if (value < 0 || value > 100) throw new NumberFormatException();
            settings.volume = value;
        } catch (NumberFormatException invalid) {
            invalidVolume = true;
            volume.func_146195_b(true);
            return;
        }
        for (Notification event : EVENTS) settings.setSound(event, sounds[event.ordinal()].func_146179_b());
        settings.save();
        field_146297_k.func_147108_a(parent);
    }
}
