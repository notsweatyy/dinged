package dinged.ornithe;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dinged.Dinged;
import net.minecraft.unmapped.C_85740840;

public final class OrnitheMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<C_85740840> getModConfigScreenFactory() {
        return parent -> new C_85740840() {
            @Override
            public void m_41805697() {
                if (f_78495264 == null || f_78495264.f_70816363 != this) return;
                f_78495264.m_52715402(parent);
                Dinged.openConfig();
            }
        };
    }
}
