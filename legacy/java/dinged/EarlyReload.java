package dinged;

import org.lwjgl.input.Keyboard;
import java.lang.reflect.Field;

final class EarlyReload {
    private final Field pack;
    private String previous;
    private boolean held;

    static EarlyReload create(Field options) {
        for (String name : new String[]{"m", "l", "k", "j"}) {
            try {
                Field pack = options.getType().getField(name);
                if (pack.getType() == String.class) return new EarlyReload(pack);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return new EarlyReload(null);
    }

    EarlyReload(Field pack) {
        this.pack = pack;
    }

    boolean poll(Object options, boolean playing) throws IllegalAccessException {
        boolean down = Keyboard.isCreated() && Keyboard.isKeyDown(61)
                && (Keyboard.isKeyDown(20) || Keyboard.isKeyDown(31));
        return changed(pack == null || options == null ? null : (String) pack.get(options), playing, down);
    }

    boolean changed(String selected, boolean playing, boolean down) {
        boolean switched = previous != null && selected != null && !previous.equals(selected);
        previous = selected;
        boolean pressed = playing && down && !held;
        held = down;
        return switched || pressed;
    }
}
