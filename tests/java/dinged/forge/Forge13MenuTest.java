package dinged.forge;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Forge13MenuTest {
    private Forge13MenuTest selectedMod;
    private final Forge13MenuTest configButton = this;
    public boolean field_146124_l;
    private String id;

    public String getModId() {
        return id;
    }

    @Test
    void onlyEnablesDinged() throws ReflectiveOperationException {
        Forge13Menu.enableConfig(this);
        assertFalse(field_146124_l);
        selectedMod = this;
        id = "another_mod";
        Forge13Menu.enableConfig(this);
        assertFalse(field_146124_l);
        id = "dinged";
        Forge13Menu.enableConfig(this);
        assertTrue(field_146124_l);
    }
}
