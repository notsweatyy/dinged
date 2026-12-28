package dinged.fabric;

import dinged.Dinged;
import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import net.minecraft.class_388;

public final class LegacyModMenu implements ModMenuApi {
    private final Runnable open;

    public LegacyModMenu() {
        this(Dinged::openConfig);
    }

    LegacyModMenu(Runnable open) {
        this.open = open;
    }

    @Override
    public ConfigScreenFactory<class_388> getModConfigScreenFactory() {
        return parent -> new class_388() {
            @Override
            public void method_1044() {
                if (field_1229 == null || field_1229.field_3816 != this) return;
                field_1229.method_2928(parent);
                open.run();
            }
        };
    }
}
