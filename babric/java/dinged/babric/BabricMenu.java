package dinged.babric;

import dinged.Dinged;
import io.github.prospector.modmenu.api.ModMenuApi;
import net.minecraft.class_32;

import java.util.function.Function;

public class BabricMenu implements ModMenuApi {
    public static final ModMenuApi INSTANCE = create();

    private static ModMenuApi create() {
        if (BabricMenu.class.getResource("/net/minecraft/class_32.class") != null) return new BetaMenu();
        ModMenuApi.addConfigOverride("dinged", Dinged::openConfig);
        return new BabricMenu();
    }

    @Override
    public String getModId() {
        return "dinged";
    }

    private static final class BetaMenu extends BabricMenu {
        @Override
        public Function<class_32, class_32> getConfigScreenFactory() {
            return parent -> new class_32() {
                @Override
                public void method_119() {
                    if (field_151 == null || field_151.field_2816 != this) return;
                    field_151.method_2112(parent);
                    Dinged.openConfig();
                }
            };
        }
    }
}
