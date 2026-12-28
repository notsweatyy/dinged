package dinged.neoforge;

import dinged.Dinged;
import dinged.config.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.logging.Level;

@Mod(value = "dinged", dist = Dist.CLIENT)
public final class DingedNeoForge {
    public DingedNeoForge() {
        try {
            try {
                Class<?> api = Class.forName("net.neoforged.neoforge.client.gui.IConfigScreenFactory");
                register(api, ConfigScreen.factory(api));
            } catch (ClassNotFoundException ignored) {
                Class<?> api = Class.forName("net.neoforged.neoforge.client.ConfigScreenHandler$ConfigScreenFactory");
                BiFunction<Object, Object, Object> open = (client, parent) -> ConfigScreen.open(parent);
                register(api, api.getConstructor(BiFunction.class).newInstance(open));
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            Dinged.LOG.log(Level.WARNING, "NeoForge config screen unavailable", ex);
        }
    }

    private static void register(Class<?> api, Object factory) throws ReflectiveOperationException {
        ModLoadingContext.class.getMethod("registerExtensionPoint", Class.class, Supplier.class)
                .invoke(ModLoadingContext.get(), api, (Supplier<?>) () -> factory);
    }
}
