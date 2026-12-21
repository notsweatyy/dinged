package dinged.fabric;

import net.minecraft.class_1600;
import net.minecraft.class_388;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LegacyModMenuTest {
    @Test
    void onlyAnActiveScreenOpensTheEditorAndRestoresTheParent() throws ReflectiveOperationException {
        class_1600 client = new class_1600() {
            public void method_2928(class_388 screen) {
                field_3816 = screen;
                screen.method_1044();
            }
        };
        class_388 parent = new class_388() {};
        client.method_2928(parent);
        AtomicInteger opens = new AtomicInteger();
        LegacyModMenu menu = new LegacyModMenu(opens::incrementAndGet);
        Field minecraft = class_388.class.getDeclaredField("field_1229");
        minecraft.setAccessible(true);
        for (int click = 1; click <= 2; click++) {
            class_388 screen = menu.getModConfigScreenFactory().create(parent);
            screen.method_1044();
            minecraft.set(screen, client);
            screen.method_1044();
            assertEquals(click - 1, opens.get());
            client.method_2928(screen);
            assertSame(parent, client.field_3816);
            screen.method_1044();
            assertEquals(click, opens.get());
        }
    }
}
